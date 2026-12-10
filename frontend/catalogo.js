const busqueda = document.getElementById("busqueda");
const categoria = document.getElementById("categoria");
const catalogo = document.getElementById("catalogo");
const estado = document.getElementById("estado");
const errorCatalogo = document.getElementById("error");
let servicios = [];
let pausa;

function mostrarServicios() {
  const texto = busqueda.value.toLowerCase().trim();
  const tipo = categoria.value;
  catalogo.textContent = "";
  const tarjetas = document.createElement("div");
  tarjetas.className = "tarjetas";
  let cantidad = 0;

  servicios.forEach(servicio => {
    const coincideTexto = servicio.nombre.toLowerCase().includes(texto);
    const coincideCategoria = tipo === "" || servicio.categoria === tipo;

    if (coincideTexto && coincideCategoria) {
      const tarjeta = document.createElement("article");
      tarjeta.className = "tarjeta";
      const imagen = document.createElement("img");
      imagen.src = urlImagen(servicio);
      imagen.alt = servicio.nombre;
      const titulo = document.createElement("h3");
      titulo.textContent = servicio.nombre;
      const tipo = document.createElement("p");
      tipo.textContent = servicio.categoria;
      const precio = document.createElement("p");
      precio.textContent = "$" + servicio.costo + " · " + servicio.duracionMinutos + " minutos";
      const enlace = document.createElement("a");
      enlace.href = "servicio.html?id=" + servicio.id;
      enlace.textContent = "Ver servicio";
      enlace.className = "boton";
      tarjeta.append(imagen, titulo, tipo, precio, enlace);
      tarjetas.append(tarjeta);
      cantidad++;
    }
  });

  estado.hidden = cantidad > 0;
  if (cantidad === 0) estado.textContent = "No hay servicios para mostrar.";
  if (cantidad > 0) catalogo.append(tarjetas);
}

pedirApi("/servicios", {}, datos => {
  servicios = datos;
  estado.textContent = "";
  mostrarServicios();
}, () => {
  mostrarError(errorCatalogo, "No se pudieron cargar los servicios.");
});

busqueda.addEventListener("input", () => {
  clearTimeout(pausa);
  pausa = setTimeout(mostrarServicios, 300);
});
categoria.addEventListener("change", mostrarServicios);
