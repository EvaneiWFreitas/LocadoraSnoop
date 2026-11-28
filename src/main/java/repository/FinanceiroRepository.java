package repository;

import database.Database;
import java.math.BigDecimal;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import model.Caixa;
import model.Despesa;
import model.Multa;
import model.Pagamento;
import util.RowMapper;

public final class FinanceiroRepository {
    private static final RowMapper<Pagamento> PAG_MAP = rs -> new Pagamento(
            rs.getInt("id"), (Integer) rs.getObject("locacao_id"), rs.getInt("cliente_id"), rs.getInt("usuario_id"),
            rs.getString("tipo"), rs.getString("forma_pagamento"), rs.getBigDecimal("valor"),
            rs.getBigDecimal("desconto"), rs.getTimestamp("data_pagamento").toLocalDateTime(),
            rs.getString("comprovante"), rs.getString("observacoes"));

    private static final RowMapper<Multa> MULTA_MAP = rs -> new Multa(
            rs.getInt("id"), rs.getInt("locacao_id"), rs.getInt("cliente_id"), rs.getBigDecimal("valor"),
            rs.getInt("dias_atraso"), rs.getString("status"),
            rs.getTimestamp("data_criacao").toLocalDateTime(),
            rs.getTimestamp("data_pagamento") == null ? null : rs.getTimestamp("data_pagamento").toLocalDateTime(),
            (Integer) rs.getObject("pagamento_id"));

    private static final RowMapper<Despesa> DESP_MAP = rs -> new Despesa(
            rs.getInt("id"), rs.getString("descricao"), rs.getString("categoria"), rs.getBigDecimal("valor"),
            rs.getTimestamp("data_despesa").toLocalDateTime(), rs.getInt("usuario_id"), rs.getString("observacoes"));

    private static final RowMapper<Caixa> CAIXA_MAP = rs -> new Caixa(
            rs.getInt("id"), rs.getTimestamp("data_abertura").toLocalDateTime(),
            rs.getTimestamp("data_fechamento") == null ? null : rs.getTimestamp("data_fechamento").toLocalDateTime(),
            rs.getInt("usuario_id"), rs.getBigDecimal("valor_abertura"), rs.getBigDecimal("valor_fechamento"),
            rs.getBigDecimal("total_entradas"), rs.getBigDecimal("total_saidas"), rs.getString("status"),
            rs.getString("observacoes"));

