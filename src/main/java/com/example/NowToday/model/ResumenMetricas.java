package com.example.NowToday.model;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class ResumenMetricas {
    private long capacidadTotal;
    private long reservasTotal;
    private long canceladas;
    private Double ocupacionTotal;
    private Double porcentajeCancelaciones;
    private List<MetricasServicio> servicios = new ArrayList<>();
    private List<MetricasServicio> populares = new ArrayList<>();
}
