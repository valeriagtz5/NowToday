import { registrar, redirigirSiHaySesion, destinoDespuesDeLogin } from '../auth.js';
import {
    initLayout, conCarga, toastAlCargar,
    mostrarErrorCampo, mostrarErroresCampos, limpiarErroresCampos, mostrarMensajeForm
} from '../ui.js';
import { validarNombre, validarCorreo, validarTelefono, validarPassword } from '../validaciones.js';

if (!redirigirSiHaySesion()) {
    initLayout();
    iniciar();
}

function iniciar() {
    const form = document.getElementById('form-registro');
    const next = new URLSearchParams(location.search).get('next');
    if (next) {
        document.getElementById('link-login').href = `login.html?next=${encodeURIComponent(next)}`;
    }

    const reglas = {
        nombre: validarNombre,
        correo: validarCorreo,
        telefono: validarTelefono,
        password: validarPassword,
        confirmar: (valor) => {
            if (!valor) return 'Confirma tu contraseña.';
            return valor === form.elements.password.value ? '' : 'Las contraseñas no coinciden.';
        }
    };

    Object.keys(reglas).forEach((nombre) => {
        form.elements[nombre].addEventListener('blur', (e) => {
            mostrarErrorCampo(form, nombre, reglas[nombre](e.target.value));
        });
    });

    // Solo permite números en el teléfono
    form.elements.telefono.addEventListener('input', (e) => {
        e.target.value = e.target.value.replace(/\D/g, '').slice(0, 10);
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        limpiarErroresCampos(form);
        mostrarMensajeForm(form, '');

        let primerInvalido = null;
        for (const [nombre, regla] of Object.entries(reglas)) {
            const error = regla(form.elements[nombre].value);
            if (error) {
                mostrarErrorCampo(form, nombre, error);
                primerInvalido ??= form.elements[nombre];
            }
        }
        if (primerInvalido) {
            primerInvalido.focus();
            return;
        }

        const datos = {
            nombre: form.elements.nombre.value.trim(),
            correo: form.elements.correo.value.trim(),
            telefono: form.elements.telefono.value.trim(),
            password: form.elements.password.value
        };

        const boton = form.querySelector('button[type="submit"]');
        try {
            const usuario = await conCarga(boton, () => registrar(datos), 'Creando cuenta...');
            toastAlCargar(`Cuenta creada. Bienvenido, ${usuario.nombre}.`, 'exito');
            location.href = destinoDespuesDeLogin();
        } catch (error) {
            mostrarErroresCampos(form, error.campos);
            if (error.status === 409) {
                mostrarErrorCampo(form, 'correo', error.message);
            } else {
                mostrarMensajeForm(form, error.message);
            }
        }
    });
}
