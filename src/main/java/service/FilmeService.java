package service;

import database.Database;
import java.util.List;
import model.Filme;
import repository.FilmeRepository;
import security.Audit;
import util.AppException;
import util.Validation;

public final class FilmeService {
    private final FilmeRepository repository = new FilmeRepository();

    public List<Filme> list(String titulo, Integer generoId, Integer categoriaId, boolean onlyAvailable) {
        return repository.list(titulo, generoId, categoriaId, onlyAvailable);
    }

    public Filme find(int id) {
        return repository.findById(id).orElseThrow(() -> new AppException("Filme não encontrado."));
    }

    public long save(Filme f) {
        String titulo = Validation.text(f.titulo(), "o título", 200);
        if (f.valorLocacao() == null || f.valorLocacao().signum() < 0) {
            throw new AppException("Informe um valor de locação válido.");
        }
        if (f.anoLancamento() != null && (f.anoLancamento() < 1888 || f.anoLancamento() > 2100)) {
            throw new AppException("Ano de lançamento inválido.");
        }
        if (f.duracaoMin() != null && f.duracaoMin() <= 0) {
            throw new AppException("Duração deve ser maior que zero.");
        }
        int quantity = Math.max(0, f.quantidade());
        String status = quantity > 0 ? "DISPONIVEL" : "INDISPONIVEL";
        Filme normalized = new Filme(f.id(), titulo, Validation.optional(f.sinopse(), 4000), f.generoId(),
                f.categoriaId(), Validation.optional(f.diretor(), 150), Validation.optional(f.elenco(), 2000),
                f.anoLancamento(), f.duracaoMin(), Validation.optional(f.classificacao(), 10),
                Validation.optional(f.idioma(), 60), Validation.optional(f.legenda(), 60),
                Validation.optional(f.distribuidora(), 150), Validation.optional(f.capaPath(), 255),
                quantity, 0, f.valorLocacao(), status, true, f.criadoEm());
        if (f.id() == 0) {
            long id = repository.insert(normalized);
            Database.transaction(c -> {
                for (int i = 0; i < quantity; i++) {
                    repository.addExemplar(c, (int) id);
                }
                repository.recalculateStock(c, (int) id);
                return null;
            });
            Audit.info("FILMES", "CADASTRO", "Filme " + titulo + " cadastrado com " + quantity + " exemplar(es).");
            return id;
        }
        Filme atual = find(f.id());
        repository.update(normalized);
        Database.transaction(c -> {
            int atualCount = repository.exemplares(f.id()).size();
            int diff = quantity - atualCount;
            if (diff > 0) {
                for (int i = 0; i < diff; i++) {
                    repository.addExemplar(c, f.id());
                }
            } else if (diff < 0) {
                int remove = -diff;
                var available = repository.exemplares(f.id()).stream()
                        .filter(e -> "DISPONIVEL".equals(e.status())).limit(remove).toList();
                if (available.size() < remove) {
                    throw new AppException("Não há exemplares disponíveis suficientes para reduzir o estoque.");
                }
                for (var e : available) {
                    repository.setExemplarStatus(c, e.id(), "MANUTENCAO");
                    Database.update(c, "DELETE FROM exemplares WHERE id=?", e.id());
                }
            }
            repository.recalculateStock(c, f.id());
            return null;
        });
        Audit.info("FILMES", "EDICAO", "Filme " + titulo + " atualizado. Estoque: " + atual.quantidade() + " -> " + quantity);
        return f.id();
    }

    public void delete(int id) {
        Filme f = find(id);
        if (repository.countReferencias(id) > 0) {
            repository.softDelete(id);
            Audit.warning("FILMES", "BAIXA", "Filme " + f.titulo() + " baixado (possui histórico).");
        } else {
            repository.hardDelete(id);
            Audit.warning("FILMES", "EXCLUSAO", "Filme " + f.titulo() + " excluído.");
        }
    }

    public List<model.Exemplar> exemplares(int filmeId) {
        return repository.exemplares(filmeId);
    }

    public void addExemplar(int filmeId) {
        find(filmeId);
        Database.transaction(c -> {
            repository.addExemplar(c, filmeId);
            repository.recalculateStock(c, filmeId);
            return null;
        });
        Audit.info("FILMES", "EXEMPLAR_ADICIONADO", "Exemplar adicionado ao filme #" + filmeId + ".");
    }

    public void removeExemplar(int exemplarId) {
        Integer filmeId = Database.queryOne("SELECT filme_id FROM exemplares WHERE id=?",
                rs -> rs.getInt(1), exemplarId).orElseThrow(() -> new AppException("Exemplar não encontrado."));
        var exemplar = repository.exemplares(filmeId).stream().filter(e -> e.id() == exemplarId).findFirst()
                .orElseThrow(() -> new AppException("Exemplar não encontrado."));
        if (!"DISPONIVEL".equals(exemplar.status())) {
            throw new AppException("Somente exemplares disponíveis podem ser removidos.");
        }
        repository.removeExemplar(exemplarId);
        Database.transaction(c -> {
            repository.recalculateStock(c, filmeId);
            return null;
        });
        Audit.warning("FILMES", "EXEMPLAR_REMOVIDO", "Exemplar " + exemplar.codigo() + " removido.");
    }

    public List<model.Genero> generos() {
        return repository.generos();
    }

    public List<model.Categoria> categorias() {
        return repository.categorias();
    }

    public void addGenero(String nome, String descricao) {
        repository.addGenero(Validation.text(nome, "o gênero", 100), Validation.optional(descricao, 500));
        Audit.info("FILMES", "GENERO_CADASTRO", "Gênero " + nome + " cadastrado.");
    }

    public void addCategoria(String nome, String descricao) {
        repository.addCategoria(Validation.text(nome, "a categoria", 100), Validation.optional(descricao, 500));
        Audit.info("FILMES", "CATEGORIA_CADASTRO", "Categoria " + nome + " cadastrada.");
    }

    public void deleteGenero(int id) {
        repository.deleteGenero(id);
        Audit.warning("FILMES", "GENERO_EXCLUSAO", "Gênero id=" + id + " removido se sem vínculos.");
    }

    public void deleteCategoria(int id) {
        repository.deleteCategoria(id);
        Audit.warning("FILMES", "CATEGORIA_EXCLUSAO", "Categoria id=" + id + " removida se sem vínculos.");
    }
}
