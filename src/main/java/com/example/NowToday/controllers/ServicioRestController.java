package com.example.NowToday.controllers;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.example.NowToday.dtos.DisponibilidadRequest;
import com.example.NowToday.dtos.DisponibilidadResponse;
import com.example.NowToday.dtos.ServicioResponse;
import com.example.NowToday.exceptions.RecursoNoEncontradoException;
import com.example.NowToday.model.CategoriaServicio;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.service.ReservaService;
import com.example.NowToday.service.ServicioService;
import jakarta.validation.Valid;

@RestController
@RequestMapping ("/api/servicios")
public class ServicioRestController {
    private final ServicioService servicioService;
    private final ReservaService reservaService;
    
    public ServicioRestController(ServicioService servicioService, ReservaService reservaService) {
        this.servicioService = servicioService;
        this.reservaService = reservaService;
    }

    @GetMapping
    public List<ServicioResponse> listar(
                                        @RequestParam (required = false) String categoria,
                                        @RequestParam (required = false) String q) {
        CategoriaServicio filtro = parsearCategoria(categoria);
        String textoBusqueda = (q != null && !q.isBlank()) ? q.trim().toLowerCase() : null;

        return servicioService.obtenerActivos().stream()
            .filter(s -> filtro == null || s.getCategoria() == filtro)
            .filter(s -> textoBusqueda == null ||
                (s.getNombre() != null && s.getNombre().toLowerCase().contains(textoBusqueda)) ||
                (s.getDescripcion() != null && s.getDescripcion().toLowerCase().contains(textoBusqueda))
            )
            .map(ServicioResponse::desde)
            .toList();
    }

    @GetMapping ("/{id}")
    public ServicioResponse obtenerPorId(@PathVariable Long id) {
        return ServicioResponse.desde(buscarActivo(id));
    }

    @GetMapping ("/{id}/disponibilidad")
    public DisponibilidadResponse disponibilidad(@PathVariable Long id, @Valid DisponibilidadRequest request) {
        buscarActivo(id);
        List<LocalTime> horarios = reservaService.calcularHorariosDisponibles(id, request.getFecha());
        return new DisponibilidadResponse(id, request.getFecha(), horarios);
    }

    private Servicio buscarActivo(Long id) {
        Servicio servicio = servicioService.obtenerPorId(id);
        if (servicio == null || !servicio.getActivo()) {
            throw new RecursoNoEncontradoException("Servicio no encontrado o inactivo");
        }
        return servicio;
    }

    private CategoriaServicio parsearCategoria(String valor) {
        if(valor == null || valor.isBlank()) return null;
        try {
            return CategoriaServicio.valueOf(valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Categoría inválida. Valores permitidos: " + Arrays.toString(CategoriaServicio.values()));
        }
    }

}
