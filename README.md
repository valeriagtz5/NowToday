# NowToday

NowToday es una aplicación para consultar servicios de spa y hacer reservaciones.

## Requisitos

- Java 21
- MySQL
- Postman, para probar la API

## Configurar MySQL

Inicia MySQL y revisa `src/main/resources/application.properties`. Ahí puedes cambiar el usuario y la contraseña de MySQL para que coincidan con tu computadora. La aplicación usa la base `nowtodaydb` y puede crearla al iniciar si el usuario tiene permiso.

## Ejecutar

Abre una terminal en la carpeta del proyecto y ejecuta:

```bash
./mvnw spring-boot:run
```

La aplicación estará disponible en `http://localhost:8080`. Al iniciar, crea los usuarios, servicios y una reserva de ejemplo si todavía no existen.

## Credenciales de prueba

| Usuario | Correo | Contraseña |
| --- | --- | --- |
| Cliente | `cliente@nowtoday.test` | `Cliente123` |
| Administrador | `admin@nowtoday.test` | `Admin123` |

Las contraseñas se guardan cifradas con BCrypt.

## Funciones del usuario

- Consultar el catálogo y sus servicios.
- Crear una reserva después de consultar los horarios disponibles.
- Ver las reservas propias y filtrarlas por estado.
- Confirmar o cancelar una reserva pendiente que todavía no haya pasado.
- Consultar y actualizar los datos del perfil.
- Cambiar la contraseña desde el perfil.

Las páginas de `mis-reservas.html` y `perfil.html` usan los endpoints REST protegidos con JWT. Para probarlas desde el navegador inicia primero la aplicación y abre `frontend/index.html` desde un servidor web local.

## Probar con Postman

1. Inicia la aplicación.
2. En Postman, selecciona **Import** y abre `postman/NowToday.postman_collection.json`.
3. En **Catálogo**, ejecuta **Listar servicios** y mira el ID del servicio que quieres usar.
4. Abre las variables de la colección y escribe ese número en `servicioId`. Escribe una fecha futura en `fecha` con el formato `AAAA-MM-DD`.
5. Ejecuta **Ver disponibilidad**. Usa una de las horas que aparezca en la respuesta y escribe la fecha y hora juntas en `fechaHora`, por ejemplo `2026-12-01T09:00:00`.
6. En **Auth**, ejecuta **Login**. El pequeño script de esa solicitud guarda el token automáticamente en la variable `token`.
7. Ya puedes ejecutar **Mi perfil** y las solicitudes de **Reservas**. Para crear una reserva, usa la misma fecha y hora que consultaste. Para cancelarla, cambia `reservaId` por el ID que aparece en la respuesta de crear o listar reservas.

La dirección base ya está configurada como `http://localhost:8080`. `{{baseUrl}}`, `{{token}}` y las demás palabras entre llaves son variables de Postman. No necesitas escribir código para usar la colección; solo el inicio de sesión tiene un script corto para guardar el token.

## Tecnologías

Java 21, Spring Boot, Spring MVC, Thymeleaf, Spring Data JPA, MySQL, JWT, BCrypt y Jakarta Bean Validation.
