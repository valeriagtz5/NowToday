package com.example.NowToday.model;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Representa los servicios ofertados en el catálogo del spa (ej. masajes, faciales),
 * definiendo sus costos, duración, disponibilidad semanal, bloqueos y citas asociadas.
 */

@Data
@Entity
@Table(name = "servicios")
public class Servicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(length = 1000)
    private String descripcion;

    @Column(nullable = false)
    private Double costo;

    @Column(nullable = false)
    private CategoriaServicio categoria;

    @Column
    private String urlImagen;

    @Column(nullable = false)
    private Boolean activo = true;

    @Column(nullable = false)
    private Integer duracionMinutos;

    // Relación uno a muchos: Un servicio define múltiples bloques de horario de atención semanal.
    // Usamos CascadeType.ALL y orphanRemoval para eliminar los horarios si el servicio se elimina o destruye.
    @OneToMany(mappedBy = "servicio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HorarioAtencion> horariosAtencion = new ArrayList<>();

    // Relación uno a muchos: Un servicio puede registrar múltiples bloqueos de fecha u hora (mantenimiento/vacaciones).
    // Usamos CascadeType.ALL y orphanRemoval para eliminar los bloqueos si el servicio se elimina.
    @OneToMany(mappedBy = "servicio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BloqueoHorario> bloqueos = new ArrayList<>();

    // Relación uno a muchos: Un servicio puede estar agendado en múltiples reservaciones.
    // Se omite REMOVE para no perder el historial de reservas si el servicio es eliminado del sistema.
    @OneToMany(mappedBy = "servicio", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Reserva> reservas = new ArrayList<>();
}
