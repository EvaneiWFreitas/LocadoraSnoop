package service;

import config.AppConfig;
import database.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import model.Locacao;
import model.Pagamento;
import repository.ClienteRepository;
import repository.FilmeRepository;
import repository.FinanceiroRepository;
import repository.LocacaoRepository;
import security.Audit;
import util.AppException;
import util.Crypto;
import util.Format;
import util.Validation;

public final class LocacaoService {
    private final LocacaoRepository repository = new LocacaoRepository();
    private final ClienteRepository clientes = new ClienteRepository();
    private final FilmeRepository filmes = new FilmeRepository();
    private final FinanceiroRepository financeiro = new FinanceiroRepository();

    public long rent(int clienteId, List<Integer> filmeIds, LocalDate prevista, BigDecimal desconto,
                     String formaPagamento, boolean pagarAgora, String observacoes) {
        return Database.transaction(c -> rent(c, clienteId, filmeIds, prevista, desconto, formaPagamento,
                pagarAgora, observacoes));
    }

    public long rent(Connection c, int clienteId, List<Integer> filmeIds, LocalDate prevista, BigDecimal desconto,
                     String formaPagamento, boolean pagarAgora, String observacoes) {
        Validation.positive(clienteId, "o cliente");
        if (filmeIds == null || filmeIds.isEmpty()) {
            throw new AppException("Selecione ao menos um filme para locar.");
        }
        List<Integer> unique = new ArrayList<>(new java.util.LinkedHashSet<>(filmeIds));
        Validation.date(prevista, "a data de devolução");
        Validation.futureOrToday(prevista, "A data de devolução");
        var cliente = clientes.findById(clienteId).orElseThrow(() -> new AppException("Cliente não encontrado."));
        if (!"ATIVO".equals(cliente.situacao())) {
            throw new AppException("Cliente com situação " + cliente.situacao() + ". Locações bloqueadas.");
        }
        BigDecimal discount = desconto == null ? BigDecimal.ZERO : desconto;
        if (discount.signum() < 0) {
            throw new AppException("Desconto não pode ser negativo.");
        }
        BigDecimal subtotal = BigDecimal.ZERO;
        List<Integer> exemplares = new ArrayList<>();
        for (Integer filmeId : unique) {
            var filme = filmes.findById(filmeId).orElseThrow(() -> new AppException("Filme não encontrado."));
            if (!filme.ativo()) {
                throw new AppException("Filme " + filme.titulo() + " não está ativo.");
            }
            int exemplarId = filmes.findAvailableExemplar(c, filmeId)
                    .orElseThrow(() -> new AppException("Não há exemplar disponível de " + filme.titulo() + "."));
            filmes.setExemplarStatus(c, exemplarId, "LOCADO");
            filmes.recalculateStock(c, filmeId);
            exemplares.add(exemplarId);
            subtotal = subtotal.add(filme.valorLocacao());
        }
        if (discount.compareTo(subtotal) > 0) {
            throw new AppException("Desconto não pode ser maior que o valor da locação.");
        }
        BigDecimal total = subtotal.subtract(discount);
        String comprovante = Crypto.receiptCode("LOC");
        Locacao locacao = new Locacao(0, clienteId, currentUserId(), LocalDateTime.now(), prevista, null,
                total, discount, pagarAgora ? total : BigDecimal.ZERO, "ABERTA",
                Validation.optional(observacoes, 2000), comprovante);
        long id = repository.insert(c, locacao);
        for (int i = 0; i < unique.size(); i++) {
            var filme = filmes.findById(unique.get(i)).orElseThrow();
            repository.insertItem(c, new model.ItemLocacao(0, (int) id, exemplares.get(i), unique.get(i),
                    filme.valorLocacao(), null, "LOCADO"));
        }
        if (pagarAgora && total.signum() > 0) {
            financeiro.insertPagamento(c, new Pagamento(0, (int) id, clienteId, currentUserId(), "LOCACAO",
                    formaPagamento == null ? "DINHEIRO" : formaPagamento, total, discount, LocalDateTime.now(),
                    comprovante, "Pagamento na locação"));
        }
        Audit.info("LOCACOES", "LOCACAO", "Locação #" + id + " para " + cliente.nome() + " - " + Format.money(total));
        return id;
    }

    public void cancel(int locacaoId) {
        Database.transaction(c -> {
            Locacao l = repository.findById(locacaoId)
                    .orElseThrow(() -> new AppException("Locação não encontrada."));
            if (!"ABERTA".equals(l.status())) {
                throw new AppException("Somente locações abertas podem ser canceladas.");
            }
            for (var item : repository.items(locacaoId)) {
                filmes.setExemplarStatus(c, item.exemplarId(), "DISPONIVEL");
                filmes.recalculateStock(c, item.filmeId());
                Database.update(c, "UPDATE itens_locacao SET status='DEVOLVIDO' WHERE id=?", item.id());
            }
            repository.updateStatus(c, locacaoId, "CANCELADA", LocalDateTime.now());
            Audit.warning("LOCACOES", "CANCELAMENTO", "Locação #" + locacaoId + " cancelada.");
            return null;
        });
    }

    public List<Object[]> table(String status, String filter) {
        return repository.table(status, filter);
    }

    public Locacao find(int id) {
        return repository.findById(id).orElseThrow(() -> new AppException("Locação não encontrada."));
    }

    public List<model.ItemLocacao> items(int locacaoId) {
        return repository.items(locacaoId);
    }

    public List<Object[]> overdue() {
        return repository.overdue();
    }

    private int currentUserId() {
        return security.Session.userId();
    }
}
