package com.example.NowToday.repository;

import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.Reserva;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interfaz de persistencia para la entidad Reserva.
 * Consulta y gestiona el historial y agenda de citas en la base de datos.
 */

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    // Obtiene todas las reservas de un usuario en específico (cliente)
    List<Reserva> findByUsuarioId(Long usuarioId);

    // Obtiene reservas filtradas por su estado (PENDIENTE, CONFIRMADA, etc.)
    @Query("SELECT r FROM Reserva r WHERE LOWER(r.estado) LIKE LOWER(CONCAT('%', :estado, '%')) and r.usuario.id = :id_usuario")
    List<Reserva> findByEstado(EstadoReserva estado, Long id_usuario);

    @Query("SELECT r FROM Reserva r WHERE r.servicio.id = :idServicio " + "AND r.estado != :estado " + "AND r.fechaHora >= :inicioDia AND r.fechaHora <= :finDia")
    List<Reserva> findReservasDelDia(@Param("idServicio") Long idServicio, @Param("inicioDia") LocalDateTime inicioDia, @Param("finDia") LocalDateTime finDia, @Param("estado") EstadoReserva estado);

    @Query("SELECT r FROM Reserva r WHERE r.estado = :cancelada or r.estado = :pendiente and r.fechaHora >= CURRENT_TIMESTAMP")
    List<Reserva> findReservas(@Param("estado1") EstadoReserva cancelada, @Param("estado2") EstadoReserva pendiente);

    @Modifying
    @Transactional 
    @Query("UPDATE Reserva r SET r.estado =:estado where id = :id")
    void confirmarReserva(@Param("estado") EstadoReserva estado, @Param("id") Long id);
}
