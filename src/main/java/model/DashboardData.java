package model;

import java.math.BigDecimal;
import java.util.List;

public record DashboardData(int totalFilmes, int totalClientes, int filmesDisponiveis, int filmesAlugados,
                            int locacoesAbertas, int locacoesAtrasadas, int reservasPendentes,
                            BigDecimal faturamentoDia, BigDecimal faturamentoMes, BigDecimal despesasMes,
                            List<List<Object>> filmesMaisAlugados, List<List<Object>> clientesMaisAtivos,
                            List<List<Object>> ultimasOperacoes, List<List<Object>> vendasPorMes) {
}
