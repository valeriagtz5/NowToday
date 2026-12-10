package com.example.NowToday.controllers;

import com.example.NowToday.model.Usuario;
import com.example.NowToday.service.UsuarioService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/login")
    public String mostrarLogin() {
        return "/login";
    }

    @PostMapping("/login")
    public String procesarLogin(
            @RequestParam("email") String email,
            @RequestParam("password") String password,
            HttpSession session,
            Model model
            ){

        Usuario usuario = usuarioService.autenticarUsuario(email, password);

        if (usuario == null) {
            model.addAttribute("error", "Credenciales incorrectas");
            return "login";
        }

        session.setAttribute("usuario_id", usuario.getId());
        session.setAttribute("usuario_rol", usuario.getRol());

        return "redirect:/inicio";

    }

    @GetMapping("/registro")
    public String mostrarRegistro(Model model) {
        model.addAttribute("usuario", new Usuario());
        return "registro";
    }


    @PostMapping("/registro")
    public String procesarRegistro(Usuario usuario) {
        usuarioService.registrarUsuario(usuario);
        return "redirect:login?registrado=true";
    }

    @GetMapping("/perfil")
    public String mostrarPerfil(Model model) {
        model.addAttribute("usuario", usuarioService.obtenerUsuarioLogueado());
        return "perfil";
    }

    @PostMapping("/perfil")
    public String actualizarPerfil(
            @RequestParam("nombre") String nombre,
            @RequestParam("telefono") String telefono,
            RedirectAttributes redirect) {

        if (nombre.isBlank() || !telefono.trim().matches("\\d{10}")) {
            redirect.addFlashAttribute("error", "Ingresa tu nombre y un teléfono de 10 dígitos");
            return "redirect:/perfil";
        }

        usuarioService.actualizarPerfil(usuarioService.obtenerUsuarioLogueado().getEmail(), nombre, telefono);
        redirect.addFlashAttribute("exito", "Datos actualizados correctamente");
        return "redirect:/perfil";
    }

    @PostMapping("/perfil/password")
    public String cambiarPassword(
            @RequestParam("contraseniaActual") String contraseniaActual,
            @RequestParam("contraseniaNueva") String contraseniaNueva,
            RedirectAttributes redirect) {

        if (contraseniaNueva.length() < 6) {
            redirect.addFlashAttribute("error", "La nueva contraseña debe tener al menos 6 caracteres");
            return "redirect:/perfil";
        }

        try {
            usuarioService.cambiarContrasenia(usuarioService.obtenerUsuarioLogueado().getEmail(), contraseniaActual, contraseniaNueva);
            redirect.addFlashAttribute("exito", "Contraseña actualizada correctamente");
        } catch (ResponseStatusException e) {
            redirect.addFlashAttribute("error", e.getReason());
        }
        return "redirect:/perfil";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return  "redirect:/login?logout=true";
    }





}
