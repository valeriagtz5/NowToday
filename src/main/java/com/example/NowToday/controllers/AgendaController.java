package com.example.NowToday.controllers;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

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
