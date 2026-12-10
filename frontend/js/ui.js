// Utilidades de interfaz compartidas: navegación, avisos, estados y formularios.

import { usuarioActual, logout } from './auth.js';

/* ---------- Layout ---------- */

const ENLACES_PUBLICOS = [
    { href: 'index.html', texto: 'Inicio' },
    { href: 'catalogo.html', texto: 'Catálogo' }
];

const ENLACES_SESION = [
    { href: 'mis-reservas.html', texto: 'Mis reservas' },
    { href: 'perfil.html', texto: 'Perfil' }
];

const ENLACES_INVITADO = [
    { href: 'login.html', texto: 'Iniciar sesión' },
    { href: 'registro.html', texto: 'Registro' }
];

// Dibuja el encabezado y el pie de página. Llamar al inicio de cada página.
export function initLayout() {
    renderHeader();
    renderFooter();
    mostrarToastPendiente();
}

export function renderHeader() {
    const header = document.querySelector('header.header');
    if (!header) return;

    const usuario = usuarioActual();
    const actual = location.pathname.split('/').pop() || 'index.html';
    const enlaces = [...ENLACES_PUBLICOS, ...(usuario ? ENLACES_SESION : ENLACES_INVITADO)];

    const items = enlaces.map(({ href, texto }) => {
        const activo = href === actual ? ' class="activo" aria-current="page"' : '';
        return `<li><a href="${href}"${activo}>${texto}</a></li>`;
    });

    if (usuario) {
        items.push(`<li class="nav-usuario">Hola, ${escapeHtml(primerNombre(usuario.nombre))}</li>`);
        items.push('<li><a href="#" data-accion="logout">Cerrar sesión</a></li>');
    }

    header.innerHTML = `
        <div class="header-content">
            <div class="logo"><a href="index.html">Now<span>Today</span></a></div>
            <nav class="nav">
                <input type="checkbox" id="menu-toggle">
                <label for="menu-toggle" class="menu-button" aria-label="Abrir menú">
                    <span></span><span></span><span></span>
                </label>
                <ul>${items.join('')}</ul>
            </nav>
        </div>`;

    header.querySelector('[data-accion="logout"]')?.addEventListener('click', (e) => {
        e.preventDefault();
        logout();
    });
}

export function renderFooter() {
    const footer = document.querySelector('footer');
    if (!footer) return;
    footer.innerHTML = `
        <div class="logo-pie"><a href="index.html">Now<span>Today</span></a></div>
        <div class="redes">
            <h4>Redes Sociales</h4>
            <ul>
                <li><a href="#" aria-label="Red social 1">Red Social 1</a></li>
                <li><a href="#" aria-label="Red social 2">Red Social 2</a></li>
                <li><a href="#" aria-label="Red social 3">Red Social 3</a></li>
                <li><a href="#" aria-label="Red social 4">Red Social 4</a></li>
            </ul>
        </div>`;
}

/* ---------- Avisos ---------- */

/**
 * Muestra un aviso temporal.
 * @param {string} mensaje Texto del aviso.
 * @param {'exito'|'error'|'aviso'|'info'} tipo Estilo del aviso.
 */
export function toast(mensaje, tipo = 'info', duracion = 3500) {
    let contenedor = document.querySelector('.toast-contenedor');
    if (!contenedor) {
        contenedor = document.createElement('div');
        contenedor.className = 'toast-contenedor';
        contenedor.setAttribute('aria-live', 'polite');
        document.body.appendChild(contenedor);
    }

    const aviso = document.createElement('div');
    aviso.className = `toast toast-${tipo}`;
    aviso.setAttribute('role', tipo === 'error' ? 'alert' : 'status');
    aviso.textContent = mensaje;
    contenedor.appendChild(aviso);

    setTimeout(() => {
        aviso.classList.add('saliendo');
        setTimeout(() => aviso.remove(), 300);
    }, duracion);
}

// Guarda un aviso para mostrarlo en la siguiente página (por ejemplo, después de redirigir)
export function toastAlCargar(mensaje, tipo = 'info') {
    sessionStorage.setItem('nowtoday_toast', JSON.stringify({ mensaje, tipo }));
}

