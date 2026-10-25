package com.example.NowToday.service;

import com.example.NowToday.model.Usuario;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Interfaz que define las operaciones de negocio relacionadas con los usuarios.
 */

@Service
public interface IUsuarioService {

    Usuario registrarUsuario(Usuario usuario);

    Usuario autenticarUsuario(String correo, String password);

    Usuario obtenerUsuarioLogueado();
}
