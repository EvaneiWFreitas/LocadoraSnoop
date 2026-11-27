package repository;

import database.Database;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import model.DashboardData;

public final class DashboardRepository {
    public DashboardData load() {
        int totalFilmes = count("SELECT COUNT(*) FROM filmes WHERE ativo=1");
        int totalClientes = count("SELECT COUNT(*) FROM clientes WHERE excluido=0");
        int disponiveis = count("SELECT COUNT(*) FROM filmes WHERE ativo=1 AND disponivel>0");
        int alugados = count("SELECT COUNT(*) FROM exemplares WHERE status='LOCADO'");
        int abertas = count("SELECT COUNT(*) FROM locacoes WHERE status IN ('ABERTA','ATRASADA')");
        int atrasadas = count("SELECT COUNT(*) FROM locacoes WHERE status IN ('ABERTA','ATRASADA') "
                + "AND data_devolucao_prevista<CURDATE()");
        int reservas = count("SELECT COUNT(*) FROM reservas WHERE status='PENDENTE'");
        BigDecimal dia = sum("SELECT COALESCE(SUM(valor),0) FROM pagamentos WHERE DATE(data_pagamento)=CURDATE()");
        BigDecimal mes = sum("SELECT COALESCE(SUM(valor),0) FROM pagamentos WHERE DATE_FORMAT(data_pagamento,'%Y-%m')="
                + "DATE_FORMAT(CURDATE(),'%Y-%m')");
        BigDecimal despesas = sum("SELECT COALESCE(SUM(valor),0) FROM despesas WHERE "
                + "DATE_FORMAT(data_despesa,'%Y-%m')=DATE_FORMAT(CURDATE(),'%Y-%m')");
        List<List<Object>> topFilmes = Database.query("SELECT f.titulo, COUNT(i.id) FROM itens_locacao i "
                        + "JOIN filmes f ON f.id=i.filme_id GROUP BY f.id, f.titulo ORDER BY COUNT(i.id) DESC LIMIT 6",
                rs -> List.of(rs.getString(1), rs.getInt(2)));
        List<List<Object>> topClientes = Database.query("SELECT c.nome, COUNT(l.id) FROM locacoes l "
                        + "JOIN clientes c ON c.id=l.cliente_id GROUP BY c.id, c.nome ORDER BY COUNT(l.id) DESC LIMIT 6",
                rs -> List.of(rs.getString(1), rs.getInt(2)));
        List<List<Object>> ultimas = Database.query("SELECT DATE_FORMAT(data_acao,'%d/%m %H:%i'), acao, modulo "
                        + "FROM logs_sistema ORDER BY data_acao DESC LIMIT 10",
                rs -> List.of(rs.getString(1), rs.getString(2), rs.getString(3)));
        List<List<Object>> vendas = Database.query("SELECT DATE_FORMAT(data_pagamento,'%m/%Y'), SUM(valor) "
                        + "FROM pagamentos GROUP BY YEAR(data_pagamento), MONTH(data_pagamento) "
                        + "ORDER BY YEAR(data_pagamento), MONTH(data_pagamento) LIMIT 12",
                rs -> List.of(rs.getString(1), rs.getBigDecimal(2)));
        return new DashboardData(totalFilmes, totalClientes, disponiveis, alugados, abertas, atrasadas, reservas,
                dia, mes, despesas, topFilmes, topClientes, ultimas, vendas);
    }

    private int count(String sql) {
        return Database.queryOne(sql, rs -> rs.getInt(1)).orElse(0);
    }

    private BigDecimal sum(String sql) {
        return Database.queryOne(sql, rs -> rs.getBigDecimal(1)).orElse(BigDecimal.ZERO);
    }
}
