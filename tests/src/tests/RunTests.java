package tests;

import controller.SnoopController;
import database.Database;
import java.awt.image.BufferedImage;
import java.io.File;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import javax.imageio.ImageIO;
import licensing.License;
import model.Cliente;
import model.Devolucao;
import model.Filme;
import model.Locacao;
import model.Usuario;
import security.Session;
import util.AppException;
import util.Exporter;
import util.Validation;

public final class RunTests {
    private static final String SUFFIX = UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    private static final String ADMIN_LOGIN = "Evanei Freitas";
    private static final String ADMIN_PASSWORD = "@mmde0566ev";
    private static final SnoopController CONTROLLER = new SnoopController();
    private static int passed;
    private static int failed;
    private static int clienteId;
    private static int filmeId;
    private static int filmeExemplarId;

    private RunTests() {
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("LOCADORA SNOOP - TESTES DE INTEGRACAO " + SUFFIX);
        System.out.println("==================================================");

        check("Conexao com MySQL", () -> {
            assertTrue(CONTROLLER.databaseAvailable(), "Banco indisponível");
            CONTROLLER.startup();
        });

        check("Login administrador e sessao", () -> {
            Usuario user = CONTROLLER.login(ADMIN_LOGIN, ADMIN_PASSWORD);
            assertTrue("ADMINISTRADOR".equals(user.perfil()), "Perfil administrador esperado");
            assertTrue(Session.isAuthenticated(), "Sessão não iniciada");
            assertTrue(CONTROLLER.hasPermission("USUARIOS"), "Admin sem permissão de usuários");
            expectFailure(() -> CONTROLLER.login(ADMIN_LOGIN, "senha_errada"));
        });

        check("Dashboard", () -> assertTrue(CONTROLLER.dashboard() != null, "Dashboard vazio"));

        check("Cadastro de cliente com CPF validado", () -> {
            clienteId = (int) CONTROLLER.salvarCliente(cliente("CLI"));
            Cliente saved = CONTROLLER.cliente(clienteId);
            assertEquals("ATIVO", saved.situacao(), "Situação inicial");
            assertTrue(CONTROLLER.clientes("CLI-" + SUFFIX).stream().anyMatch(c -> c.id() == clienteId),
                    "Cliente não apareceu na pesquisa");
            expectFailure(() -> CONTROLLER.salvarCliente(new Cliente(0, "Inválido", "11111111111", null,
                    null, null, null, null, null, null, null, null, null, null, null, null, "ATIVO", false)));
        });

        check("Cadastro de filmes, genero, categoria e exemplares", () -> {
            CONTROLLER.addGenero("G" + SUFFIX, "Gênero do teste");
            CONTROLLER.addCategoria("C" + SUFFIX, "Categoria do teste");
            filmeId = (int) CONTROLLER.salvarFilme(filme("FILME", new BigDecimal("12.50"), 2));
            assertEquals(2, CONTROLLER.exemplares(filmeId).size(), "Quantidade de exemplares");
            assertEquals(2, CONTROLLER.filme(filmeId).disponivel(), "Exemplares disponíveis");
            filmeExemplarId = CONTROLLER.exemplares(filmeId).get(0).id();
            CONTROLLER.adicionarExemplar(filmeId);
            assertEquals(3, CONTROLLER.exemplares(filmeId).size(), "Exemplar adicionado");
            CONTROLLER.removerExemplar(filmeExemplarId);
            assertEquals(2, CONTROLLER.exemplares(filmeId).size(), "Exemplar removido");
        });

        int[] locacaoId = new int[1];

        check("Locacao transaction, estoque, desconto e pagamento", () -> {
            int before = CONTROLLER.exemplares(filmeId).stream()
                    .filter(e -> "DISPONIVEL".equals(e.status())).toList().size();
            locacaoId[0] = (int) CONTROLLER.locar(clienteId, List.of(filmeId), LocalDate.now().plusDays(2),
                    new BigDecimal("2.50"), "DINHEIRO", true, "Teste de locação");
            Locacao locacao = CONTROLLER.locacao(locacaoId[0]);
            assertEquals(new BigDecimal("10.00"), locacao.valorTotal(), "Valor total com desconto");
            assertEquals(new BigDecimal("10.00"), locacao.valorPago(), "Pagamento na locação");
            assertEquals("ABERTA", locacao.status(), "Status da locação");
            assertEquals(1, CONTROLLER.itensLocacao(locacaoId[0]).size(), "Itens da locação");
            int after = CONTROLLER.exemplares(filmeId).stream()
                    .filter(e -> "DISPONIVEL".equals(e.status())).toList().size();
            assertEquals(before - 1, after, "Baixa de estoque");
            assertTrue(CONTROLLER.pagamentos(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1))
                    .stream().anyMatch(r -> locacao.comprovante().equals(String.valueOf(r[6]))),
                    "Pagamento não listado");
        });

