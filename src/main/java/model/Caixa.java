package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Caixa(int id, LocalDateTime dataAbertura, LocalDateTime dataFechamento, int usuarioId,
                    BigDecimal valorAbertura, BigDecimal valorFechamento, BigDecimal totalEntradas,
                    BigDecimal totalSaidas, String status, String observacoes) {
}
