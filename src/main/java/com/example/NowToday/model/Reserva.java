package com.example.NowToday.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Representa las citas agendadas por los clientes en el sistema, registrando la fecha,
 * hora, estado del proceso y la vinculación entre el cliente y el servicio reservado.
 */

@Data
@Entity
@Table(name = "reservas")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fechaHora;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EstadoReserva estado = EstadoReserva.PENDIENTE;

    private String notas;

    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // Relación muchos a uno: Muchas reservas pueden ser realizadas por un mismo usuario (cliente).
    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    // Relación muchos a uno: Muchas reservas pueden pertenecer al mismo servicio del catálogo.
    @ManyToOne
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;
}