        check("Devolucao com atraso, multa e pagamento", () -> {
            int c = (int) CONTROLLER.salvarCliente(cliente("DEV"));
            int f = (int) CONTROLLER.salvarFilme(filme("DEV", new BigDecimal("9.00"), 1));
            int loc = (int) CONTROLLER.locar(c, List.of(f), LocalDate.now().plusDays(1), BigDecimal.ZERO,
                    "DINHEIRO", false, "Teste de devolução");
            Database.update("UPDATE locacoes SET data_devolucao_prevista=? WHERE id=?",
                    LocalDate.now().minusDays(3), loc);
            long devolucaoId = CONTROLLER.devolver(loc, true, "DINHEIRO", "Atraso simulado");
            Devolucao devolucao = CONTROLLER.devolucaoPorLocacao(loc);
            assertTrue(devolucao.id() == devolucaoId, "Devolução não localizada");
            assertTrue(devolucao.diasAtraso() >= 3, "Dias de atraso");
            assertTrue(devolucao.valorMulta().compareTo(BigDecimal.ZERO) > 0, "Multa não calculada");
            assertEquals("DEVOLVIDA", CONTROLLER.locacao(loc).status(), "Status após devolução");
            Integer pagas = Database.queryOne("SELECT COUNT(*) FROM multas WHERE locacao_id=? AND status='PAGA'",
                    rs -> rs.getInt(1), loc).orElse(0);
            assertTrue(pagas > 0, "Multa não marcada como paga");

            CONTROLLER.excluirDevolucao((int) devolucaoId);
            assertTrue(CONTROLLER.devolucoes().stream().noneMatch(r -> (Integer) r[0] == (int) devolucaoId),
                    "Devolução não excluída");
            assertEquals("ATRASADA", CONTROLLER.locacao(loc).status(), "Status após exclusão");
            var item = CONTROLLER.itensLocacao(loc).get(0);
            assertEquals("LOCADO", item.status(), "Item não revertido");
            String exemplar = Database.queryOne("SELECT status FROM exemplares WHERE id=?",
                    rs -> rs.getString(1), item.exemplarId()).orElse("");
            assertEquals("LOCADO", exemplar, "Exemplar não revertido");
            Integer multasApos = Database.queryOne("SELECT COUNT(*) FROM multas WHERE locacao_id=?",
                    rs -> rs.getInt(1), loc).orElse(0);
            assertEquals(0, multasApos, "Multa não estornada");
            Integer pagamentosMulta = Database.queryOne(
                    "SELECT COUNT(*) FROM pagamentos WHERE locacao_id=? AND tipo='MULTA'",
                    rs -> rs.getInt(1), loc).orElse(0);
            assertEquals(0, pagamentosMulta, "Pagamento da multa não estornado");
        });

