package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Cliente(int id, String nome, String cpf, String rg, LocalDate dataNascimento, String telefone,
                      String whatsapp, String email, String cep, String endereco, String numero, String bairro,
                      String cidade, String estado, LocalDateTime dataCadastro, String observacoes, String situacao,
                      boolean excluido) {
}
