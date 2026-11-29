package com.example.NowToday.service;

import com.example.NowToday.model.Rol;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.repository.UsuarioRepository;
//import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

    /*@Autowired
    private HttpSession session;*/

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

    @Override
    public Usuario obtenerUsuarioLogueado() {
        Authentication autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if(autenticacion == null || !autenticacion.isAuthenticated() || "anonymousUser".equals(autenticacion.getPrincipal())){
            throw new UsernameNotFoundException("No existe dicho usuario!");
        }

        if(autenticacion.getPrincipal() instanceof Usuario usuario){
            return usuario;
        }

        String email = autenticacion.getName();
        return usuarioRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado!"));
        
            /*Long usuarioId = (Long) session.getAttribute("usuario_id");
        if (usuarioId != null) {
            Optional<Usuario> usuarioOpt = usuarioRepository.findById(usuarioId);
            if (usuarioOpt.isPresent()) {
                return usuarioOpt.get();
            }
        }

        return null;*/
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

}
