package com.example.NowToday.dtos;

import java.time.LocalDateTime;

import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.Reserva;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Datos de la reserva que se muestran en reservaciones-usuario
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReservaResponse {
    private Long id;
    private Long servicioId;
    private String servicioNombre;
    private String urlImagen;
    private Double costo;
    private LocalDateTime fechaHora;
    private EstadoReserva estado;
    private String notas;
    private LocalDateTime fechaCreacion;

    public static ReservaResponse desde(Reserva reserva) {
        return new ReservaResponse(
            reserva.getId(),
            reserva.getServicio().getId(),
            reserva.getServicio().getNombre(),
            reserva.getServicio().getUrlImagen(),
            reserva.getServicio().getCosto(),
            reserva.getFechaHora(),
            reserva.getEstado(),
            reserva.getNotas(),
            reserva.getFechaCreacion()
        );
    }
}
