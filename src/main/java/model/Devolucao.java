package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Devolucao(int id, int locacaoId, int usuarioId, LocalDateTime dataDevolucao, int diasAtraso,
                        BigDecimal valorMulta, BigDecimal valorPago, String observacoes, String comprovante) {
}
