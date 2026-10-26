package com.example.NowToday.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor para validar que exista una sesión activa antes de permitir
 * el acceso a rutas protegidas del panel administrativo.
 */

@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(
            HttpServletRequest request,
            HttpServletResponse response,
            Object handler) throws Exception {

        // Se indica que no se cree una sesion nueva si no existe una
        HttpSession session = request.getSession(false);

        // Si no hay sesión o no se ha guardado el usuario/rol, redirige al login
        if (session == null || session.getAttribute("usuario_id") == null) {
            response.sendRedirect("/login");
            return false;
        }

        return true;
    }
}
