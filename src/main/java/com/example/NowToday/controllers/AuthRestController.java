package com.example.NowToday.controllers;

import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.NowToday.dtos.AuthResponse;
import com.example.NowToday.dtos.LoginRequest;
import com.example.NowToday.dtos.RegistroRequest;
import com.example.NowToday.dtos.UsuarioResponse;
import com.example.NowToday.model.Rol;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.repository.UsuarioRepository;
import com.example.NowToday.service.JwtService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController 
@RequestMapping("/api/auth")
@RequiredArgsConstructor 
public class AuthRestController {
    
    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @PostMapping("/registro")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestAttribute RegistroRequest request){
        if(usuarioRepository.existsByEmail(request.getCorreo())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        Usuario nuevo = new Usuario();
        nuevo.setNombre(request.getNombre());
        nuevo.setEmail(request.getCorreo());
        nuevo.setPassword(passwordEncoder.encode(request.getPassword()));
        nuevo.setTelefono(request.getTelefono());
        nuevo.setRol(Rol.CLIENTE);
        nuevo.setFechaRegistro(LocalDate.now());

        Usuario guardado = usuarioRepository.save(nuevo);

        String jwtToken = jwtService.generateToken(guardado.getEmail());

        return ResponseEntity.status(HttpStatus.CREATED)
                    .body(new AuthResponse(jwtToken, mapToResponse(guardado)));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getCorreo(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getCorreo())
                .orElseThrow();

        String jwtToken = jwtService.generateToken(usuario.getEmail());

        return ResponseEntity.ok(new AuthResponse(jwtToken, mapToResponse(usuario)));
    }

    private UsuarioResponse mapToResponse(Usuario u) {
        UsuarioResponse nuevo = new UsuarioResponse();
        nuevo.setId(u.getId());
        nuevo.setEmail(u.getEmail());
        nuevo.setNombre(u.getNombre());
        nuevo.setFechaRegistro(u.getFechaRegistro());
        nuevo.setRol(u.getRol());
        return nuevo;
    }
}