        check("Financeiro: total de locacoes devolvidas e pagas", () -> {
            CONTROLLER.devolver(locacaoId[0], false, "DINHEIRO", "Devolucao para resumo financeiro");
            LocalDate hoje = LocalDate.now();
            LocalDate inicio = hoje.minusDays(1);
            LocalDate fim = hoje.plusDays(1);
            List<Object[]> pagas = CONTROLLER.locacoesDevolvidasPagas(inicio, fim);
            assertTrue(pagas.stream().anyMatch(r -> locacaoId[0] == (Integer) r[0]), "Locacao paga nao listada");
            BigDecimal total = CONTROLLER.totalLocacoesDevolvidasPagas(inicio, fim);
            assertTrue(total.compareTo(new BigDecimal("10.00")) >= 0, "Total das locacoes nao somado");
        });

        check("Reserva, confirmacao e retirada", () -> {
            int c = (int) CONTROLLER.salvarCliente(cliente("RES"));
            int f = (int) CONTROLLER.salvarFilme(filme("RES", new BigDecimal("7.00"), 1));
            long reservaId = CONTROLLER.reservar(c, f, LocalDate.now().plusDays(1), "Teste de reserva");
            CONTROLLER.confirmarReserva((int) reservaId);
            String status = Database.queryOne("SELECT status FROM reservas WHERE id=?", rs -> rs.getString(1),
                    (int) reservaId).orElse("");
            assertEquals("CONFIRMADA", status, "Status da reserva confirmada");
            long reservaLocacaoId = CONTROLLER.retirarReserva((int) reservaId, 2, "DINHEIRO", false);
            assertTrue(CONTROLLER.locacao((int) reservaLocacaoId).status().equals("ABERTA"), "Locação da reserva");
            status = Database.queryOne("SELECT status FROM reservas WHERE id=?", rs -> rs.getString(1),
                    (int) reservaId).orElse("");
            assertEquals("RETIRADA", status, "Status da reserva retirada");
        });

        check("Financeiro: despesas, caixa e listagens", () -> {
            long despesaId = CONTROLLER.registrarDespesa("Despesa " + SUFFIX, "Teste",
                    new BigDecimal("15.75"), LocalDate.now(), "Teste financeiro");
            assertTrue(CONTROLLER.despesas(LocalDate.now().minusDays(1), LocalDate.now().plusDays(1))
                    .stream().anyMatch(r -> String.valueOf(despesaId).equals(String.valueOf(r[0]))),
                    "Despesa não listada");
            assertTrue(CONTROLLER.movimentacoes(LocalDate.now().minusDays(30), LocalDate.now().plusDays(1)) != null,
                    "Movimentações não retornadas");
            assertTrue(CONTROLLER.multas("TODOS") != null, "Multas não retornadas");
            if (CONTROLLER.caixaAberto() != null) {
                CONTROLLER.fecharCaixa("Fechamento antes do teste");
            }
            CONTROLLER.abrirCaixa(new BigDecimal("50.00"));
            assertTrue(CONTROLLER.caixaAberto() != null, "Caixa não aberto");
            CONTROLLER.fecharCaixa("Fechamento do teste");
            assertTrue(CONTROLLER.caixaAberto() == null, "Caixa não fechado");
            CONTROLLER.excluirDespesa((int) despesaId);
        });

        check("Relatorios em todos os tipos", () -> {
            List<String> tipos = List.of("FILMES_CADASTRADOS", "FILMES_DISPONIVEIS", "FILMES_ALUGADOS",
                    "LOCACOES", "DEVOLUCOES", "ATRASOS", "CLIENTES", "INADIMPLENCIA", "FATURAMENTO",
                    "DESPESAS", "MULTAS", "MOVIMENTACOES", "HISTORICO_FUNCIONARIOS");
            for (String tipo : tipos) {
                var report = CONTROLLER.relatorio(tipo, LocalDate.now().minusDays(30), LocalDate.now().plusDays(1));
                assertTrue(report != null && report.titulo() != null && !report.colunas().isEmpty(),
                        "Relatório inválido: " + tipo);
            }
        });

