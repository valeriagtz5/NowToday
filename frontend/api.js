const API = "http://localhost:8080/api";

function pedirApi(ruta, opciones, listo, fallo) {
  const token = localStorage.getItem("token");
  const encabezados = { "Content-Type": "application/json" };

  if (token) {
    encabezados.Authorization = "Bearer " + token;
  }

  fetch(API + ruta, {
    method: opciones.metodo || "GET",
    headers: encabezados,
    body: opciones.datos
  })
    .then(respuesta => {
      if (!respuesta.ok) throw new Error("No se pudo completar la solicitud.");
      return respuesta.json();
    })
    .then(datos => listo(datos))
    .catch(error => fallo(error));
}

function mostrarError(elemento, texto) {
  elemento.textContent = texto;
  elemento.hidden = false;
}

function urlImagen(servicio) {
  if (servicio.urlImagen === "entrada-spa.jpg") {
    return "http://localhost:8080/imgs/entrada-spa.jpg";
  }
  if (servicio.urlImagen) {
    return "http://localhost:8080/uploads/" + servicio.urlImagen;
  }
  return "http://localhost:8080/imgs/masaje-sueco.jpg";
}
