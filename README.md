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
- Registro e inicio de sesión de usuarios, con formularios validados (íconos y mensajes de error). Las cuentas viven en el backend: la clave se guarda solo como hash y cada sesión usa un token.
- **4 roles de usuario** con permisos distintos (ver tabla de roles).
- **Recuperación de contraseña** con palabra secreta y **edición de perfil** (nombre y clave).
- Lista y detalle de recintos deportivos, con el clima actual obtenido de una **API externa** (Open-Meteo).
- Solicitud de reserva con validaciones: fecha no pasada, capacidad máxima y **choque de horarios** (validado por el servicio de reservas del backend).
- "Mis reservas" con estado (pendiente, aprobada, rechazada) y opción de **cancelar** solicitudes pendientes.
- Panel de administrador para aprobar o rechazar solicitudes, con el nombre y rol de quien pidió cada reserva.
- **Autorización en el servidor:** el backend comprueba la sesión y el rol en cada operación (aprobar, rechazar, eliminar, gestionar recintos). Ocultar un botón en la app no es la protección.
- **Gestión de recintos** para el administrador: crear, editar y eliminar recintos en el servicio de recintos del backend (POST, PUT y DELETE).
- **Editar una reserva pendiente** (PUT) y **agenda de solo lectura** para el encargado de rama.
- Límite de personas por rol, validado en la app y en el backend.
- Foto de perfil con la **cámara** (recurso nativo, con permiso en tiempo de ejecución); se puede quitar desde el perfil, con confirmación.
- Agregar reserva aprobada al **calendario** del dispositivo (recurso nativo).
- **Backend propio** (Spring Boot) que guarda y administra cuentas, recintos y reservas, consumido desde la app con Retrofit.
- Persistencia local con **Room (SQLite)** para la copia del perfil y la foto, con migración entre versiones (sin borrar datos); el token de sesión se guarda cifrado con el Android Keystore.
- Animaciones: transiciones entre pantallas, mensajes de error animados, tarjetas animadas y cambio animado de color de estado.
- **Identidad visual propia:** logo e ícono de la app (escudo con calendario, diseñados por el equipo como vectores en `res/drawable`), ilustración de cancha en el detalle del recinto e imagen por tipo de deporte en cada tarjeta.
- Fecha elegida con **calendario (DatePicker)**, sin días pasados.
- Estados de carga y error con botón **Reintentar** en todas las pantallas que dependen del backend.
- **Tema claro, oscuro o automático**, elegible en Configuración > Apariencia y guardado en el teléfono.
- **Tamaño del texto** (Normal, Grande, Muy grande) y opción de **reducir animaciones**, también en Apariencia.
- **Accesibilidad:** estados de reserva con ícono y texto (no solo color), colores del tema con buen contraste en claro y en oscuro, títulos anunciados como encabezado y acciones con nombre para el lector de pantalla (TalkBack).
- **Confirmación antes de cancelar** una solicitud, para evitar toques accidentales.
- **Barra de navegación inferior** (Material 3) con Recintos, Mis reservas y Perfil.
- **Configuración por secciones** (Apariencia, Seguridad y Cuenta), accesible desde Mi perfil.
- **Paleta y estilo:** verde oscuro con salvia en tema claro y oscuro, esquinas redondeadas, títulos con más peso y un color por deporte.
- **Inicio de sesión rediseñado:** cabecera con degradado, formulario en tarjeta, íconos en los campos y botón para mostrar u ocultar la clave.
- **Inicio con cabecera** (saludo, avatar con foto o iniciales, rol) y tarjeta de la próxima reserva aprobada con fecha destacada y cantidades por estado.
- **Recintos favoritos**, guardados en el teléfono por usuario, con filtro propio.
- **Filtros por estado** en Mis reservas, con la cantidad de cada uno.
- **Buscador y filtro por deporte** en la lista de recintos (la búsqueda ignora mayúsculas y tildes).

