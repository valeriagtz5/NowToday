package com.example.NowToday.controllers;

import com.example.NowToday.model.CategoriaServicio;
import com.example.NowToday.model.Servicio;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
        List<Servicio> servicios = servicioService.obtenerActivos();
        Map<CategoriaServicio, List<Servicio>> serviciosPorCategoria = new LinkedHashMap<>();
        for (CategoriaServicio categoria : CategoriaServicio.values()) {
            List<Servicio> grupo = new ArrayList<>();
            for (Servicio servicio : servicios) {
                if (servicio.getCategoria() == categoria) {
                    grupo.add(servicio);
                }
            }
            if (!grupo.isEmpty()) {
                serviciosPorCategoria.put(categoria, grupo);
            }
        }
        model.addAttribute("servicios", servicios);
        model.addAttribute("serviciosPorCategoria", serviciosPorCategoria);
        return "catalogo";
    }


}
