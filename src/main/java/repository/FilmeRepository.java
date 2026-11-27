package repository;

import database.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import model.Categoria;
import model.Exemplar;
import model.Filme;
import model.Genero;
import util.RowMapper;

public final class FilmeRepository {
    private static final RowMapper<Filme> MAP = rs -> new Filme(
            rs.getInt("id"), rs.getString("titulo"), rs.getString("sinopse"),
            (Integer) rs.getObject("genero_id"), (Integer) rs.getObject("categoria_id"),
            rs.getString("diretor"), rs.getString("elenco"), (Integer) rs.getObject("ano_lancamento"),
            (Integer) rs.getObject("duracao_min"), rs.getString("classificacao"), rs.getString("idioma"),
            rs.getString("legenda"), rs.getString("distribuidora"), rs.getString("capa_path"),
            rs.getInt("quantidade"), rs.getInt("disponivel"), rs.getBigDecimal("valor_locacao"),
            rs.getString("status"), rs.getBoolean("ativo"),
            rs.getTimestamp("criado_em") == null ? null : rs.getTimestamp("criado_em").toLocalDateTime());

    public List<Filme> list(String titulo, Integer generoId, Integer categoriaId, boolean onlyAvailable) {
        StringBuilder sql = new StringBuilder("SELECT * FROM filmes WHERE ativo=1 ");
        if (titulo != null && !titulo.isBlank()) sql.append("AND titulo LIKE ? ");
        if (generoId != null && generoId > 0) sql.append("AND genero_id=? ");
        if (categoriaId != null && categoriaId > 0) sql.append("AND categoria_id=? ");
        if (onlyAvailable) sql.append("AND disponivel>0 AND status='DISPONIVEL' ");
        sql.append("ORDER BY titulo LIMIT 1000");
        return Database.query(sql.toString(), MAP, buildParams(titulo, generoId, categoriaId));
    }

    public List<Filme> listAll() {
        return Database.query("SELECT * FROM filmes ORDER BY titulo", MAP);
    }

    public Optional<Filme> findById(int id) {
        return Database.queryOne("SELECT * FROM filmes WHERE id=?", MAP, id);
    }

    public long insert(Filme f) {
        return Database.insert("INSERT INTO filmes (titulo, sinopse, genero_id, categoria_id, diretor, elenco, "
                        + "ano_lancamento, duracao_min, classificacao, idioma, legenda, distribuidora, capa_path, "
                        + "quantidade, disponivel, valor_locacao, status, ativo) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                f.titulo(), f.sinopse(), f.generoId(), f.categoriaId(), f.diretor(), f.elenco(), f.anoLancamento(),
                f.duracaoMin(), f.classificacao(), f.idioma(), f.legenda(), f.distribuidora(), f.capaPath(),
                f.quantidade(), f.disponivel(), f.valorLocacao(), f.status(), f.ativo() ? 1 : 0);
    }

    public void update(Filme f) {
        Database.update("UPDATE filmes SET titulo=?, sinopse=?, genero_id=?, categoria_id=?, diretor=?, elenco=?, "
                        + "ano_lancamento=?, duracao_min=?, classificacao=?, idioma=?, legenda=?, distribuidora=?, "
                        + "capa_path=?, quantidade=?, valor_locacao=?, status=?, ativo=? WHERE id=?",
                f.titulo(), f.sinopse(), f.generoId(), f.categoriaId(), f.diretor(), f.elenco(), f.anoLancamento(),
                f.duracaoMin(), f.classificacao(), f.idioma(), f.legenda(), f.distribuidora(), f.capaPath(),
                f.quantidade(), f.valorLocacao(), f.status(), f.ativo() ? 1 : 0, f.id());
    }

    public void softDelete(int id) {
        Database.transaction(c -> {
            Database.update(c, "UPDATE filmes SET ativo=0, disponivel=0, status='INDISPONIVEL' WHERE id=?", id);
            Database.update(c, "UPDATE exemplares SET status='MANUTENCAO' WHERE filme_id=? AND status='DISPONIVEL'", id);
            return null;
        });
    }

