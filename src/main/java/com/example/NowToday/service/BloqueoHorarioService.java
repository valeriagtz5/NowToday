package com.example.NowToday.service;

import com.example.NowToday.model.BloqueoHorario;
import com.example.NowToday.model.Servicio;
import com.example.NowToday.repository.BloqueoHorarioRepository;
import com.example.NowToday.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BloqueoHorarioService {

    @Autowired
    private BloqueoHorarioRepository bloqueoRepository;

    @Autowired
    private ServicioRepository servicioRepository;

    // Método encargado de obtener los bloqueos activos de un servicio (los que ya terminaron no se muestran)
    public List<BloqueoHorario> obtenerActivos(Long servicioId) {
        return bloqueoRepository.findByServicioIdAndFechaFinAfterOrderByFechaInicioAsc(servicioId, LocalDateTime.now());
    }

    // Método encargado de agregar un bloqueo a un servicio, regresa false si los datos no son válidos
    public boolean agregarBloqueo(Long servicioId, LocalDateTime inicio, LocalDateTime fin, String motivo) {
        Servicio servicio = servicioRepository.findById(servicioId).orElse(null);

        if (servicio == null || inicio == null || fin == null || !fin.isAfter(inicio)) {
            return false;
        }

        BloqueoHorario bloqueo = new BloqueoHorario();
        bloqueo.setFechaInicio(inicio);
        bloqueo.setFechaFin(fin);
        bloqueo.setMotivo(motivo);
        bloqueo.setServicio(servicio);

        bloqueoRepository.save(bloqueo);
        return true;
    }

    // Método encargado de eliminar un bloqueo, solo si pertenece al servicio indicado en la URL
    public void eliminarBloqueo(Long servicioId, Long bloqueoId) {
        bloqueoRepository.findById(bloqueoId)
                .filter(b -> b.getServicio().getId().equals(servicioId))
                .ifPresent(bloqueoRepository::delete);
    }
}
