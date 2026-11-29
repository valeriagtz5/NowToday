package com.example.NowToday.dtos;

import com.example.NowToday.model.EstadoReserva;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Nuevo estado de la reserva: CONFIRMADA o CANCELADA
@Getter
@Setter
@NoArgsConstructor
public class CambioEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoReserva estado;
}