## Arquitectura
Patrón **MVVM**:
- `model/`: `Usuario` (entidad Room, sin clave), `Rol` (sealed class: cada rol hereda de ella y define sus permisos), `Recinto` y `Reserva` (datos que vienen del backend).
- `data/`: `UsuarioDao`, `AppDatabase`, `Migraciones` y `Repository` (Room); `AlmacenSesion` (token cifrado); `RepositorioRemoto` (clase base) y sus tres subclases `AuthRemoteRepository`, `ReservaRemoteRepository` y `RecintoRemoteRepository` (backend); `AuthRepository` (coordina backend, Room y token); `ClimaRepository` (API externa).
- `network/`: Retrofit (`RetrofitClient`, `AuthApi`, `ReservaApi`, `RecintoApi`, `ClimaApi`), `SesionActiva` (token en memoria) y los DTO.
- `viewmodel/`: AuthViewModel, ReservaViewModel, RecintoViewModel, GestionRecintosViewModel, ClimaViewModel (estado con StateFlow) y las validaciones (`ValidacionesUsuario`, `ValidacionesReserva`, `ValidacionesRecinto`), separadas de la UI para poder probarlas.
- `ui/screens` y `ui/components`: pantallas y componentes con Jetpack Compose y Material 3.
- `navigation/`: Navigation Compose. Las rutas de administración comprueban el rol al entrar.
- `util/`: calendario, huella dactilar y fechas.

Flujo de una reserva: pantalla → `ReservaViewModel` → `ReservaRemoteRepository` → `ReservaApi` (Retrofit, con el token de la sesión) → backend (`ReservaController` comprueba sesión y permisos → `ReservaService` → base de datos H2).

### Programación orientada a objetos
- **Herencia y polimorfismo en los roles:** `Rol` es una sealed class; `RolConLimite` agrega el tope de personas y lo heredan `ALUMNO` y `EXTERNO`.
- **Herencia en los repositorios:** `RepositorioRemoto` concentra la traducción de errores de red a `Result`; lo heredan los tres repositorios remotos.
- **Interfaz y polimorfismo en la app:** `AlmacenSesion` es la interfaz del almacén del token; `AlmacenSesionCifrado` es la implementación real y en las pruebas se reemplaza por un doble.
- **Herencia y polimorfismo en el backend:** `PoliticaReserva` (clase abstracta) con una subclase por rol, y la jerarquía `ErrorNegocio` (400, 401, 403, 404 y 409). Detalle en `backend/README.md`.

### Seguridad
- La app **no guarda claves**. Registro, login, recuperación y cambio de clave se resuelven en el backend, que guarda solo el hash (PBKDF2 con sal).
- Al iniciar sesión el backend entrega un token; la app lo envía en `Authorization: Bearer <token>` solo a su backend (nunca a Open-Meteo) y lo guarda cifrado con AES-GCM usando una llave del Android Keystore.
- La huella dactilar no reemplaza la clave: reabre la sesión guardada y el backend confirma que el token sigue vigente.
- El registro de peticiones en Logcat solo existe en la versión de depuración, sin cuerpos y con la cabecera de autorización oculta.
- Limitaciones conocidas: el backend de desarrollo usa HTTP sin cifrar (`10.0.2.2`), y no hay límite de intentos de login.

## Tecnologías
Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room, StateFlow, Coil, Retrofit, OkHttp, Gson.
Backend: Spring Boot, Spring Data JPA, H2. Pruebas: JUnit y MockK.

## Cómo ejecutar
1. Instalar Android Studio y JDK 17.
2. Clonar el repositorio: `git clone https://github.com/GGJP-LBM/reservas-escuela-militar.git`
3. **Levantar el backend primero**, en una terminal:
   `cd backend` y luego `gradlew.bat bootRun` (Windows) o `./gradlew bootRun` (Mac/Linux). Queda en el puerto 8080.
4. Abrir en Android Studio el archivo `build.gradle.kts` que está fuera de la carpeta `app` y esperar la sincronización de Gradle.
5. Crear un emulador o conectar un teléfono Android.
6. Presionar **Run**.

La app necesita el backend encendido también para registrarse e iniciar sesión. Se conecta en `http://10.0.2.2:8080/` (dirección del computador vista desde el emulador). Con un teléfono físico, cambiar `BASE_URL_MS` en `network/RetrofitClient.kt` por la IP del computador en la misma red WiFi.

### Roles y usuarios de prueba
| Rol | Qué puede hacer | Usuario de prueba |
|---|---|---|
| Administrador | Aprueba o rechaza solicitudes y administra los recintos | `admin@em.cl` / `Admin123` |
| Encargado de rama | Reserva hasta la capacidad del recinto y ve la agenda completa | `rama@em.cl` / `Rama1234` |
| Alumno | Reserva para hasta 20 personas | `alumno@em.cl` / `Alumno123` |
| Externo (exalumnos y organizaciones) | Reserva para hasta 10 personas | `externo@em.cl` / `Externo123` |

