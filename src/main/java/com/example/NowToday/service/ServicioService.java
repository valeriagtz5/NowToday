package com.example.NowToday.service;

import com.example.NowToday.model.CategoriaServicio;
import com.example.NowToday.model.HorarioAtencion;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioService {

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";
    private static final String IMAGEN_POR_DEFECTO = "entrada-spa.jpg";

    @Autowired
    private ServicioRepository servicioRepository;

    // Método encargado de registrar un servicio nuevo
    public Servicio registrarServicio(Servicio servicio, MultipartFile imagen,
                                      List<DayOfWeek> dias, LocalTime apertura, LocalTime cierre) {

        // Usamos el método auxiliar para guardar la imagen, se queda por defecto en caso de fallar.
        String nombreArchivo = IMAGEN_POR_DEFECTO;
        if (imagen != null && !imagen.isEmpty()) {
            nombreArchivo = guardarImagenLocal(imagen);
        }
        servicio.setUrlImagen(nombreArchivo);

        // Agregamos el horario al servicio
        agregarHorarios(servicio, dias, apertura, cierre);
        return servicioRepository.save(servicio);

    }

    // Método encargado de actualizar un servicio ya existente
    public Servicio actualizarServicio(Long id, Servicio datos, MultipartFile imagen,
                                       List<DayOfWeek> dias, LocalTime apertura, LocalTime cierre) {

        // Encontramos el servicio seleccionado por us id
        Servicio servicio = servicioRepository.findById(id).orElse(null);

        // Actualizamos los datos del servicio
        servicio.setNombre(datos.getNombre());
        servicio.setDescripcion(datos.getDescripcion());
        servicio.setCategoria(datos.getCategoria());
        servicio.setCosto(datos.getCosto());
        servicio.setDuracionMinutos(datos.getDuracionMinutos());

        // Dejamos la misma imagen en caso no suban otra
        if (imagen != null && !imagen.isEmpty()) {
            servicio.setUrlImagen(guardarImagenLocal(imagen));
        }

        // Borramos los horarios de atención pasados
        servicio.getHorariosAtencion().clear();
        // Agregamos los nuevos horarios al servicio
        agregarHorarios(servicio, dias, apertura, cierre);

        // Guardamos el servicio
        return servicioRepository.save(servicio);

    }

    // Método encargado de obtener todos los servicios existentes
    public List<Servicio> obtenerTodos() {
        return servicioRepository.findAll();
    }

    // Método encargado de obtener todos los servicios activos existentes
    public List<Servicio> obtenerActivos() {
        return servicioRepository.findByActivoTrue();
    }

    // Método encargado de buscar un servicio por su id
    public Servicio obtenerPorId(Long id) {
        return servicioRepository.findById(id).orElse(null);
    }

    // Método auxiliar encargado de guardar una imagen de manera local
    private String guardarImagenLocal(MultipartFile portada) {

        try{
            Path uploadPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            // generamos un nombre único para evitar sobreescribir archivos con el mismo nombre
            String nombreArchivo = UUID.randomUUID().toString() + "_" + portada.getOriginalFilename();
            Path filePath = uploadPath.resolve(nombreArchivo);

            // Guardamos el archivos fisicamente en disco
            Files.copy(portada.getInputStream(), filePath);

            return nombreArchivo;

        } catch (IOException e) {
            e.printStackTrace();
            return IMAGEN_POR_DEFECTO;
            // En un proyecto real, manejamos una exepción apropiadamente (ej. redirigir con error)
        }

    }

    // Método encargado de agregar horarios en un servicio proporcionado
    private void agregarHorarios(Servicio servicio, List<DayOfWeek> dias,
                                 LocalTime apertura, LocalTime cierre) {

        if (dias == null || dias.isEmpty() || apertura == null || cierre == null) {
            return;
        }

        for (DayOfWeek dia: dias) {
            HorarioAtencion horario = new HorarioAtencion();
            horario.setDiaSemana(dia);
            horario.setHoraApertura(apertura);
            horario.setHoraCierre(cierre);

            // Hacemos la relación bidireccional
            horario.setServicio(servicio);
            servicio.getHorariosAtencion().add(horario);
        }

    }

    public List<Servicio> obtenerServiciosPorCategoria(CategoriaServicio categoria){
        return servicioRepository.findByCategoria(categoria);
    }

}
