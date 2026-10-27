package com.example.NowToday.controllers;

import com.example.NowToday.model.HorarioAtencion;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.service.ServicioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class ServicioController {

    @Autowired
    private ServicioService servicioService;

    @GetMapping("/registrar-servicio")
    public String mostrarRegistroServicio(Model model) {
        model.addAttribute("servicio", new Servicio());
        model.addAttribute("Horario", new HorarioAtencion());
        return "registrar-servicio";
    }

    @PostMapping("/registrar-servicio")
    public String procesarRegistroServicio(
            @ModelAttribute Servicio servicio,
            @RequestParam("imagen") MultipartFile imagen
    ) {
        servicioService.registrarServicio(servicio, imagen);
        return "redirect:/registrar-servicio?registrado=true";
    }

}
