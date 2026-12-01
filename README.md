# Reservas Escuela Militar

Aplicación móvil Android para solicitar y administrar reservas de recintos deportivos de la Escuela Militar.
Proyecto de la asignatura **DSY1105 Desarrollo de Aplicaciones Móviles** (Evaluación Parcial 2 y 3).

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
- Lista y detalle de recintos deportivos.
- Solicitud de reserva con validaciones: fecha no pasada, capacidad máxima y **choque de horarios**.
- "Mis reservas" con estado (pendiente, aprobada, rechazada).
- Panel de administrador para aprobar o rechazar solicitudes.
- Foto de perfil con la **cámara** (recurso nativo, con permiso en tiempo de ejecución).
- Agregar reserva aprobada al **calendario** del dispositivo (recurso nativo).
- Persistencia local con **Room (SQLite)**.
- Animaciones: transiciones entre pantallas, mensajes de error animados, tarjetas animadas y cambio animado de color de estado.

## Arquitectura
Patrón **MVVM**:
- `model/`: entidades Room (Usuario, Recinto, Reserva).
- `data/`: DAOs, base de datos y Repository.
- `viewmodel/`: AuthViewModel, ReservaViewModel, RecintoViewModel (estado con StateFlow).
- `ui/screens` y `ui/components`: pantallas y componentes con Jetpack Compose y Material 3.
- `navigation/`: Navigation Compose.
- `util/`: acceso al calendario.

## Tecnologías
Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room, StateFlow, Coil.
Trello: https://trello.com/b/WkOTTXr2/reservas-escuela-militar-dsy1105

## Cómo ejecutar
1. Instalar Android Studio.
2. Clonar el repositorio: `git clone <URL del repositorio>`
3. Abrir el archivo build.gradle.kts que esta fuera de la carpeta app
4. Crear un emulador o conectar un teléfono Android.
5. Presionar **Run**.

**Usuario administrador de prueba:** `admin@em.cl` / `Admin123`

## Organización del equipo
- Control de versiones: GitHub (ramas por funcionalidad y pull requests).
- Planificación: Trello _(pegar el enlace del tablero)_.

| Integrante | Responsabilidad principal |
|---|---|
| Luis Romero | Base de datos Room, Repository, creación de usuario y login |
| Martín Valdés | Reservas, validaciones, choque de horarios y panel de administrador |
| Bastián Henríquez | Navegación, pantallas de recintos, cámara, calendario y animaciones |



## Microservicio (backend)
Código en la carpeta backend/ (Spring Boot, Kotlin, H2).
Levantar: cd backend && ./gradlew bootRun (puerto 8080).
Base URL desde el emulador: http://10.0.2.2:8080/
Detalle de endpoints en backend/README.md.
