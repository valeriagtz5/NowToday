package com.example.NowToday.controllers;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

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

    @PostMapping("/reservar-usuario")
    public String procesarReservarUsuario(@ModelAttribute Reserva reserva){
        reserva.setUsuario(usuarioService.obtenerUsuarioLogueado());
        reservaService.registrarReserva(reserva);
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
    public String procesarConfirmarReservaUsuario(@PathVariable("id") Long idReserva){
        reservaService.confirmarReserva(EstadoReserva.CONFIRMADA, idReserva);
        return "redirect:/reservaciones-usuario";
    }

    @PostMapping("/reservaciones-usuario/{id}/cancelar")
    public String procesarCancelarReservaUsuario(@PathVariable("id") Long idReserva){
        reservaService.cancelarReserva(idReserva);
        return "redirect:/reservaciones-usuario";
    }

    /*
        Los siguientes tres métodos son desde el lado del administrador
    */
    @GetMapping("/reservar-admin")
    public String mostrarReservarAdmin(
                                       @RequestParam(value="idServicio", required=false) Long idServicio, 
                                       @RequestParam(required=false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
                                       @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.TIME) LocalTime hora, 
                                       Model model){

        // cargar lista de servicios (se requiere ese método en servicios)
        List<Servicio> servicios = servicioService.obtenerTodos();
        model.addAttribute("servicios", servicios);                               

        // si no dan fecha, poner la actual
        if(fecha == null){
            fecha = LocalDate.now();
        }
        model.addAttribute("fechaSeleccionada", fecha);

        // poner un servicio como 'default'
        if(idServicio == null && !servicios.isEmpty()){
            idServicio = servicios.get(0).getId();
        }
        model.addAttribute("servicioIdSeleccionado", idServicio);

        // calcular las horas disponibles
        if(idServicio != null){
            Servicio servicio = servicioService.obtenerPorId(idServicio);
            model.addAttribute("servicio", servicio);
            List<LocalTime> horarios = reservaService.calcularHorariosDisponibles(idServicio, fecha);
            model.addAttribute("horariosDisponibles", horarios);
        }

        // hacer la nueva reserva ya con la fecha y hora que hayan seleccionado
        Reserva reserva = new Reserva();
        if(idServicio != null && hora != null){
            reserva.setServicio(servicioService.obtenerPorId(idServicio));
            reserva.setFechaHora(LocalDateTime.of(fecha, hora));
        }
        model.addAttribute("reserva", reserva);
        model.addAttribute("horaSeleccionada", hora);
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
    public String mostarReservacionesAdmin(@RequestParam(value="categoria", required = false) CategoriaServicio categoria, @RequestParam(value="servicioId", required = false) Long servicioId, Model model){
        model.addAttribute("categorias", CategoriaServicio.values());
        model.addAttribute("categoriaSeleccionada", categoria);

        List<Servicio> servicios;
        if(categoria != null){
            servicios = servicioService.obtenerServiciosPorCategoria(categoria);
        } else {
            servicios = servicioService.obtenerActivos();
        }

        model.addAttribute("servicios", servicios);
        model.addAttribute("servicioIdSeleccionado", servicioId);
        
        List<Reserva> reservasAgendadas = reservaService.obtenerTodasLasReservas();
        model.addAttribute("reservas", reservasAgendadas);
        
        return "reservaciones-agendadas";
    }
}