Son cuentas de demostración que crea el backend al arrancar con la base vacía (`DatosIniciales`). La palabra secreta de los usuarios de prueba es `escuela`. Al registrarse se puede elegir Alumno, Encargado de rama o Externo; el administrador no se puede elegir.

### Almacenamiento local y externo
- **Local (Room):** copia del perfil de quien inició sesión en el teléfono (nombre, correo y rol) y ruta de la foto de perfil, que solo existe en ese dispositivo. **Local (SharedPreferences):** token de sesión cifrado, correo de la cuenta con huella activada y tema elegido.
- **Externo (backend con H2):** cuentas y credenciales (hash), recintos y reservas, porque los comparten todos los usuarios y porque el servidor debe poder comprobar quién hace cada operación.

La base Room está en la versión 3. La migración 2 → 3 elimina las columnas de clave y palabra secreta y conserva nombre, correo, rol y foto. Las cuentas creadas con versiones anteriores de la app existían solo en el teléfono: deben registrarse de nuevo (con el mismo correo recuperan su foto).

## Pruebas unitarias y cobertura
App (JUnit 4, MockK y coroutines-test):

```bash
./gradlew :app:testDebugUnitTest          # ejecuta las pruebas
./gradlew :app:jacocoTestReport           # pruebas + informe de cobertura
./gradlew :app:jacocoVerificarCobertura   # falla si la cobertura de líneas es menor al 80 %
```
Informe: `app/build/reports/jacoco/jacocoTestReport/html/index.html`.

La cobertura se mide sobre la lógica (`model`, `data`, `network`, `viewmodel`, `util`). Se excluye lo que no puede ejecutarse sin teléfono o emulador: pantallas Compose, navegación, `MainActivity`, `ReservasApp`, el constructor de Room y el Intent del calendario (lista exacta en `app/build.gradle.kts`).

Backend (JUnit 5 y MockK): `cd backend` y `./gradlew test`. Informe: `backend/build/reports/jacoco/test/html/index.html`.

> Cobertura medida con JaCoCo el 14/12/2026. App: 90,4 % de líneas (1031 de 1141), con 235 pruebas. Backend: 98,5 % de líneas (452 de 459).

## APK firmado
- **APK firmado:** `apk/app-release.apk`
- **Almacén de claves (.jks):** `firma/reservas-release.jks` (alias `reservas`)
- **Configuración de la firma:** `keystore.properties` en la raíz del proyecto (ruta del .jks, alias y contraseñas). `app/build.gradle.kts` lo lee en el bloque `signingConfigs`, que usa `buildTypes → release`.

> El `.jks` y `keystore.properties` están en el repositorio porque el Encargo pide dejar el APK firmado y su configuración funcional. Es una llave creada solo para este proyecto académico: en un proyecto real nunca se sube a GitHub.

