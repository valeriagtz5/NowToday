package com.example.NowToday.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CambiarPasswordRequest {
    
    @NotBlank(message = "Favor de ingresar la contraseña actual")
    private String contraseniaActual;

    @NotBlank(message = "Por favor ingrese una nueva contraseña")
    @Size(min = 6, message = "La nueva contraseña debe tener al menos 6 caracteres")
    private String contraseniaNueva;
}
