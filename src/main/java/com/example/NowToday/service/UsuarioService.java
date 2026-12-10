package com.example.NowToday.service;

import com.example.NowToday.model.Rol;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.repository.UsuarioRepository;
import com.example.NowToday.exceptions.RecursoNoEncontradoException;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

/**
 * Implementación de la lógica de negocio para la gestión y autenticación de usuarios.
 */

@Service
public class UsuarioService implements IUsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private HttpSession session;

    @Override
    public Usuario registrarUsuario(Usuario usuario) {
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setRol(Rol.ADMINISTRADOR);
        return usuarioRepository.save(usuario);
    }

    @Override
    public Usuario autenticarUsuario(String email, String password) {
        Optional<Usuario> usuarioOpt = usuarioRepository.findByEmail(email);

        if (usuarioOpt.isPresent()) {
            Usuario usuario = usuarioOpt.get();
            if (passwordEncoder.matches(password, usuario.getPassword())) {
                return usuario;
            }
        }
        return null; // Credenciales inválidas
    }

    // Usuario de la sesión (vistas)
    @Override
    public Usuario obtenerUsuarioLogueado() {
        Long usuarioId = (Long) session.getAttribute("usuario_id");
        if (usuarioId != null) {
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
            if (usuarioOpt.isPresent()) {
                return usuarioOpt.get();
            }
        }
        return null;
    }

    // Usuario del token (API)
    public Usuario obtenerPorEmail(String email) {
        return usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }
 
    public Usuario findByEmail(String correo){
        return usuarioRepository.findByEmail(correo).orElse(null);
    }

    /*
        este método es porque cuando el administrador está haciendo la reserva por el cliente, para que se almacenen con los datos que el
        cliente proporcionó.
    */
    public Usuario registrarUsuarioDesdeAdministracion(Usuario usuario){
        usuario.setPassword(passwordEncoder.encode(usuario.getPassword()));
        usuario.setRol(Rol.CLIENTE);
        return usuarioRepository.save(usuario);
    }

    public Usuario actualizarPerfil(String email, String nombre, String telefono){
        Usuario u = obtenerPorEmail(email);
        u.setNombre(nombre.trim());
        u.setTelefono(telefono.trim());
        return usuarioRepository.save(u);
    }

    public void cambiarContrasenia(String email, String contraseniaActual, String contraseniaNueva){
        Usuario u = obtenerPorEmail(email);
        if(!passwordEncoder.matches(contraseniaActual, u.getPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "La contraseña actual que ingresó es incorrecta");
        }
        u.setPassword(passwordEncoder.encode(contraseniaNueva));
        usuarioRepository.save(u);
    }

}
