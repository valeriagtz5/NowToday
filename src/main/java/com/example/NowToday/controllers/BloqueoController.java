package com.example.NowToday.controllers;

import com.example.NowToday.model.Servicio;
import com.example.NowToday.service.BloqueoHorarioService;
import com.example.NowToday.service.ServicioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * Pantalla de administración de bloqueos de fechas de un servicio.
 * Todas las rutas quedan bajo /admin/** por lo que ya pasan por el AuthInterceptor.
 */
@Controller
@RequestMapping("/admin/servicios/{id}/bloqueos")
public class BloqueoController {

    @Autowired
    private ServicioService servicioService;

    @Autowired
    private BloqueoHorarioService bloqueoService;

    // Muestra los bloqueos activos del servicio y el formulario para agregar uno nuevo
    @GetMapping
    public String mostrarBloqueos(@PathVariable Long id, Model model) {
        Servicio servicio = servicioService.obtenerPorId(id);
        if (servicio == null) {
            return "redirect:/catalogo";
        }

        model.addAttribute("servicio", servicio);
        model.addAttribute("bloqueos", bloqueoService.obtenerActivos(id));
        return "bloqueos-servicio";
    }

    // Agrega un bloqueo y vuelve a cargar la página (Post-Redirect-Get) para ver la lista actualizada
    @PostMapping
    public String agregarBloqueo(
            @PathVariable Long id,
            @RequestParam("fechaInicio") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaInicio,
            @RequestParam("fechaFin") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fechaFin,
            @RequestParam(value = "motivo", required = false) String motivo) {

        boolean agregado = bloqueoService.agregarBloqueo(id, fechaInicio, fechaFin, motivo);

        return agregado
                ? "redirect:/admin/servicios/" + id + "/bloqueos?bloqueoAgregado=true"
                : "redirect:/admin/servicios/" + id + "/bloqueos?errorFechas=true";
    }

    // Elimina un bloqueo y vuelve a cargar la página
    @PostMapping("/{bloqueoId}/eliminar")
    public String eliminarBloqueo(@PathVariable Long id, @PathVariable Long bloqueoId) {
        bloqueoService.eliminarBloqueo(id, bloqueoId);
        return "redirect:/admin/servicios/" + id + "/bloqueos?bloqueoEliminado=true";
    }
}
