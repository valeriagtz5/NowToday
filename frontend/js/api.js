// Cliente HTTP común para consumir la API REST de NowToday.

export const SERVER_URL = 'http://localhost:8080';
export const API_URL = `${SERVER_URL}/api`;

const TOKEN_KEY = 'token';
const USUARIO_KEY = 'usuario';

// Error con el formato de la API: { status, mensaje, campos }
export class ApiError extends Error {
    constructor(status, mensaje, campos = null) {
        super(mensaje);
        this.name = 'ApiError';
        this.status = status;
        this.campos = campos;
    }
}

/* ---------- Sesión ---------- */

export function getToken() {
    return localStorage.getItem(TOKEN_KEY);
}

export function getUsuario() {
    const json = localStorage.getItem(USUARIO_KEY);
    return json ? JSON.parse(json) : null;
}

export function guardarSesion(token, usuario) {
    localStorage.setItem(TOKEN_KEY, token);
    localStorage.setItem(USUARIO_KEY, JSON.stringify(usuario));
}

export function actualizarUsuario(usuario) {
    localStorage.setItem(USUARIO_KEY, JSON.stringify(usuario));
}

export function limpiarSesion() {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USUARIO_KEY);
}

/* ---------- Peticiones ---------- */

const MENSAJES_POR_ESTADO = {
    400: 'Los datos enviados no son válidos.',
    401: 'Tu sesión no es válida. Inicia sesión de nuevo.',
    403: 'No tienes permiso para realizar esta acción.',
    404: 'El recurso solicitado no existe.',
    409: 'La operación no se pudo completar por un conflicto.',
    500: 'Ocurrió un error en el servidor. Intenta más tarde.'
};

/**
 * Realiza una petición a la API.
 * @param {string} ruta Ruta relativa a /api, por ejemplo '/servicios'.
 * @param {object} opciones method, body (se envía como JSON) y auth (envía el token, true por defecto).
 * @returns {Promise<any>} Cuerpo de la respuesta ya convertido de JSON, o null si viene vacío.
 * @throws {ApiError} Si la respuesta no es exitosa o no hay conexión.
 */
export async function apiFetch(ruta, { method = 'GET', body, auth = true } = {}) {
    const headers = { Accept: 'application/json' };
    if (body !== undefined) headers['Content-Type'] = 'application/json';

    const token = getToken();
    if (auth && token) headers.Authorization = `Bearer ${token}`;

    let respuesta;
    try {
        respuesta = await fetch(API_URL + ruta, {
            method,
            headers,
            body: body !== undefined ? JSON.stringify(body) : undefined
        });
    } catch {
        throw new ApiError(0, 'No se pudo conectar con el servidor. Verifica que el backend esté en ejecución.');
    }

    const datos = await leerCuerpo(respuesta);

    if (!respuesta.ok) {
        // Un 401 con token enviado significa que la sesión venció o es inválida
        if (respuesta.status === 401 && auth && token) {
            cerrarSesionExpirada();
        }
        const mensaje = datos?.mensaje || MENSAJES_POR_ESTADO[respuesta.status] || 'Ocurrió un error inesperado.';
        throw new ApiError(respuesta.status, mensaje, datos?.campos || null);
    }

    return datos;
}

async function leerCuerpo(respuesta) {
    const texto = await respuesta.text();
    if (!texto) return null;
    try {
        return JSON.parse(texto);
    } catch {
        return null;
    }
}

function cerrarSesionExpirada() {
    limpiarSesion();
    const actual = location.pathname.split('/').pop() + location.search;
    location.href = `login.html?expirada=1&next=${encodeURIComponent(actual)}`;
}

// Atajos por verbo HTTP
export const api = {
    get: (ruta, opciones) => apiFetch(ruta, { ...opciones, method: 'GET' }),
    post: (ruta, body, opciones) => apiFetch(ruta, { ...opciones, method: 'POST', body }),
    put: (ruta, body, opciones) => apiFetch(ruta, { ...opciones, method: 'PUT', body }),
    patch: (ruta, body, opciones) => apiFetch(ruta, { ...opciones, method: 'PATCH', body }),
    delete: (ruta, opciones) => apiFetch(ruta, { ...opciones, method: 'DELETE' })
};

/* ---------- Imágenes ---------- */

const IMAGEN_POR_CATEGORIA = {
    TERAPIA: 'img/masaje-sueco.jpg',
    TRATAMIENTOS: 'img/masaje-facial.jpg',
    HIDROTERAPIA: 'img/agua-termal.jpg'
};

/**
 * Devuelve la URL de la imagen de un servicio.
 * Las imágenes subidas desde el panel se sirven en el backend (/uploads).
 */
export function urlImagenServicio(servicio) {
    const imagen = servicio?.urlImagen;
    if (!imagen || imagen === 'default.png') {
        return IMAGEN_POR_CATEGORIA[servicio?.categoria] || 'img/entrada-spa.jpg';
    }
    if (imagen === 'entrada-spa.jpg') return 'img/entrada-spa.jpg';
    return `${SERVER_URL}/uploads/${encodeURIComponent(imagen)}`;
}
