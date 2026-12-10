package com.example.NowToday.controllers;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.NowToday.dtos.CrearReservaRequest;
import com.example.NowToday.exceptions.AccesoDenegadoException;
import com.example.NowToday.exceptions.RecursoNoEncontradoException;
import com.example.NowToday.exceptions.ReglaNegocioException;
import com.example.NowToday.model.CategoriaServicio;
import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.Reserva;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.service.ReservaService;
import com.example.NowToday.service.ServicioService;
import com.example.NowToday.service.UsuarioService;

@Controller 
public class ReservaController {
    
    @Autowired 
    private ReservaService reservaService;

    /*
        está aquí porque ocupo que estén los servicios a la hora de abrir la reserva de los mismos
    */
    @Autowired 
    private ServicioService servicioService;

    /*
        está aquí porque ocupo saber el usuario loggeado o para generarle cuentas a los usuarios si las reservas se hacen desde el lado admin
    */
    @Autowired 
    private UsuarioService usuarioService;

    /*
        Los primeros cinco métodos son desde el lado del usuario.
    */
    @GetMapping("/reservar-usuario/{idServicio}")
    public String mostrarReservarUsuario(
                                         @PathVariable Long idServicio, 
                                         @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha, 
                                         @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime hora,
                                         Model model) {

        if(fecha == null){
            fecha = LocalDate.now();
        }

        Servicio servicio = servicioService.obtenerPorId(idServicio);
        if(servicio == null){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Servicio no encontrado");
        }
        List<LocalTime> disponibles = reservaService.calcularHorariosDisponibles(idServicio, fecha);

        Reserva reserva = new Reserva();
        reserva.setServicio(servicio);

        if(hora != null){
            reserva.setFechaHora(LocalDateTime.of(fecha, hora));
            model.addAttribute("horaSeleccionada", hora);
        }
        model.addAttribute("servicio", servicio);
        model.addAttribute("fechaSeleccionada", fecha);
        model.addAttribute("horariosDisponibles", disponibles);
        model.addAttribute("reserva", reserva);
        return "reservar-usuario";
    }

    // La agenda del cliente empieza eligiendo un servicio del catálogo
    @GetMapping("/reservar-usuario")
    public String mostrarAgendaUsuario() {
        return "redirect:/catalogo";
    }

    @PostMapping("/reservar-usuario")
    public String procesarReservarUsuario(
                                          @RequestParam("idServicio") Long idServicio,
                                          @RequestParam("fecha") @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha,
                                          @RequestParam("hora") @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime hora,
                                          RedirectAttributes redirect){
        CrearReservaRequest request = new CrearReservaRequest();
        request.setServicioId(idServicio);
        request.setFechaHora(LocalDateTime.of(fecha, hora));

        try {
            reservaService.crearReservaCliente(request, usuarioService.obtenerUsuarioLogueado());
        } catch (ReglaNegocioException | RecursoNoEncontradoException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            redirect.addAttribute("fecha", fecha.toString());
            return "redirect:/reservar-usuario/" + idServicio;
        }
        return "redirect:/reservaciones-usuario";
    }

    @GetMapping("/reservaciones-usuario")
    public String mostrarReservacionesUsuario(Model model){
        Long idUsuarioLogueado = usuarioService.obtenerUsuarioLogueado().getId();
        List<Reserva> reservasUsuario = reservaService.obtenerReservasUsuario(idUsuarioLogueado);
        model.addAttribute("reservas", reservasUsuario);
        return "reservaciones-usuario";
    }

    @PostMapping("/reservaciones-usuario/{id}/confirmar")
    public String procesarConfirmarReservaUsuario(@PathVariable("id") Long idReserva, RedirectAttributes redirect){
        return cambiarEstadoUsuario(idReserva, EstadoReserva.CONFIRMADA, redirect);
    }

    @PostMapping("/reservaciones-usuario/{id}/cancelar")
    public String procesarCancelarReservaUsuario(@PathVariable("id") Long idReserva, RedirectAttributes redirect){
        return cambiarEstadoUsuario(idReserva, EstadoReserva.CANCELADA, redirect);
    }

