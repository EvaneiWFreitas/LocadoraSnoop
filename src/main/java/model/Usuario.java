package model;

import java.time.LocalDateTime;

public record Usuario(int id, String nome, String login, String senhaHash, String perfil, String email,
                      String telefone, boolean ativo, LocalDateTime ultimoAcesso, LocalDateTime criadoEm) {
}
