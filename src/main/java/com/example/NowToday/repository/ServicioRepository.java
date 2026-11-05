package com.example.NowToday.repository;

import com.example.NowToday.model.CategoriaServicio;
import com.example.NowToday.model.Servicio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;


/**
 * Interfaz de persistencia para la entidad Servicio.
 * Maneja las consultas a la base de datos para el catálogo de servicios del spa.
 */

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Long> {

    // Obtiene únicamente los servicios activos (para el portal público del cliente)
    List<Servicio> findByActivoTrue();

    @Query("SELECT s FROM Servicio s WHERE s.categoria =:categoria")
    List<Servicio> findByCategoria(@Param("categoria") CategoriaServicio categoria);
}
