package com.example.NowToday.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.NowToday.dtos.CrearReservaRequest;
import com.example.NowToday.exceptions.AccesoDenegadoException;
import com.example.NowToday.exceptions.RecursoNoEncontradoException;
import com.example.NowToday.exceptions.ReglaNegocioException;
import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.HorarioAtencion;
import com.example.NowToday.model.Reserva;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.model.Usuario;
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

    /*
        Métodos para la API del cliente
    */

    // Crea la reserva solo si la hora está en la disponibilidad real del servicio
    public Reserva crearReservaCliente(CrearReservaRequest request, Usuario usuario) {
        Servicio servicio = servicioRepository.findById(request.getServicioId())
                .filter(s -> Boolean.TRUE.equals(s.getActivo()))
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado o inactivo"));

        LocalDateTime fechaHora = request.getFechaHora().truncatedTo(ChronoUnit.MINUTES);

        List<LocalTime> disponibles = calcularHorariosDisponibles(servicio.getId(), fechaHora.toLocalDate());
        if (!disponibles.contains(fechaHora.toLocalTime())) {
            throw new ReglaNegocioException("La hora seleccionada no está disponible");
        }

        Reserva reserva = new Reserva();
        reserva.setServicio(servicio);
        reserva.setUsuario(usuario);
        reserva.setFechaHora(fechaHora);
        reserva.setNotas(request.getNotas());
        reserva.setEstado(EstadoReserva.PENDIENTE);
        reserva.setFechaCreacion(LocalDateTime.now());
        return reservaRepository.save(reserva);
    }

    // Confirma o cancela una reserva del usuario
    public Reserva cambiarEstadoCliente(Long idReserva, EstadoReserva nuevoEstado, Usuario usuario) {
        Reserva reserva = reservaRepository.findById(idReserva)
                .orElseThrow(() -> new RecursoNoEncontradoException("Reserva no encontrada"));

        // solo el dueño puede modificarla
        if (!reserva.getUsuario().getId().equals(usuario.getId())) {
            throw new AccesoDenegadoException("No puedes modificar una reserva de otro usuario");
        }

        if (nuevoEstado != EstadoReserva.CONFIRMADA && nuevoEstado != EstadoReserva.CANCELADA) {
            throw new ReglaNegocioException("Solo se permite CONFIRMADA o CANCELADA");
        }
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            throw new ReglaNegocioException("La reserva ya está cancelada");
        }
        if (reserva.getFechaHora().isBefore(LocalDateTime.now())) {
            throw new ReglaNegocioException("No se puede modificar una reserva pasada");
        }
        if (nuevoEstado == EstadoReserva.CONFIRMADA && reserva.getEstado() != EstadoReserva.PENDIENTE) {
            throw new ReglaNegocioException("Solo se puede confirmar una reserva pendiente");
        }

        reserva.setEstado(nuevoEstado);
        return reservaRepository.save(reserva);
    }
}
