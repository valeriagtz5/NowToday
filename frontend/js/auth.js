// Inicio de sesión, registro, cierre de sesión y protección de páginas.

import { api, getToken, getUsuario, guardarSesion, limpiarSesion } from './api.js';

export async function login(correo, password) {
    const datos = await api.post('/auth/login', { correo, password }, { auth: false });
    guardarSesion(datos.token, datos.usuario);
    return datos.usuario;
}

export async function registrar({ nombre, correo, telefono, password }) {
    const datos = await api.post('/auth/registro', { nombre, correo, telefono, password }, { auth: false });
    guardarSesion(datos.token, datos.usuario);
    return datos.usuario;
}

export function logout() {
    limpiarSesion();
    location.href = 'index.html';
}

// Hay sesión si existe un token y no ha expirado
export function haySesion() {
    const token = getToken();
    if (!token) return false;
    if (tokenExpirado(token)) {
        limpiarSesion();
        return false;
    }
    return true;
}

export function usuarioActual() {
    return haySesion() ? getUsuario() : null;
}

/**
 * Protege una página: si no hay sesión, redirige al login
 * y guarda la página actual para regresar después.
 */
export function requireAuth() {
    if (haySesion()) return true;
    const actual = location.pathname.split('/').pop() + location.search;
    location.replace(`login.html?next=${encodeURIComponent(actual)}`);
    return false;
}

// Para login y registro: si ya hay sesión, no tiene sentido mostrarlos
export function redirigirSiHaySesion() {
    if (haySesion()) {
        location.replace(destinoDespuesDeLogin());
        return true;
    }
    return false;
}

// Solo se aceptan páginas locales para evitar redirecciones a otros sitios
export function destinoDespuesDeLogin() {
    const next = new URLSearchParams(location.search).get('next');
    return next && /^[\w-]+\.html(\?[^#]*)?$/.test(next) ? next : 'index.html';
}

// Lee la fecha de expiración (exp) del payload del JWT
function tokenExpirado(token) {
    try {
        const payload = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
        const { exp } = JSON.parse(atob(payload));
        return typeof exp === 'number' && Date.now() >= exp * 1000;
    } catch {
        return true;
    }
}
