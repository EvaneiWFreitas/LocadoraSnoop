package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ItemLocacao(int id, int locacaoId, int exemplarId, int filmeId, BigDecimal valorUnitario,
                          LocalDateTime dataDevolucao, String status) {
}
