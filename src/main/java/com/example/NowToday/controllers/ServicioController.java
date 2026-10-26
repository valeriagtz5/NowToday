package com.example.NowToday.controllers;

import com.example.NowToday.model.Servicio;
import com.example.NowToday.service.ServicioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class ServicioController {

    @Autowired
    private ServicioService servicioService;

    @GetMapping("/registrar-servicio")
    public String mostrarRegistroServicio() { return "registrar-servicio"; }

    @PostMapping("/registrar-servicio")
    public String procesarRegistroServicio(Servicio servicio) {
        servicioService.registrarServicio(servicio);
        return "registrar-servicio?registrado=true";
    }

}
