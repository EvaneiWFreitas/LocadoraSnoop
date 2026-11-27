package model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record Reserva(int id, int clienteId, int filmeId, int usuarioId, LocalDateTime dataReserva,
                      LocalDate dataRetiradaPrevista, String status, String observacoes) {
}
