package model;

import java.time.LocalDateTime;

public record ConfigEntry(String chave, String valor, String descricao, LocalDateTime atualizadoEm) {
}
