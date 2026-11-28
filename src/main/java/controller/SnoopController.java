package controller;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import licensing.License;
import licensing.LicenseHistory;
import licensing.LicenseService;
import model.*;
import repository.LogRepository;
import security.Audit;
import security.Session;
import service.*;
import util.AppException;

public final class SnoopController {
    private final AuthService auth = new AuthService();
    private final LicenseService license = new LicenseService();
    private final ClienteService clientes = new ClienteService();
    private final FilmeService filmes = new FilmeService();
    private final LocacaoService locacoes = new LocacaoService();
    private final DevolucaoService devolucoes = new DevolucaoService();
    private final ReservaService reservas = new ReservaService(locacoes);
    private final FinanceiroService financeiro = new FinanceiroService();
    private final UsuarioService usuarios = new UsuarioService();
    private final BackupService backup = new BackupService();
    private final ReportService reports = new ReportService();
    private final DashboardService dashboard = new DashboardService();
    private final ConfigService config = new ConfigService();

    public void startup() {
        license.initialize();
        reservas.expirar();
        Audit.info("SISTEMA", "INICIO", "Sistema LOCADORA SNOOP iniciado.");
    }

    public boolean databaseAvailable() { return auth.databaseAvailable(); }
    public Usuario login(String user, String pass) { return auth.login(user, pass); }
    public void logout() { auth.logout(); }
    public Usuario currentUser() { return Session.get(); }
    public boolean hasPermission(String module) { return Session.hasPermission(module); }
    public void require(String module) { Session.require(module); }

    public DashboardData dashboard() {
        require("DASHBOARD");
        return dashboard.load();
    }

    public List<Filme> filmes(String titulo, Integer genero, Integer categoria, boolean available) {
        require("FILMES");
        return filmes.list(titulo, genero, categoria, available);
    }
    public Filme filme(int id) { require("FILMES"); return filmes.find(id); }
    public long salvarFilme(Filme f) { require("FILMES"); return filmes.save(f); }
    public void excluirFilme(int id) { require("FILMES"); filmes.delete(id); }
    public List<Exemplar> exemplares(int filmeId) { require("FILMES"); return filmes.exemplares(filmeId); }
    public void adicionarExemplar(int filmeId) { require("FILMES"); filmes.addExemplar(filmeId); }
    public void removerExemplar(int exemplarId) { require("FILMES"); filmes.removeExemplar(exemplarId); }
    public List<Genero> generos() { require("FILMES"); return filmes.generos(); }

    public List<Categoria> categorias() { require("FILMES"); return filmes.categorias(); }
    public void addGenero(String nome, String desc) { require("FILMES"); filmes.addGenero(nome, desc); }
    public void addCategoria(String nome, String desc) { require("FILMES"); filmes.addCategoria(nome, desc); }

    public List<Cliente> clientes(String filter) { require("CLIENTES"); return clientes.list(filter); }
    public Cliente cliente(int id) { require("CLIENTES"); return clientes.find(id); }
    public long salvarCliente(Cliente c) { require("CLIENTES"); return clientes.save(c); }
    public void excluirCliente(int id) { require("CLIENTES"); clientes.delete(id); }
    public void clienteSituacao(int id, String situacao) { require("CLIENTES"); clientes.setStatus(id, situacao); }
    public List<Object[]> historicoLocacoes(int id) { require("CLIENTES"); return clientes.rentalHistory(id); }
    public List<Object[]> historicoFinanceiro(int id) { require("CLIENTES"); return clientes.financialHistory(id); }
    public BigDecimal dividaCliente(int id) { require("CLIENTES"); return clientes.debt(id); }

