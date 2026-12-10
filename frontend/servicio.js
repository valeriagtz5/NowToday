const id = new URLSearchParams(location.search).get("id");
const estadoServicio = document.getElementById("estado");
const errorServicio = document.getElementById("error");
const detalle = document.getElementById("detalle");

function mostrarServicio(servicio) {
  const texto = document.createElement("div");
  texto.className = "detalle-texto";
  const imagen = document.createElement("img");
  imagen.src = urlImagen(servicio);
  imagen.alt = servicio.nombre;
  const titulo = document.createElement("h1");
  titulo.textContent = servicio.nombre;
  const descripcion = document.createElement("p");
  descripcion.textContent = servicio.descripcion;
  const precio = document.createElement("p");
  precio.textContent = "$" + servicio.costo + " · " + servicio.duracionMinutos + " minutos";
  const reservar = document.createElement("a");
  reservar.href = "reservar.html?id=" + servicio.id;
  reservar.textContent = "Reservar";
  reservar.className = "boton";
  texto.append(titulo, descripcion, precio, reservar);
  detalle.append(imagen, texto);
  detalle.hidden = false;
  estadoServicio.hidden = true;
}

pedirApi("/servicios/" + id, {}, servicio => {
  mostrarServicio(servicio);
}, () => {
  estadoServicio.hidden = true;
  mostrarError(errorServicio, "No se pudo cargar este servicio.");
});
