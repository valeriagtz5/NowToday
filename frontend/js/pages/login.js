import { login, redirigirSiHaySesion, destinoDespuesDeLogin } from '../auth.js';
import {
    initLayout, conCarga, toastAlCargar,
    mostrarErrorCampo, mostrarErroresCampos, limpiarErroresCampos, mostrarMensajeForm
} from '../ui.js';
import { validarCorreo, validarRequerido } from '../validaciones.js';

if (!redirigirSiHaySesion()) {
    initLayout();
    iniciar();
}

function iniciar() {
    const form = document.getElementById('form-login');
    const params = new URLSearchParams(location.search);

    if (params.has('expirada')) {
        mostrarMensajeForm(form, 'Tu sesión expiró. Inicia sesión de nuevo.', 'info');
    } else if (params.has('next')) {
        mostrarMensajeForm(form, 'Inicia sesión para continuar.', 'info');
    }

    // Conserva la página de destino si el usuario decide registrarse
    if (params.has('next')) {
        document.getElementById('link-registro').href = `registro.html?next=${encodeURIComponent(params.get('next'))}`;
    }

    const reglas = {
        correo: validarCorreo,
        password: (v) => validarRequerido(v, 'Ingresa tu contraseña.')
    };

    // Valida cada campo al salir de él
    Object.keys(reglas).forEach((nombre) => {
        form.elements[nombre].addEventListener('blur', (e) => {
            mostrarErrorCampo(form, nombre, reglas[nombre](e.target.value));
        });
    });

    form.addEventListener('submit', async (e) => {
        e.preventDefault();
        limpiarErroresCampos(form);
        mostrarMensajeForm(form, '');

        let valido = true;
        for (const [nombre, regla] of Object.entries(reglas)) {
            const error = regla(form.elements[nombre].value);
            if (error) {
                mostrarErrorCampo(form, nombre, error);
                valido = false;
            }
        }
        if (!valido) return;

        const boton = form.querySelector('button[type="submit"]');
        try {
            const usuario = await conCarga(boton, () =>
                login(form.elements.correo.value.trim(), form.elements.password.value), 'Ingresando...');
            toastAlCargar(`Bienvenido, ${usuario.nombre}.`, 'exito');
            location.href = destinoDespuesDeLogin();
        } catch (error) {
            mostrarErroresCampos(form, error.campos);
            mostrarMensajeForm(form, error.status === 401 ? 'Correo o contraseña incorrectos.' : error.message);
            form.elements.password.value = '';
        }
    });
}
