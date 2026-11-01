package com.example.NowToday.controllers;

import com.example.NowToday.model.BloqueoHorario;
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

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

@Controller
public class ServicioController {

    @Autowired
    private ServicioService servicioService;

    @GetMapping("/registrar-servicio")
    public String mostrarRegistroServicio(Model model) {
        model.addAttribute("servicio", new Servicio());
        model.addAttribute("horario", new HorarioAtencion());

        return "formulario-servicio";
    }

    @PostMapping("/registrar-servicio")
    public String procesarRegistroServicio(
            @ModelAttribute Servicio servicio,
            @RequestParam("imagen") MultipartFile imagen,
            @RequestParam(value = "dias", required = false) List<DayOfWeek> dias,
            @ModelAttribute("horaApertura") LocalTime horaApertua,
            @ModelAttribute("horaCierre") LocalTime horaCierre

    ) {

        if (dias != null && !dias.isEmpty()) {
            for (DayOfWeek dia : dias) {
                HorarioAtencion horario = new HorarioAtencion();
                horario.setDiaSemana(dia);
                horario.setHoraApertura(horaApertua);
                horario.setHoraCierre(horaCierre);

                // Establecemos la relacíón bidireccional
                horario.setServicio(servicio);
                servicio.getHorariosAtencion().add(horario);
            }
        }

        servicioService.registrarServicio(servicio, imagen);
        return "redirect:/catalogo?servicioRegistrado=true";
    }

}
