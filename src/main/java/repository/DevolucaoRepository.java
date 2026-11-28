package repository;

import database.Database;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;
import model.Devolucao;
import util.RowMapper;

public final class DevolucaoRepository {
    private static final RowMapper<Devolucao> MAP = rs -> new Devolucao(
            rs.getInt("id"), rs.getInt("locacao_id"), rs.getInt("usuario_id"),
            rs.getTimestamp("data_devolucao").toLocalDateTime(), rs.getInt("dias_atraso"),
            rs.getBigDecimal("valor_multa"), rs.getBigDecimal("valor_pago"), rs.getString("observacoes"),
            rs.getString("comprovante"));

    public List<Object[]> table() {
        return Database.query("SELECT d.id, l.id, c.nome, DATE_FORMAT(d.data_devolucao,'%d/%m/%Y %H:%i'), "
                        + "d.dias_atraso, d.valor_multa, d.valor_pago FROM devolucoes d "
                        + "JOIN locacoes l ON l.id=d.locacao_id JOIN clientes c ON c.id=l.cliente_id "
                        + "ORDER BY d.data_devolucao DESC LIMIT 1000",
                rs -> new Object[]{rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4),
                        rs.getInt(5), rs.getBigDecimal(6), rs.getBigDecimal(7)});
    }

    public Optional<Devolucao> findByLocacao(int locacaoId) {
        return Database.queryOne("SELECT * FROM devolucoes WHERE locacao_id=?", MAP, locacaoId);
    }

    public Optional<Devolucao> findById(Connection c, int id) {
        return Database.queryOne(c, "SELECT * FROM devolucoes WHERE id=?", MAP, id);
    }

    public void delete(Connection c, int id) {
        Database.update(c, "DELETE FROM devolucoes WHERE id=?", id);
    }

    public long insert(Connection c, Devolucao d) {
        return Database.insert(c, "INSERT INTO devolucoes (locacao_id, usuario_id, data_devolucao, dias_atraso, "
                        + "valor_multa, valor_pago, observacoes, comprovante) VALUES (?,?,?,?,?,?,?,?)",
                d.locacaoId(), d.usuarioId(), d.dataDevolucao(), d.diasAtraso(), d.valorMulta(), d.valorPago(),
                d.observacoes(), d.comprovante());
    }
}
