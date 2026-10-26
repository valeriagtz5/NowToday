package com.example.NowToday.controllers;

import com.example.NowToday.model.Servicio;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AgendaController {

    @GetMapping({"/", "/inicio"})
    public String mostrarInicio() {
        return "inicio";
    }

    @GetMapping("/catalogo")
    public String mostrarCatalogo(){
        return "catalogo";
    }


}
