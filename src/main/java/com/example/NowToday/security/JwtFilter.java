package com.example.NowToday.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.example.NowToday.service.JwtService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    private JwtService jwtService;

    // ================================================================
    // Definir las rutas que NO requieren token (rutas públicas)
    // ================================================================

    /**
     * Este método define si una ruta es pública o no, sin requerir de una
     * autenticación o si requiere un token.
     *
     * @param request la petición HTTP actual
     * @return true si la ruta es pública (no necesita token)
     */
    private boolean isPublicRoute(HttpServletRequest request) {
        String method = request.getMethod(); // GET, POST, PUT, DELETE...
        String path = request.getRequestURI(); // /api/auth/login, /api/posts, etc.

        // siempre se podrá hacer el login sin requerir un token
        if (path.equals("/api/auth/login") && method.equals("POST"))
            return true;

        // siempre se podrá hacer el registro sin requerir un token
        if (path.equals("/api/auth/registro") && method.equals("POST"))
            return true;

        // ver los servicios no requiere autenticación
        if (path.equals("/api/servicios?categoria=") && method.equals("GET"))
            return true;

        // ver un servicio espcífico igual es público
        if(path.equals("/api/servicios/{id}") && method.equals("GET")){
            return true;
        }

        // ver la disponibilidad de un servicio también es público
        if(path.startsWith("/api/servicios/{id}/disponibilidad?fecha=") && method.equals("GET")){
                return true;
        }

        // Todo lo demás requiere autenticación
        return false;
    }

    /**
     * Este método se ejecuta en CADA petición HTTP.
     * @param request  el objeto que representa la petición HTTP del cliente
     * @param response el objeto que representa la respuesta que devolveremos
     * @param chain    la cadena de filtros: llamar a chain.doFilter() significa
     *                 "dejar pasar este request al siguiente filtro o al
     *                 Controller"
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        // NOTA PARA LOS ALUMNOS: Esto es SOLO para entorno de pruebas/desarrollo.
        // Se abren los permisos de CORS para que cualquier frontend pueda consumir esta
        // API sin bloqueos.
        response.setHeader("Access-Control-Allow-Origin", "*");
        response.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD");
        response.setHeader("Access-Control-Allow-Headers",
                "Authorization, Content-Type, Accept, Origin, X-Requested-With");

        // Si es una petición preflight (OPTIONS), respondemos OK (200) de inmediato sin
        // validar token
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            response.setStatus(HttpServletResponse.SC_OK);
            return;
        }

        // válida si es una ruta pública 
        if (isPublicRoute(request)) {
            // Dejamos pasar sin validar nada
            chain.doFilter(request, response);
            return; // Terminamos aquí, no seguimos con la validación
        }

        // leer el header de autorización
        String authHeader = request.getHeader("Authorization");

        // validar existencia y formato del header
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // No hay token → respondemos 401 Unauthorized
            sendUnauthorized(response, "Se requiere token de autenticación");
            return;
        }

        // extraer token
        String token = authHeader.substring(7);

        // validar token
        if (!jwtService.isTokenValid(token)) {
            // Token inválido (vencido, firma incorrecta, malformado) → 401
            sendUnauthorized(response, "Token inválido o expirado");
            return;
        }

        // si sí es válido, deja pasar al controller
        //
        String username = jwtService.extractUsername(token);
        request.setAttribute("username", username);

        // Continuamos la cadena: el request pasa al Controller
        chain.doFilter(request, response);
    }

    /**
     * Escribe una respuesta 401 Unauthorized en formato JSON.
     * @param response el objeto de respuesta HTTP
     * @param message  el mensaje de error a incluir en el JSON
     */
    private void sendUnauthorized(HttpServletResponse response, String message) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // código 401
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        // Construimos el JSON manualmente. Para un objeto tan sencillo
        // ({ "error": "..." }) no necesitamos una librería extra.
        String json = String.format("{\"error\": \"%s\"}", message);
        response.getWriter().write(json);
    }

}
