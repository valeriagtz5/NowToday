import { api, urlImagenServicio } from '../api.js';
import { initLayout, mostrarCarga, mostrarError, formatearPrecio } from '../ui.js';

const id = new URLSearchParams(location.search).get('id');
const estado = document.getElementById('estado');
const detalle = document.getElementById('detalle');

initLayout();
cargarServicio();

async function cargarServicio() {
    if (!id) {
        mostrarError(estado, 'No se indicó el servicio.');
        return;
    }
    mostrarCarga(estado, 'Cargando servicio...');
    try {
        const servicio = await api.get(`/servicios/${encodeURIComponent(id)}`, { auth: false });
        mostrarServicio(servicio);
    } catch (error) {
        mostrarError(estado, error.message, cargarServicio);
    }
}

function mostrarServicio(servicio) {
    document.title = `NowToday - ${servicio.nombre}`;
    document.getElementById('nombre-servicio').textContent = servicio.nombre;

    const imagen = document.getElementById('imagen-servicio');
    imagen.addEventListener('error', () => { imagen.src = 'img/entrada-spa.jpg'; }, { once: true });
    imagen.src = urlImagenServicio(servicio);
    imagen.alt = servicio.nombre;

    document.getElementById('costo-servicio').textContent = `Costo: ${formatearPrecio(servicio.costo)}`;
    document.getElementById('duracion-servicio').textContent = `Duración: ${servicio.duracionMinutos} min`;
    document.getElementById('descripcion-servicio').textContent = servicio.descripcion || '';
    document.getElementById('link-reservar').href = `reservar.html?id=${encodeURIComponent(servicio.id)}`;

    estado.innerHTML = '';
    detalle.hidden = false;
}
