package com.example.NowToday.dtos;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
public class DisponibilidadRequest{
    @NotNull(message = "La fecha es obligatoria")
    @FutureOrPresent (message = "La fecha no puede ser anterior a hoy")
    @DateTimeFormat (iso = DateTimeFormat.ISO.DATE)
    private LocalDate fecha;
    
}
