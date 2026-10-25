package com.example.NowToday.controller;

import com.example.NowToday.model.Rol;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador encargo de gestionar las peticiones de inicio y cierre de sesión.
 */

@Controller
public class AuthController {
    @Autowired
    UsuarioService usuarioService;

    // Muestra la vista del formulario de login
    @GetMapping("/login")
    private String mostrarLogin(){
        return "login";
    }

    @PostMapping("/login")
    public String procesarLogin(@RequestParam("correo") String correo,
                                @RequestParam("password") String password,
                                HttpSession session,
                                Model model) {

        Usuario usuario = usuarioService.autenticarUsuario(correo, password);

        if (usuario != null) {
            // Guardamos los datos clave en la sesión HTTP
            session.setAttribute("usuario_id", usuario.getId());
            session.setAttribute("usuario", usuario);

            // Redirección  según el rol del usuario
            if (usuario.getRol() == Rol.ADMINISTRADOR) {
                return "redirect:/admin/dashboard";
            } else {
                return "redirect:/servicios";
            }
        } else {
            model.addAttribute("error", "Credenciales Inválidas");
            return "login";
        }
    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }

    @PostMapping("/registro")
    public String procesarRegistro(Usuario usuario) {
        // Por defecto, los usuarios registrados desde la web reciben el rol CLIENTE
        usuario.setRol(Rol.CLIENTE);
        usuarioService.registrarUsuario(usuario);
        return "redirect:/login?registrado=true";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // Destruye la sesión activa
        return "redirect:/login?logout=true";
    }
}
