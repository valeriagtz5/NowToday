package com.example.NowToday.dtos;

import java.time.LocalDate;

import com.example.NowToday.model.Rol;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class UsuarioResponse {
    
    public Long id;
    public String nombre;
    public String email;
    public String telefono;
    public LocalDate fechaRegistro; 
    public Rol rol;
    
}
