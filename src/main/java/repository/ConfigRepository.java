package repository;

import database.Database;
import java.util.List;
import model.ConfigEntry;
import util.RowMapper;

public final class ConfigRepository {
    private static final RowMapper<ConfigEntry> MAP = rs -> new ConfigEntry(
            rs.getString("chave"), rs.getString("valor"), rs.getString("descricao"),
            rs.getTimestamp("atualizado_em").toLocalDateTime());

    public List<ConfigEntry> list() {
        return Database.query("SELECT * FROM configuracoes ORDER BY chave", MAP);
    }

    public String get(String chave, String fallback) {
        return Database.queryOne("SELECT valor FROM configuracoes WHERE chave=?", rs -> rs.getString(1), chave)
                .orElse(fallback);
    }

    public void set(String chave, String valor, String descricao, int usuarioId) {
        Database.update("INSERT INTO configuracoes (chave, valor, descricao, atualizado_por) VALUES (?,?,?,?) "
                        + "ON DUPLICATE KEY UPDATE valor=VALUES(valor), descricao=VALUES(descricao), "
                        + "atualizado_por=VALUES(atualizado_por), atualizado_em=NOW()",
                chave, valor, descricao, usuarioId > 0 ? usuarioId : null);
    }
}
