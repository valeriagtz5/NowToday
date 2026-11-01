package com.example.NowToday.service;

import com.example.NowToday.model.Servicio;
import com.example.NowToday.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Service
public class ServicioService {

    private static final String UPLOAD_DIR = "src/main/resources/static/uploads/";

    @Autowired
    private ServicioRepository servicioRepository;

    public Servicio registrarServicio(Servicio servicio, MultipartFile imagen) {

        String nombreArchivo = "default.png";

        if (!imagen.isEmpty()) {
            nombreArchivo = guardarImagenLocal(imagen);
        }

        servicio.setUrlImagen(nombreArchivo);
        return servicioRepository.save(servicio);

    }

    public List<Servicio> obtenerTodos() {
        return servicioRepository.findAll();
    }

    public List<Servicio> obtenerActivos() {
        return servicioRepository.findByActivoTrue();
    }

    public Servicio obtenerPorId(Long id) {
        return servicioRepository.findById(id).orElse(null);
    }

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
            return "default.png";
            // En un proyecto real, manejamos una exepción apropiadamente (ej. redirigir con error)
        }

    }

}
