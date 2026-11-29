package com.example.NowToday.dtos;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
public class DisponibilidadResponse {
    private Long servicioId;
    private LocalDate fecha;
    private List<LocalTime> horarios;
}
