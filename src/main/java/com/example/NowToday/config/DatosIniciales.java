package com.example.NowToday.config;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.NowToday.model.CategoriaServicio;
import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.HorarioAtencion;
import com.example.NowToday.model.Reserva;
import com.example.NowToday.model.Rol;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.model.Usuario;
import com.example.NowToday.repository.ReservaRepository;
import com.example.NowToday.repository.ServicioRepository;
import com.example.NowToday.repository.UsuarioRepository;

/** Carga datos de ejemplo al iniciar la aplicación. */
@Configuration
public class DatosIniciales {

    @Bean
    CommandLineRunner cargarDatosDemo(UsuarioRepository usuarios, ServicioRepository servicios,
            ReservaRepository reservas, PasswordEncoder encoder) {
        return args -> {
            Usuario cliente = usuarios.findByEmail("cliente@nowtoday.test").orElse(null);
            if (cliente == null) {
                cliente = crearUsuario(usuarios, encoder, "Cliente Demo", "cliente@nowtoday.test",
                        "Cliente123", Rol.CLIENTE);
            }

            Usuario admin = usuarios.findByEmail("admin@nowtoday.test").orElse(null);
            if (admin == null) {
                crearUsuario(usuarios, encoder, "Admin Demo", "admin@nowtoday.test", "Admin123", Rol.ADMINISTRADOR);
            }

            // cosas nuevas
            Servicio masaje = obtenerOCrearServicio(servicios, "Masaje relajante demo", "Masaje de cuerpo completo con aceites esenciales para liberar tensión muscular.", 650.0, 60, CategoriaServicio.TERAPIA);

            Servicio piedras = obtenerOCrearServicio(servicios, "Terapia con piedras calientes", "Aplicación de piedras volcánicas calientes en puntos energéticos.", 850.0, 75, CategoriaServicio.TERAPIA);

            Servicio hidro = obtenerOCrearServicio(servicios, "Baño de vapor aromático", "Sesión purificante de vapor con eucalipto y menta fresca.", 800.0, 60, CategoriaServicio.HIDROTERAPIA);

            obtenerOCrearServicio(servicios, "Baño de vapor aromático", "Sesión purificante de vapor con eucalipto y menta fresca", 500.0, 45, CategoriaServicio.HIDROTERAPIA);

            Servicio facial = obtenerOCrearServicio(servicios, "Facial hidratante profundo", "Limpieza facial completa con mascarilla nutritiva y ácido hialurónico.", 720.0, 60, CategoriaServicio.TRATAMIENTOS);

            obtenerOCrearServicio(servicios, "Exfoliación corporal orgánica", "Renovación de piel con sales marinas y extractos botánicos.", 680.0, 50, CategoriaServicio.TRATAMIENTOS);

            if(reservas.count() == 0){
                crearReserva(reservas, cliente, masaje, LocalDate.now().plusDays(2).atTime(12, 0), EstadoReserva.PENDIENTE, "Reserva pendiente de confirmación.");
                crearReserva(reservas, cliente, hidro, LocalDate.now().plusDays(4).atTime(10, 0), EstadoReserva.CONFIRMADA, "Cliente confirmó asistencia");
                crearReserva(reservas, cliente, facial, LocalDate.now().minusDays(3).atTime(15, 0), EstadoReserva.COMPLETADA, "Sesión realizada sin novedades");
                crearReserva(reservas, cliente, piedras, LocalDate.now().minusDays(1).atTime(11, 0), EstadoReserva.CANCELADA, "Cancelada por cambio de horario");
            }
        };
    }

    private Servicio obtenerOCrearServicio(ServicioRepository repositorio, String nombre, String descripcion, double costo, int duracion, CategoriaServicio categoria){
        Servicio existente = buscarServicio(repositorio, nombre);
        if(existente != null){
            return existente;
        }
        return crearServicio(repositorio, nombre, descripcion, costo, duracion, categoria);
    }

    private void crearReserva(ReservaRepository repositorio, Usuario usuario, Servicio servicio, LocalDateTime fechaHora, EstadoReserva estado, String notas){
        Reserva reserva = new Reserva();
        reserva.setUsuario(usuario);
        reserva.setServicio(servicio);
        reserva.setFechaHora(fechaHora);
        reserva.setFechaCreacion(LocalDateTime.now());
        reserva.setEstado(estado);
        reserva.setNotas(notas);
        repositorio.save(reserva);
    }

    private Servicio buscarServicio(ServicioRepository repositorio, String nombre) {
        for (Servicio servicio : repositorio.findAll()) {
            if (nombre.equals(servicio.getNombre())) {
                return servicio;
            }
        }
        return null;
    }

    private Usuario crearUsuario(UsuarioRepository repositorio, PasswordEncoder encoder,
            String nombre, String email, String password, Rol rol) {
        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(encoder.encode(password));
        usuario.setTelefono("6621234567");
        usuario.setRol(rol);
        usuario.setFechaRegistro(LocalDate.now());
        return repositorio.save(usuario);
    }

    private Servicio crearServicio(ServicioRepository repositorio, String nombre, String descripcion,
            double costo, int duracion, CategoriaServicio categoria) {
        Servicio servicio = new Servicio();
        servicio.setNombre(nombre);
        servicio.setDescripcion(descripcion);
        servicio.setCosto(costo);
        servicio.setDuracionMinutos(duracion);
        servicio.setCategoria(categoria);
        servicio.setUrlImagen("entrada-spa.jpg");
        servicio.setActivo(true);
        for (DayOfWeek dia : DayOfWeek.values()) {
            HorarioAtencion horario = new HorarioAtencion();
            horario.setDiaSemana(dia);
            horario.setHoraApertura(LocalTime.of(9, 0));
            horario.setHoraCierre(LocalTime.of(18, 0));
            horario.setServicio(servicio);
            servicio.getHorariosAtencion().add(horario);
        }
        return repositorio.save(servicio);
    }
}
