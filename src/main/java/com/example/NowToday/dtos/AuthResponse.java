package com.example.NowToday.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data 
@AllArgsConstructor 
@NoArgsConstructor 
public class AuthResponse {
    
    public String token;
    public UsuarioResponse usuario;
    
}
