package repository;

import database.Database;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.ReportResult;
import util.RowMapper;

public final class ReportRepository {
    private RowMapper<List<Object>> rowMapper() {
        return rs -> {
            ResultSetMetaData meta = rs.getMetaData();
            List<Object> row = new ArrayList<>();
            for (int i = 1; i <= meta.getColumnCount(); i++) {
                Object value = rs.getObject(i);
                row.add(value);
            }
            return row;
        };
    }

    private ReportResult build(String title, String sql, Object... params) {
        return new ReportResult(title, columns(sql), Database.query(sql, rowMapper(), params));
    }

    private List<String> columns(String sql) {
        List<String> cols = new ArrayList<>();
        String select = sql.substring(sql.toUpperCase().indexOf("SELECT") + 6, sql.toUpperCase().indexOf(" FROM"));
        for (String part : select.split(",")) {
            String clean = part.trim().replaceAll("(?i)\\s+AS\\s+", " ");
            int space = clean.lastIndexOf(' ');
            cols.add((space > 0 ? clean.substring(space + 1) : clean).replaceAll("(?i)^COALESCE\\(", ""));
        }
        return cols;
    }

    public ReportResult filmesCadastrados() {
        return build("Filmes cadastrados", "SELECT f.titulo AS Titulo, g.nome AS Genero, c.nome AS Categoria, "
                + "f.quantidade AS Exemplares, f.disponivel AS Disponiveis, f.valor_locacao AS Valor, f.status AS Status "
                + "FROM filmes f LEFT JOIN generos g ON g.id=f.genero_id LEFT JOIN categorias c ON c.id=f.categoria_id "
                + "WHERE f.ativo=1 ORDER BY f.titulo");
    }

    public ReportResult filmesDisponiveis() {
        return build("Filmes disponíveis", "SELECT titulo AS Titulo, quantidade AS Exemplares, disponivel AS Disponiveis, "
                + "valor_locacao AS Valor FROM filmes WHERE ativo=1 AND disponivel>0 ORDER BY titulo");
    }

    public ReportResult filmesAlugados() {
        return build("Filmes alugados", "SELECT f.titulo AS Titulo, COUNT(i.id) AS ExemplaresAlugados, "
                + "c.nome AS Cliente, l.data_devolucao_prevista AS Previsao FROM itens_locacao i "
                + "JOIN filmes f ON f.id=i.filme_id JOIN locacoes l ON l.id=i.locacao_id "
                + "JOIN clientes c ON c.id=l.cliente_id WHERE i.status='LOCADO' "
                + "GROUP BY f.id, c.id, l.id ORDER BY f.titulo");
    }

    public ReportResult locacoes(LocalDate inicio, LocalDate fim) {
        return build("Locações por período", "SELECT l.id AS Codigo, c.nome AS Cliente, "
                + "l.data_locacao AS DataLocacao, l.data_devolucao_prevista AS Previsao, l.valor_total AS Valor, "
                + "l.status AS Status FROM locacoes l JOIN clientes c ON c.id=l.cliente_id "
                + "WHERE DATE(l.data_locacao) BETWEEN ? AND ? ORDER BY l.data_locacao DESC", inicio, fim);
    }

    public ReportResult devolucoes(LocalDate inicio, LocalDate fim) {
        return build("Devoluções", "SELECT d.id AS Codigo, c.nome AS Cliente, d.data_devolucao AS Data, "
                + "d.dias_atraso AS DiasAtraso, d.valor_multa AS Multa, d.valor_pago AS Pago "
                + "FROM devolucoes d JOIN locacoes l ON l.id=d.locacao_id JOIN clientes c ON c.id=l.cliente_id "
                + "WHERE DATE(d.data_devolucao) BETWEEN ? AND ? ORDER BY d.data_devolucao DESC", inicio, fim);
    }

