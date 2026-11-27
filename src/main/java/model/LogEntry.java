package model;

import java.time.LocalDateTime;

public record LogEntry(int id, Integer usuarioId, String acao, String modulo, String detalhes, String ip,
                       String nivel, LocalDateTime dataAcao) {
}
