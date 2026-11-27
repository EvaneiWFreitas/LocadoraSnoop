package service;

import database.Database;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import model.Devolucao;
import model.Multa;
import model.Pagamento;
import repository.ClienteRepository;
import repository.ConfigRepository;
import repository.DevolucaoRepository;
import repository.FilmeRepository;
import repository.FinanceiroRepository;
import repository.LocacaoRepository;
import security.Audit;
import security.Session;
import util.AppException;
import util.Crypto;
import util.Format;
import util.Validation;

public final class DevolucaoService {
    private final DevolucaoRepository repository = new DevolucaoRepository();
    private final LocacaoRepository locacoes = new LocacaoRepository();
    private final FilmeRepository filmes = new FilmeRepository();
    private final ClienteRepository clientes = new ClienteRepository();
    private final FinanceiroRepository financeiro = new FinanceiroRepository();
    private final ConfigRepository config = new ConfigRepository();

    public long devolver(int locacaoId, boolean pagarMulta, String formaPagamento, String observacoes) {
        return Database.transaction(c -> {
            var locacao = locacoes.findById(locacaoId)
                    .orElseThrow(() -> new AppException("Locação não encontrada."));
            if ("DEVOLVIDA".equals(locacao.status()) || "CANCELADA".equals(locacao.status())) {
                throw new AppException("Esta locação já foi finalizada.");
            }
            var items = locacoes.items(locacaoId);
            if (items.isEmpty()) {
                throw new AppException("Locação sem itens não pode ser devolvida.");
            }
            long days = Math.max(0, ChronoUnit.DAYS.between(locacao.dataDevolucaoPrevista(), LocalDate.now()));
            BigDecimal daily = new BigDecimal(config.get("multa_diaria", "2.00"));
            BigDecimal fine = daily.multiply(BigDecimal.valueOf(days));
            LocalDateTime now = LocalDateTime.now();
            String comprovante = Crypto.receiptCode("DEV");
            BigDecimal paid = BigDecimal.ZERO;
            if (pagarMulta && fine.signum() > 0) {
                paid = fine;
            }
            for (var item : items) {
                Database.update(c, "UPDATE itens_locacao SET status='DEVOLVIDO', data_devolucao=? WHERE id=?",
                        now, item.id());
                filmes.setExemplarStatus(c, item.exemplarId(), "DISPONIVEL");
                filmes.recalculateStock(c, item.filmeId());
            }
            long id = repository.insert(c, new Devolucao(0, locacaoId, Session.userId(), now, (int) days,
                    fine, paid, Validation.optional(observacoes, 2000), comprovante));
            locacoes.updateStatus(c, locacaoId, "DEVOLVIDA", now);
            if (fine.signum() > 0) {
                long multaId = financeiro.insertMulta(c, new Multa(0, locacaoId, locacao.clienteId(), fine,
                        (int) days, pagarMulta ? "PAGA" : "PENDENTE", now,
                        pagarMulta ? now : null, null));
                if (pagarMulta) {
                    long pagamentoId = financeiro.insertPagamento(c, new Pagamento(0, locacaoId,
                            locacao.clienteId(), Session.userId(), "MULTA",
                            formaPagamento == null ? "DINHEIRO" : formaPagamento, fine, BigDecimal.ZERO, now,
                            comprovante, "Multa por atraso"));
                    financeiro.payMulta(c, (int) multaId, (int) pagamentoId, now);
                }
            }
            var cliente = clientes.findById(locacao.clienteId()).orElse(null);
            Audit.info("DEVOLUCOES", "DEVOLUCAO", "Devolução #" + id + " da locação #" + locacaoId
                    + (cliente == null ? "" : " (" + cliente.nome() + ")") + ". Multa " + Format.money(fine));
            return id;
        });
    }

    public List<Object[]> table() {
        return repository.table();
    }

    public Devolucao findByLocacao(int locacaoId) {
        return repository.findByLocacao(locacaoId)
                .orElseThrow(() -> new AppException("Devolução não encontrada para esta locação."));
    }
}
