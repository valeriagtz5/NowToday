package com.example.NowToday;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.NowToday.model.Usuario;
import com.example.NowToday.repository.UsuarioRepository;
import com.example.NowToday.service.UsuarioService;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {
    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioService usuarioService;

    @Test
    void actualizarPerfil_debeGuardarNuevoNombreYTelefono() {
        Usuario usuario = new Usuario();
        usuario.setEmail("cliente@nowtoday.test");
        usuario.setNombre("Nombre Viejo");
        usuario.setTelefono("6620000000");

        when(usuarioRepository.findByEmail("cliente@nowtoday.test")).thenReturn(Optional.of(usuario));
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        Usuario resultado = usuarioService.actualizarPerfil("cliente@nowtoday.test", "Nombre Nuevo", "6441234567");

        assertEquals("Nombre Nuevo", resultado.getNombre());
        assertEquals("6441234567", resultado.getTelefono());
    }

    @Test
    void cambiarPassword_conPasswordActualIncorrecta_debeLanzarExcepcion() {
        Usuario usuario = new Usuario();
        usuario.setEmail("cliente@nowtoday.test");
        usuario.setPassword("$2a$10$hashGuardado");

        when(usuarioRepository.findByEmail("cliente@nowtoday.test")).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("claveEquivocada", "$2a$10$hashGuardado")).thenReturn(false);

        assertThrows(RuntimeException.class, () ->
            usuarioService.cambiarContrasenia("cliente@nowtoday.test", "claveEquivocada", "NuevaClave123")
        );
        verify(usuarioRepository, never()).save(any());
    }
}
