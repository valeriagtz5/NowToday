import { api } from '../api.js';
import { haySesion } from '../auth.js';
import { initLayout, mostrarCarga, mostrarError, conCarga, toastAlCargar, escapeHtml, formatearFecha } from '../ui.js';

const idServicio = new URLSearchParams(location.search).get('id');
const fecha = document.getElementById('fecha');
const fechaTexto = document.getElementById('fecha-texto');
const horarios = document.getElementById('horarios');
const errorReserva = document.getElementById('error');
const modal = document.getElementById('modal');
const form = document.getElementById('form-reserva');
let nombreServicio = '';
let horaElegida = '';

initLayout();
iniciar();

function iniciar() {
    if (!idServicio) {
        mostrarError(horarios, 'No se indicó el servicio.');
        return;
    }
    fecha.min = fechaDeHoy();
    fecha.value = fechaDeHoy();
    fecha.addEventListener('change', buscarHorarios);
    document.getElementById('cerrar-modal').addEventListener('click', cerrarModal);
    form.addEventListener('submit', reservar);
    cargarServicio();
    buscarHorarios();
}

async function cargarServicio() {
    try {
        const servicio = await api.get(`/servicios/${encodeURIComponent(idServicio)}`, { auth: false });
        nombreServicio = servicio.nombre;
        document.getElementById('nombre-servicio').textContent = servicio.nombre;
        document.title = `NowToday - ${servicio.nombre}`;
    } catch (error) {
        mostrarAviso(error.message);
    }
}

async function buscarHorarios() {
    ocultarAviso();
    fechaTexto.textContent = fecha.value ? formatearFecha(fecha.value, false) : '';
    if (!fecha.value) {
        horarios.innerHTML = '<p>Elige una fecha para consultar.</p>';
        return;
    }
    mostrarCarga(horarios, 'Buscando horarios...');
    try {
        const datos = await api.get(`/servicios/${encodeURIComponent(idServicio)}/disponibilidad?fecha=${fecha.value}`, { auth: false });
        ponerHorarios(datos.horarios || []);
    } catch (error) {
        mostrarError(horarios, error.message, buscarHorarios);
    }
}

function ponerHorarios(lista) {
    if (!lista.length) {
        horarios.innerHTML = '<p>No hay horarios disponibles para la fecha seleccionada.</p>';
        return;
    }
    horarios.innerHTML = lista.map((hora) => {
        const valor = escapeHtml(hora.slice(0, 5));
        return `<button type="button" class="btn-hora" data-hora="${valor}">${valor}</button>`;
    }).join('');
    horarios.querySelectorAll('[data-hora]').forEach((boton) => {
        boton.addEventListener('click', () => abrirModal(boton.dataset.hora));
    });
}

function abrirModal(hora) {
    horaElegida = hora;
    document.getElementById('resumen-nombre').textContent = nombreServicio;
    document.getElementById('resumen-fecha').textContent = formatearFecha(`${fecha.value}T${hora}:00`);
    modal.hidden = false;
}

function cerrarModal() {
    modal.hidden = true;
    horaElegida = '';
}

async function reservar(evento) {
    evento.preventDefault();
    if (!horaElegida) return;

    // Sin sesión se pide iniciar sesión y se regresa a esta página
    if (!haySesion()) {
        const actual = `reservar.html?id=${encodeURIComponent(idServicio)}`;
        location.href = `login.html?next=${encodeURIComponent(actual)}`;
        return;
    }

    const boton = form.querySelector('button[type="submit"]');
    try {
        await conCarga(boton, () => api.post('/reservas', {
            servicioId: Number(idServicio),
            fechaHora: `${fecha.value}T${horaElegida}:00`,
            notas: document.getElementById('notas').value.trim()
        }), 'Guardando...');
        toastAlCargar('¡Reserva creada!', 'exito');
        location.href = 'mis-reservas.html';
    } catch (error) {
        cerrarModal();
        buscarHorarios();
        mostrarAviso(error.message);
    }
}

function mostrarAviso(texto) {
    errorReserva.textContent = texto;
    errorReserva.hidden = false;
}

function ocultarAviso() {
    errorReserva.hidden = true;
}

function fechaDeHoy() {
    const hoy = new Date();
    hoy.setMinutes(hoy.getMinutes() - hoy.getTimezoneOffset());
    return hoy.toISOString().slice(0, 10);
}
