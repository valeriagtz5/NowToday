package com.example.NowToday.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.HorarioAtencion;
import com.example.NowToday.model.Reserva;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.repository.ReservaRepository;
import com.example.NowToday.repository.ServicioRepository;

@Service
public class ReservaService {

    @Autowired
    private ReservaRepository reservaRepository;

    // siento q esto debería ir en servicio service pero no quiero meter cuchara ahí
    @Autowired
    private ServicioRepository servicioRepository;

    public List<Reserva> obtenerReservasUsuario(Long id_usuario) {
        return reservaRepository.findByUsuarioId(id_usuario);
    }

    public Reserva registrarReserva(Reserva reserva) {
        return reservaRepository.save(reserva);
    }

    public List<Reserva> obtenerReservasUsuarioPorEstado(EstadoReserva estado, Long id_usuario) {
        if (estado == null || id_usuario == null) {
            List<Reserva> listaVacia = new ArrayList<>();
            return listaVacia;
        }
        return reservaRepository.findByEstado(estado, id_usuario);
    }

    public void cancelarReserva(Long id) {
        reservaRepository.deleteById(id);
    }

    public List<LocalTime> calcularHorariosDisponibles(Long idServicio, LocalDate fecha) {
        Servicio servicio = servicioRepository.findById(idServicio).orElse(null);
        if(servicio == null || servicio.getHorariosAtencion() == null){
            return new ArrayList<>();
        }
        DayOfWeek dia = fecha.getDayOfWeek();

        // primero debo saber cuál es el horario en dicho día
        HorarioAtencion horario = servicio.getHorariosAtencion()
                .stream()
                .filter(h -> h.getDiaSemana() == dia)
                .findFirst()
                .orElse(null);

        // por si ese día no hay atención regresar nada (lista vacía)
        if (horario == null) {
            return new ArrayList<>();
        }

        List<LocalTime> horarios = new ArrayList<>();
        LocalTime horaActual = horario.getHoraApertura();
        int intervaloMinutos = servicio.getDuracionMinutos();

        // después debemos recorrer cada intervalo realizado
        while (!horaActual.plusMinutes(intervaloMinutos).isAfter(horario.getHoraCierre())) {
            LocalDateTime inicio = LocalDateTime.of(fecha, horaActual);
            LocalDateTime fin = inicio.plusMinutes(intervaloMinutos);

            // después se debe validar que el rango no choque con las horas bloqueadas ni
            // las reservas
            boolean ocupado = isInvalid(servicio, inicio, fin);
            if (!ocupado) {
                horarios.add(horaActual); // esto va agregando los botones que se muestran al lado del calendario
            }

            // para calcular el sig horario
            horaActual = horaActual.plusMinutes(intervaloMinutos);
        }
        return horarios;
    }

    private boolean isInvalid(Servicio servicio, LocalDateTime inicio, LocalDateTime fin) {
        // checar si coincide con algún horario bloqueado
        if (servicio.getBloqueos() != null) {
            boolean bloqueado = servicio.getBloqueos()
                    .stream()
                    .anyMatch(
                            bloqueo -> inicio.isBefore(bloqueo.getFechaFin()) && fin.isAfter(bloqueo.getFechaInicio()));

            if (bloqueado) {
                return true;
            }
        }

        // checar si ya existe una reserva para esa hora
        LocalDateTime inicioDia = inicio.toLocalDate().atStartOfDay();
        LocalDateTime finDia = inicio.toLocalDate().atTime(LocalTime.MAX);

        List<Reserva> reservasExistentes = reservaRepository.findReservasDelDia(servicio.getId(), inicioDia, finDia, EstadoReserva.CANCELADA);

        for(Reserva r : reservasExistentes){
            LocalDateTime inicioReserva = r.getFechaHora();
            LocalDateTime finReserva = inicioReserva.plusMinutes(servicio.getDuracionMinutos());
            
            if(inicio.isBefore(finReserva) && fin.isAfter(inicioReserva)) {
                return true;
            }
        }
        return false;
    }

    public List<Reserva> obtenerTodasLasReservas(){
        return reservaRepository.findReservas(EstadoReserva.CONFIRMADA, EstadoReserva.PENDIENTE);
    }

    public Reserva obtenerPorId(Long id){
        return reservaRepository.findById(id).orElse(null);
    }

    public void confirmarReserva(EstadoReserva estado, Long id){
        reservaRepository.confirmarReserva(estado, id);
    }
}
