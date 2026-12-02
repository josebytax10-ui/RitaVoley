# RitaVoley – Sistema de reservas de cancha de vóley

Aplicación web que permite consultar la disponibilidad de la cancha, registrar y gestionar reservas, y calcular el importe a pagar según el horario seleccionado.

## Funcionalidades

- Registro, listado, edición y eliminación de reservas (CRUD).
- Consulta de disponibilidad mediante una API REST interna con respuesta JSON.
- Cálculo automático de precios, descuentos y recargos.
- Validación de fechas pasadas y horarios ocupados.
- Cambio de idioma entre español e inglés.
- Interfaz adaptable a dispositivos móviles con Bootstrap y fotografías de la cancha.

## Tecnologías utilizadas

Java 21, Jakarta Faces 4 (JSF), XHTML, Facelets, Bootstrap 5.3.6, JAX-RS, JSON, PostgreSQL, JDBC, Maven y Jetty.

## Arquitectura

El sistema utiliza MVC y el patrón DAO para separar las vistas XHTML, los controladores, la lógica de negocio y el acceso a la base de datos. La internacionalización se implementa mediante Resource Bundles (`.properties`).

## Instalación y ejecución

1. Tener instalado Java 21 y PostgreSQL, y disponer de Maven (se puede utilizar el integrado en IntelliJ IDEA).
2. Crear una base de datos llamada `bd_ritavoley` en PostgreSQL.
3. Ejecutar el contenido de `postgresql.sql` dentro de dicha base de datos.
4. Abrir el proyecto en IntelliJ IDEA y cargar las dependencias del archivo `pom.xml`.
5. En **Settings → Build, Execution, Deployment → Build Tools → Maven → Runner**, configurar las variables de entorno:

   | Variable | Valor |
   | --- | --- |
   | `RITAVOLEY_DB_URL` | `jdbc:postgresql://localhost:5432/bd_ritavoley` |
   | `RITAVOLEY_DB_USER` | `postgres` (o el usuario local) |
   | `RITAVOLEY_DB_PASSWORD` | Contraseña local de PostgreSQL |

6. Desde el panel Maven, ejecutar `clean` y luego `jetty:run`. También se puede ejecutar `mvn clean jetty:run` desde una terminal con Maven y las variables de entorno configuradas.
7. Abrir [http://localhost:8080/RitaVoley/](http://localhost:8080/RitaVoley/) en el navegador.

## API REST

Consulta la disponibilidad y el precio de una reserva mediante una petición GET:

```http
GET /RitaVoley/api/reservas/disponibilidad?fecha=2027-01-04&inicio=8&fin=12
```

La respuesta se devuelve en formato JSON. Utilizar la fecha actual o una fecha futura para realizar la consulta.

## Tarifas y horarios

- S/ 15 por hora.
- 10 % de descuento a partir de tres horas.
- 20 % de recargo los fines de semana.
- Atención de 08:00 a 03:00 del día siguiente.
