import { api, urlImagenServicio } from '../api.js';
import { usuarioActual } from '../auth.js';
import { initLayout, mostrarCarga, mostrarVacio, mostrarError, escapeHtml, formatearPrecio } from '../ui.js';

const CATEGORIAS = {
    TERAPIA: 'Terapia corporal',
    TRATAMIENTOS: 'Tratamientos faciales',
    HIDROTERAPIA: 'Hidroterapias'
};

const busqueda = document.getElementById('busqueda');
const categoria = document.getElementById('categoria');
const contenedor = document.getElementById('catalogo');
let servicios = [];
let pausa;

initLayout();
cargarServicios();

busqueda.addEventListener('input', () => {
    clearTimeout(pausa);
    pausa = setTimeout(mostrarServicios, 300);
});
categoria.addEventListener('change', mostrarServicios);

async function cargarServicios() {
    mostrarCarga(contenedor, 'Cargando servicios...');
    try {
        servicios = await api.get('/servicios', { auth: false });
        mostrarServicios();
    } catch (error) {
        mostrarError(contenedor, error.message, cargarServicios);
    }
}

function mostrarServicios() {
    const texto = busqueda.value.toLowerCase().trim();
    const tipo = categoria.value;
    const visibles = servicios.filter((s) =>
        s.nombre.toLowerCase().includes(texto) && (tipo === '' || s.categoria === tipo));

    if (!visibles.length) {
        mostrarVacio(contenedor, 'No hay servicios para mostrar.');
        return;
    }

    // Agrupa por categoría en el mismo orden que el panel
    contenedor.innerHTML = Object.keys(CATEGORIAS)
        .map((clave) => [clave, visibles.filter((s) => s.categoria === clave)])
        .filter(([, lista]) => lista.length)
        .map(([clave, lista]) => `
            <section class="catalogo-categoria">
                <h2>${CATEGORIAS[clave]}</h2>
                <div class="grid-consulta-servicio">${lista.map(crearTarjeta).join('')}</div>
            </section>`)
        .join('');

    contenedor.querySelectorAll('img').forEach((img) => {
        img.addEventListener('error', () => { img.src = 'img/entrada-spa.jpg'; }, { once: true });
    });
}

function crearTarjeta(servicio) {
    const nombre = escapeHtml(servicio.nombre);
    const detalle = `servicio.html?id=${encodeURIComponent(servicio.id)}`;
    const enlace = usuarioActual()
        ? `<a href="${detalle}">Consultar</a>`
        : `<a href="login.html?next=${encodeURIComponent(detalle)}">Reservar</a>`;
    return `
        <article class="tarjeta-servicio">
            <div class="card-img">
                <img src="${urlImagenServicio(servicio)}" alt="${nombre}" loading="lazy">
            </div>
            <div class="tarjeta-contenido">
                <h3>${nombre}</h3>
                <p class="servicio-precio">${formatearPrecio(servicio.costo)}</p>
                <p class="servicio-duracion">${escapeHtml(servicio.duracionMinutos)} min.</p>
                <div class="servicio-acciones">${enlace}</div>
            </div>
        </article>`;
}
