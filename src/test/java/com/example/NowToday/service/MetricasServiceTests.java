package com.example.NowToday.service;

import com.example.NowToday.model.BloqueoHorario;
import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.HorarioAtencion;
import com.example.NowToday.model.Reserva;
import com.example.NowToday.model.ResumenMetricas;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.repository.ReservaRepository;
import com.example.NowToday.repository.ServicioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MetricasServiceTests {
    private final LocalDate fecha = LocalDate.of(2026, 11, 5);
    private ServicioRepository servicios;
    private ReservaRepository reservas;
    private MetricasService metricas;

    @BeforeEach
    void preparar() {
        servicios = mock(ServicioRepository.class);
        reservas = mock(ReservaRepository.class);
        metricas = new MetricasService(servicios, reservas);
    }

    @Test
    void descuentaBloqueosYSeparaLasCancelaciones() {
        Servicio servicio = crearServicio();
        HorarioAtencion horario = new HorarioAtencion();
        horario.setDiaSemana(fecha.getDayOfWeek());
        horario.setHoraApertura(LocalTime.of(9, 0));
        horario.setHoraCierre(LocalTime.of(12, 0));
        servicio.getHorariosAtencion().add(horario);
        BloqueoHorario bloqueo = new BloqueoHorario();
        bloqueo.setFechaInicio(fecha.atTime(10, 0));
        bloqueo.setFechaFin(fecha.atTime(11, 0));
        servicio.getBloqueos().add(bloqueo);
        Reserva confirmada = crearReserva(servicio, EstadoReserva.CONFIRMADA);
        Reserva cancelada = crearReserva(servicio, EstadoReserva.CANCELADA);
        when(servicios.findAll()).thenReturn(List.of(servicio));
        when(reservas.findByFechaHoraGreaterThanEqualAndFechaHoraLessThan(
                fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay()))
                .thenReturn(List.of(confirmada, cancelada));

        ResumenMetricas resultado = metricas.calcular(fecha, fecha);

        assertEquals(2, resultado.getCapacidadTotal());
        assertEquals(1, resultado.getReservasTotal());
        assertEquals(1, resultado.getCanceladas());
        assertEquals(50.0, resultado.getOcupacionTotal());
        assertEquals(50.0, resultado.getPorcentajeCancelaciones());
        assertEquals(1, resultado.getPopulares().size());
        verify(reservas).findByFechaHoraGreaterThanEqualAndFechaHoraLessThan(
                fecha.atStartOfDay(), fecha.plusDays(1).atStartOfDay());
    }

    @Test
    void sinReservasNiHorariosNoInventaPorcentajes() {
        when(servicios.findAll()).thenReturn(List.of(crearServicio()));
        when(reservas.findByFechaHoraGreaterThanEqualAndFechaHoraLessThan(any(), any()))
                .thenReturn(List.of());

        ResumenMetricas resultado = metricas.calcular(fecha, fecha);

        assertEquals(0, resultado.getCapacidadTotal());
        assertNull(resultado.getOcupacionTotal());
        assertNull(resultado.getPorcentajeCancelaciones());
        assertNull(resultado.getServicios().get(0).getOcupacion());
        assertTrue(resultado.getPopulares().isEmpty());
    }

    @Test
    void soloCuentaTurnosQueCabenCompletosEnElHorario() {
        Servicio servicio = crearServicio();
        servicio.setDuracionMinutos(90);
        HorarioAtencion horario = new HorarioAtencion();
        horario.setDiaSemana(fecha.getDayOfWeek());
        horario.setHoraApertura(LocalTime.of(9, 0));
        horario.setHoraCierre(LocalTime.of(11, 0));
        servicio.getHorariosAtencion().add(horario);
        when(servicios.findAll()).thenReturn(List.of(servicio));
        when(reservas.findByFechaHoraGreaterThanEqualAndFechaHoraLessThan(any(), any()))
                .thenReturn(List.of());

        ResumenMetricas resultado = metricas.calcular(fecha, fecha);

        assertEquals(1, resultado.getCapacidadTotal());
        assertEquals(0.0, resultado.getOcupacionTotal());
    }

    private Servicio crearServicio() {
        Servicio servicio = new Servicio();
        servicio.setId(1L);
        servicio.setNombre("Servicio de prueba");
        servicio.setDuracionMinutos(60);
        return servicio;
    }

    private Reserva crearReserva(Servicio servicio, EstadoReserva estado) {
        Reserva reserva = new Reserva();
        reserva.setServicio(servicio);
        reserva.setEstado(estado);
        reserva.setFechaHora(fecha.atTime(9, 0));
        return reserva;
    }
}
