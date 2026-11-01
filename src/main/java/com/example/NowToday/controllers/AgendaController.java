package com.example.NowToday.controllers;

import com.example.NowToday.model.Servicio;
import com.example.NowToday.service.ServicioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AgendaController {

    @Autowired
    private ServicioService servicioService;

    @GetMapping({"/", "/inicio"})
    public String mostrarInicio() {
        return "inicio";
    }

    @GetMapping("/catalogo")
    public String mostrarCatalogo(Model model){
        model.addAttribute("servicios", servicioService.obtenerActivos());
        return "catalogo";
    }


}
