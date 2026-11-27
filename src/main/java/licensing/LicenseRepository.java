package licensing;

import database.Database;
import java.time.LocalDate;
import java.util.List;
import util.RowMapper;

public final class LicenseRepository {
    private static final RowMapper<License> MAP = rs -> new License(
            rs.getInt("id"), rs.getString("proprietario"), rs.getString("empresa"),
            rs.getString("codigo_licenca"),
            rs.getTimestamp("data_ativacao") == null ? null : rs.getTimestamp("data_ativacao").toLocalDateTime(),
            rs.getDate("data_vencimento") == null ? null : rs.getDate("data_vencimento").toLocalDate(),
            rs.getInt("dias_contratados"), rs.getString("status"), rs.getString("observacoes"),
            rs.getString("hash_integridade"),
            rs.getTimestamp("atualizado_em") == null ? null : rs.getTimestamp("atualizado_em").toLocalDateTime(),
            (Integer) rs.getObject("atualizado_por"));

    private static final RowMapper<LicenseHistory> HISTORY_MAP = rs -> new LicenseHistory(
            rs.getInt("id"), rs.getInt("licenca_id"), rs.getString("acao"), rs.getInt("dias_adicionais"),
            rs.getDate("validade_anterior") == null ? null : rs.getDate("validade_anterior").toLocalDate(),
            rs.getDate("validade_nova") == null ? null : rs.getDate("validade_nova").toLocalDate(),
            (Integer) rs.getObject("usuario_id"),
            rs.getTimestamp("data_acao") == null ? null : rs.getTimestamp("data_acao").toLocalDateTime(),
            rs.getString("observacoes"), rs.getString("hash_anterior"), rs.getString("hash_novo"));

    public License find() {
        return Database.queryOne("SELECT * FROM licencas WHERE id=1", MAP).orElseThrow();
    }

    public List<LicenseHistory> history() {
        return Database.query("SELECT * FROM historico_licencas WHERE licenca_id=1 ORDER BY data_acao DESC, id DESC",
                HISTORY_MAP);
    }

    public void save(License license) {
        Database.update("UPDATE licencas SET proprietario=?, empresa=?, codigo_licenca=?, data_ativacao=?, "
                        + "data_vencimento=?, dias_contratados=?, status=?, observacoes=?, hash_integridade=?, "
                        + "atualizado_em=NOW(), atualizado_por=? WHERE id=1",
                license.proprietario(), license.empresa(), license.codigo(),
                license.dataAtivacao(), license.dataVencimento(), license.diasContratados(), license.status(),
                license.observacoes(), license.hashIntegridade(), license.atualizadoPor());
    }

    public void save(java.sql.Connection c, License license) {
        Database.update(c, "UPDATE licencas SET proprietario=?, empresa=?, codigo_licenca=?, data_ativacao=?, "
                        + "data_vencimento=?, dias_contratados=?, status=?, observacoes=?, hash_integridade=?, "
                        + "atualizado_em=NOW(), atualizado_por=? WHERE id=1",
                license.proprietario(), license.empresa(), license.codigo(),
                license.dataAtivacao(), license.dataVencimento(), license.diasContratados(), license.status(),
                license.observacoes(), license.hashIntegridade(), license.atualizadoPor());
    }

    public void addHistory(java.sql.Connection c, LicenseHistory entry) {
        Database.insert(c, "INSERT INTO historico_licencas (licenca_id, acao, dias_adicionais, validade_anterior, "
                        + "validade_nova, usuario_id, data_acao, observacoes, hash_anterior, hash_novo) "
                        + "VALUES (?,?,?,?,?,?,?,?,?,?)",
                entry.licencaId(), entry.acao(), entry.diasAdicionais(), entry.validadeAnterior(),
                entry.validadeNova(), entry.usuarioId(), entry.dataAcao(), entry.observacoes(),
                entry.hashAnterior(), entry.hashNovo());
    }
}
