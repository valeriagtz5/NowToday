package com.example.NowToday.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Configuración de Spring MVC para el mapeo de recursos estáticos (imágenes subidas)
 * y el registro de interceptores de autenticación.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    // Permite servir las imágenes subidas de los servicios desde la carpeta /uploads
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        Path uploadDir = Paths.get("src/main/resources/static/uploads").toAbsolutePath();

        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(uploadDir.toUri().toString());
    }

    // Registra el interceptor para proteger las rutas que necesitan sesión
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns( // Vistas que requieren una sesión iniciada
                        "/admin/**",
                        "/registrar-servicio",
                        "/metricas",
                        "/reservar-admin",
                        "/reservaciones-agendadas",
                        "/reservar-usuario/**",
                        "/reservaciones-usuario/**",
                        "/perfil/**"
                )
                .excludePathPatterns(
                        "/",
                        "/login",
                        "/registro",
                        "/servicios/**",
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/uploads/**"
                );
    }
}