        check("Exportação PDF e Excel de relatório", () -> {
            var report = CONTROLLER.relatorio("CLIENTES", LocalDate.now().minusDays(30), LocalDate.now().plusDays(1));
            try {
                Path pdf = Files.createTempFile("snoop_relatorio_", ".pdf");
                Path xlsx = Files.createTempFile("snoop_relatorio_", ".xlsx");
                Exporter.pdf(report, pdf);
                Exporter.excel(report, xlsx);
                assertTrue(Files.size(pdf) > 0, "PDF vazio");
                assertTrue(Files.size(xlsx) > 0, "Excel vazio");
                Files.deleteIfExists(pdf);
                Files.deleteIfExists(xlsx);
            } catch (Exception e) {
                throw new AssertionError("Falha ao exportar: " + e.getMessage(), e);
            }
        });

        check("Destino de exportação respeita o diretório escolhido", () -> {
            try {
                Path temp = Files.createTempDirectory("snoop_destino_");
                File escolhido = temp.resolve("escolhido").toFile();
                assertTrue(escolhido.mkdirs(), "Diretório escolhido não criado");
                Path relativo = Exporter.destination(new File("meu_relatorio"), escolhido, "Clientes.pdf", ".pdf");
                assertEquals(escolhido.toPath().resolve("meu_relatorio.pdf").toAbsolutePath(),
                        relativo.toAbsolutePath(), "Arquivo relativo não resolvido no diretório escolhido");
                Path pasta = Exporter.destination(escolhido, temp.toFile(), "Clientes.pdf", ".pdf");
                assertEquals(new File(escolhido, "Clientes.pdf").toPath().toAbsolutePath(),
                        pasta.toAbsolutePath(), "Pasta escolhida não recebeu o nome padrão");
                Path comExtensao = Exporter.destination(new File("out.PDF"), escolhido, "Clientes.pdf", ".pdf");
                assertEquals(escolhido.toPath().resolve("out.PDF").toAbsolutePath(),
                        comExtensao.toAbsolutePath(), "Extensão existente foi duplicada");
            } catch (Exception e) {
                throw new AssertionError("Falha ao resolver destino: " + e.getMessage(), e);
            }
        });

        check("Backup completo", () -> {
            Path file = CONTROLLER.fazerBackup();
            assertTrue(Files.isRegularFile(file), "Arquivo de backup não criado");
            assertTrue(file.toFile().length() > 0, "Backup vazio");
            assertTrue(CONTROLLER.historicoBackups().stream()
                    .anyMatch(b -> b.caminho().equals(file.toAbsolutePath().toString())),
                    "Backup não registrado no histórico");
        });

        check("Usuarios, permissoes, edicao de login/senha e bloqueio", () -> {
            String loginCriado = "usr_" + SUFFIX.toLowerCase();
            long userId = CONTROLLER.criarUsuario("Usuario " + SUFFIX, loginCriado, "Senha123!", "ATENDENTE",
                    "usuario" + SUFFIX.toLowerCase() + "@teste.com", "11999999999",
                    List.of("FILMES", "CLIENTES"));
            assertTrue(CONTROLLER.permissoes((int) userId).contains("FILMES"), "Permissão não gravada");
            CONTROLLER.logout();
            CONTROLLER.login(loginCriado, "Senha123!");
            assertTrue(CONTROLLER.hasPermission("FILMES"), "Permissão de filmes negada");
            assertTrue(!CONTROLLER.hasPermission("USUARIOS"), "Atendente com acesso a usuários");
            expectFailure(() -> CONTROLLER.require("USUARIOS"));

            CONTROLLER.login(ADMIN_LOGIN, ADMIN_PASSWORD);
            String loginEditado = "usr_ed_" + SUFFIX.toLowerCase();
            String senhaEditada = "NovaSenha123!";
            CONTROLLER.editarUsuario((int) userId, "Usuario Editado", loginEditado, senhaEditada, "ATENDENTE",
                    "editado" + SUFFIX.toLowerCase() + "@teste.com", "11988888888", true,
                    List.of("FILMES", "CLIENTES"));
            CONTROLLER.logout();
            CONTROLLER.login(loginEditado, senhaEditada);
            assertTrue(CONTROLLER.currentUser().login().equals(loginEditado), "Login editado não salvo");
            expectFailure(() -> CONTROLLER.login(loginCriado, "Senha123!"));

            CONTROLLER.login(ADMIN_LOGIN, ADMIN_PASSWORD);
            CONTROLLER.bloquearUsuario((int) userId, true);
            CONTROLLER.logout();
            expectFailure(() -> CONTROLLER.login(loginEditado, senhaEditada));
            CONTROLLER.login(ADMIN_LOGIN, ADMIN_PASSWORD);
        });

