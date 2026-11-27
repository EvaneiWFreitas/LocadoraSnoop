package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Despesa(int id, String descricao, String categoria, BigDecimal valor, LocalDateTime dataDespesa,
                      int usuarioId, String observacoes) {
}
