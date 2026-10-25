package com.example.NowToday.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;

/**
 * Representa las cuentas registradas en la plataforma (tanto clientes como administradores),
 * gestionando las credenciales de acceso, roles y las reservaciones asociadas.
 */

@Data
@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(unique = true, nullable = false)
    private String correo;

    @Column(nullable = false)
    private String password;

    private String telefono;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Rol rol;

    private LocalDate fechaRegistro = LocalDate.now();

    // Relación uno a muchos: Un usuario (cliente) puede registrar múltiples reservaciones en el tiempo.
    // PERSIST y MERGE guardan/actualizan en cascada. Se omite REMOVE para no destruir el historial de citas si se elimina este registro.
    @OneToMany(mappedBy = "usuario", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<Reserva> reservaciones;
}