        check("Edicao do proprio administrador reflete no login", () -> {
            Usuario original = CONTROLLER.currentUser();
            String hashOriginal = Database.queryOne("SELECT senha_hash FROM usuarios WHERE id=?",
                    rs -> rs.getString(1), original.id()).orElseThrow();
            String novoLogin = "admin_tmp_" + SUFFIX.toLowerCase();
            String novaSenha = "SenhaTemp123!";
            try {
                CONTROLLER.editarUsuario(original.id(), original.nome(), novoLogin, novaSenha, original.perfil(),
                        original.email(), original.telefone(), true, CONTROLLER.permissoes(original.id()));
                CONTROLLER.logout();
                CONTROLLER.login(novoLogin, novaSenha);
                assertEquals(novoLogin, CONTROLLER.currentUser().login(), "Login próprio não atualizado");
            } finally {
                Database.update("UPDATE usuarios SET nome=?, login=?, senha_hash=?, perfil=?, email=?, "
                                + "telefone=?, ativo=1, excluido=0 WHERE id=?",
                        original.nome(), original.login(), hashOriginal, original.perfil(), original.email(),
                        original.telefone(), original.id());
                CONTROLLER.logout();
                CONTROLLER.login(ADMIN_LOGIN, ADMIN_PASSWORD);
            }
        });

        check("Configuracoes e logs", () -> {
            String key = "teste_" + SUFFIX.toLowerCase();
            CONTROLLER.salvarConfiguracao(key, "1", "Chave temporária de teste");
            assertTrue(CONTROLLER.configuracoes().stream().anyMatch(c -> key.equals(c.chave())),
                    "Configuração não gravada");
            Database.update("DELETE FROM configuracoes WHERE chave=?", key);
            String logoAnterior = CONTROLLER.logoDashboard();
            try {
                Path temporario = Files.createTempFile("snoop-logo-", ".png");
                BufferedImage imagem = new BufferedImage(32, 16, BufferedImage.TYPE_INT_RGB);
                ImageIO.write(imagem, "png", temporario.toFile());
                String relativo = CONTROLLER.salvarLogoDashboard(temporario.toString());
                assertEquals("storage/logo/logo.png", relativo, "Caminho do logo incorreto");
                assertTrue(Files.isRegularFile(Path.of(relativo)), "Arquivo do logo não copiado");
                assertEquals(relativo, CONTROLLER.logoDashboard(), "Logo não salvo na configuração");
            } catch (java.io.IOException e) {
                throw new AppException("Falha ao criar logo de teste: " + e.getMessage());
            } finally {
                CONTROLLER.salvarLogoDashboard(logoAnterior);
            }
            assertTrue(!CONTROLLER.logs("INFO", "SEGURANCA", 500).isEmpty(), "Logs de segurança não registrados");
        });

