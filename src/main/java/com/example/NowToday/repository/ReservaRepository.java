package com.example.NowToday.repository;

import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.Reserva;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Interfaz de persistencia para la entidad Reserva.
 * Consulta y gestiona el historial y agenda de citas en la base de datos.
 */

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Obtiene todas las reservas de un usuario en específico (cliente)
    List<Reserva> findByUsuarioId(Long usuarioId);

    @Query("SELECT r FROM Reserva r WHERE LOWER(r.estado) LIKE LOWER(CONCAT('%', :estado, '%')) and r.usuario.id = :id_usuario")
    List<Reserva> findByEstado(EstadoReserva estado, Long id_usuario);
    // Obtiene reservas filtradas por su estado (PENDIENTE, CONFIRMADA, etc.)
}
