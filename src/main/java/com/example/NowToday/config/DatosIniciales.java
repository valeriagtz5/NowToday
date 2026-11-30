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

            Servicio masaje = buscarServicio(servicios, "Masaje relajante demo");
            if (masaje == null) {
                masaje = crearServicio(servicios, "Masaje relajante demo",
                        "Servicio de demostración para probar catálogo y disponibilidad.",
                        650.0, 60, CategoriaServicio.TERAPIA);
            }

            if (buscarServicio(servicios, "Hidroterapia demo") == null) {
                crearServicio(servicios, "Hidroterapia demo", "Sesión de hidroterapia de demostración.",
                        800.0, 60, CategoriaServicio.HIDROTERAPIA);
            }

            if (reservas.count() == 0) {
                Reserva reserva = new Reserva();
                reserva.setUsuario(cliente);
                reserva.setServicio(masaje);
                reserva.setFechaHora(LocalDate.now().plusDays(2).atTime(12, 0));
                reserva.setFechaCreacion(LocalDateTime.now());
                reserva.setEstado(EstadoReserva.PENDIENTE);
                reserva.setNotas("Reserva de ejemplo");
                reservas.save(reserva);
            }
        };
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
