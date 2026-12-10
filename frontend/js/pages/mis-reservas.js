import { api, urlImagenServicio } from '../api.js';
import { requireAuth } from '../auth.js';
import {
    initLayout, mostrarCarga, mostrarVacio, mostrarError,
    escapeHtml, formatearPrecio, formatearFecha, conCarga, toast
} from '../ui.js';

if (requireAuth()) {
    initLayout();
    iniciar();
}

let reservas = [];
let filtroActual = 'TODAS';

function iniciar() {
    document.querySelectorAll('[data-filtro]').forEach((boton) => {
        boton.addEventListener('click', () => {
            filtroActual = boton.dataset.filtro;
            document.querySelectorAll('[data-filtro]').forEach((item) => item.classList.remove('activo'));
            boton.classList.add('activo');
            renderizar();
        });
    });
    cargarReservas();
}

async function cargarReservas() {
    const contenedor = document.getElementById('lista-reservas');
    mostrarCarga(contenedor, 'Cargando reservas...');
    try {
        reservas = await api.get('/reservas');
        renderizar();
    } catch (error) {
        mostrarError(contenedor, error.message, cargarReservas);
    }
}

function renderizar() {
    const contenedor = document.getElementById('lista-reservas');
    const visibles = filtroActual === 'TODAS'
        ? reservas
        : reservas.filter((reserva) => reserva.estado === filtroActual);

    if (!visibles.length) {
        mostrarVacio(contenedor, 'No tienes reservas con ese estado.');
        return;
    }

    contenedor.innerHTML = visibles.map(crearTarjeta).join('');
    contenedor.querySelectorAll('[data-confirmar], [data-cancelar]').forEach((boton) => {
        boton.addEventListener('click', () => cambiarEstado(boton));
    });
}

function crearTarjeta(reserva) {
    const estado = reserva.estado;
    const pasada = new Date(reserva.fechaHora).getTime() <= Date.now();
    const modificable = !pasada && estado !== 'CANCELADA' && estado !== 'COMPLETADA';

    return `
        <article class="card-reservacion">
            <div class="card-reservacion-img">
                <img src="${urlImagenServicio({ urlImagen: reserva.urlImagen, categoria: reserva.categoria })}"
                     alt="${escapeHtml(reserva.servicioNombre)}" loading="lazy">
            </div>
            <div class="card-reservacion-info">
                <h3>${escapeHtml(reserva.servicioNombre)}</h3>
                <div class="info-fila">
                    <span class="label">Fecha y hora:</span>
                    <span class="valor">${escapeHtml(formatearFecha(reserva.fechaHora))}</span>
                </div>
                <div class="info-fila">
                    <span class="label">Costo:</span>
                    <span class="valor">${formatearPrecio(reserva.costo)}</span>
                </div>
                <div class="info-fila">
                    <span class="label">Estado:</span>
                    <span class="estado-reserva estado-${estado}">${estado}</span>
                </div>
                ${reserva.notas ? `<p>${escapeHtml(reserva.notas)}</p>` : ''}
                <p class="nota-cancelacion">Favor de cancelar cita con un día de anticipación por lo menos.</p>
            </div>
            <div class="card-reservacion-acciones">
                ${estado === 'PENDIENTE'
                    ? `<button class="btn-confirmar-reserva" type="button" data-confirmar="${reserva.id}" ${modificable ? '' : 'disabled'}>Confirmar</button>`
                    : ''}
                ${estado !== 'CANCELADA' && estado !== 'COMPLETADA'
                    ? `<button class="btn-cancelar-reserva" type="button" data-cancelar="${reserva.id}" ${modificable ? '' : 'disabled'}>Cancelar</button>`
                    : ''}
            </div>
        </article>`;
}

async function cambiarEstado(boton) {
    const id = boton.dataset.confirmar || boton.dataset.cancelar;
    const estado = boton.dataset.confirmar ? 'CONFIRMADA' : 'CANCELADA';
    const accion = () => api.patch(`/reservas/${id}`, { estado });

    try {
        const actualizada = await conCarga(
            boton,
            accion,
            estado === 'CONFIRMADA' ? 'Confirmando...' : 'Cancelando...'
        );
        reservas = reservas.map((reserva) => reserva.id === actualizada.id ? actualizada : reserva);
        renderizar();
        toast(estado === 'CONFIRMADA' ? 'Reserva confirmada.' : 'Reserva cancelada.', 'exito');
    } catch (error) {
        toast(error.message, 'error');
    }
}
