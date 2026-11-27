package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Multa(int id, int locacaoId, int clienteId, BigDecimal valor, int diasAtraso, String status,
                    LocalDateTime dataCriacao, LocalDateTime dataPagamento, Integer pagamentoId) {
}
