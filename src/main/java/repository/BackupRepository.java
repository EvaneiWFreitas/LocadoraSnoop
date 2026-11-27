package repository;

import database.Database;
import java.util.List;
import model.BackupEntry;
import util.RowMapper;

public final class BackupRepository {
    private static final RowMapper<BackupEntry> MAP = rs -> new BackupEntry(
            rs.getInt("id"), (Integer) rs.getObject("usuario_id"), rs.getString("caminho"), rs.getString("tipo"),
            rs.getLong("tamanho_bytes"), rs.getTimestamp("data_backup").toLocalDateTime(), rs.getString("status"),
            rs.getString("observacoes"));

    public List<BackupEntry> list() {
        return Database.query("SELECT * FROM backup_historico ORDER BY data_backup DESC LIMIT 200", MAP);
    }

    public long register(int usuarioId, String caminho, String tipo, long size, String status, String observacoes) {
        return Database.insert("INSERT INTO backup_historico (usuario_id, caminho, tipo, tamanho_bytes, status, observacoes) "
                        + "VALUES (?,?,?,?,?,?)",
                usuarioId > 0 ? usuarioId : null, caminho, tipo, size, status, observacoes);
    }
}
