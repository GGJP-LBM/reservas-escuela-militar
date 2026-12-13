# reservas-ms

Microservicio de reservas de recintos deportivos, desarrollado en Spring Boot (Kotlin). Es el backend de la app Android [reservas-escuela-militar](https://github.com/GGJP-LBM/reservas-escuela-militar).

## Integrantes
- Martín Valdés (@MaValdesN): lógica de reservas (CRUD, validaciones, aprobación y rechazo) y pruebas unitarias
- Bastián Henriquez
- Luis Romero

## Tecnologías
Kotlin, Spring Boot 4.2, Spring Data JPA, H2, JUnit 5, MockK, Gradle (Kotlin DSL), JDK 17.

## Funcionalidades
- CRUD de **recintos** (con validación de nombre, tipo y capacidad, y nombre único).
- CRUD de **reservas**, con consulta de las reservas de un usuario.
- Aprobación y rechazo de reservas (solo si están `PENDIENTE`).
- Validación de recinto existente, capacidad, bloque horario, fecha y choque de horario.
- Carga inicial de 9 recintos al primer arranque.
- Respuestas de error uniformes con `status` y `message`.

## Modelos

### `Recinto`
```json
{
  "id": 1,
  "nombre": "Estadio",
  "tipo": "Fútbol y atletismo",
  "capacidad": 200
}
```

### `Reserva`
```json
{
  "id": 1,
  "usuarioId": 1,
  "recintoId": 1,
  "recintoNombre": "Estadio",
  "fecha": "15/12/2026",
  "bloque": "08:00 - 10:00",
  "motivo": "Taller de liderazgo",
  "personas": 20,
  "estado": "PENDIENTE",
  "usuarioNombre": "Alumno de Prueba",
  "rolUsuario": "ALUMNO"
}
```
- `fecha` en formato `dd/MM/yyyy`.
- `estado`: `PENDIENTE`, `APROBADA` o `RECHAZADA`. Al crear siempre queda `PENDIENTE`.
- `usuarioNombre` y `rolUsuario`: quién pidió la reserva. Son opcionales (las reservas antiguas no los tienen). Roles válidos: `ADMINISTRADOR`, `ENCARGADO_RAMA`, `ALUMNO` (máximo 20 personas) y `EXTERNO` (máximo 10 personas).
- Bloques válidos: `08:00 - 10:00`, `10:00 - 12:00`, `12:00 - 14:00`, `14:00 - 16:00`, `16:00 - 18:00`.

## Endpoints
URL base local: `http://localhost:8080` (desde el emulador Android: `http://10.0.2.2:8080/`).

### Recintos (`/api/recintos`)
| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/recintos` | Listar recintos | 200 |
| GET | `/api/recintos/{id}` | Consultar un recinto | 200 / 404 |
| POST | `/api/recintos` | Crear recinto | 201 / 400 / 409 |
| PUT | `/api/recintos/{id}` | Modificar recinto | 200 / 400 / 404 / 409 |
| DELETE | `/api/recintos/{id}` | Eliminar recinto | 204 / 404 |

### Reservas (`/api/reservas`)
| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/reservas` | Listar reservas | 200 |
| GET | `/api/reservas/{id}` | Consultar una reserva | 200 / 404 |
| GET | `/api/reservas/usuario/{usuarioId}` | Reservas de un usuario | 200 |
| POST | `/api/reservas` | Crear reserva (queda `PENDIENTE`) | 201 / 400 / 404 / 409 |
| PUT | `/api/reservas/{id}` | Modificar reserva | 200 / 400 / 404 / 409 |
| DELETE | `/api/reservas/{id}` | Eliminar reserva | 204 / 404 |
| PATCH | `/api/reservas/{id}/aprobar` | Aprobar reserva | 200 / 400 / 404 / 409 |
| PATCH | `/api/reservas/{id}/rechazar` | Rechazar reserva | 200 / 404 / 409 |

## Validaciones y errores
Formato de error: `{"status": 400, "message": "..."}`

### Recintos
| HTTP | Caso |
|---|---|
| 400 | Nombre o tipo vacío, o capacidad menor o igual a 0 |
| 404 | Recinto inexistente |
| 409 | Ya existe un recinto con ese nombre (sin distinguir mayúsculas) |

### Reservas
| HTTP | Caso |
|---|---|
| 400 | Personas menor o igual a 0, o más que la capacidad del recinto |
| 400 | Bloque horario no válido |
| 400 | Fecha mal formada (se exige `dd/MM/yyyy` estricto) o fecha pasada |
| 404 | Reserva inexistente |
| 404 | Recinto inexistente al crear o modificar |
| 409 | Choque con una reserva `APROBADA` (mismo recinto, fecha y bloque) |
| 409 | Aprobar o rechazar una reserva que no está `PENDIENTE` |
| 409 | Modificar una reserva que no está `PENDIENTE` |
| 400 | Rol no válido, o más personas que el máximo del rol (alumno 20, externo 10) |

Al aprobar se vuelve a validar el horario, así que una reserva pendiente puede fallar con 400 (fecha ya pasada) o 409 (otra reserva se aprobó antes en ese bloque).

## Cómo ejecutar
Requisitos: JDK 17.

```bash
git clone https://github.com/GGJP-LBM/reservas-escuela-militar.git
cd reservas-escuela-militar/backend
./gradlew bootRun
```
En Windows (PowerShell o CMD) usa `gradlew.bat bootRun`.

El servicio queda en el puerto 8080. Usa H2 en archivo (`backend/data/reservas.mv.db`, se crea solo), por lo que los datos se conservan al reiniciar. Cada PC tiene su propia base. Para empezar de cero, borra la carpeta `backend/data/`.

Ejemplo:
```bash
curl -X POST http://localhost:8080/api/reservas -H "Content-Type: application/json" \
  -d '{"usuarioId":1,"recintoId":1,"recintoNombre":"Estadio","fecha":"15/12/2026","bloque":"08:00 - 10:00","motivo":"Taller","personas":20}'
```
> La fecha del ejemplo debe ser igual o posterior a hoy; si no, responde 400.

## Pruebas unitarias
74 pruebas con JUnit 5 y MockK, distribuidas así:

| Archivo | Pruebas |
|---|---|
| `ReservaServiceTest` | 26 |
| `RecintoServiceTest` | 13 |
| `RecintoServiceNombreDuplicadoTest` | 3 |
| `ReservaControllerTest` | 12 |
| `RecintoControllerTest` | 11 |
| `ReservaServiceRolTest` | 8 |
| `ReservasMsApplicationTests` | 1 |

Las pruebas de servicio validan las reglas de negocio con repositorios simulados; las de controlador verifican rutas, códigos HTTP y el formato de error. Para las pruebas se usa H2 en memoria (`src/test/resources/application.properties`).

```bash
./gradlew test
```

### Cobertura
Medida con IntelliJ (*Run All Tests with Coverage*). La tabla es de la versión anterior (66 pruebas); hay que volver a medirla después de agregar los roles:

| Paquete | Líneas | Ramas |
|---|---|---|
| **Total `reservas_ms`** | **99% (153/154)** | 93% (28/30) |
| `controller` | 100% (22/22) | n/a |
| `service` | 100% (87/87) | 96% (27/28) |
| `model` | 100% (29/29) | n/a |
| `config` | 100% (14/14) | 50% (1/2) |

Clases: 90% (10/11). Métodos: 97% (45/46). Lo único sin cubrir es la función `main` de `ReservasMsApplication`.

![Cobertura](docs/cobertura.png)

## Flujo de trabajo
Ramas por funcionalidad y Pull Requests hacia `main`. Planificación en Trello: https://trello.com/b/WkOTTXr2/reservas-escuela-militar-dsy1105
