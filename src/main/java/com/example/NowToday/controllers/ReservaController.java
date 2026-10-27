package com.example.NowToday.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.example.NowToday.model.Reserva;
import com.example.NowToday.service.ReservaService;

@Controller 
public class ReservaController {
    
    @Autowired 
    private ReservaService reservaService;

    /*
        Los primeros tres métodos son desde el lado del usuario.
    */
    @GetMapping("/reservar-usuario")
    public String mostrarReservarUsuario(Model model){
        model.addAttribute("reserva", new Reserva());
        return "reservar-usuario";
    }

    @PostMapping("/reservar-usuario")
    public String procesarReservarUsuario(@ModelAttribute Reserva reserva){
        reservaService.registrarReserva(reserva);
        return "redirect:/reservaciones-usuario";
    }

    @GetMapping("/reservaciones-usuario")
    public String mostrarReservacionesUsuario(){
        return "reservaciones-usuario";
    }

    /*
        Los siguientes tres métodos son desde el lado del administrador
    */
    @GetMapping("/reservar-admin")
    public String mostrarReservarAdmin(Model model){
        model.addAttribute("reserva", new Reserva());
        return "reservar-admin";
    }

    @PostMapping("/reservar-admin")
    public String procesarReservarAdmin(@ModelAttribute Reserva reserva){
        reservaService.registrarReserva(reserva);
        return "redirect:/reservaciones-agendadas";
    }

    @GetMapping("/reservaciones-agendadas")
    public String mostarReservacionesAdmin(){
        return "reservaciones-agendadas";
    }
}