    public void recalculateStock(Connection c, int filmeId) {
        Database.update(c, "UPDATE filmes f SET disponivel=(SELECT COUNT(*) FROM exemplares e "
                        + "WHERE e.filme_id=f.id AND e.status='DISPONIVEL'), "
                        + "quantidade=(SELECT COUNT(*) FROM exemplares e WHERE e.filme_id=f.id), "
                        + "status=CASE WHEN (SELECT COUNT(*) FROM exemplares e WHERE e.filme_id=f.id "
                        + "AND e.status='DISPONIVEL')>0 THEN 'DISPONIVEL' ELSE 'INDISPONIVEL' END WHERE f.id=?", filmeId);
    }

    public Optional<Integer> findAvailableExemplar(Connection c, int filmeId) {
        return Database.queryOne(c, "SELECT id FROM exemplares WHERE filme_id=? AND status='DISPONIVEL' "
                + "ORDER BY id LIMIT 1 FOR UPDATE", rs -> rs.getInt(1), filmeId);
    }

    public void setExemplarStatus(Connection c, int exemplarId, String status) {
        Database.update(c, "UPDATE exemplares SET status=? WHERE id=?", status, exemplarId);
    }

    public List<Exemplar> exemplares(int filmeId) {
        return Database.query("SELECT id, filme_id, codigo, status, observacoes FROM exemplares WHERE filme_id=? ORDER BY codigo",
                rs -> new Exemplar(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5)), filmeId);
    }

    public void addExemplar(Connection c, int filmeId) {
        String code = "EX-" + filmeId + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Database.insert(c, "INSERT INTO exemplares (filme_id, codigo, status) VALUES (?,?,'DISPONIVEL')", filmeId, code);
    }

    public void removeExemplar(int exemplarId) {
        Database.update("DELETE FROM exemplares WHERE id=? AND status='DISPONIVEL'", exemplarId);
    }

    public List<Genero> generos() {
        return Database.query("SELECT id, nome, descricao, ativo FROM generos ORDER BY nome",
                rs -> new Genero(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBoolean(4)));
    }

    public List<Categoria> categorias() {
        return Database.query("SELECT id, nome, descricao, ativo FROM categorias ORDER BY nome",
                rs -> new Categoria(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBoolean(4)));
    }

    public long addGenero(String nome, String descricao) {
        return Database.insert("INSERT INTO generos (nome, descricao) VALUES (?,?)", nome, descricao);
    }

    public long addCategoria(String nome, String descricao) {
        return Database.insert("INSERT INTO categorias (nome, descricao) VALUES (?,?)", nome, descricao);
    }

    public void deleteGenero(int id) {
        Database.update("DELETE FROM generos WHERE id=? AND NOT EXISTS (SELECT 1 FROM filmes WHERE genero_id=?)", id, id);
    }

    public void deleteCategoria(int id) {
        Database.update("DELETE FROM categorias WHERE id=? AND NOT EXISTS (SELECT 1 FROM filmes WHERE categoria_id=?)", id, id);
    }

    public int countReferencias(int filmeId) {
        return Database.queryOne("SELECT (SELECT COUNT(*) FROM itens_locacao WHERE filme_id=?) + "
                        + "(SELECT COUNT(*) FROM reservas WHERE filme_id=?)",
                rs -> rs.getInt(1), filmeId, filmeId).orElse(0);
    }

    public void hardDelete(int filmeId) {
        Database.transaction(c -> {
            Database.update(c, "DELETE FROM exemplares WHERE filme_id=?", filmeId);
            Database.update(c, "DELETE FROM filmes WHERE id=?", filmeId);
            return null;
        });
    }

    private Object[] buildParams(String titulo, Integer generoId, Integer categoriaId) {
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (titulo != null && !titulo.isBlank()) params.add("%" + titulo.trim() + "%");
        if (generoId != null && generoId > 0) params.add(generoId);
        if (categoriaId != null && categoriaId > 0) params.add(categoriaId);
        return params.toArray();
    }
}
