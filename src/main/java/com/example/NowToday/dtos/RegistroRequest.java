package com.example.NowToday.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class RegistroRequest {
    
   @NotBlank(message="Nombre es obligatorio para el registro")
   private String nombre;
   
   @NotBlank(message="Email es obligatorio para el registro")
   @Email(message="Formato de correo inválido")
   private String correo;

   @NotBlank(message="Por favor, ingrese una contraseña")
   @Size(min=6, message="La contraseña debe ser de 6 caracteres mínimo")
   private String password;

   @NotBlank(message="El teléfono es obligatorio!")
   @NotNull 
   @Size(min=10, max=10)
   private String telefono;
}
