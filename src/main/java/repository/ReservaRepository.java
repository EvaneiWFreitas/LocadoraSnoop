package repository;

import database.Database;
import java.sql.Connection;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import model.Reserva;
import util.RowMapper;

public final class ReservaRepository {
    private static final RowMapper<Reserva> MAP = rs -> new Reserva(
            rs.getInt("id"), rs.getInt("cliente_id"), rs.getInt("filme_id"), rs.getInt("usuario_id"),
            rs.getTimestamp("data_reserva").toLocalDateTime(), rs.getDate("data_retirada_prevista").toLocalDate(),
            rs.getString("status"), rs.getString("observacoes"));

    public List<Object[]> table(String status) {
        StringBuilder sql = new StringBuilder("SELECT r.id, c.nome, f.titulo, "
                + "DATE_FORMAT(r.data_reserva,'%d/%m/%Y %H:%i'), DATE_FORMAT(r.data_retirada_prevista,'%d/%m/%Y'), "
                + "r.status FROM reservas r JOIN clientes c ON c.id=r.cliente_id "
                + "JOIN filmes f ON f.id=r.filme_id WHERE 1=1 ");
        if (status != null && !status.isBlank() && !"TODAS".equals(status)) {
            sql.append("AND r.status=? ");
        }
        sql.append("ORDER BY r.data_reserva DESC LIMIT 1000");
        Object[] params = status == null || status.isBlank() || "TODAS".equals(status)
                ? new Object[0] : new Object[]{status};
        return Database.query(sql.toString(), rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getString(4), rs.getString(5), rs.getString(6)}, params);
    }

    public Optional<Reserva> findById(int id) {
        return Database.queryOne("SELECT * FROM reservas WHERE id=?", MAP, id);
    }

    public long insert(Reserva r) {
        return Database.insert("INSERT INTO reservas (cliente_id, filme_id, usuario_id, data_reserva, "
                        + "data_retirada_prevista, status, observacoes) VALUES (?,?,?,?,?,?,?)",
                r.clienteId(), r.filmeId(), r.usuarioId(), r.dataReserva(), r.dataRetiradaPrevista(),
                r.status(), r.observacoes());
    }

    public long insert(Connection c, Reserva r) {
        return Database.insert(c, "INSERT INTO reservas (cliente_id, filme_id, usuario_id, data_reserva, "
                        + "data_retirada_prevista, status, observacoes) VALUES (?,?,?,?,?,?,?)",
                r.clienteId(), r.filmeId(), r.usuarioId(), r.dataReserva(), r.dataRetiradaPrevista(),
                r.status(), r.observacoes());
    }

    public void setStatus(int id, String status) {
        Database.update("UPDATE reservas SET status=? WHERE id=?", status, id);
    }

    public void setStatus(Connection c, int id, String status) {
        Database.update(c, "UPDATE reservas SET status=? WHERE id=?", status, id);
    }

    public int expireOld() {
        return Database.update("UPDATE reservas SET status='EXPIRADA' WHERE status IN ('PENDENTE','CONFIRMADA') "
                + "AND data_retirada_prevista<?", LocalDate.now().minusDays(1));
    }
}
