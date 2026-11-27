package service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import model.Cliente;
import repository.ClienteRepository;
import security.Audit;
import util.AppException;
import util.Validation;

public final class ClienteService {
    private final ClienteRepository repository = new ClienteRepository();

    public List<Cliente> list(String filter) {
        return repository.list(filter);
    }

    public Cliente find(int id) {
        return repository.findById(id).orElseThrow(() -> new AppException("Cliente não encontrado."));
    }

    public long save(Cliente c) {
        String nome = Validation.text(c.nome(), "o nome", 180);
        String cpf = Validation.cpf(c.cpf());
        String email = Validation.email(c.email());
        Cliente existing = repository.findByCpf(cpf).filter(x -> x.id() != c.id()).orElse(null);
        if (existing != null) {
            throw new AppException("Já existe cliente cadastrado com este CPF.");
        }
        String estado = c.estado() == null ? null : c.estado().trim().toUpperCase();
        if (estado != null && estado.length() != 2) {
            throw new AppException("Estado deve ser a sigla com 2 letras (ex.: SP).");
        }
        Cliente normalized = new Cliente(c.id(), nome, cpf, Validation.optional(c.rg(), 20), c.dataNascimento(),
                Validation.optional(c.telefone(), 20), Validation.optional(c.whatsapp(), 20), email,
                Validation.optional(c.cep(), 10), Validation.optional(c.endereco(), 200),
                Validation.optional(c.numero(), 20), Validation.optional(c.bairro(), 100),
                Validation.optional(c.cidade(), 100), estado,
                c.dataCadastro() == null ? LocalDateTime.now() : c.dataCadastro(),
                Validation.optional(c.observacoes(), 2000),
                c.situacao() == null ? "ATIVO" : c.situacao(), false);
        long id;
        if (c.id() == 0) {
            id = repository.insert(normalized);
            Audit.info("CLIENTES", "CADASTRO", "Cliente " + nome + " cadastrado.");
        } else {
            find(c.id());
            repository.update(normalized);
            id = c.id();
            Audit.info("CLIENTES", "EDICAO", "Cliente " + nome + " atualizado.");
        }
        return id;
    }

    public void delete(int id) {
        Cliente c = find(id);
        if (!repository.openByClient(id).isEmpty()) {
            throw new AppException("Não é possível excluir: cliente possui locações em andamento.");
        }
        if (repository.totalDebt(id).compareTo(BigDecimal.ZERO) > 0) {
            throw new AppException("Não é possível excluir: cliente possui multas pendentes.");
        }
        repository.softDelete(id);
        Audit.warning("CLIENTES", "EXCLUSAO_LOGICA", "Cliente " + c.nome() + " excluído logicamente.");
    }

    public void setStatus(int id, String status) {
        if (!List.of("ATIVO", "BLOQUEADO", "INADIMPLENTE", "INATIVO").contains(status)) {
            throw new AppException("Situação inválida.");
        }
        Cliente c = find(id);
        repository.setStatus(id, status);
        Audit.info("CLIENTES", "ALTERACAO_SITUACAO", c.nome() + " -> " + status);
    }

    public List<Object[]> rentalHistory(int id) {
        return repository.rentalHistory(id);
    }

    public List<Object[]> financialHistory(int id) {
        return repository.financialHistory(id);
    }

    public BigDecimal debt(int id) {
        return repository.totalDebt(id);
    }
}
