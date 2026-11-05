package com.example.NowToday.controllers;

import com.example.NowToday.model.Rol;
import com.example.NowToday.service.MetricasService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Controller
public class MetricasController {
    private final MetricasService metricasService;

    public MetricasController(MetricasService metricasService) {
        this.metricasService = metricasService;
    }

    @GetMapping("/metricas")
    public String mostrarMetricas(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            HttpSession session, Model model) {
        if (session.getAttribute("usuario_rol") != Rol.ADMINISTRADOR) {
            return "redirect:/inicio";
        }
        if (desde == null) {
            desde = LocalDate.now().withDayOfMonth(1);
        }
        if (hasta == null) {
            hasta = desde.withDayOfMonth(desde.lengthOfMonth());
        }
        model.addAttribute("desde", desde);
        model.addAttribute("hasta", hasta);
        if (hasta.isBefore(desde)) {
            model.addAttribute("error", "La fecha final debe ser igual o posterior a la inicial.");
        } else if (ChronoUnit.DAYS.between(desde, hasta) > 365) {
            model.addAttribute("error", "Selecciona un rango de hasta un año.");
        } else {
            model.addAttribute("metricas", metricasService.calcular(desde, hasta));
        }
        return "metricas";
    }
}