        check("Licenca, renovacao, integridade e bloqueio", () -> {
            License original = CONTROLLER.licenca();
            try {
                License activated = CONTROLLER.ativarLicenca("Proprietario " + SUFFIX,
                        "Empresa " + SUFFIX, 2, "Ativação automática");
                assertTrue(CONTROLLER.licencaAtiva(), "Licença não ficou ativa");
                assertTrue(CONTROLLER.diasRestantes() >= 1 && CONTROLLER.diasRestantes() <= 2,
                        "Dias restantes incorretos");
                LocalDate before = activated.dataVencimento();
                License renewed = CONTROLLER.renovarLicenca(3, "Renovação automática");
                assertEquals(before.plusDays(3), renewed.dataVencimento(), "Renovação não somou dias");
                assertTrue(CONTROLLER.historicoLicenca().stream()
                        .anyMatch(h -> "ATIVACAO".equals(h.acao())), "Histórico de ativação ausente");
                assertTrue(CONTROLLER.historicoLicenca().stream()
                        .anyMatch(h -> "RENOVACAO".equals(h.acao())), "Histórico de renovação ausente");
                Database.update("UPDATE licencas SET status='SUSPENSA' WHERE id=?", original.id());
                assertTrue(!CONTROLLER.licencaAtiva(), "Licença adulterada continuou ativa");
                assertTrue(!CONTROLLER.integridadeLicenca(), "Divergência de integridade não detectada");
                expectFailure(() -> CONTROLLER.renovarLicenca(1, "Deve falhar"));
            } finally {
                Database.update("UPDATE licencas SET proprietario=?, empresa=?, codigo_licenca=?, "
                                + "data_ativacao=?, data_vencimento=?, dias_contratados=?, status=?, "
                                + "observacoes=?, hash_integridade=?, atualizado_em=?, atualizado_por=? WHERE id=?",
                        original.proprietario(), original.empresa(), original.codigo(), original.dataAtivacao(),
                        original.dataVencimento(), original.diasContratados(), original.status(),
                        original.observacoes(), original.hashIntegridade(), original.atualizadoEm(),
                        original.atualizadoPor(), original.id());
            }
        });

        System.out.println("==================================================");
        System.out.println("Passaram: " + passed + " | Falharam: " + failed);
        if (failed > 0) {
            throw new AssertionError(failed + " teste(s) falharam");
        }
    }

    private static void check(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("[OK] " + name);
        } catch (Throwable e) {
            failed++;
            System.out.println("[FALHA] " + name + ": " + e.getMessage());
            e.printStackTrace(System.out);
        }
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message + " | esperado=" + expected + " | atual=" + actual);
        }
    }

    private static void expectFailure(Runnable body) {
        try {
            body.run();
        } catch (AppException expected) {
            return;
        }
        throw new AssertionError("Era esperada uma AppException");
    }

    private static Cliente cliente(String prefix) {
        String label = prefix + "-" + SUFFIX;
        return new Cliente(0, "Cliente " + label, cpf(), "RG" + SUFFIX, LocalDate.of(1990, 1, 1),
                "11988887777", "11988887777", label.toLowerCase() + "@teste.com", "01001000",
                "Rua Teste", "100", "Centro", "Sao Paulo", "SP", null, "Cadastro de teste", "ATIVO", false);
    }

    private static Filme filme(String prefix, BigDecimal valor, int quantidade) {
        return new Filme(0, prefix + " " + SUFFIX, "Filme de teste", null, null, "Diretor Teste",
                "Elenco Teste", 2024, 100, "L", "Portugues", null, "Distribuidora Teste", null,
                quantidade, 0, valor, "DISPONIVEL", true, null);
    }

    private static String cpf() {
        Random random = new Random();
        int[] digits = new int[9];
        for (int i = 0; i < digits.length; i++) {
            digits[i] = random.nextInt(10);
        }
        java.util.Set<Integer> distinct = new java.util.HashSet<>();
        for (int digit : digits) {
            distinct.add(digit);
        }
        if (distinct.size() == 1) {
            digits[0] = (digits[0] + 1) % 10;
        }
        int d1 = digit(digits, new int[]{10, 9, 8, 7, 6, 5, 4, 3, 2});
        int[] tenDigits = java.util.Arrays.copyOf(digits, 10);
        tenDigits[9] = d1;
        int d2 = digit(tenDigits, new int[]{11, 10, 9, 8, 7, 6, 5, 4, 3, 2});
        StringBuilder raw = new StringBuilder();
        for (int digit : digits) {
            raw.append(digit);
        }
        raw.append(d1).append(d2);
        return Validation.formatCpf(raw.toString());
    }

    private static int digit(int[] digits, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += digits[i] * weights[i];
        }
        int rest = sum % 11;
        return rest < 2 ? 0 : 11 - rest;
    }
}
