package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Filme(int id, String titulo, String sinopse, Integer generoId, Integer categoriaId, String diretor,
                    String elenco, Integer anoLancamento, Integer duracaoMin, String classificacao, String idioma,
                    String legenda, String distribuidora, String capaPath, int quantidade, int disponivel,
                    BigDecimal valorLocacao, String status, boolean ativo, LocalDateTime criadoEm) {
}
