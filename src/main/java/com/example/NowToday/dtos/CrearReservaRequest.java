package com.example.NowToday.dtos;

import java.time.LocalDateTime;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Datos que manda el cliente para crear una reserva
@Getter
@Setter
@NoArgsConstructor
public class CrearReservaRequest {

    @NotNull(message = "El servicio es obligatorio")
    private Long servicioId;

    @NotNull(message = "La fecha y hora son obligatorias")
    @Future(message = "La fecha y hora deben ser futuras")
    private LocalDateTime fechaHora;

    @Size(max = 255, message = "Las notas no pueden pasar de 255 caracteres")
    private String notas;
}
