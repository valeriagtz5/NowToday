package com.example.NowToday.security;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.NowToday.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Filtro que valida el token en las rutas /api/*
@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    // Rutas públicas
    private boolean isPublicRoute(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();

        if (path.equals("/api/auth/login") && method.equals("POST")) return true;
        if (path.equals("/api/auth/registro") && method.equals("POST")) return true;

        if (path.startsWith("/api/servicios") && method.equals("GET")) return true;

        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        // NOTA PARA LOS ALUMNOS: CORS abierto solo para desarrollo.
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, PATCH, DELETE, OPTIONS, HEAD");
        response.setHeader("Access-Control-Allow-Headers",
                "Authorization, Content-Type, Accept, Origin, X-Requested-With");

        // Preflight
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // Ruta pública
        if (isPublicRoute(request)) {
            chain.doFilter(request, response);
            return;
        }

        // Leer el token
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            sendUnauthorized(response, "Se requiere token de autenticación");
            return;
        }

        String token = authHeader.substring(7);
        if (!jwtService.isTokenValid(token)) {
            sendUnauthorized(response, "Token inválido o expirado");
            return;
        }

        // Guardar el email del token
        request.setAttribute("username", jwtService.extractUsername(token));

        chain.doFilter(request, response);
    }

    // Respuesta 401
    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        String json = String.format(
                "{\"timestamp\":\"%s\",\"status\":401,\"error\":\"Unauthorized\",\"mensaje\":\"%s\",\"campos\":null}",
                LocalDateTime.now(), message);
        response.getWriter().write(json);
    }
}