export function mostrarToastPendiente() {
    const pendiente = sessionStorage.getItem('nowtoday_toast');
    if (!pendiente) return;
    sessionStorage.removeItem('nowtoday_toast');
    const { mensaje, tipo } = JSON.parse(pendiente);
    toast(mensaje, tipo);
}

/* ---------- Estados de carga, vacío y error ---------- */

export function mostrarCarga(contenedor, texto = 'Cargando...') {
    contenedor.innerHTML = `
        <div class="estado" role="status">
            <span class="spinner" aria-hidden="true"></span>
            <p>${escapeHtml(texto)}</p>
        </div>`;
}

export function mostrarVacio(contenedor, texto = 'No hay elementos para mostrar.') {
    contenedor.innerHTML = `<div class="estado"><p>${escapeHtml(texto)}</p></div>`;
}

// Si se recibe una función de reintento, se muestra un botón para volver a intentar
export function mostrarError(contenedor, texto = 'Ocurrió un error.', reintentar = null) {
    contenedor.innerHTML = `
        <div class="estado estado-error" role="alert">
            <p>${escapeHtml(texto)}</p>
            ${reintentar ? '<button type="button">Reintentar</button>' : ''}
        </div>`;
    if (reintentar) contenedor.querySelector('button').addEventListener('click', reintentar);
}

/**
 * Deshabilita el botón mientras se ejecuta la acción para evitar dobles envíos.
 * @returns {Promise<any>} El resultado de la acción.
 */
export async function conCarga(boton, accion, textoCarga = 'Procesando...') {
    const textoOriginal = boton.textContent;
    boton.disabled = true;
    boton.setAttribute('aria-busy', 'true');
    boton.textContent = textoCarga;
    try {
        return await accion();
    } finally {
        boton.disabled = false;
        boton.removeAttribute('aria-busy');
        boton.textContent = textoOriginal;
    }
}

/* ---------- Formularios ---------- */

// Muestra un mensaje debajo del campo con el atributo name indicado
export function mostrarErrorCampo(form, nombre, mensaje) {
    const input = form.elements[nombre];
    const error = form.querySelector(`[data-error-de="${nombre}"]`);
    if (input) input.setAttribute('aria-invalid', mensaje ? 'true' : 'false');
    if (error) error.textContent = mensaje || '';
}

// Recibe el objeto "campos" de la API: { campo: mensaje }
export function mostrarErroresCampos(form, campos) {
    Object.entries(campos || {}).forEach(([nombre, mensaje]) => mostrarErrorCampo(form, nombre, mensaje));
}

export function limpiarErroresCampos(form) {
    form.querySelectorAll('[data-error-de]').forEach((el) => {
        mostrarErrorCampo(form, el.dataset.errorDe, '');
    });
}

export function mostrarMensajeForm(form, mensaje, tipo = 'error') {
    const caja = form.querySelector('.form-mensaje');
    if (!caja) return;
    caja.className = `form-mensaje ${tipo}`;
    caja.textContent = mensaje || '';
}

/* ---------- Formato ---------- */

// Escapa texto antes de insertarlo con innerHTML
export function escapeHtml(texto) {
    return String(texto ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
}

export function formatearPrecio(valor) {
    return new Intl.NumberFormat('es-MX', { style: 'currency', currency: 'MXN' }).format(valor ?? 0);
}

// Recibe fechas ISO de la API, por ejemplo '2026-12-01' o '2026-12-01T09:00:00'
export function formatearFecha(fechaIso, conHora = true) {
    // Sin hora, JavaScript la tomaría como UTC y podría mostrar el día anterior
    const fecha = new Date(fechaIso.length === 10 ? `${fechaIso}T00:00:00` : fechaIso);
    const opciones = { day: 'numeric', month: 'long', year: 'numeric' };
    if (conHora) Object.assign(opciones, { hour: '2-digit', minute: '2-digit' });
    return fecha.toLocaleString('es-MX', opciones);
}

function primerNombre(nombre) {
    return (nombre || '').trim().split(/\s+/)[0];
}