    public ReportResult atrasos() {
        return build("Atrasos", "SELECT l.id AS Codigo, c.nome AS Cliente, l.data_devolucao_prevista AS Previsao, "
                + "DATEDIFF(CURDATE(), l.data_devolucao_prevista) AS DiasAtraso FROM locacoes l "
                + "JOIN clientes c ON c.id=l.cliente_id WHERE l.status IN ('ABERTA','ATRASADA') "
                + "AND l.data_devolucao_prevista<CURDATE() ORDER BY l.data_devolucao_prevista");
    }

    public ReportResult clientes() {
        return build("Clientes", "SELECT nome AS Nome, cpf AS CPF, telefone AS Telefone, email AS Email, "
                + "cidade AS Cidade, situacao AS Situacao FROM clientes WHERE excluido=0 ORDER BY nome");
    }

    public ReportResult inadimplencia() {
        return build("Inadimplência", "SELECT c.nome AS Cliente, c.cpf AS CPF, SUM(m.valor) AS ValorPendente, "
                + "COUNT(m.id) AS Multas FROM clientes c JOIN multas m ON m.cliente_id=c.id "
                + "WHERE m.status='PENDENTE' GROUP BY c.id, c.nome, c.cpf ORDER BY SUM(m.valor) DESC");
    }

    public ReportResult faturamento(LocalDate inicio, LocalDate fim) {
        return build("Faturamento", "SELECT DATE(data_pagamento) AS Data, tipo AS Tipo, COUNT(*) AS Quantidade, "
                + "SUM(valor) AS Total FROM pagamentos WHERE DATE(data_pagamento) BETWEEN ? AND ? "
                + "GROUP BY DATE(data_pagamento), tipo ORDER BY Data DESC", inicio, fim);
    }

    public ReportResult despesas(LocalDate inicio, LocalDate fim) {
        return build("Despesas", "SELECT DATE(data_despesa) AS Data, descricao AS Descricao, categoria AS Categoria, "
                + "valor AS Valor FROM despesas WHERE DATE(data_despesa) BETWEEN ? AND ? ORDER BY data_despesa DESC",
                inicio, fim);
    }

    public ReportResult multas() {
        return build("Multas", "SELECT m.id AS Codigo, c.nome AS Cliente, m.valor AS Valor, m.dias_atraso AS Dias, "
                + "m.status AS Status, m.data_criacao AS Criacao FROM multas m JOIN clientes c ON c.id=m.cliente_id "
                + "ORDER BY m.data_criacao DESC");
    }

    public ReportResult movimentacoes(LocalDate inicio, LocalDate fim) {
        return build("Movimentações financeiras", "SELECT data, tipo, descricao, valor, origem FROM ("
                + "SELECT DATE_FORMAT(p.data_pagamento,'%d/%m/%Y') AS data, CONCAT('PAGAMENTO ',p.tipo) AS tipo, "
                + "c.nome AS descricao, p.valor AS valor, 'ENTRADA' AS origem, p.data_pagamento AS ordem "
                + "FROM pagamentos p JOIN clientes c ON c.id=p.cliente_id WHERE DATE(p.data_pagamento) BETWEEN ? AND ? "
                + "UNION ALL SELECT DATE_FORMAT(d.data_despesa,'%d/%m/%Y'), d.descricao, COALESCE(d.categoria,''), "
                + "d.valor, 'SAIDA', d.data_despesa FROM despesas d WHERE DATE(d.data_despesa) BETWEEN ? AND ?) x "
                + "ORDER BY ordem DESC", inicio, fim, inicio, fim);
    }

    public ReportResult historicoFuncionarios() {
        return build("Histórico de funcionários", "SELECT DATE_FORMAT(data_acao,'%d/%m/%Y %H:%i') AS DataHora, "
                + "acao AS Acao, modulo AS Modulo, nivel AS Nivel, detalhes AS Detalhes FROM logs_sistema "
                + "WHERE modulo IN ('USUARIOS','LICENCIAMENTO','SEGURANCA') ORDER BY data_acao DESC LIMIT 500");
    }
}
