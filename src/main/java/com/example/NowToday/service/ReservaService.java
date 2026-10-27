package com.example.NowToday.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.NowToday.model.EstadoReserva;
import com.example.NowToday.model.Reserva;
import com.example.NowToday.repository.ReservaRepository;

@Service 
public class ReservaService {
    
    @Autowired 
    private ReservaRepository reservaRepository;

    public List<Reserva> obtenerReservasUsuario(Long id_usuario){
        return reservaRepository.findByUsuarioId(id_usuario);
    }

    public Reserva registrarReserva(Reserva reserva){
        return reservaRepository.save(reserva);
    }

    public List<Reserva> obtenerReservasUsuarioPorEstado(EstadoReserva estado, Long id_usuario){
        if(estado == null || id_usuario == null){
            List<Reserva> listaVacia = new ArrayList<>();
            return listaVacia;
        }
        return reservaRepository.findByEstado(estado, id_usuario);
    }

    public void cancelarReserva(Reserva reserva){
        reservaRepository.delete(reserva);
    }
}
