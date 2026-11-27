package service;

import database.Database;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import model.Reserva;
import repository.ClienteRepository;
import repository.FilmeRepository;
import repository.ReservaRepository;
import security.Audit;
import security.Session;
import util.AppException;
import util.Validation;

public final class ReservaService {
    private final ReservaRepository repository = new ReservaRepository();
    private final ClienteRepository clientes = new ClienteRepository();
    private final FilmeRepository filmes = new FilmeRepository();
    private final LocacaoService locacoes;

    public ReservaService(LocacaoService locacoes) {
        this.locacoes = locacoes;
    }

    public long create(int clienteId, int filmeId, LocalDate retirada, String observacoes) {
        Validation.positive(clienteId, "o cliente");
        Validation.positive(filmeId, "o filme");
        Validation.date(retirada, "a data de retirada");
        Validation.futureOrToday(retirada, "A data de retirada");
        var cliente = clientes.findById(clienteId).orElseThrow(() -> new AppException("Cliente não encontrado."));
        if (!"ATIVO".equals(cliente.situacao())) {
            throw new AppException("Cliente não está ativo para reservar.");
        }
        var filme = filmes.findById(filmeId).orElseThrow(() -> new AppException("Filme não encontrado."));
        if (!filme.ativo() || filme.disponivel() <= 0) {
            throw new AppException("Filme sem exemplares disponíveis para reserva.");
        }
        long id = repository.insert(new Reserva(0, clienteId, filmeId, Session.userId(), LocalDateTime.now(),
                retirada, "PENDENTE", Validation.optional(observacoes, 1000)));
        Audit.info("RESERVAS", "RESERVA", "Reserva #" + id + " criada para " + cliente.nome() + ".");
        return id;
    }

    public void confirmarDisponibilidade(int id) {
        Reserva r = find(id);
        if (!"PENDENTE".equals(r.status())) {
            throw new AppException("Somente reservas pendentes podem ser confirmadas.");
        }
        var filme = filmes.findById(r.filmeId()).orElseThrow();
        if (filme.disponivel() <= 0) {
            throw new AppException("Filme sem disponibilidade no momento.");
        }
        repository.setStatus(id, "CONFIRMADA");
        Audit.info("RESERVAS", "CONFIRMACAO", "Reserva #" + id + " confirmada.");
    }

    public long retirar(int id, int diasLocacao, String formaPagamento, boolean pagarAgora) {
        return Database.transaction(c -> {
            Reserva r = find(id);
            if (!"PENDENTE".equals(r.status()) && !"CONFIRMADA".equals(r.status())) {
                throw new AppException("Esta reserva não pode ser retirada.");
            }
            Validation.positive(diasLocacao, "A quantidade de dias");
            long locacaoId = locacoes.rent(c, r.clienteId(), List.of(r.filmeId()),
                    LocalDate.now().plusDays(diasLocacao), BigDecimal.ZERO, formaPagamento, pagarAgora,
                    "Retirada da reserva #" + id);
            repository.setStatus(c, id, "RETIRADA");
            Audit.info("RESERVAS", "RETIRADA", "Reserva #" + id + " convertida na locação #" + locacaoId + ".");
            return locacaoId;
        });
    }

    public void cancelar(int id) {
        Reserva r = find(id);
        if ("RETIRADA".equals(r.status()) || "CANCELADA".equals(r.status())) {
            throw new AppException("Esta reserva não pode ser cancelada.");
        }
        repository.setStatus(id, "CANCELADA");
        Audit.warning("RESERVAS", "CANCELAMENTO", "Reserva #" + id + " cancelada.");
    }

    public int expirar() {
        int count = repository.expireOld();
        if (count > 0) {
            Audit.warning("RESERVAS", "EXPIRACAO", count + " reserva(s) expirada(s) automaticamente.");
        }
        return count;
    }

    public Reserva find(int id) {
        return repository.findById(id).orElseThrow(() -> new AppException("Reserva não encontrada."));
    }

    public List<Object[]> table(String status) {
        return repository.table(status);
    }
}
