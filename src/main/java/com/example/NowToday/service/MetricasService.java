package com.example.NowToday.service;

import com.example.NowToday.model.BloqueoHorario;
import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.HorarioAtencion;
import com.example.NowToday.model.MetricasServicio;
import com.example.NowToday.model.Reserva;
import com.example.NowToday.model.ResumenMetricas;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.repository.ReservaRepository;
import com.example.NowToday.repository.ServicioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

@Service
public class MetricasService {
    private final ServicioRepository servicioRepository;
    private final ReservaRepository reservaRepository;

    public MetricasService(ServicioRepository servicioRepository, ReservaRepository reservaRepository) {
        this.servicioRepository = servicioRepository;
        this.reservaRepository = reservaRepository;
    }

    @Transactional(readOnly = true)
    public ResumenMetricas calcular(LocalDate desde, LocalDate hasta) {
        ResumenMetricas resumen = new ResumenMetricas();
        List<Reserva> reservas = reservaRepository.findByFechaHoraGreaterThanEqualAndFechaHoraLessThan(
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());

        for (Reserva reserva : reservas) {
            if (reserva.getEstado() == EstadoReserva.CANCELADA) {
                resumen.setCanceladas(resumen.getCanceladas() + 1);
            }
        }
        if (!reservas.isEmpty()) {
            resumen.setPorcentajeCancelaciones(100.0 * resumen.getCanceladas() / reservas.size());
        }

        for (Servicio servicio : servicioRepository.findAll()) {
            MetricasServicio fila = new MetricasServicio();
            fila.setNombre(servicio.getNombre());
            fila.setCapacidad(calcularCapacidad(servicio, desde, hasta));
            for (Reserva reserva : reservas) {
                if (reserva.getServicio().getId().equals(servicio.getId())
                        && reserva.getEstado() != EstadoReserva.CANCELADA) {
                    fila.setReservado(fila.getReservado() + 1);
                }
            }
            if (fila.getCapacidad() > 0) {
                fila.setOcupacion(100.0 * fila.getReservado() / fila.getCapacidad());
            }
            resumen.getServicios().add(fila);
            resumen.setCapacidadTotal(resumen.getCapacidadTotal() + fila.getCapacidad());
            resumen.setReservasTotal(resumen.getReservasTotal() + fila.getReservado());
        }
        if (resumen.getCapacidadTotal() > 0) {
            resumen.setOcupacionTotal(100.0 * resumen.getReservasTotal() / resumen.getCapacidadTotal());
        }

        resumen.getServicios().sort(Comparator.comparingLong(MetricasServicio::getReservado)
                .reversed().thenComparing(MetricasServicio::getNombre));
        for (MetricasServicio fila : resumen.getServicios()) {
            if (fila.getReservado() > 0 && resumen.getPopulares().size() < 3) {
                resumen.getPopulares().add(fila);
            }
        }
        return resumen;
    }

    // Contar turnos completos, descontando los que coinciden con un bloqueo.
    private long calcularCapacidad(Servicio servicio, LocalDate desde, LocalDate hasta) {
        if (servicio.getDuracionMinutos() == null || servicio.getDuracionMinutos() <= 0) {
            return 0;
        }
        long capacidad = 0;
        for (LocalDate fecha = desde; !fecha.isAfter(hasta); fecha = fecha.plusDays(1)) {
            for (HorarioAtencion horario : servicio.getHorariosAtencion()) {
                if (horario.getDiaSemana() != fecha.getDayOfWeek()) {
                    continue;
                }
                int minutos = servicio.getDuracionMinutos();
                long minutosDisponibles = java.time.Duration.between(horario.getHoraApertura(), horario.getHoraCierre()).toMinutes();
                long turnos = minutosDisponibles / minutos;
                for (long i = 0; i < turnos; i++) {
                    LocalTime hora = horario.getHoraApertura().plusMinutes(i * minutos);
                    LocalDateTime inicio = fecha.atTime(hora);
                    LocalDateTime fin = inicio.plusMinutes(minutos);
                    boolean bloqueado = false;
                    for (BloqueoHorario bloqueo : servicio.getBloqueos()) {
                        if (inicio.isBefore(bloqueo.getFechaFin()) && fin.isAfter(bloqueo.getFechaInicio())) {
                            bloqueado = true;
                            break;
                        }
                    }
                    if (!bloqueado) {
                        capacidad++;
                    }
                }
                break;
            }
        }
        return capacidad;
    }
}
