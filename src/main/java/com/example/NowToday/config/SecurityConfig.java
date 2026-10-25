package com.example.NowToday.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Configuración central de seguridad del sistema.
 * Define las reglas de acceso por rol, gestión de inicio de sesión y el cifrado de contraseñas.
 */

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Define el algoritmo de cifrado para las contraseñas guardadas en la base de datos
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

}
