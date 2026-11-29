package com.example.NowToday.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.NowToday.dtos.UsuarioResponse;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;

import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioRestController {
    
    private final UsuarioService usuarioService;

    @GetMapping("/me")
    public ResponseEntity<UsuarioResponse> obtenerPerfilActual(HttpServletRequest request){
        // email guardado por JwtFilter
        String email = (String) request.getAttribute("username");
        Usuario u = usuarioService.obtenerPorEmail(email);

        UsuarioResponse response = new UsuarioResponse(
            u.getId(),
            u.getNombre(),
            u.getEmail(),
            u.getTelefono(),
            u.getFechaRegistro(),
            u.getRol()
        );

        return ResponseEntity.ok(response);
    }
}
