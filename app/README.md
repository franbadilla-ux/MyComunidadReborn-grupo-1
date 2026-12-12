# Comunidad – Gestión móvil de oportunidades y activaciones corporativas

Proyecto del **Caso 007D** · Asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** · Duoc UC

**Integrantes (Equipo N° __):**
- Nombre Apellido 1
- Nombre Apellido 2

---

## 1. ¿Qué hace la app?

App Android para registrar y gestionar oportunidades comerciales y activaciones corporativas (ferias, conciertos, activaciones de marca). Cada usuario entra con un rol y ve solo lo que le corresponde.

| Rol | Qué puede hacer |
|---|---|
| **Admin** | Todo |
| **Ejecutivo** | Registrar oportunidades, gestiones y propuestas, actividades |
| **Supervisor** | Lista de oportunidades, supervisión (estado, prioridad, reasignar, historial) |
| **Coordinador** | Lista de oportunidades y gestión de actividades |

Todos los roles pueden ver y editar su perfil y consultar los feriados de Chile.

Funciones principales: login, registro, recuperar contraseña, modificar perfil, CRUD de oportunidades, historial de cambios, búsqueda y filtros, escaneo de QR, ubicación por GPS, prioridad sugerida según el tipo de oportunidad, validaciones con íconos de error y animaciones de navegación.

## 2. Usuarios de prueba

| Usuario | Clave | Rol |
|---|---|---|
| admin | 123 | ADMIN |
| ejecutivo | 2662 | EJECUTIVO |
| supervisor | 6226 | SUPERVISOR |
| coordinador | 7337 | COORDINADOR |

Un registro nuevo siempre crea un usuario con rol EJECUTIVO.

## 3. Arquitectura

**App Android** (Kotlin + Jetpack Compose, patrón **MVVM**):

```
app/src/main/java/com/example/dsy1105_007d_2026/
├── data/
│   ├── local/        Room: base local (caché de oportunidades e historial)
│   ├── model/        Enums y entidades
│   ├── remote/       Retrofit: ApiClient, DTOs, Sesion
│   └── repository/   AuthRepository, OportunidadRepository
├── domain/           TipoOportunidad (sealed class), AppException (jerarquía de errores)
├── navigation/       AppNavigation (rutas y animaciones)
├── ui/ y view/       Pantallas Compose
├── utils/            Ayudantes de cámara y ubicación
└── viewmodel/        ViewModels (estado de cada pantalla)
```

**Backend:** dos microservicios independientes en Spring Boot (Kotlin) con base H2.

| Servicio | Puerto | Responsabilidad |
|---|---|---|
| `usuarios-service` | 8081 | Registro, login, recuperación, perfil, roles |
| `oportunidades-service` | 8082 | CRUD de oportunidades e historial de cambios |

El servidor es la fuente de datos. Room guarda una copia local de las oportunidades y el historial para poder consultarlos sin conexión.

### Programación orientada a objetos
- `TipoOportunidad`: clase sellada (Feria, Concierto, Activación, Otro) con polimorfismo en `prioridadSugerida`.
- `AppException`: jerarquía de errores (credenciales inválidas, sin conexión, error de servidor) traducidos desde Retrofit.

## 4. Recursos nativos del dispositivo
1. **Cámara + escáner QR** (CameraX + ML Kit): registrar una oportunidad escaneando un código.
2. **GPS / ubicación** (Play Services Location + Geocoder): botón «Usar mi ubicación» que rellena la comuna.

## 5. API externa
Feriados públicos de Chile (Nager.Date):

`GET https://date.nager.at/api/v3/PublicHolidays/{año}/CL`

Se muestra en la pantalla «Feriados de Chile» del menú.

## 6. Almacenamiento
- **Local (Room):** caché de oportunidades e historial. Permite ver los datos sin conexión.
- **Remoto (microservicios + H2):** usuarios, claves (con BCrypt) y oportunidades. Es la fuente de verdad y permite que varios usuarios y dispositivos compartan los mismos datos.

## 7. Cómo ejecutar

### 7.1 Backend
Requisitos: JDK 17 y Maven (o abrir en IntelliJ).

```
cd backend/usuarios-service
mvn spring-boot:run

cd backend/oportunidades-service
mvn spring-boot:run
```
Cada servicio se ejecuta en su propia terminal. Para empezar con datos limpios, detén el servicio y borra su carpeta `data`.

### 7.2 App
1. Abrir el proyecto en Android Studio y esperar el *Gradle Sync*.
2. En `data/remote/ApiClient.kt`, cambiar la constante `IP`:
    - **Emulador:** `10.0.2.2`
    - **Celular físico:** la IPv4 del PC (`ipconfig`, adaptador Wi-Fi), con el celular y el PC en la misma red.
3. Ejecutar en el emulador o en el celular.

Si el celular no conecta, permitir los puertos en el firewall de Windows (red privada):
```
netsh advfirewall firewall add rule name="Backend 8081-8082" dir=in action=allow protocol=TCP localport=8081-8082
```

### 7.3 APK firmado
El APK firmado está en `app/release/app-release.apk`. La firma se configura en `app/build.gradle.kts` (`signingConfigs`) con el keystore incluido en el repositorio (`app/My_comunidad.jks`).
Para generarlo: `./gradlew assembleRelease`.

> La app necesita el backend en ejecución y la IP configurada para iniciar sesión y sincronizar.

## 8. Pruebas unitarias
JUnit 4 + MockK + kotlinx-coroutines-test. **66 pruebas, todas pasan.**

Cobertura de la lógica (Run with Coverage):

| Paquete | Líneas |
|---|---|
| `viewmodel` | 91% |
| `domain` | 100% |
| `data` | 80% |

Las pantallas Compose (`ui`, `view`, `navigation`) se verificaron manualmente en un celular real.

Ejecutar: clic derecho en `app/src/test/java` → *Run Tests with Coverage*, o `./gradlew testDebugUnitTest`.

## 9. Gestión del proyecto
- Repositorio: <URL de GitHub>
- Tablero Trello: <URL de Trello>