    public long locar(int clienteId, List<Integer> filmesIds, LocalDate prevista, BigDecimal desconto,
                      String forma, boolean pagar, String obs) {
        require("LOCACOES");
        return locacoes.rent(clienteId, filmesIds, prevista, desconto, forma, pagar, obs);
    }
    public void cancelarLocacao(int id) { require("LOCACOES"); locacoes.cancel(id); }
    public List<Object[]> locacoes(String status, String filtro) { require("LOCACOES"); return locacoes.table(status, filtro); }
    public Locacao locacao(int id) { require("LOCACOES"); return locacoes.find(id); }
    public List<ItemLocacao> itensLocacao(int id) { require("LOCACOES"); return locacoes.items(id); }
    public List<Object[]> atrasos() { require("LOCACOES"); return locacoes.overdue(); }

    public long devolver(int locacaoId, boolean pagarMulta, String forma, String obs) {
        require("DEVOLUCOES");
        return devolucoes.devolver(locacaoId, pagarMulta, forma, obs);
    }
    public List<Object[]> devolucoes() { require("DEVOLUCOES"); return devolucoes.table(); }
    public void excluirDevolucao(int id) { require("DEVOLUCOES"); devolucoes.excluir(id); }
    public Devolucao devolucaoPorLocacao(int locacaoId) { require("DEVOLUCOES"); return devolucoes.findByLocacao(locacaoId); }

    public long reservar(int clienteId, int filmeId, LocalDate retirada, String obs) {
        require("RESERVAS");
        return reservas.create(clienteId, filmeId, retirada, obs);
    }
    public void confirmarReserva(int id) { require("RESERVAS"); reservas.confirmarDisponibilidade(id); }
    public long retirarReserva(int id, int dias, String forma, boolean pagar) {
        require("RESERVAS");
        return reservas.retirar(id, dias, forma, pagar);
    }
    public void cancelarReserva(int id) { require("RESERVAS"); reservas.cancelar(id); }
    public List<Object[]> reservas(String status) { require("RESERVAS"); return reservas.table(status); }

    public List<Object[]> pagamentos(LocalDate i, LocalDate f) { require("FINANCEIRO"); return financeiro.pagamentos(i, f); }
    public List<Object[]> multas(String status) { require("FINANCEIRO"); return financeiro.multas(status); }
    public List<Object[]> despesas(LocalDate i, LocalDate f) { require("FINANCEIRO"); return financeiro.despesas(i, f); }
    public List<Object[]> movimentacoes(LocalDate i, LocalDate f) { require("FINANCEIRO"); return financeiro.movimentacoes(i, f); }
    public List<Object[]> locacoesDevolvidasPagas(LocalDate i, LocalDate f) { require("FINANCEIRO"); return financeiro.locacoesDevolvidasPagas(i, f); }
    public BigDecimal totalLocacoesDevolvidasPagas(LocalDate i, LocalDate f) { require("FINANCEIRO"); return financeiro.totalLocacoesDevolvidasPagas(i, f); }
    public long registrarDespesa(String desc, String cat, BigDecimal valor, LocalDate data, String obs) {
        require("FINANCEIRO");
        return financeiro.registrarDespesa(desc, cat, valor, data, obs);
    }
    public void excluirDespesa(int id) { require("FINANCEIRO"); financeiro.excluirDespesa(id); }
    public long pagarMulta(int id, String forma) { require("FINANCEIRO"); return financeiro.pagarMulta(id, forma); }
    public long abrirCaixa(BigDecimal valor) { require("FINANCEIRO"); return financeiro.abrirCaixa(valor); }
    public void fecharCaixa(String obs) { require("FINANCEIRO"); financeiro.fecharCaixa(obs); }
    public Caixa caixaAberto() { require("FINANCEIRO"); return financeiro.caixaAberto(); }
    public List<Object[]> caixas() { require("FINANCEIRO"); return financeiro.caixas(); }

