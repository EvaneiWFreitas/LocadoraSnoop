package repository;

import database.Database;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import model.Cliente;
import util.RowMapper;

public final class ClienteRepository {
    private static final RowMapper<Cliente> MAP = rs -> new Cliente(
            rs.getInt("id"), rs.getString("nome"), rs.getString("cpf"), rs.getString("rg"),
            rs.getDate("data_nascimento") == null ? null : rs.getDate("data_nascimento").toLocalDate(),
            rs.getString("telefone"), rs.getString("whatsapp"), rs.getString("email"), rs.getString("cep"),
            rs.getString("endereco"), rs.getString("numero"), rs.getString("bairro"), rs.getString("cidade"),
            rs.getString("estado"),
            rs.getTimestamp("data_cadastro") == null ? null : rs.getTimestamp("data_cadastro").toLocalDateTime(),
            rs.getString("observacoes"), rs.getString("situacao"), rs.getBoolean("excluido"));

    public List<Cliente> list(String filter) {
        String f = filter == null ? "" : filter.trim();
        return Database.query("SELECT * FROM clientes WHERE excluido=0 AND (nome LIKE ? OR cpf LIKE ? OR email LIKE ?) "
                        + "ORDER BY nome LIMIT 1000", MAP, "%" + f + "%", "%" + f + "%", "%" + f + "%");
    }

    public Optional<Cliente> findById(int id) {
        return Database.queryOne("SELECT * FROM clientes WHERE id=?", MAP, id);
    }

    public Optional<Cliente> findByCpf(String cpf) {
        return Database.queryOne("SELECT * FROM clientes WHERE cpf=?", MAP, cpf);
    }

    public long insert(Cliente c) {
        return Database.insert("INSERT INTO clientes (nome, cpf, rg, data_nascimento, telefone, whatsapp, email, cep, "
                        + "endereco, numero, bairro, cidade, estado, data_cadastro, observacoes, situacao) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)",
                c.nome(), c.cpf(), c.rg(), c.dataNascimento(), c.telefone(), c.whatsapp(), c.email(), c.cep(),
                c.endereco(), c.numero(), c.bairro(), c.cidade(), c.estado(),
                c.dataCadastro() == null ? LocalDateTime.now() : c.dataCadastro(), c.observacoes(), c.situacao());
    }

    public void update(Cliente c) {
        Database.update("UPDATE clientes SET nome=?, cpf=?, rg=?, data_nascimento=?, telefone=?, whatsapp=?, email=?, "
                        + "cep=?, endereco=?, numero=?, bairro=?, cidade=?, estado=?, observacoes=?, situacao=? WHERE id=?",
                c.nome(), c.cpf(), c.rg(), c.dataNascimento(), c.telefone(), c.whatsapp(), c.email(), c.cep(),
                c.endereco(), c.numero(), c.bairro(), c.cidade(), c.estado(), c.observacoes(), c.situacao(), c.id());
    }

    public void softDelete(int id) {
        Database.update("UPDATE clientes SET excluido=1, situacao='INATIVO' WHERE id=?", id);
    }

    public void setStatus(int id, String status) {
        Database.update("UPDATE clientes SET situacao=? WHERE id=?", status, id);
    }

    public List<Object[]> openByClient(int clientId) {
        return Database.query("SELECT id FROM locacoes WHERE cliente_id=? AND status IN ('ABERTA','ATRASADA')",
                rs -> new Object[]{rs.getInt(1)}, clientId);
    }

    public List<Object[]> rentalHistory(int clientId) {
        return Database.query("SELECT l.id, DATE_FORMAT(l.data_locacao,'%d/%m/%Y'), "
                        + "DATE_FORMAT(l.data_devolucao_prevista,'%d/%m/%Y'), l.status, l.valor_total, l.valor_pago "
                        + "FROM locacoes l WHERE l.cliente_id=? ORDER BY l.data_locacao DESC",
                rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                        rs.getBigDecimal(5), rs.getBigDecimal(6)}, clientId);
    }

    public List<Object[]> financialHistory(int clientId) {
        List<Object[]> rows = new ArrayList<>(Database.query(
                "SELECT p.id, DATE_FORMAT(p.data_pagamento,'%d/%m/%Y %H:%i'), p.tipo, p.valor, p.forma_pagamento "
                        + "FROM pagamentos p WHERE p.cliente_id=? ORDER BY p.data_pagamento DESC",
                rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4), rs.getString(5)},
                clientId));
        rows.addAll(Database.query(
                "SELECT m.id, DATE_FORMAT(m.data_criacao,'%d/%m/%Y %H:%i'), 'MULTA', m.valor, m.status "
                        + "FROM multas m WHERE m.cliente_id=? ORDER BY m.data_criacao DESC",
                rs -> new Object[]{rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBigDecimal(4), rs.getString(5)},
                clientId));
        return rows;
    }

    public BigDecimal totalDebt(int clientId) {
        return Database.queryOne("SELECT COALESCE(SUM(valor),0) FROM multas WHERE cliente_id=? AND status='PENDENTE'",
                rs -> rs.getBigDecimal(1), clientId).orElse(BigDecimal.ZERO);
    }
}
