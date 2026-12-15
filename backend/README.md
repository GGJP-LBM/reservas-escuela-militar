# reservas-ms

Backend de reservas de recintos deportivos, desarrollado en Spring Boot (Kotlin): cuentas de usuario, sesiones, recintos y reservas. Es el backend de la app Android [reservas-escuela-militar](https://github.com/GGJP-LBM/reservas-escuela-militar).

## Integrantes
- Martín Valdés (@MaValdesN): lógica de reservas (CRUD, validaciones, aprobación y rechazo) y pruebas unitarias
- Bastián Henriquez
- Luis Romero

## Tecnologías
Kotlin, Spring Boot 4.2, Spring Data JPA, H2, JUnit 5, MockK, JaCoCo, Gradle (Kotlin DSL), JDK 17.

## Funcionalidades
- **Cuentas y sesiones:** registro, inicio de sesión, recuperación de clave, perfil y cierre de sesión. Las claves se guardan solo como hash.
- **Autorización por rol** comprobada en el servidor en cada operación.
- CRUD de **recintos** (con validación de nombre, tipo y capacidad, y nombre único).
- CRUD de **reservas**, con consulta de las reservas de un usuario.
- Aprobación y rechazo de reservas (solo si están `PENDIENTE`).
- Validación de recinto existente, capacidad, bloque horario, fecha y choque de horario.
- Carga inicial de 9 recintos y de 4 usuarios de demostración (uno por rol) al primer arranque.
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
- `usuarioId`, `usuarioNombre` y `rolUsuario`: quién pidió la reserva. **Los fija el servidor con los datos de la sesión**; lo que envíe el cliente en esos campos se ignora. Roles: `ADMINISTRADOR`, `ENCARGADO_RAMA`, `ALUMNO` (máximo 20 personas) y `EXTERNO` (máximo 10 personas).
- Bloques válidos: `08:00 - 10:00`, `10:00 - 12:00`, `12:00 - 14:00`, `14:00 - 16:00`, `16:00 - 18:00`.

## Autenticación y autorización
1. La app llama a `POST /api/auth/login` con correo y clave. El backend responde un `token`.
2. En las demás peticiones la app envía la cabecera `Authorization: Bearer <token>`.
3. El backend busca la sesión de ese token y obtiene el usuario y su rol **desde su propia base de datos**. Nunca confía en un rol o un id de usuario enviados por el cliente.

Detalles:
- Claves y palabras secretas: hash PBKDF2-HMAC-SHA256 con sal aleatoria por clave (`CodificadorClaves`, sin dependencias externas).
- Token: 256 bits aleatorios. En la base se guarda solo su hash SHA-256. Vence a los 30 días. Recuperar la clave cierra todas las sesiones de la cuenta.
- Sin token, o con token inválido o vencido: **401**. Con sesión válida pero sin permiso: **403**.

| Operación | Administrador | Encargado de rama | Alumno | Externo |
|---|---|---|---|---|
| Ver recintos | Sí (público) | Sí | Sí | Sí |
| Crear, modificar y eliminar recintos | Sí | No | No | No |
| Listar reservas | Todas | Todas | Solo las propias | Solo las propias |
| Crear reserva | Sí | Sí | Sí (máx. 20) | Sí (máx. 10) |
| Modificar reserva | Solo las propias | Solo las propias | Solo las propias | Solo las propias |
| Eliminar reserva | Cualquiera | Solo las propias | Solo las propias | Solo las propias |
| Aprobar y rechazar | Sí | No | No | No |

## Endpoints
URL base local: `http://localhost:8080` (desde el emulador Android: `http://10.0.2.2:8080/`).

### Autenticación (`/api/auth`)
| Método | Ruta | Sesión | Descripción | Respuestas |
|---|---|---|---|---|
| POST | `/api/auth/registro` | No | Crear cuenta (rol `ALUMNO`, `ENCARGADO_RAMA` o `EXTERNO`) | 201 / 400 / 403 / 409 |
| POST | `/api/auth/login` | No | Iniciar sesión, devuelve `token` y `usuario` | 200 / 401 |
| POST | `/api/auth/recuperar` | No | Cambiar la clave con la palabra secreta | 204 / 400 |
| GET | `/api/auth/perfil` | Sí | Cuenta de la sesión | 200 / 401 |
| PUT | `/api/auth/perfil` | Sí | Cambiar nombre y, opcionalmente, la clave | 200 / 400 / 401 |
| POST | `/api/auth/logout` | Sí | Cerrar la sesión del token | 204 |

Cuerpos:
```json
// POST /api/auth/registro
{"nombre":"Ana Soto","correo":"ana@em.cl","clave":"Clave123","palabraSecreta":"escuela","rol":"ALUMNO"}
// POST /api/auth/login
{"correo":"alumno@em.cl","clave":"Alumno123"}
// respuesta del login
{"token":"...","usuario":{"id":3,"nombre":"Alumno de Prueba","correo":"alumno@em.cl","rol":"ALUMNO"}}
// POST /api/auth/recuperar
{"correo":"alumno@em.cl","palabraSecreta":"escuela","nuevaClave":"Nueva123"}
// PUT /api/auth/perfil (claveActual y nuevaClave son opcionales)
{"nombre":"Nuevo Nombre","claveActual":"Alumno123","nuevaClave":"Nueva123"}
```

### Recintos (`/api/recintos`)
| Método | Ruta | Sesión | Descripción | Respuestas |
|---|---|---|---|---|
| GET | `/api/recintos` | No | Listar recintos | 200 |
| GET | `/api/recintos/{id}` | No | Consultar un recinto | 200 / 404 |
| POST | `/api/recintos` | Administrador | Crear recinto | 201 / 400 / 401 / 403 / 409 |
| PUT | `/api/recintos/{id}` | Administrador | Modificar recinto | 200 / 400 / 401 / 403 / 404 / 409 |
| DELETE | `/api/recintos/{id}` | Administrador | Eliminar recinto | 204 / 401 / 403 / 404 |

### Reservas (`/api/reservas`)
Todas exigen sesión (401 sin ella).

| Método | Ruta | Descripción | Respuestas |
|---|---|---|---|
| GET | `/api/reservas` | Todas (administrador y encargado) o solo las propias (alumno y externo) | 200 |
| GET | `/api/reservas/{id}` | Consultar una reserva propia (o cualquiera, administrador y encargado) | 200 / 403 / 404 |
| GET | `/api/reservas/usuario/{usuarioId}` | Reservas de un usuario (las propias, o de cualquiera para administrador y encargado) | 200 / 403 |
| POST | `/api/reservas` | Crear reserva a nombre de la sesión (queda `PENDIENTE`) | 201 / 400 / 404 / 409 |
| PUT | `/api/reservas/{id}` | Modificar una reserva propia | 200 / 400 / 403 / 404 / 409 |
| DELETE | `/api/reservas/{id}` | Eliminar una reserva propia (o cualquiera, administrador) | 204 / 403 / 404 |
| PATCH | `/api/reservas/{id}/aprobar` | Aprobar reserva (administrador) | 200 / 400 / 403 / 404 / 409 |
| PATCH | `/api/reservas/{id}/rechazar` | Rechazar reserva (administrador) | 200 / 403 / 404 / 409 |

Las rutas, los métodos y el JSON de recintos y reservas son los mismos de la versión anterior; lo nuevo es la cabecera `Authorization`.

## Validaciones y errores
Formato de error: `{"status": 400, "message": "..."}`

### Generales
| HTTP | Caso |
|---|---|
| 400 | JSON mal formado |
| 401 | Falta el token, no existe o venció; correo o clave incorrectos en el login |
| 403 | El rol o el dueño no permiten la operación; intento de registrarse como administrador |
| 409 | Correo ya registrado |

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
| 400 | Fecha mal formada (se exige `dd/MM/yyyy` estricto), fecha pasada o con más de 60 días de anticipación |
| 404 | Reserva inexistente |
| 404 | Recinto inexistente al crear o modificar |
| 409 | Choque con una reserva `APROBADA` (mismo recinto, fecha y bloque) |
| 409 | Aprobar o rechazar una reserva que no está `PENDIENTE` |
| 409 | Modificar una reserva que no está `PENDIENTE` |
| 400 | Rol no válido, o más personas que el máximo del rol (alumno 20, externo 10) |

Al aprobar se vuelve a validar el horario, así que una reserva pendiente puede fallar con 400 (fecha ya pasada) o 409 (otra reserva se aprobó antes en ese bloque).

## Programación orientada a objetos
- **`PoliticaReserva`** (clase abstracta, `model/PoliticaReserva.kt`): define qué puede hacer un rol. De ella heredan `PoliticaCapacidadCompleta` (administrador y encargado de rama) y `PoliticaConTope` (alumno y externo), y de estas las cuatro políticas concretas. El servicio y los controladores usan la clase base: llaman a `errorDeCantidad(...)` o consultan `puedeResolverSolicitudes` sin preguntar qué rol es (polimorfismo). Las reglas de capacidad y cantidad de personas son las mismas de antes.
- **`ErrorNegocio`** (`excepcion/ErroresNegocio.kt`): hereda de `ResponseStatusException`; sus subclases fijan el código HTTP (`DatosInvalidosException` 400, `NoAutenticadoException` 401, `SinPermisoException` 403, `NoEncontradoException` 404, `ConflictoException` 409). `ManejadorErrores` las convierte todas al mismo formato con un solo método.

## Cómo ejecutar
Requisitos: JDK 17.

```bash
git clone https://github.com/GGJP-LBM/reservas-escuela-militar.git
cd reservas-escuela-militar/backend
./gradlew bootRun
```
En Windows (PowerShell o CMD) usa `gradlew.bat bootRun`.

El servicio queda en el puerto 8080. Usa H2 en archivo (`backend/data/reservas.mv.db`, se crea solo), por lo que los datos se conservan al reiniciar. Cada PC tiene su propia base.

> **Al actualizar desde la versión sin cuentas:** borra la carpeta `backend/data/` antes de arrancar. Las reservas antiguas guardaban el id del usuario en el teléfono, que ya no corresponde a las cuentas del backend.

Usuarios de demostración (se crean con la base vacía; palabra secreta `escuela`): `admin@em.cl` / `Admin123`, `rama@em.cl` / `Rama1234`, `alumno@em.cl` / `Alumno123`, `externo@em.cl` / `Externo123`.

Ejemplo con Git Bash:
```bash
# 1) Iniciar sesión y copiar el valor de "token" de la respuesta
curl -s -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" \
  -d '{"correo":"alumno@em.cl","clave":"Alumno123"}'

# 2) Crear una reserva con ese token
curl -X POST http://localhost:8080/api/reservas -H "Content-Type: application/json" \
  -H "Authorization: Bearer PEGAR_TOKEN" \
  -d '{"usuarioId":0,"recintoId":1,"recintoNombre":"Estadio","fecha":"15/12/2026","bloque":"08:00 - 10:00","motivo":"Taller","personas":20}'

# 3) Sin token responde 401; aprobar con el token del alumno responde 403
curl -i -X PATCH http://localhost:8080/api/reservas/1/aprobar
```
> La fecha del ejemplo debe ser igual o posterior a hoy; si no, responde 400.

## Pruebas unitarias
143 pruebas con JUnit 5 y MockK, distribuidas así:

| Archivo | Pruebas | Qué cubre |
|---|---|---|
| `ReservaServiceTest` | 28 | Reglas de reservas, choques de horario, capacidad y límite de 60 días |
| `ReservaServiceRolTest` | 8 | Límite de personas por rol |
| `RecintoServiceTest` | 13 | Reglas de recintos |
| `RecintoServiceNombreDuplicadoTest` | 3 | Nombre único |
| `AuthServiceTest` | 22 | Registro, login, token, recuperación y perfil |
| `CodificadorClavesTest` | 5 | Hash de claves (sin mocks) |
| `PoliticaReservaTest` | 10 | Políticas por rol (herencia y polimorfismo) |
| `ReservaControllerTest` | 24 | Rutas, códigos HTTP y autorización de reservas |
| `RecintoControllerTest` | 16 | Rutas, códigos HTTP y autorización de recintos |
| `AuthControllerTest` | 11 | Rutas de autenticación |
| `DatosInicialesTest` | 2 | Carga inicial |
| `ReservasMsApplicationTests` | 1 | Arranque del contexto de Spring |

Las pruebas de servicio validan las reglas de negocio con repositorios simulados; las de controlador verifican rutas, códigos HTTP, autorización y el formato de error. Para las pruebas se usa H2 en memoria (`src/test/resources/application.properties`).

```bash
./gradlew test
```

### Cobertura
`./gradlew test` genera además el informe de JaCoCo en `build/reports/jacoco/test/html/index.html` (y `jacocoTestReport.xml` en `build/reports/jacoco/test/`).

Cobertura medida con JaCoCo después de ejecutar `./gradlew test` (143 pruebas, todas correctas):

> Cobertura de líneas: 98,5 % (452 de 459) · Cobertura de ramas: 93,7 % (133 de 142) · Fecha de medición: 14-12-2026

## Flujo de trabajo
Ramas por funcionalidad y Pull Requests hacia `main`. Planificación en Trello: https://trello.com/b/diQTm4y4/reservas-escuela-militar-dsy1105
