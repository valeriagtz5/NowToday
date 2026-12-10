// Reglas de validación del lado del cliente. Cada función devuelve un mensaje de error o '' si es válido.

const REGEX_CORREO = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

export function validarRequerido(valor, mensaje = 'Este campo es obligatorio.') {
    return valor.trim() ? '' : mensaje;
}

export function validarCorreo(valor) {
    if (!valor.trim()) return 'Ingresa tu correo.';
    return REGEX_CORREO.test(valor.trim()) ? '' : 'Ingresa un correo válido, por ejemplo nombre@correo.com.';
}

export function validarPassword(valor) {
    if (!valor) return 'Ingresa una contraseña.';
    return valor.length >= 6 ? '' : 'La contraseña debe tener al menos 6 caracteres.';
}

export function validarTelefono(valor) {
    if (!valor.trim()) return 'Ingresa tu teléfono.';
    return /^\d{10}$/.test(valor.trim()) ? '' : 'El teléfono debe tener 10 dígitos.';
}

export function validarNombre(valor) {
    const nombre = valor.trim();
    if (!nombre) return 'Ingresa tu nombre.';
    return nombre.length >= 3 ? '' : 'El nombre debe tener al menos 3 caracteres.';
}
