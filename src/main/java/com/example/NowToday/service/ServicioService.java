package com.example.NowToday.service;

import com.example.NowToday.model.Servicio;
import com.example.NowToday.repository.ServicioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ServicioService {

    @Autowired
    private ServicioRepository servicioRepository;

    public Servicio registrarServicio(Servicio servicio){
        return servicioRepository.save(servicio);
    }

}