    public List<Object[]> pagamentos(LocalDate inicio, LocalDate fim) {
        return Database.query("SELECT p.id, DATE_FORMAT(p.data_pagamento,'%d/%m/%Y %H:%i'), c.nome, p.tipo, "
                        + "p.forma_pagamento, p.valor, p.comprovante FROM pagamentos p "
                        + "JOIN clientes c ON c.id=p.cliente_id "
                        + "WHERE DATE(p.data_pagamento) BETWEEN ? AND ? ORDER BY p.data_pagamento DESC",
                rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getString(5), rs.getBigDecimal(6), rs.getString(7)}, inicio, fim);
    }

    public long insertPagamento(Connection c, Pagamento p) {
        return Database.insert(c, "INSERT INTO pagamentos (locacao_id, cliente_id, usuario_id, tipo, "
                        + "forma_pagamento, valor, desconto, data_pagamento, comprovante, observacoes) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?)",
                p.locacaoId(), p.clienteId(), p.usuarioId(), p.tipo(), p.formaPagamento(), p.valor(),
                p.desconto(), p.dataPagamento(), p.comprovante(), p.observacoes());
    }

    public long insertMulta(Connection c, Multa m) {
        return Database.insert(c, "INSERT INTO multas (locacao_id, cliente_id, valor, dias_atraso, status, "
                        + "data_criacao) VALUES (?,?,?,?,?,?)",
                m.locacaoId(), m.clienteId(), m.valor(), m.diasAtraso(), m.status(), m.dataCriacao());
    }

    public void payMulta(Connection c, int multaId, int pagamentoId, LocalDateTime data) {
        Database.update(c, "UPDATE multas SET status='PAGA', data_pagamento=?, pagamento_id=? WHERE id=?",
                data, pagamentoId, multaId);
    }

    public List<Object[]> multas(String status) {
        StringBuilder sql = new StringBuilder("SELECT m.id, c.nome, l.id, m.dias_atraso, m.valor, m.status, "
                + "DATE_FORMAT(m.data_criacao,'%d/%m/%Y') FROM multas m JOIN clientes c ON c.id=m.cliente_id "
                + "JOIN locacoes l ON l.id=m.locacao_id WHERE 1=1 ");
        Object[] params = new Object[0];
        if (status != null && !status.isBlank() && !"TODAS".equals(status)) {
            sql.append("AND m.status=? ");
            params = new Object[]{status};
        }
        sql.append("ORDER BY m.data_criacao DESC");
        return Database.query(sql.toString(), rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getInt(3),
                rs.getInt(4), rs.getBigDecimal(5), rs.getString(6), rs.getString(7)}, params);
    }

    public List<Object[]> despesas(LocalDate inicio, LocalDate fim) {
        return Database.query("SELECT d.id, DATE_FORMAT(d.data_despesa,'%d/%m/%Y'), d.descricao, d.categoria, "
                        + "d.valor FROM despesas d WHERE DATE(d.data_despesa) BETWEEN ? AND ? "
                        + "ORDER BY d.data_despesa DESC",
                rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getBigDecimal(5)}, inicio, fim);
    }

    public long insertDespesa(Despesa d) {
        return Database.insert("INSERT INTO despesas (descricao, categoria, valor, data_despesa, usuario_id, observacoes) "
                        + "VALUES (?,?,?,?,?,?)",
                d.descricao(), d.categoria(), d.valor(), d.dataDespesa(), d.usuarioId(), d.observacoes());
    }

    public void deleteDespesa(int id) {
        Database.update("DELETE FROM despesas WHERE id=?", id);
    }

    public List<Object[]> movimentacoes(LocalDate inicio, LocalDate fim) {
        String sql = "SELECT data, tipo, descricao, valor, origem FROM ("
                + "SELECT DATE_FORMAT(p.data_pagamento,'%d/%m/%Y') AS data, "
                + "CONCAT('PAGAMENTO ', p.tipo) AS tipo, c.nome AS descricao, p.valor AS valor, "
                + "'ENTRADA' AS origem, p.data_pagamento AS ordem FROM pagamentos p "
                + "JOIN clientes c ON c.id=p.cliente_id WHERE DATE(p.data_pagamento) BETWEEN ? AND ? "
                + "UNION ALL "
                + "SELECT DATE_FORMAT(d.data_despesa,'%d/%m/%Y') AS data, "
                + "CONCAT('DESPESA ', COALESCE(d.categoria,'GERAL')) AS tipo, d.descricao AS descricao, "
                + "d.valor AS valor, 'SAIDA' AS origem, d.data_despesa AS ordem FROM despesas d "
                + "WHERE DATE(d.data_despesa) BETWEEN ? AND ?) x ORDER BY ordem DESC";
        return Database.query(sql, rs -> new Object[]{rs.getString(1), rs.getString(2), rs.getString(3),
                rs.getBigDecimal(4), rs.getString(5)}, inicio, fim, inicio, fim);
    }

    public List<Object[]> locacoesDevolvidasPagas(LocalDate inicio, LocalDate fim) {
        String sql = "SELECT l.id, c.nome, DATE_FORMAT(l.data_devolucao_real,'%d/%m/%Y'), "
                + "l.valor_total, l.desconto, l.valor_pago, "
                + "(SELECT MAX(p.forma_pagamento) FROM pagamentos p "
                + "WHERE p.locacao_id=l.id AND p.tipo='LOCACAO') AS forma, l.comprovante "
                + "FROM locacoes l JOIN clientes c ON c.id=l.cliente_id "
                + "WHERE l.status='DEVOLVIDA' AND l.valor_total>0 AND l.valor_pago>=l.valor_total "
                + "AND DATE(l.data_devolucao_real) BETWEEN ? AND ? "
                + "ORDER BY l.data_devolucao_real DESC";
        return Database.query(sql, rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3),
                rs.getBigDecimal(4), rs.getBigDecimal(5), rs.getBigDecimal(6), rs.getString(7), rs.getString(8)},
                inicio, fim);
    }

    public BigDecimal totalLocacoesDevolvidasPagas(LocalDate inicio, LocalDate fim) {
        return Database.queryOne("SELECT COALESCE(SUM(valor_pago),0) FROM locacoes "
                        + "WHERE status='DEVOLVIDA' AND valor_total>0 AND valor_pago>=valor_total "
                        + "AND DATE(data_devolucao_real) BETWEEN ? AND ?",
                rs -> rs.getBigDecimal(1), inicio, fim).orElse(BigDecimal.ZERO);
    }

    public Optional<Caixa> openCaixa() {
        return Database.queryOne("SELECT * FROM caixa WHERE status='ABERTO' ORDER BY data_abertura DESC LIMIT 1", CAIXA_MAP);
    }

    public long openCaixa(Connection c, BigDecimal valorAbertura, int usuarioId) {
        return Database.insert(c, "INSERT INTO caixa (data_abertura, usuario_id, valor_abertura, status) "
                + "VALUES (NOW(),?,?,'ABERTO')", usuarioId, valorAbertura);
    }

    public void closeCaixa(Connection c, int caixaId, BigDecimal entradas, BigDecimal saidas, BigDecimal fechamento,
                           String observacoes) {
        Database.update(c, "UPDATE caixa SET data_fechamento=NOW(), total_entradas=?, total_saidas=?, "
                        + "valor_fechamento=?, status='FECHADO', observacoes=? WHERE id=?",
                entradas, saidas, fechamento, observacoes, caixaId);
    }

    public BigDecimal totalEntradas(LocalDateTime inicio, LocalDateTime fim) {
        return Database.queryOne("SELECT COALESCE(SUM(valor),0) FROM pagamentos WHERE data_pagamento BETWEEN ? AND ?",
                rs -> rs.getBigDecimal(1), inicio, fim).orElse(BigDecimal.ZERO);
    }

    public BigDecimal totalSaidas(LocalDateTime inicio, LocalDateTime fim) {
        return Database.queryOne("SELECT COALESCE(SUM(valor),0) FROM despesas WHERE data_despesa BETWEEN ? AND ?",
                rs -> rs.getBigDecimal(1), inicio, fim).orElse(BigDecimal.ZERO);
    }
}
