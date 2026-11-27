package repository;

import database.Database;
import java.util.List;
import model.ConfigEntry;
import model.LogEntry;
import util.RowMapper;

public final class LogRepository {
    private static final RowMapper<LogEntry> MAP = rs -> new LogEntry(
            rs.getInt("id"), (Integer) rs.getObject("usuario_id"), rs.getString("acao"), rs.getString("modulo"),
            rs.getString("detalhes"), rs.getString("ip"), rs.getString("nivel"),
            rs.getTimestamp("data_acao").toLocalDateTime());

    public List<LogEntry> list(String nivel, String modulo, int limit) {
        StringBuilder sql = new StringBuilder("SELECT * FROM logs_sistema WHERE 1=1 ");
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (nivel != null && !nivel.isBlank() && !"TODOS".equals(nivel)) {
            sql.append("AND nivel=? ");
            params.add(nivel);
        }
        if (modulo != null && !modulo.isBlank()) {
            sql.append("AND modulo LIKE ? ");
            params.add("%" + modulo + "%");
        }
        sql.append("ORDER BY data_acao DESC LIMIT ?");
        params.add(Math.min(Math.max(limit, 1), 1000));
        return Database.query(sql.toString(), MAP, params.toArray());
    }
}