    // Reutiliza las validaciones del servicio: dueño de la reserva, estado actual y fecha futura
    private String cambiarEstadoUsuario(Long idReserva, EstadoReserva estado, RedirectAttributes redirect) {
        try {
            reservaService.cambiarEstadoCliente(idReserva, estado, usuarioService.obtenerUsuarioLogueado());
        } catch (ReglaNegocioException | RecursoNoEncontradoException | AccesoDenegadoException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/reservaciones-usuario";
    }

    /*
        Los siguientes tres métodos son desde el lado del administrador
    */
    @GetMapping("/reservar-admin")
    public String mostrarReservarAdmin(
            @RequestParam(value="idServicio", required=false) Long idServicio,
            @RequestParam(required=false) CategoriaServicio categoria,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime hora,
            Model model) {

        if (fecha == null) {
            fecha = LocalDate.now();
        }

        List<Servicio> servicios = categoria == null
                ? servicioService.obtenerTodos()
                : servicioService.obtenerServiciosPorCategoria(categoria);
        Servicio servicioSeleccionado = null;
        for (Servicio servicio : servicios) {
            if (servicio.getId().equals(idServicio)) {
                servicioSeleccionado = servicio;
                break;
            }
        }
        if (servicioSeleccionado == null && !servicios.isEmpty()) {
            servicioSeleccionado = servicios.get(0);
        }
        idServicio = servicioSeleccionado == null ? null : servicioSeleccionado.getId();

        List<LocalTime> horarios = new ArrayList<>();
        if (idServicio != null) {
            horarios = reservaService.calcularHorariosDisponibles(idServicio, fecha);
        }
        if (hora != null && !horarios.contains(hora)) {
            hora = null;
        }

        model.addAttribute("categorias", CategoriaServicio.values());
        model.addAttribute("categoriaSeleccionada", categoria);
        model.addAttribute("servicios", servicios);
        model.addAttribute("servicio", servicioSeleccionado);
        model.addAttribute("servicioIdSeleccionado", idServicio);
        model.addAttribute("fechaSeleccionada", fecha);
        model.addAttribute("horaSeleccionada", hora);
        model.addAttribute("horariosDisponibles", horarios);
        return "reservar-admin";
    }

    @PostMapping("/reservar-admin")
    public String procesarReservarAdmin(
                                        @RequestParam("idServicio") Long idServicio,
                                        @RequestParam("fecha") @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha,
                                        @RequestParam("hora") @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime hora, 
                                        @RequestParam("nombreCliente") String nombre,
                                        @RequestParam("telCliente") String telefono,
                                        @RequestParam("correoCliente") String correo,
                                        @RequestParam("notas") String notas){
                                            
        Usuario cliente = usuarioService.findByEmail(correo);

        if(cliente == null){
            Usuario nuevoUsuario = new Usuario();
            nuevoUsuario.setNombre(nombre);
            nuevoUsuario.setTelefono(telefono);
            nuevoUsuario.setEmail(correo);
            nuevoUsuario.setPassword("1234");                
            
            cliente = usuarioService.registrarUsuarioDesdeAdministracion(nuevoUsuario);
            if(cliente == null){
                cliente = nuevoUsuario;
            }
        }

        Reserva reserva = new Reserva();
        reserva.setServicio(servicioService.obtenerPorId(idServicio));
        reserva.setFechaHora(LocalDateTime.of(fecha, hora));
        reserva.setUsuario(cliente);
        reserva.setNotas(notas);
        reserva.setFechaCreacion(LocalDateTime.now());
        reservaService.registrarReserva(reserva);
        return "redirect:/reservaciones-agendadas";
    }

    @GetMapping("/reservaciones-agendadas")
    public String mostarReservacionesAdmin(
            @RequestParam(value="categoria", required = false) CategoriaServicio categoria,
            @RequestParam(value="servicioId", required = false) Long servicioId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            @RequestParam(defaultValue = "dia") String vista,
            Model model){
        if (fecha == null) {
            fecha = LocalDate.now();
        }
        if (!"semana".equals(vista)) {
            vista = "dia";
        }
        model.addAttribute("fechaSeleccionada", fecha);
        model.addAttribute("vistaSeleccionada", vista);
        model.addAttribute("categorias", CategoriaServicio.values());
        model.addAttribute("categoriaSeleccionada", categoria);

        List<Servicio> servicios;
        if(categoria != null){
            servicios = servicioService.obtenerServiciosPorCategoria(categoria);
        } else {
            servicios = servicioService.obtenerActivos();
        }

        // Si cambia la categoría, se descarta un servicio que ya no pertenece a ella.
        boolean servicioEnLista = false;
        for (Servicio servicio : servicios) {
            if (servicio.getId().equals(servicioId)) {
                servicioEnLista = true;
                break;
            }
        }
        if (!servicioEnLista) {
            servicioId = null;
        }
        model.addAttribute("servicios", servicios);
        model.addAttribute("servicioIdSeleccionado", servicioId);

        LocalDate inicio = fecha;
        LocalDate fin = fecha.plusDays(1);
        if ("semana".equals(vista)) {
            inicio = fecha.with(DayOfWeek.MONDAY);
            fin = inicio.plusWeeks(1);
        }

        List<Reserva> reservasAgendadas = new ArrayList<>();
        for (Reserva reserva : reservaService.obtenerTodasLasReservas()) {
            LocalDate dia = reserva.getFechaHora().toLocalDate();
            boolean mismaCategoria = categoria == null || reserva.getServicio().getCategoria() == categoria;
            boolean mismoServicio = servicioId == null || reserva.getServicio().getId().equals(servicioId);
            boolean dentroDelPeriodo = !dia.isBefore(inicio) && dia.isBefore(fin);
            if (mismaCategoria && mismoServicio && dentroDelPeriodo) {
                reservasAgendadas.add(reserva);
            }
        }
        reservasAgendadas.sort(Comparator
                .comparing((Reserva reserva) -> reserva.getServicio().getNombre())
                .thenComparing(reserva -> reserva.getServicio().getId())
                .thenComparing(Reserva::getFechaHora));
        model.addAttribute("reservas", reservasAgendadas);
        
        return "reservaciones-agendadas";
    }
}