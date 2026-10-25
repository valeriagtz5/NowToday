package com.example.NowToday.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * Representa los periodos de tiempo inhabilitados en la agenda de un servicio
 * (ej. por mantenimiento o vacaciones) para evitar que los clientes reserven.
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bloqueos_horario")
public class BloqueoHorario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime fechaInicio;

    @Column(nullable = false)
    private LocalDateTime fechaFin;

    private String motivo;

    // Relación muchos a uno: muchos bloqueos pueden pertenecer a un solo servicio.
    @ManyToOne
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;
}