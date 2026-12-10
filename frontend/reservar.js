const idServicio = new URLSearchParams(location.search).get("id");
const fecha = document.getElementById("fecha");
const horarios = document.getElementById("horarios");
const confirmar = document.getElementById("confirmar");
const errorReserva = document.getElementById("error");
const aviso = document.getElementById("aviso");
let horaElegida = "";

function fechaDeHoy() {
  const hoy = new Date();
  hoy.setMinutes(hoy.getMinutes() - hoy.getTimezoneOffset());
  return hoy.toISOString().slice(0, 10);
}

function ponerHorarios(datos) {
  horarios.textContent = "";
  if (datos.horarios.length === 0) {
    horarios.textContent = "No hay horarios disponibles ese día.";
    return;
  }

  datos.horarios.forEach(hora => {
    const boton = document.createElement("button");
    boton.type = "button";
    boton.textContent = hora.slice(0, 5);
    boton.className = "hora";
    boton.addEventListener("click", () => {
      horaElegida = hora.slice(0, 5);
      confirmar.disabled = false;
      horarios.querySelectorAll("button").forEach(b => b.className = "hora");
      boton.className = "hora seleccionada";
    });
    horarios.append(boton);
  });
}

function buscarHorarios() {
  horaElegida = "";
  confirmar.disabled = true;
  horarios.textContent = "Buscando horarios...";
  pedirApi("/servicios/" + idServicio + "/disponibilidad?fecha=" + fecha.value, {}, datos => {
    ponerHorarios(datos);
  }, () => {
    mostrarError(errorReserva, "No se pudieron buscar horarios.");
  });
}

fecha.min = fechaDeHoy();
fecha.value = fechaDeHoy();
fecha.addEventListener("change", buscarHorarios);
buscarHorarios();

document.getElementById("form-reserva").addEventListener("submit", evento => {
  evento.preventDefault();
  if (horaElegida === "") return;
  if (!localStorage.getItem("token")) {
    location.href = "login.html";
    return;
  }

  confirmar.disabled = true;
  confirmar.textContent = "Guardando...";
  const fechaHora = fecha.value + "T" + horaElegida + ":00";
  const datos = JSON.stringify({
    servicioId: Number(idServicio),
    fechaHora: fechaHora,
    notas: document.getElementById("notas").value
  });

  pedirApi("/reservas", { metodo: "POST", datos: datos }, () => {
    aviso.textContent = "¡Reserva creada!";
    aviso.hidden = false;
    horarios.textContent = "";
    confirmar.textContent = "Reserva confirmada";
  }, () => {
    confirmar.textContent = "Confirmar reserva";
    mostrarError(errorReserva, "Ese horario ya no está disponible. Elige otro.");
    buscarHorarios();
  });
});
