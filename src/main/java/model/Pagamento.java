package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Pagamento(int id, Integer locacaoId, int clienteId, int usuarioId, String tipo, String formaPagamento,
                        BigDecimal valor, BigDecimal desconto, LocalDateTime dataPagamento, String comprovante,
                        String observacoes) {
}
