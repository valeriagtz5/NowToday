package com.example.NowToday.repository;

import com.example.NowToday.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Interfaz de persistencia para la entidad Usuario.
 * Proporciona operaciones CRUD y métodos de búsqueda personalizados para la autenticación en la base de datos.
 */

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Busca un usuario por su correo para el proceso de inicio de sesión
    Optional<Usuario> findByEmail(String correo);

    boolean existsByEmail(String email);
}
