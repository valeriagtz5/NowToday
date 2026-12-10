package com.example.NowToday.controllers;

//import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.NowToday.dtos.ActualizarPerfilRequest;
import com.example.NowToday.dtos.CambiarPasswordRequest;
import com.example.NowToday.dtos.UsuarioResponse;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.service.UsuarioService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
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
        return ResponseEntity.ok(mappearResponse(u));
    }

    @PatchMapping("/me")
    public ResponseEntity<UsuarioResponse> actualizarPerfil(HttpServletRequest request, @Valid @RequestBody ActualizarPerfilRequest body){
        String email = (String) request.getAttribute("username");
        Usuario actualizado = usuarioService.actualizarPerfil(email, body.getNombre(), body.getTelefono());
        return ResponseEntity.ok(mappearResponse(actualizado));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<Void> cambiarContrasenia(HttpServletRequest request, @Valid @RequestBody CambiarPasswordRequest body){
        String email = (String) request.getAttribute("username");
        usuarioService.cambiarContrasenia(email, body.getContraseniaActual(), body.getContraseniaNueva());
        return ResponseEntity.noContent().build();
    }

    private UsuarioResponse mappearResponse(Usuario u){
        return new UsuarioResponse(
            u.getId(),
            u.getNombre(),
            u.getEmail(),
            u.getTelefono(),
            u.getFechaRegistro(),
            u.getRol()
        );

    }
}
