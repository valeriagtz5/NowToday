import { api, urlImagenServicio } from '../api.js';
import { usuarioActual } from '../auth.js';
import {
    initLayout, mostrarCarga, mostrarVacio, mostrarError, escapeHtml, formatearPrecio
} from '../ui.js';

const CANTIDAD_DESTACADOS = 3;

initLayout();
personalizarBanner();
cargarDestacados();

function personalizarBanner() {
    const banner = document.getElementById('banner-texto');
    if (usuarioActual()) {
        banner.innerHTML = '<a href="catalogo.html">Agenda tu próxima cita hoy.</a>';
    } else {
        banner.innerHTML = '<a href="registro.html">Crea tu cuenta</a> y agenda tu cita hoy.';
    }
}

async function cargarDestacados() {
    const contenedor = document.getElementById('servicios-destacados');
    mostrarCarga(contenedor, 'Cargando servicios...');

    try {
        const servicios = await api.get('/servicios', { auth: false });
        if (!servicios.length) {
            mostrarVacio(contenedor, 'Pronto tendremos servicios disponibles.');
            return;
        }
        contenedor.innerHTML = servicios.slice(0, CANTIDAD_DESTACADOS).map(crearTarjeta).join('');
        // Imagen de respaldo si la imagen del servicio no existe
        contenedor.querySelectorAll('img').forEach((img) => {
            img.addEventListener('error', () => { img.src = 'img/entrada-spa.jpg'; }, { once: true });
        });
    } catch (error) {
        mostrarError(contenedor, error.message, cargarDestacados);
    }
}

function crearTarjeta(servicio) {
    const nombre = escapeHtml(servicio.nombre);
    return `
        <article class="card-servicio">
            <img src="${urlImagenServicio(servicio)}" loading="lazy" width="306" height="210" alt="${nombre}">
            <h3><a href="servicio.html?id=${encodeURIComponent(servicio.id)}">${nombre}</a></h3>
            <p>${formatearPrecio(servicio.costo)} · ${escapeHtml(servicio.duracionMinutos)} min</p>
        </article>`;
}
