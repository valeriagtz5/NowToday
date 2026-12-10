import api from '../api.js';
import actualizarUsuario from '../api.js';
import requireAuth from '../auth.js';
import initLayout from '../ui.js';
import mostrarCarga from '../ui.js';
import mostrarErroresCampos from '../ui.js';
import limpiarErroresCampos from '../ui.js';
import mostrarMensajeForm from '../ui.js';
import mostrarCarga from '../ui.js';
import conCarga from '../ui.js';
import toast from '../ui.js';
import validarNombre from '../validaciones.js';
import validarTelefono from '../validaciones.js';
import validarPassword from '../validaciones.js';

if (requireAuth()) {
    initLayout();
    iniciar();
}

function iniciar() {
    cargarPerfil();
    configurarPerfil();
    configurarPassword();
}

async function cargarPerfil() {
    const metricas = document.getElementById('metricas-perfil');
    mostrarCarga(metricas, 'Cargando perfil...');
    try {
        const [perfil, reservas] = await Promise.all([
            api.get('/usuarios/me'),
            api.get('/reservas')
        ]);
        mostrarPerfil(perfil);
        mostrarMetricas(reservas);
        actualizarUsuario(perfil);
        initLayout();
    } catch (error) {
        metricas.innerHTML = '';
        toast(error.message, 'error');
    }
}

function mostrarPerfil(perfil) {
    document.getElementById('nombre').value = perfil.nombre || '';
    document.getElementById('correo').value = perfil.email || '';
    document.getElementById('telefono').value = perfil.telefono || '';
}

function mostrarMetricas(reservas) {
    const contenedor = document.getElementById('metricas-perfil');
    const total = reservas.length;
    const activas = reservas.filter((r) => r.estado === 'PENDIENTE' || r.estado === 'CONFIRMADA').length;
    const canceladas = reservas.filter((r) => r.estado === 'CANCELADA').length;
    contenedor.innerHTML = `
        <div><strong>${total}</strong><span>Total</span></div>
        <div><strong>${activas}</strong><span>Activas</span></div>
        <div><strong>${canceladas}</strong><span>Canceladas</span></div>`;
}

function configurarPerfil() {
    const form = document.getElementById('form-perfil');
    form.elements.nombre.addEventListener('blur', (e) =>
        mostrarError(form, 'nombre', validarNombre(e.target.value)));
    form.elements.telefono.addEventListener('blur', (e) =>
        mostrarError(form, 'telefono', validarTelefono(e.target.value)));

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        limpiarErroresCampos(form);
        mostrarMensajeForm(form, '');

        const nombreError = validarNombre(form.elements.nombre.value);
        const telefonoError = validarTelefono(form.elements.telefono.value);
        if (nombreError) mostrarError(form, 'nombre', nombreError);
        if (telefonoError) mostrarError(form, 'telefono', telefonoError);
        if (nombreError || telefonoError) return;

        const boton = form.querySelector('button[type="submit"]');
        try {
            const perfil = await conCarga(boton, () => api.patch('/usuarios/me', {
                nombre: form.elements.nombre.value.trim(),
                telefono: form.elements.telefono.value.trim()
            }), 'Guardando...');
            mostrarPerfil(perfil);
            actualizarUsuario(perfil);
            initLayout();
            mostrarMensajeForm(form, 'Datos personales actualizados.', 'exito');
        } catch (error) {
            mostrarErroresCampos(form, error.campos);
            mostrarMensajeForm(form, error.message);
        }
    });
}

function configurarPassword() {
    const form = document.getElementById('form-password');
    form.elements.contraseniaActual.addEventListener('blur', (e) =>
        mostrarError(form, 'contraseniaActual', e.target.value ? '' : 'Ingresa tu contraseña actual.'));
    form.elements.contraseniaNueva.addEventListener('blur', (e) =>
        mostrarError(form, 'contraseniaNueva', validarPassword(e.target.value)));

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        limpiarErroresCampos(form);
        mostrarMensajeForm(form, '');

        const actual = form.elements.contraseniaActual.value;
        const nueva = form.elements.contraseniaNueva.value;
        if (!actual) mostrarError(form, 'contraseniaActual', 'Ingresa tu contraseña actual.');
        if (!nueva) mostrarError(form, 'contraseniaNueva', 'Ingresa una contraseña nueva.');
        else if (validarPassword(nueva)) mostrarError(form, 'contraseniaNueva', validarPassword(nueva));
        if (!actual || !nueva || validarPassword(nueva)) return;

        const boton = form.querySelector('button[type="submit"]');
        try {
            await conCarga(boton, () => api.patch('/usuarios/me/password', {
                contraseniaActual: actual,
                contraseniaNueva: nueva
            }), 'Actualizando...');
            form.reset();
            mostrarMensajeForm(form, 'Contraseña actualizada.', 'exito');
            toast('Contraseña actualizada.', 'exito');
        } catch (error) {
            mostrarErroresCampos(form, error.campos);
            mostrarMensajeForm(form, error.message);
        }
    });
}

function mostrarError(form, nombre, mensaje) {
    const input = form.elements[nombre];
    const error = form.querySelector(`[data-error-de="${nombre}"]`);
    if (input) input.setAttribute('aria-invalid', mensaje ? 'true' : 'false');
    if (error) error.textContent = mensaje || '';
}
