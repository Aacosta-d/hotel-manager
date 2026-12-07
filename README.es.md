# Hotel Manager

[English](README.md) · **Español**

[![CI](https://github.com/Aacosta-d/Gestor-de-habitaciones/actions/workflows/ci.yml/badge.svg)](https://github.com/Aacosta-d/Gestor-de-habitaciones/actions/workflows/ci.yml)

Aplicación de escritorio para administrar un hotel pequeño: habitaciones, huéspedes, reservaciones y llegadas. Hecha con **Java 21, Swing, JDBC y MySQL**, con interfaz en español e inglés.

![Recepción con el estado de cada habitación](docs/today-es.png)

## Qué hace

| Rol | Puede |
|---|---|
| **Huésped** | Registrarse, buscar habitaciones libres por fecha, reservar una o varias y cancelar reservaciones pendientes |
| **Recepcionista** | Ver el estado de las habitaciones en cualquier fecha, registrar las llegadas de hoy, administrar huéspedes y reservar por ellos |
| **Administrador** | Todo lo anterior, más habitaciones, tipos, mantenimiento y cuentas del personal |

## Capturas

| Inicio de sesión | Reservar |
|---|---|
| ![Inicio de sesión](docs/login-es.png) | ![Reservar](docs/booking-es.png) |
| **Reservaciones** | **Administración de habitaciones** |
| ![Reservaciones](docs/reservations-es.png) | ![Administración de habitaciones](docs/rooms-es.png) |

## Cómo ejecutarla

Necesitas Java 21, Maven y Docker.

```bash
docker compose up -d --wait
mvn compile exec:java
```

Cuentas de demostración, todas con la contraseña `demo1234`: `admin@hotel.test`, `desk@hotel.test` y `guest@hotel.test`.

Para usar otra base de datos, carga `db/01-schema.sql` y define `HOTEL_DB_URL`, `HOTEL_DB_USER` y `HOTEL_DB_PASSWORD`.

## Lo más interesante

- **Una habitación no se puede reservar dos veces.** [`ReservationService.book`](src/main/java/com/aacosta/hotel/service/ReservationService.java) bloquea las habitaciones y vuelve a revisar la disponibilidad dentro de una transacción. Una prueba lanza 8 reservaciones a la misma habitación y solo una gana; sin el bloqueo, en una corrida la obtuvieron 6.
- **La disponibilidad se calcula, no se guarda.** Sale de las reservaciones y el mantenimiento, así que no hay una segunda copia que sincronizar. El día de salida queda libre para el siguiente huésped.
- **Las contraseñas se guardan como hashes de BCrypt** y todas las consultas usan parámetros.
- **La ventana no se congela.** El trabajo con la base de datos corre en segundo plano con `SwingWorker`.

```
ui       pantallas Swing, sin SQL
service  reglas de negocio y consultas
model    records inmutables
db       conexiones y transacciones
```

## Pruebas

```bash
HOTEL_IT=true mvn verify
```

12 pruebas cubren precios, fechas, traducciones y los flujos de reservación, llegada, mantenimiento y cuentas contra un MySQL real. Sin `HOTEL_IT` se omiten las de base de datos. Agregan sus propios registros; usa `docker compose down -v` para recuperar los datos de demostración.

## Límites

La aplicación se conecta directo a MySQL, así que los roles los aplica la interfaz y no la base de datos. Sirve para una red local de confianza; para abrirla a internet haría falta una API en medio.

## Historia

Primera versión en 2025. En diciembre de 2026 se reestructuró por capas, con interfaz nueva, esquema versionado, pruebas y traducción al español.
