package com.example.NowToday.dtos;

import com.example.NowToday.model.Servicio;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter 
@Setter 
@NoArgsConstructor 
@AllArgsConstructor 
public class ServicioResponse {
    private Long id; 
    private String nombre;
    private String descripcion;
    private Double costo;
    private String urlImagen;
    private Integer duracionMinutos;
    private String categoria;

    public static ServicioResponse desde(Servicio servicio) {
        return new ServicioResponse(
            servicio.getId(),
            servicio.getNombre(),
            servicio.getDescripcion(),
            servicio.getCosto(),
            servicio.getUrlImagen(),
            servicio.getDuracionMinutos(),
            servicio.getCategoria() == null ? null : servicio.getCategoria().name()
        );
    }
}
