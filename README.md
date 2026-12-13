# Reservas Escuela Militar

Aplicación móvil Android para solicitar y administrar reservas de recintos deportivos de la Escuela Militar.
Proyecto de la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles** (Evaluaciones Parciales 2, 3, 4 y 5).

## Integrantes
- Luis Romero
- Martín Valdés
- Bastián Henríquez

Equipo N.°: _(GGJP)_

## Problemática
La Escuela Militar tiene muchos recintos deportivos usados por alumnos, ramas, exalumnos y organizaciones externas.
Con alta demanda semanal, se necesita ordenar las solicitudes y evitar choques de horario.
Esta app permite solicitar reservas, validar que el bloque esté libre y aprobar o rechazar solicitudes.

## Funcionalidades implementadas
- Registro e inicio de sesión de usuarios, con formularios validados (íconos y mensajes de error).
- **4 roles de usuario** con permisos distintos (ver tabla de roles).
- **Recuperación de contraseña** con palabra secreta y **edición de perfil** (nombre y clave).
- Lista y detalle de recintos deportivos, con el clima actual obtenido de una **API externa** (Open-Meteo).
- Solicitud de reserva con validaciones: fecha no pasada, capacidad máxima y **choque de horarios** (validado por el microservicio).
- "Mis reservas" con estado (pendiente, aprobada, rechazada) y opción de **cancelar** solicitudes pendientes.
- Panel de administrador para aprobar o rechazar solicitudes, con el nombre y rol de quien pidió cada reserva.
- **Gestión de recintos** para el administrador: crear, editar y eliminar recintos en el microservicio (POST, PUT y DELETE).
- **Editar una reserva pendiente** (PUT) y **agenda de solo lectura** para el encargado de rama.
- Límite de personas por rol, validado en la app y en el microservicio.
- Foto de perfil con la **cámara** (recurso nativo, con permiso en tiempo de ejecución).
- Agregar reserva aprobada al **calendario** del dispositivo (recurso nativo).
- **Microservicio propio** (Spring Boot) que guarda y administra las reservas, consumido desde la app con Retrofit.
- Persistencia local con **Room (SQLite)** solo para las cuentas de usuario; recintos y reservas viven en el microservicio.
- Animaciones: transiciones entre pantallas, mensajes de error animados, tarjetas animadas y cambio animado de color de estado.
- **Identidad visual propia:** logo e ícono de la app (escudo con calendario, diseñados por el equipo como vectores en `res/drawable`), ilustración de cancha en el detalle del recinto e imagen por tipo de deporte en cada tarjeta.
- Fecha elegida con **calendario (DatePicker)**, sin días pasados.
- Estados de carga y error con botón **Reintentar** en todas las pantallas que dependen del microservicio.

## Arquitectura
Patrón **MVVM**:
- `model/`: `Usuario` (entidad Room), `Rol` (enum con los permisos de cada rol), `Recinto` y `Reserva` (datos que vienen del microservicio).
- `data/`: `UsuarioDao`, base de datos, `Repository` (Room), `ClimaRepository` (API externa), `ReservaRemoteRepository` y `RecintoRemoteRepository` (microservicio).
- `network/`: Retrofit (`RetrofitClient`, `ClimaApi`, `ReservaApi`) y los DTO de las respuestas.
- `viewmodel/`: AuthViewModel, ReservaViewModel, RecintoViewModel, GestionRecintosViewModel, ClimaViewModel (estado con StateFlow) y las validaciones (`ValidacionesUsuario`, `ValidacionesReserva`, `ValidacionesRecinto`), separadas de la UI para poder probarlas.
- `ui/screens` y `ui/components`: pantallas y componentes con Jetpack Compose y Material 3.
- `navigation/`: Navigation Compose.
- `util/`: acceso al calendario.

Flujo de una reserva: pantalla → `ReservaViewModel` → `ReservaRemoteRepository` → `ReservaApi` (Retrofit) → microservicio (`ReservaController` → `ReservaService` → base de datos H2).

## Tecnologías
Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room, StateFlow, Coil, Retrofit, OkHttp, Gson.
Backend: Spring Boot, Spring Data JPA, H2. Pruebas: JUnit y MockK.

## Cómo ejecutar
1. Instalar Android Studio y JDK 17.
2. Clonar el repositorio: `git clone https://github.com/GGJP-LBM/reservas-escuela-militar.git`
3. **Levantar el microservicio primero**, en una terminal:
   `cd backend` y luego `gradlew.bat bootRun` (Windows) o `./gradlew bootRun` (Mac/Linux). Queda en el puerto 8080.
4. Abrir en Android Studio el archivo `build.gradle.kts` que está fuera de la carpeta `app` y esperar la sincronización de Gradle.
5. Crear un emulador o conectar un teléfono Android.
6. Presionar **Run**.

La app se conecta al microservicio en `http://10.0.2.2:8080/` (dirección del computador vista desde el emulador). Con un teléfono físico, cambiar `BASE_URL_MS` en `network/RetrofitClient.kt` por la IP del computador en la misma red WiFi.

### Roles y usuarios de prueba
| Rol | Qué puede hacer | Usuario de prueba |
|---|---|---|
| Administrador | Aprueba o rechaza solicitudes y administra los recintos | `admin@em.cl` / `Admin123` |
| Encargado de rama | Reserva hasta la capacidad del recinto y ve la agenda completa | `rama@em.cl` / `Rama1234` |
| Alumno | Reserva para hasta 20 personas | `alumno@em.cl` / `Alumno123` |
| Externo (exalumnos y organizaciones) | Reserva para hasta 10 personas | `externo@em.cl` / `Externo123` |

La palabra secreta de los usuarios de prueba es `escuela`. Al registrarse se puede elegir Alumno, Encargado de rama o Externo; el administrador no se puede elegir.

### Almacenamiento local y externo
- **Local (Room):** cuentas de usuario, rol, palabra secreta y ruta de la foto de perfil. Son datos personales del dispositivo y la sesión.
- **Externo (microservicio con H2):** recintos y reservas, porque los comparten todos los usuarios y el administrador.

## Pruebas unitarias
- App: `./gradlew :app:testDebugUnitTest` (clima y `ReservaRemoteRepository`, con MockK).
- Microservicio: `cd backend` y `./gradlew test` (servicio y controlador).

## APK firmado
La firma está configurada en `app/build.gradle.kts` (bloque `signingConfigs`, usado por `buildTypes → release`).
Para generarlo: `./gradlew assembleRelease`. El resultado queda en `app/build/outputs/apk/release/app-release.apk`.

## Organización del equipo
- Control de versiones: GitHub (ramas por funcionalidad y pull requests).
- Planificación: Trello https://trello.com/b/WkOTTXr2/reservas-escuela-militar-dsy1105

| Integrante | Responsabilidad principal |
|---|---|
| Luis Romero | Base de datos Room, Repository, creación de usuario y login. Conexión de la app con el microservicio (`ReservaRemoteRepository`, cambios en `ReservaViewModel`, cancelar solicitud) y sus pruebas unitarias |
| Martín Valdés | Reservas, validaciones, choque de horarios, panel de administrador y lógica del microservicio |
| Bastián Henríquez | Navegación, pantallas de recintos, cámara, calendario y animaciones |

## Microservicio (backend)
Código en la carpeta `backend/` (Spring Boot, Kotlin, H2).
Levantar: `cd backend` y `./gradlew bootRun` (puerto 8080).
Base URL desde el emulador: `http://10.0.2.2:8080/`
Detalle de endpoints en `backend/README.md`.