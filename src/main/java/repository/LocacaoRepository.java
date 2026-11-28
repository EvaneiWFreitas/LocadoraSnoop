package repository;

import database.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import model.ItemLocacao;
import model.Locacao;
import util.RowMapper;

public final class LocacaoRepository {
    private static final String ITENS_SQL = "SELECT id, locacao_id, exemplar_id, filme_id, valor_unitario, "
            + "data_devolucao, status FROM itens_locacao WHERE locacao_id=? ORDER BY id";
    private static final RowMapper<ItemLocacao> ITEM_MAP = rs -> new ItemLocacao(rs.getInt(1), rs.getInt(2),
            rs.getInt(3), rs.getInt(4), rs.getBigDecimal(5),
            rs.getTimestamp(6) == null ? null : rs.getTimestamp(6).toLocalDateTime(), rs.getString(7));
    private static final RowMapper<Locacao> MAP = rs -> new Locacao(
            rs.getInt("id"), rs.getInt("cliente_id"), rs.getInt("usuario_id"),
            rs.getTimestamp("data_locacao").toLocalDateTime(),
            rs.getDate("data_devolucao_prevista").toLocalDate(),
            rs.getTimestamp("data_devolucao_real") == null ? null : rs.getTimestamp("data_devolucao_real").toLocalDateTime(),
            rs.getBigDecimal("valor_total"), rs.getBigDecimal("desconto"), rs.getBigDecimal("valor_pago"),
            rs.getString("status"), rs.getString("observacoes"), rs.getString("comprovante"));

    public List<Object[]> table(String status, String filter) {
        StringBuilder sql = new StringBuilder("SELECT l.id, c.nome, DATE_FORMAT(l.data_locacao,'%d/%m/%Y %H:%i'), "
                + "DATE_FORMAT(l.data_devolucao_prevista,'%d/%m/%Y'), l.status, l.valor_total, l.valor_pago, "
                + "GROUP_CONCAT(f.titulo SEPARATOR ', ') FROM locacoes l "
                + "JOIN clientes c ON c.id=l.cliente_id LEFT JOIN itens_locacao i ON i.locacao_id=l.id "
                + "LEFT JOIN filmes f ON f.id=i.filme_id WHERE 1=1 ");
        java.util.List<Object> params = new java.util.ArrayList<>();
        if (status != null && !status.isBlank() && !"TODOS".equals(status)) {
            sql.append("AND l.status=? ");
            params.add(status);
        }
        if (filter != null && !filter.isBlank()) {
            sql.append("AND (c.nome LIKE ? OR c.cpf LIKE ? OR l.comprovante LIKE ?) ");
            String f = "%" + filter + "%";
            params.add(f); params.add(f); params.add(f);
        }
        sql.append("GROUP BY l.id ORDER BY l.data_locacao DESC LIMIT 1000");
        return Database.query(sql.toString(), rs -> new Object[]{
                rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getBigDecimal(6), rs.getBigDecimal(7), rs.getString(8)}, params.toArray());
    }

    public Optional<Locacao> findById(int id) {
        return Database.queryOne("SELECT * FROM locacoes WHERE id=?", MAP, id);
    }

    public List<Locacao> openByClient(int clientId) {
        return Database.query("SELECT * FROM locacoes WHERE cliente_id=? AND status IN ('ABERTA','ATRASADA') ORDER BY id",
                MAP, clientId);
    }

    public long insert(Connection c, Locacao l) {
        return Database.insert(c, "INSERT INTO locacoes (cliente_id, usuario_id, data_locacao, "
                        + "data_devolucao_prevista, valor_total, desconto, valor_pago, status, observacoes, comprovante) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?)",
                l.clienteId(), l.usuarioId(), l.dataLocacao(), l.dataDevolucaoPrevista(), l.valorTotal(),
                l.desconto(), l.valorPago(), l.status(), l.observacoes(), l.comprovante());
    }

    public void insertItem(Connection c, ItemLocacao item) {
        Database.insert(c, "INSERT INTO itens_locacao (locacao_id, exemplar_id, filme_id, valor_unitario, status) "
                        + "VALUES (?,?,?,?,?)",
                item.locacaoId(), item.exemplarId(), item.filmeId(), item.valorUnitario(), item.status());
    }

    public List<ItemLocacao> items(int locacaoId) {
        return Database.query(ITENS_SQL, ITEM_MAP, locacaoId);
    }

    public List<ItemLocacao> items(Connection c, int locacaoId) {
        return Database.query(c, ITENS_SQL, ITEM_MAP, locacaoId);
    }

    public void updateStatus(Connection c, int id, String status, LocalDateTime devolucaoReal) {
        Database.update(c, "UPDATE locacoes SET status=?, data_devolucao_real=? WHERE id=?", status, devolucaoReal, id);
    }

    public void updatePayment(Connection c, int id, BigDecimal pago) {
        Database.update(c, "UPDATE locacoes SET valor_pago=? WHERE id=?", pago, id);
    }

    public List<Object[]> overdue() {
        return Database.query("SELECT l.id, c.nome, DATE_FORMAT(l.data_devolucao_prevista,'%d/%m/%Y'), "
                        + "DATEDIFF(CURDATE(), l.data_devolucao_prevista) FROM locacoes l "
                        + "JOIN clientes c ON c.id=l.cliente_id WHERE l.status IN ('ABERTA','ATRASADA') "
                        + "AND l.data_devolucao_prevista<CURDATE() ORDER BY l.data_devolucao_prevista",
                rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4)});
    }
}
