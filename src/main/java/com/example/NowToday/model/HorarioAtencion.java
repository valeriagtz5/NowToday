package com.example.NowToday.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.DayOfWeek;
import java.time.LocalTime;

/**
 * Define la disponibilidad recurrente semanal de un servicio
 * (ej. de lunes a viernes de 9:00 a 18:00) para calcular los horarios libres.
 */

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "horarios_atencion")
public class HorarioAtencion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek diaSemana;

    @Column(nullable = false)
    private LocalTime horaApertura;

    @Column(nullable = false)
    private LocalTime horaCierre;

    // Relación muchos a uno: Múltiples bloques de horario pertenecen a un único servicio.
    @ManyToOne
    @JoinColumn(name = "servicio_id", nullable = false)
    private Servicio servicio;
}