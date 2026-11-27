package model;

import java.time.LocalDateTime;

public record BackupEntry(int id, Integer usuarioId, String caminho, String tipo, long tamanhoBytes,
                          LocalDateTime dataBackup, String status, String observacoes) {
}
