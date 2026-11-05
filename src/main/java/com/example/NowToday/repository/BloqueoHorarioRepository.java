package com.example.NowToday.repository;

import com.example.NowToday.model.BloqueoHorario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.time.LocalDateTime;

@Repository
public interface BloqueoHorarioRepository extends JpaRepository<BloqueoHorario, Long> {

    // Bloqueos de un servicio que aún no terminan (en curso o futuros), del más próximo al más lejano
    List<BloqueoHorario> findByServicioIdAndFechaFinAfterOrderByFechaInicioAsc(Long servicioId, LocalDateTime ahora);

}