Para generarlo de nuevo:
1. Crear el almacén (solo si no existe `firma/reservas-release.jks`):
   ```bash
   mkdir -p firma
   keytool -genkeypair -v -keystore firma/reservas-release.jks -alias reservas -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Revisar que `keystore.properties` tenga `storeFile=firma/reservas-release.jks`, el alias `reservas` y las contraseñas. La plantilla es `keystore.properties.example`.
3. Generar: `./gradlew :app:assembleRelease`. Resultado: `app/build/outputs/apk/release/app-release.apk`.
4. Verificar la firma (herramienta del SDK de Android):
   ```bash
   "$ANDROID_HOME"/build-tools/<versión>/apksigner verify --verbose --print-certs app/build/outputs/apk/release/app-release.apk
   ```
   Debe decir `Verifies` y mostrar el certificado del almacén.

> El almacén anterior (`app/reservas.jks`) y su contraseña estuvieron publicados en el repositorio y ya no se usan: el APK actual está firmado con `firma/reservas-release.jks`.

## Organización del equipo
- Control de versiones: GitHub (ramas por funcionalidad y pull requests).
- Planificación: Trello https://trello.com/b/diQTm4y4/reservas-escuela-militar-dsy1105

| Integrante | Responsabilidad principal |
|---|---|
| Luis Romero | Base de datos Room (entidad, DAO, migración) y Repository; creación de usuario y login; sesión con token cifrado en el teléfono. Conexión de la app con el backend (`ReservaRemoteRepository`, cambios en `ReservaViewModel`, cancelar solicitud). Quitar foto de perfil. Mejoras de interfaz y accesibilidad: tema claro y oscuro, tamaño de texto, barra inferior, buscador, favoritos, configuración por secciones y paleta. APK firmado. Pruebas unitarias de esas partes |
| Martín Valdés | Backend: servicios de cuentas (clave en hash y token de sesión), recintos y reservas; reglas por rol, validaciones y choque de horarios. Panel de administrador y gestión de recintos. Pruebas unitarias del backend |
| Bastián Henríquez | Navegación, pantallas de recintos, cámara, calendario, huella digital, consumo de la API del clima y animaciones. Estados de carga, protección de rutas por rol y configuración de cobertura. Pruebas unitarias de esas partes |

La tabla sigue el historial de commits del repositorio.

## Evidencia de trabajo colaborativo
- Commits por persona (gráfico de GitHub): https://github.com/GGJP-LBM/reservas-escuela-militar/graphs/contributors
- Ramas por funcionalidad y Pull Requests: https://github.com/GGJP-LBM/reservas-escuela-militar/pulls?q=is%3Apr
- Conteo por persona desde la terminal: `git shortlog -sn --no-merges`
- Tablero de tareas en Trello (enlace arriba).

## Backend: tres servicios
Código en la carpeta `backend/` (Spring Boot, Kotlin, JPA y H2). Está organizado en tres servicios, cada uno con su entidad, su repositorio, su lógica y su controlador con endpoints propios:

| Servicio | Qué resuelve | Entidades | Lógica | Controlador y ruta |
|---|---|---|---|---|
| **Cuentas** | Registro, inicio de sesión, recuperación de clave, perfil y sesiones | `Usuario`, `Sesion` | `AuthService`, `CodificadorClaves` | `AuthController` · `/api/auth` |
| **Recintos** | Catálogo de recintos y su administración | `Recinto` | `RecintoService` | `RecintoController` · `/api/recintos` |
| **Reservas** | Solicitudes, reglas por rol, choque de horarios, aprobación y rechazo | `Reserva` | `ReservaService`, `PoliticaReserva` | `ReservaController` · `/api/reservas` |

Los tres se ejecutan en una misma aplicación Spring Boot (puerto 8080) y comparten la base de datos H2, que se guarda en archivo (`backend/data/`). El servicio de reservas consulta a los otros dos: al de cuentas para identificar al usuario por su token, y al de recintos para validar la capacidad.

Levantar: `cd backend` y `./gradlew bootRun` (puerto 8080).
Base URL desde el emulador: `http://10.0.2.2:8080/`
Detalle completo (parámetros, JSON y códigos de respuesta) en `backend/README.md`.

### Endpoints usados
**Propios (backend, `http://10.0.2.2:8080`)**

| Servicio | Método | Ruta | Uso |
|---|---|---|---|
| Cuentas | POST | `/api/auth/registro` | Crear cuenta |
| Cuentas | POST | `/api/auth/login` | Iniciar sesión (devuelve el token) |
| Cuentas | POST | `/api/auth/recuperar` | Recuperar la clave con la palabra secreta |
| Cuentas | GET / PUT | `/api/auth/perfil` | Consultar y modificar el perfil |
| Cuentas | POST | `/api/auth/logout` | Cerrar la sesión |
| Recintos | GET | `/api/recintos`, `/api/recintos/{id}` | Listar y consultar recintos |
| Recintos | POST / PUT / DELETE | `/api/recintos`, `/api/recintos/{id}` | Crear, editar y eliminar recintos (administrador) |
| Reservas | GET | `/api/reservas`, `/api/reservas/{id}`, `/api/reservas/usuario/{usuarioId}` | Consultar reservas |
| Reservas | POST / PUT / DELETE | `/api/reservas`, `/api/reservas/{id}` | Crear, editar y eliminar reservas |
| Reservas | PATCH | `/api/reservas/{id}/aprobar`, `/api/reservas/{id}/rechazar` | Aprobar o rechazar (administrador) |

**Externo (API pública Open-Meteo, sin clave)**

| Método | URL | Uso |
|---|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude=..&longitude=..&current=..` | Clima actual del recinto, consumido con Retrofit (`ClimaApi`) |