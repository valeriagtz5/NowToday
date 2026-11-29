package com.example.NowToday.controllers;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.NowToday.dtos.CambioEstadoRequest;
import com.example.NowToday.dtos.CrearReservaRequest;
import com.example.NowToday.dtos.ReservaResponse;
import com.example.NowToday.model.Reserva;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.service.ReservaService;
import com.example.NowToday.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

// Reservas del cliente (requieren token)
@RestController
@RequestMapping("/api/reservas")
@RequiredArgsConstructor
public class ReservaRestController {

    private final ReservaService reservaService;
    private final UsuarioService usuarioService;

    // reservar-usuario.html (enviar)
    @PostMapping
    public ResponseEntity<ReservaResponse> crear(@Valid @RequestBody CrearReservaRequest request,
                                                 HttpServletRequest http) {
        Reserva reserva = reservaService.crearReservaCliente(request, usuarioActual(http));
        return ResponseEntity.status(HttpStatus.CREATED).body(ReservaResponse.desde(reserva));
    }

    // reservaciones-usuario.html (lista)
    @GetMapping
    public ResponseEntity<List<ReservaResponse>> listar(HttpServletRequest http) {
        List<ReservaResponse> reservas = reservaService.obtenerReservasUsuario(usuarioActual(http).getId())
                .stream()
                .map(ReservaResponse::desde)
                .toList();
        return ResponseEntity.ok(reservas);
    }

    // reservaciones-usuario.html (confirmar / cancelar)
    @PatchMapping("/{id}")
    public ResponseEntity<ReservaResponse> cambiarEstado(@PathVariable Long id,
                                                         @Valid @RequestBody CambioEstadoRequest request,
                                                         HttpServletRequest http) {
        Reserva reserva = reservaService.cambiarEstadoCliente(id, request.getEstado(), usuarioActual(http));
        return ResponseEntity.ok(ReservaResponse.desde(reserva));
    }

    // Usuario del token (lo guarda JwtFilter)
    private Usuario usuarioActual(HttpServletRequest http) {
        return usuarioService.obtenerPorEmail((String) http.getAttribute("username"));
    }
}
