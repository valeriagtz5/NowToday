package com.example.NowToday.model;

import jakarta.persistence.*;
import lombok.Data;
import java.util.List;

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

    private String urlImagen;

    private Boolean activo = true;

    @Column(nullable = false)
    private Integer duracionMinutos;

    @OneToMany(mappedBy = "servicio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<HorarioAtencion> horariosAtencion;

    @OneToMany(mappedBy = "servicio", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<BloqueoHorario> bloqueos;

    // Se omite REMOVE para no perder el historial de reservas si el servicio es eliminado del sistema.
    @OneToMany(mappedBy = "servicio", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Reserva> reservas;
}
