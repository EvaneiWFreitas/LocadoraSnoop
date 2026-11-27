package licensing;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record License(int id, String proprietario, String empresa, String codigo, LocalDateTime dataAtivacao,
                      LocalDate dataVencimento, int diasContratados, String status, String observacoes,
                      String hashIntegridade, LocalDateTime atualizadoEm, Integer atualizadoPor) {
}
