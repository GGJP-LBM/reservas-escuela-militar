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
- Lista y detalle de recintos deportivos, con el clima actual obtenido de una **API externa** (Open-Meteo).
- Solicitud de reserva con validaciones: fecha no pasada, capacidad máxima y **choque de horarios** (validado por el microservicio).
- "Mis reservas" con estado (pendiente, aprobada, rechazada) y opción de **cancelar** solicitudes pendientes.
- Panel de administrador para aprobar o rechazar solicitudes.
- Foto de perfil con la **cámara** (recurso nativo, con permiso en tiempo de ejecución).
- Agregar reserva aprobada al **calendario** del dispositivo (recurso nativo).
- **Microservicio propio** (Spring Boot) que guarda y administra las reservas, consumido desde la app con Retrofit.
- Persistencia local con **Room (SQLite)** para usuarios y recintos.
- Animaciones: transiciones entre pantallas, mensajes de error animados, tarjetas animadas y cambio animado de color de estado.

## Arquitectura
Patrón **MVVM**:
- `model/`: entidades Room (Usuario, Recinto, Reserva).
- `data/`: DAOs, base de datos, `Repository` (Room), `ClimaRepository` (API externa) y `ReservaRemoteRepository` (microservicio de reservas).
- `network/`: Retrofit (`RetrofitClient`, `ClimaApi`, `ReservaApi`) y los DTO de las respuestas.
- `viewmodel/`: AuthViewModel, ReservaViewModel, RecintoViewModel, ClimaViewModel (estado con StateFlow).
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

**Usuario administrador de prueba:** `admin@em.cl` / `Admin123`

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