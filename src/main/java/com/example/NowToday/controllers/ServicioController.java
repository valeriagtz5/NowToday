package com.example.NowToday.controllers;

import com.example.NowToday.model.BloqueoHorario;
import com.example.NowToday.model.CategoriaServicio;
import com.example.NowToday.model.HorarioAtencion;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.service.ServicioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Controller
public class ServicioController {

    @Autowired
    private ServicioService servicioService;

    @GetMapping("/registrar-servicio")
    public String mostrarRegistroServicio(Model model, @RequestParam(value="categoria", required=false) CategoriaServicio categoria) {
        Servicio servicio = new Servicio();
        servicio.setCategoria(categoria);
        model.addAttribute("servicio", servicio);
        model.addAttribute("diasSeleccionados", new HashSet<String>()); // HashSet almacena elementos sin duplicados
        model.addAttribute("categorias", CategoriaServicio.values());
        model.addAttribute("categoriaSeleccionada", categoria);
        return "formulario-servicio";
    }

    @PostMapping("/registrar-servicio")
    public String procesarRegistroServicio(
            @ModelAttribute Servicio servicio,
            @RequestParam("imagen") MultipartFile imagen,
            @RequestParam(value = "dias", required = false) List<DayOfWeek> dias,
            @RequestParam(value = "horaApertura", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaApertura,
            @RequestParam(value = "horaCierre", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaCierre
            ) {
        servicioService.registrarServicio(servicio, imagen, dias, horaApertura, horaCierre);
        return "redirect:/catalogo?servicioRegistrado=true";
    }

    @GetMapping("/admin/servicios/{id}/editar")
    public String mostrarEditarServicio(@PathVariable Long id, Model model) {
        Servicio servicio = servicioService.obtenerPorId(id);
        if (servicio == null) {
            return "redirect:/catalogo";
        }

        // Días con horario guardad, para marcar los checkboxes
        Set<String> dias = new HashSet<>();
        for(HorarioAtencion h : servicio.getHorariosAtencion()) {
            dias.add(h.getDiaSemana().name());
        }

        model.addAttribute("servicio", servicio);
        model.addAttribute("categorias", CategoriaServicio.values());
        model.addAttribute("diasSeleccionados", dias);

        // Hay que pasar los datos del horario que esta en la lista, de momento solo guardamos uno.
        if (!servicio.getHorariosAtencion().isEmpty()) {
            HorarioAtencion horario = servicio.getHorariosAtencion().get(0);
            model.addAttribute("horaApertura", horario.getHoraApertura());
            model.addAttribute("horaCierre", horario.getHoraCierre());
        }

        return "formulario-servicio";

    }

    @PostMapping("/admin/servicios/{id}/editar")
    public String procesarEditarServicio(
            @PathVariable Long id,
            @ModelAttribute Servicio servicio,
            @RequestParam("imagen") MultipartFile imagen,
            @RequestParam(value = "dias", required = false) List<DayOfWeek> dias,
            @RequestParam(value = "horaApertura", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaApertura,
            @RequestParam(value = "horaCierre", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime horaCierre
    ){

        servicioService.actualizarServicio(id, servicio, imagen, dias, horaApertura, horaCierre);
        return "redirect:/catalogo?servicioEditado=true";
    }


}
