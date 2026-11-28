package com.example.NowToday.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class LoginRequest {
    
    @NotBlank(message="Ingrese el correo de su cuenta")
    @Email(message="Formato de correo inválido")
    public String correo;

    @NotBlank(message="Ingrese la contraseña para autenticarse")
    public String password;
}