    public List<Usuario> usuarios() { require("USUARIOS"); return usuarios.list(); }
    public long criarUsuario(String nome, String login, String senha, String perfil, String email, String tel,
                             List<String> perms) {
        require("USUARIOS");
        return usuarios.create(nome, login, senha, perfil, email, tel, perms);
    }
    public void editarUsuario(int id, String nome, String login, String senha, String perfil, String email,
                              String tel, boolean ativo, List<String> perms) {
        require("USUARIOS");
        usuarios.update(id, nome, login, senha, perfil, email, tel, ativo, perms);
    }
    public void redefinirSenha(int id, String senha) { require("USUARIOS"); usuarios.resetPassword(id, senha); }
    public void alterarMinhaSenha(String atual, String nova) { usuarios.changeOwnPassword(atual, nova); }
    public void bloquearUsuario(int id, boolean bloquear) { require("USUARIOS"); usuarios.block(id, bloquear); }
    public void excluirUsuario(int id) { require("USUARIOS"); usuarios.delete(id); }
    public List<String> permissoes(int userId) { require("USUARIOS"); return usuarios.permissions(userId); }
    public List<String> modulos() { require("USUARIOS"); return usuarios.allModules(); }

    public License licenca() { return license.get(); }
    public boolean licencaAtiva() { return license.isOperational(); }
    public String mensagemLicenca() { return license.alertMessage(); }
    public LicenseService.AlertLevel nivelAlerta() { return license.alertLevel(); }
    public long diasRestantes() { return license.daysRemaining(); }
    public boolean integridadeLicenca() { return license.verifyIntegrity(); }
    public License ativarLicenca(String owner, String company, int days, String obs) {
        return license.activate(owner, company, days, obs);
    }
    public License renovarLicenca(int days, String obs) { return license.renew(days, obs); }
    public License alterarLicenca(String owner, String company, String code, String obs, String status) {
        return license.updateMetadata(owner, company, code, obs, status);
    }
    public List<LicenseHistory> historicoLicenca() { return license.history(); }
    public java.util.Optional<String> validarRemotamente() { return license.validateOnRemoteServer(); }
    public Path backupLicenca() { return license.backupSnapshot(); }

    public Path fazerBackup() { require("BACKUP"); return backup.backup(); }
    public void restaurarBackup(Path arquivo) { require("BACKUP"); backup.restore(arquivo); }
    public List<BackupEntry> historicoBackups() { require("BACKUP"); return backup.history(); }
    public Path diretorioBackups() { require("BACKUP"); return backup.directory(); }

    public ReportResult relatorio(String tipo, LocalDate inicio, LocalDate fim) {
        require("RELATORIOS");
        return switch (tipo) {
            case "FILMES_CADASTRADOS" -> reports.filmesCadastrados();
            case "FILMES_DISPONIVEIS" -> reports.filmesDisponiveis();
            case "FILMES_ALUGADOS" -> reports.filmesAlugados();
            case "LOCACOES" -> reports.locacoes(inicio, fim);
            case "DEVOLUCOES" -> reports.devolucoes(inicio, fim);
            case "ATRASOS" -> reports.atrasos();
            case "CLIENTES" -> reports.clientes();
            case "INADIMPLENCIA" -> reports.inadimplencia();
            case "FATURAMENTO" -> reports.faturamento(inicio, fim);
            case "DESPESAS" -> reports.despesas(inicio, fim);
            case "MULTAS" -> reports.multas();
            case "MOVIMENTACOES" -> reports.movimentacoes(inicio, fim);
            case "HISTORICO_FUNCIONARIOS" -> reports.historicoFuncionarios();
            default -> throw new AppException("Relatório desconhecido: " + tipo);
        };
    }

    public List<ConfigEntry> configuracoes() { require("CONFIGURACOES"); return config.list(); }
    public void salvarConfiguracao(String chave, String valor, String descricao) {
        require("CONFIGURACOES");
        config.set(chave, valor, descricao);
    }
    public String logoDashboard() { require("DASHBOARD"); return config.logo(); }
    public String logoConfiguracao() { require("CONFIGURACOES"); return config.logo(); }
    public String salvarLogoDashboard(String origem) { require("CONFIGURACOES"); return config.salvarLogo(origem); }
    public List<LogEntry> logs(String nivel, String modulo, int limite) {
        require("LOGS");
        return new LogRepository().list(nivel, modulo, limite);
    }
}
