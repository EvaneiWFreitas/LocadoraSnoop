package licensing;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record LicenseHistory(int id, int licencaId, String acao, int diasAdicionais, LocalDate validadeAnterior,
                             LocalDate validadeNova, Integer usuarioId, LocalDateTime dataAcao, String observacoes,
                             String hashAnterior, String hashNovo) {
}
