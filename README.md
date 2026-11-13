# EasyHair — App móvil

Aplicación Android para la peluquería y centro de estética **EasyHair** (Maipú, Santiago). La idea nace de un caso real: la peluquería agendaba las horas por mensajes, lo que generaba citas superpuestas y reservas sin confirmar. Con la app el cliente revisa el catálogo, agenda su hora con el peluquero que prefiera y recibe un **código QR** de su reserva; el staff ve su agenda del día, escanea ese QR para atenderlo y registra los insumos que usó, que después aprueba la administradora.

Proyecto de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (Duoc UC), Evaluación Parcial 2 y 3.

**Versión 2.0:** la app ahora trabaja con un backend de **microservicios Spring Boot** desplegado en **AWS**, con la base de datos en **Supabase**.

## Integrantes
- Franco Sepúlveda Romero
- Luis Grossoli Fica

## Enlaces
| Qué | Dónde |
|---|---|
| Backend (microservicios) | https://github.com/Sepu5/easyhair-backend |
| API en la nube (gateway) | `http://54.152.113.142/api/` |
| Documentación de la API (Swagger) | `http://54.152.113.142/swagger-ui.html` |
| Diagramas | rama [`documents`](https://github.com/lugrossolli-ux/EASYHAIR/tree/documents/documents) |
| Trello | https://trello.com/b/M5Qf1Xa1/easyhair |

## Arquitectura
```
App Android (MVVM) --Retrofit + token JWT--> gateway-service (AWS EC2, puerto 80)
                                                 ├── auth-service        registro, login, JWT
                                                 ├── catalogo-service    servicios y peluqueros
                                                 ├── reservas-service    reservas, estados y bloqueos
                                                 ├── inventario-service  materiales, consumos y compras
                                                 └── finanzas-service    ingresos y egresos
                                                          └── Supabase (PostgreSQL, un esquema por servicio)
```
- Cada microservicio corre en su propio contenedor **Docker** y se levantan juntos con **docker compose** en una instancia **EC2 t3.medium** con **IP elástica**.
- El **gateway** es la única puerta de entrada: valida el token y reenvía a cada servicio.
- En el teléfono, **Room (SQLite)** guarda el usuario que inició sesión (id, nombre, correo y rol) y una copia de las reservas para verlas sin conexión; **DataStore** guarda el token.

## Tecnologías
- Kotlin + Jetpack Compose (Material Design 3)
- Arquitectura **MVVM** (Screen → ViewModel → Model / datos)
- **Retrofit + OkHttp** con un interceptor que agrega el token `Bearer` a cada petición
- **Room** (SQLite) para la sesión y la caché de reservas
- **DataStore** para el token y el rol
- Navigation Compose con barra inferior distinta según el rol
- Coroutines (`viewModelScope`)
- ZXing para generar y leer códigos QR
- osmdroid + Google Play Services Location para el mapa y el GPS

## Funcionalidades
### Cliente
- Catálogo de servicios con fotos y precios, cargado desde la API (se puede ver sin iniciar sesión).
- Registro e inicio de sesión contra **auth-service**, con validaciones por campo.
- Agendar hora: uno o más servicios, **peluquero** (o "sin preferencia"), día y hora. Solo se muestran las horas libres reales.
- Al agendar: mensaje, **vibración** y **notificación**.
- "Mis horas agendadas" con el **código QR** de cada reserva, su estado, y los botones **Reprogramar** y **Cancelar**.
- Perfil: ver y editar nombre, correo y contraseña (se guarda en el backend).
- "Cómo llegar": mapa con la ubicación del usuario (GPS) y la ruta a la peluquería.

### Staff (Trabajador/a)
Las cuentas con correo `@easyhair.cl` tienen rol **STAFF** (lo asigna auth-service) y se asocian a su peluquero por el correo.
- **Agenda de hoy:** reservas del día con su estado, resumen de lo atendido y lo vendido, y botón **"No asistió"**.
- **Mis ventas:** historial de servicios atendidos y el total.
- **Mis turnos:** bloquear o liberar horas (colación, trámites); esas horas dejan de aparecer libres para los clientes.
- **Escanear QR:** abre la cámara, muestra la reserva y la marca como **atendida** (el ingreso se registra solo en finanzas).
- **Insumos:** registrar el material usado; queda **pendiente** hasta que la administradora lo aprueba (ahí se descuenta el stock). "Mis registros" muestra el estado de cada uno.

### Recursos nativos usados
| Recurso | Permiso | Dónde se usa |
|---|---|---|
| Cámara | `CAMERA` | Escanear el QR de la reserva (staff) |
| GPS | `ACCESS_FINE_LOCATION` | Pantalla "Cómo llegar" |
| Notificaciones | `POST_NOTIFICATIONS` | Aviso al agendar una hora |
| Vibración | `VIBRATE` | Al agendar y al validar un QR |
| Internet | `INTERNET` | Conexión con el backend |

### Animaciones
- Transición al cambiar de pestaña, en el `NavHost`.
- Las tarjetas del catálogo aparecen deslizándose hacia arriba.
- En Agendar: las horas aparecen al elegir el día, el resumen crece con `animateContentSize` y el total cambia con `AnimatedContent`.
- En Perfil: cambio animado entre "ver perfil" y "editar perfil".
- Al validar un QR la tarjeta de la reserva tiembla mientras el teléfono vibra.

## Estructura del proyecto
```
com.example.myapp1
├── ui
│   ├── screen        Pantallas de cliente (Catálogo, Agendar, Perfil, Login, Registro, Cómo llegar)
│   │                 y de staff (Agenda de hoy, Escanear, Insumos, Mis ventas, Mis turnos)
│   ├── navigation    NavGraph con las rutas y la barra inferior según el rol
│   ├── components    Header, Footer y componentes del staff
│   └── theme         Colores (Paleta.kt) y tema
├── viewmodel         Login, Register, Catalogo, Agenda, Perfil, Escanear y Staff
├── model             Estado de cada pantalla (AgendaModel, StaffModel, ...)
├── data              Room (entities, DAO, AppDatabase) y TokenDataStore
├── network           Retrofit: RetrofitClient, ApiService y modelos de la API
└── util              Notificaciones, vibración y QR
```

## Cómo ejecutar
1. Clonar el repositorio:
   ```
   git clone https://github.com/lugrossolli-ux/EASYHAIR.git
   ```
2. Abrir la carpeta en **Android Studio** y esperar la sincronización de Gradle.
3. Ejecutar en un emulador o celular con **Android 7.0 (API 24) o superior**.
4. La app usa el backend en AWS (`BASE_URL` en `network/RetrofitClient.kt`). Para usar el backend local con Docker, cambiarla a `http://10.0.2.2/api/`.
5. Para probar el rol de staff, entrar con una cuenta `@easyhair.cl` que esté registrada como peluquero en catalogo-service.
6. Para probar el escáner en el emulador: en *Extended controls → Camera* se puede poner una imagen del QR en la escena virtual.

> La instancia de AWS es del AWS Academy Learner Lab: si el laboratorio está apagado la app muestra "No se pudo conectar con el servidor".

## APK firmada
La APK de la versión 2.0 está en los *Releases* del repositorio. Para generarla: **Build → Generate Signed App Bundle or APK → APK → release**. El keystore se guarda fuera del repositorio y no se sube a GitHub.

## Trabajo colaborativo
- Planificación en **Trello** con épicas y tareas (Por hacer / En progreso / Testing / Terminado), con capturas de las pruebas en cada tarjeta.
- **Git Flow:** `main` tiene las versiones entregadas, `desarrollo` junta todo, y cada tarea se hace en su rama `tarea/...` con un **Pull Request** que revisa y aprueba el compañero.

### Ramas y quién las hizo
#### Versión 1.0
| Rama | Qué se hizo | Integrante |
|---|---|---|
| `tarea/pantallas-navegacion` | Pantallas base y navegación | Luis Grossoli |
| `tarea/agenda` | Agendar hora: servicio, día y hora | Franco Sepúlveda |
| `tarea/perfil` | Perfil con datos del usuario y validación | Franco Sepúlveda |
| `tarea/gps` | Cómo llegar con GPS, varios servicios en la agenda, errores por campo | Luis Grossoli |
| `arregloshome` | Imágenes del catálogo, botón Cómo llegar y cambios estéticos | Luis Grossoli |
| `tarea/notificaciones` | Notificación y vibración al agendar | Franco Sepúlveda |
| `tarea/qr` | QR de la reserva, escáner con cámara y rol staff | Franco Sepúlveda |
| `tarea/mejorar-perfil` | Editar perfil (nombre, correo y contraseña) | Franco Sepúlveda |
| `tarea/animaciones` y `tarea/animaciones-pantallas` | Animaciones en varias pantallas | Franco Sepúlveda |
| `tarea/iconos-formularios` | Íconos en formularios y Footer | Franco Sepúlveda |
| `tarea/readme` | README de la versión 1.0 | Franco Sepúlveda |

#### Versión 2.0 (conexión con los microservicios)
| Rama | Qué se hizo | Integrante |
|---|---|---|
| `tarea/android-conexion-login` | Retrofit, login y registro con auth-service, sesión en Room | Luis Grossoli |
| `tarea/android-catalogo` | Catálogo y peluqueros desde la API | Luis Grossoli |
| `tarea/android-registro-perfil` | Perfil conectado a la API | Luis Grossoli |
| `tarea/android-agenda` | Agendar con peluquero, mis reservas y cancelar con la API | Luis Grossoli |
| `tarea/android-cache-reservas` | Reservas guardadas en Room para verlas sin conexión | Luis Grossoli |
| `tarea/android-qr` | Escanear QR y marcar la reserva como atendida | Luis Grossoli |
| `tarea/android-detalle-id` | Detalle del servicio por id | Luis Grossoli |
| `tarea/android-staff` | Agenda de hoy, insumos, mis ventas, mis turnos, reprogramar y conexión con AWS | Franco Sepúlveda |
| `tarea/arreglo-registro-staff` | El staff recién registrado entra a su agenda | Franco Sepúlveda |
| `documents` | Diagramas de arquitectura, base de datos, flujos y navegación | Franco Sepúlveda |
| `tarea/readme-v2` | Este README | Franco Sepúlveda |

## Próximos pasos
- Portal web para la administradora (Fullstack) con **Auth0**: precios, peluqueros, aprobación de insumos, inventario y finanzas.
