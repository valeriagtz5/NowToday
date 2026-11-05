package com.example.NowToday.model;

import lombok.Data;

@Data
public class MetricasServicio {
    private String nombre;
    private long capacidad;
    private long reservado;
    private Double ocupacion;
}
