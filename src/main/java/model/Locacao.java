package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record Locacao(int id, int clienteId, int usuarioId, LocalDateTime dataLocacao, LocalDate dataDevolucaoPrevista,
                      LocalDateTime dataDevolucaoReal, BigDecimal valorTotal, BigDecimal desconto, BigDecimal valorPago,
                      String status, String observacoes, String comprovante) {
}
