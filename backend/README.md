# reservas-ms

Microservicio de reservas de recintos, desarrollado en Spring Boot (Kotlin). Es el backend de la app Android [reservas-escuela-militar](https://github.com/GGJP-LBM/reservas-escuela-militar).

## Integrantes
- Martín Valdés (@MaValdesN): lógica de reservas (CRUD, validaciones, aprobación y rechazo, pruebas unitarias)
- Bastián Henriquez
- Luis Romero

## Tecnologías
Kotlin, Spring Boot 4.2, Spring Data JPA, H2, JUnit 5, MockK, Gradle (Kotlin DSL), JDK 17.

## Funcionalidades
- Crear, consultar, modificar y eliminar reservas.
- Consultar las reservas de un usuario.
- Aprobar y rechazar reservas.
- Validación de bloque horario, fecha y choque de horario.
- Respuestas de error con `status` y `message`.

## Modelo `Reserva`
```json
{
  "id": 1,
  "usuarioId": 1,
  "recintoId": 1,
  "recintoNombre": "Gimnasio",
  "fecha": "15/12/2026",
  "bloque": "08:00 - 10:00",
  "motivo": "Taller de liderazgo",
  "personas": 20,
  "estado": "PENDIENTE"
}
```
- `fecha` en formato `dd/MM/yyyy`.
- `estado`: `PENDIENTE`, `APROBADA` o `RECHAZADA`.
- Bloques válidos: `08:00 - 10:00`, `10:00 - 12:00`, `12:00 - 14:00`, `14:00 - 16:00`, `16:00 - 18:00`.

## Endpoints
Base URL local: `http://localhost:8080` (desde el emulador Android: `http://10.0.2.2:8080/`).

| Método | Ruta | Descripción | Respuesta |
|---|---|---|---|
| GET | `/api/reservas` | Listar reservas | 200 |
| GET | `/api/reservas/{id}` | Consultar una reserva | 200 / 404 |
| GET | `/api/reservas/usuario/{usuarioId}` | Reservas de un usuario | 200 |
| POST | `/api/reservas` | Crear (queda PENDIENTE) | 201 / 400 / 409 |
| PUT | `/api/reservas/{id}` | Modificar | 200 / 400 / 404 / 409 |
| DELETE | `/api/reservas/{id}` | Eliminar | 204 / 404 |
| PATCH | `/api/reservas/{id}/aprobar` | Aprobar | 200 / 404 / 409 |
| PATCH | `/api/reservas/{id}/rechazar` | Rechazar | 200 / 404 / 409 |

### Reglas y errores
Formato de error: `{"status":400,"message":"..."}`

| HTTP | Caso |
|---|---|
| 400 | Bloque no válido, fecha mal formada o fecha pasada |
| 404 | Reserva inexistente |
| 409 | Choque con una reserva APROBADA (mismo recinto, fecha y bloque) |
| 409 | Aprobar o rechazar una reserva que no está PENDIENTE |

## Cómo ejecutar
Requisitos: JDK 17.

```bash
git clone https://github.com/MaValdesN/reservas-ms.git
cd reservas-ms
./gradlew bootRun
```
El servicio queda en el puerto 8080. Usa H2 en archivo (`backend/data/reservas.mv.db`, se crea solo): los datos se conservan al reiniciar. Cada PC tiene su propia base. Para empezar de cero, borra la carpeta `backend/data/`.

Ejemplo:
```bash
curl -X POST http://localhost:8080/api/reservas -H "Content-Type: application/json" \
  -d '{"usuarioId":1,"recintoId":1,"recintoNombre":"Gimnasio","fecha":"15/12/2026","bloque":"08:00 - 10:00","motivo":"Taller","personas":20}'
```

## Pruebas unitarias
21 pruebas con JUnit 5 y MockK sobre `ReservaService`.

```bash
./gradlew test
```

Cobertura de `ReservaService`: 100% de líneas y métodos, 92% de ramas.

![Cobertura](docs/cobertura.png)

## Flujo de trabajo
Ramas por funcionalidad y Pull Requests hacia `main`. Planificación en Trello: https://trello.com/b/WkOTTXr2/reservas-escuela-militar-dsy1105