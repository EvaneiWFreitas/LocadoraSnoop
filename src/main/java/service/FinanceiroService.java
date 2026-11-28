package service;

import database.Database;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import model.Caixa;
import model.Despesa;
import model.Pagamento;
import repository.FinanceiroRepository;
import repository.LocacaoRepository;
import security.Audit;
import security.Session;
import util.AppException;
import util.Format;
import util.Validation;

public final class FinanceiroService {
    private final FinanceiroRepository repository = new FinanceiroRepository();
    private final LocacaoRepository locacoes = new LocacaoRepository();

    public List<Object[]> pagamentos(LocalDate inicio, LocalDate fim) {
        return repository.pagamentos(inicio, fim);
    }

    public List<Object[]> multas(String status) {
        return repository.multas(status);
    }

    public List<Object[]> despesas(LocalDate inicio, LocalDate fim) {
        return repository.despesas(inicio, fim);
    }

    public List<Object[]> movimentacoes(LocalDate inicio, LocalDate fim) {
        return repository.movimentacoes(inicio, fim);
    }

    public List<Object[]> locacoesDevolvidasPagas(LocalDate inicio, LocalDate fim) {
        return repository.locacoesDevolvidasPagas(inicio, fim);
    }

    public BigDecimal totalLocacoesDevolvidasPagas(LocalDate inicio, LocalDate fim) {
        return repository.totalLocacoesDevolvidasPagas(inicio, fim);
    }

    public long registrarDespesa(String descricao, String categoria, BigDecimal valor, LocalDate data, String obs) {
        Validation.text(descricao, "a descrição", 200);
        if (valor == null || valor.signum() <= 0) {
            throw new AppException("Informe um valor de despesa maior que zero.");
        }
        long id = repository.insertDespesa(new Despesa(0, descricao.trim(), Validation.optional(categoria, 100),
                valor, (data == null ? LocalDate.now() : data).atStartOfDay(), Session.userId(),
                Validation.optional(obs, 1000)));
        Audit.info("FINANCEIRO", "DESPESA", "Despesa " + Format.money(valor) + " registrada.");
        return id;
    }

    public void excluirDespesa(int id) {
        repository.deleteDespesa(id);
        Audit.warning("FINANCEIRO", "DESPESA_EXCLUSAO", "Despesa #" + id + " excluída.");
    }

    public long pagarMulta(int multaId, String formaPagamento) {
        return Database.transaction(c -> {
            var multa = Database.queryOne(c, "SELECT locacao_id, cliente_id, valor, status FROM multas WHERE id=?",
                    rs -> new Object[]{rs.getInt(1), rs.getInt(2), rs.getBigDecimal(3), rs.getString(4)}, multaId)
                    .orElseThrow(() -> new AppException("Multa não encontrada."));
            if ("PAGA".equals(multa[3])) {
                throw new AppException("Esta multa já foi paga.");
            }
            int locacaoId = (Integer) multa[0];
            int clienteId = (Integer) multa[1];
            BigDecimal valor = (BigDecimal) multa[2];
            String comprovante = util.Crypto.receiptCode("MUL");
            long pagamentoId = repository.insertPagamento(c, new Pagamento(0, locacaoId, clienteId, Session.userId(),
                    "MULTA", formaPagamento == null ? "DINHEIRO" : formaPagamento, valor, BigDecimal.ZERO,
                    LocalDateTime.now(), comprovante, "Pagamento de multa #" + multaId));
            repository.payMulta(c, multaId, (int) pagamentoId, LocalDateTime.now());
            Audit.info("FINANCEIRO", "MULTA_PAGA", "Multa #" + multaId + " paga - " + Format.money(valor));
            return pagamentoId;
        });
    }

    public long abrirCaixa(BigDecimal valorAbertura) {
        if (repository.openCaixa().isPresent()) {
            throw new AppException("Já existe um caixa aberto. Feche-o antes de abrir outro.");
        }
        long id = Database.transaction(c -> repository.openCaixa(c,
                valorAbertura == null ? BigDecimal.ZERO : valorAbertura, Session.userId()));
        Audit.info("FINANCEIRO", "CAIXA_ABERTURA", "Caixa #" + id + " aberto.");
        return id;
    }

    public void fecharCaixa(String observacoes) {
        Caixa caixa = repository.openCaixa().orElseThrow(() -> new AppException("Não há caixa aberto."));
        LocalDateTime now = LocalDateTime.now();
        BigDecimal entradas = repository.totalEntradas(caixa.dataAbertura(), now);
        BigDecimal saidas = repository.totalSaidas(caixa.dataAbertura(), now);
        BigDecimal fechamento = caixa.valorAbertura().add(entradas).subtract(saidas);
        Database.transaction(c -> {
            repository.closeCaixa(c, caixa.id(), entradas, saidas, fechamento,
                    Validation.optional(observacoes, 1000));
            return null;
        });
        Audit.info("FINANCEIRO", "CAIXA_FECHAMENTO", "Caixa #" + caixa.id() + " fechado. Saldo " + Format.money(fechamento));
    }

    public Caixa caixaAberto() {
        return repository.openCaixa().orElse(null);
    }

    public List<Object[]> caixas() {
        return Database.query("SELECT id, DATE_FORMAT(data_abertura,'%d/%m/%Y %H:%i'), "
                        + "DATE_FORMAT(data_fechamento,'%d/%m/%Y %H:%i'), valor_abertura, total_entradas, "
                        + "total_saidas, valor_fechamento, status FROM caixa ORDER BY data_abertura DESC LIMIT 200",
                rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4),
                        rs.getBigDecimal(5), rs.getBigDecimal(6), rs.getBigDecimal(7), rs.getString(8)});
    }
}
