# EasyHair — App móvil

Aplicación Android para la peluquería y centro de estética **EasyHair** (Maipú, Santiago). La idea nace de un caso real: la peluquería agendaba las horas por mensajes, lo que generaba citas superpuestas y reservas sin confirmar. Con la app el cliente revisa el catálogo, agenda su hora y recibe un **código QR** de su reserva, y el staff escanea ese QR con la cámara para validarla cuando lo atiende.

Proyecto de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (Duoc UC), Evaluación Parcial 2 y 3.

## Integrantes
- Franco Sepúlveda Romero
- Luis Grossoli Fica

## Tecnologías
- Kotlin + Jetpack Compose (Material Design 3)
- Arquitectura **MVVM** (Screen → ViewModel → Model / datos)
- **Room** (SQLite) para guardar usuarios y reservas en el teléfono
- **DataStore** para guardar la sesión y el rol del usuario
- Navigation Compose con barra inferior
- Coroutines (`viewModelScope`)
- ZXing para generar y leer códigos QR
- osmdroid + Google Play Services Location para el mapa y el GPS
- Retrofit (preparado para conectar el backend en la siguiente etapa)

## Funcionalidades
### Cliente
- Catálogo de servicios con fotos y precios (pantalla principal, se puede ver sin iniciar sesión).
- Detalle de cada servicio.
- Registro e inicio de sesión con validaciones por campo (mensaje de error debajo de cada campo).
- Agendar hora: elegir uno o más servicios, el día y la hora. Las horas ya ocupadas aparecen desactivadas y se muestra un resumen con el total a pagar.
- Al agendar: mensaje Toast, **vibración** y **notificación** de "Hora agendada".
- "Mis horas agendadas" con el **código QR** de cada reserva.
- Perfil: muestra nombre, correo y rol. Botón "Editar perfil" para cambiar nombre, correo y contraseña (con validaciones).
- "Cómo llegar": mapa con la ubicación del usuario (GPS) y la ruta a la peluquería.

### Staff (Trabajador/a)
- Por ahora los correos que terminan en `@easyhair.cl` entran como staff (es temporal hasta tener el backend).
- Pestaña "Escanear QR": abre la cámara, lee el QR del cliente y muestra si la reserva es válida.

### Recursos nativos usados
| Recurso | Permiso | Dónde se usa |
|---|---|---|
| Cámara | `CAMERA` | Escanear el QR de la reserva (staff) |
| GPS | `ACCESS_FINE_LOCATION` | Pantalla "Cómo llegar" |
| Notificaciones | `POST_NOTIFICATIONS` | Aviso al agendar una hora |
| Vibración | `VIBRATE` | Al agendar y al validar un QR |

### Animaciones
- Transición (aparece / se desvanece) al cambiar de pestaña, en el `NavHost`.
- Las tarjetas del catálogo aparecen deslizándose hacia arriba.
- En Agendar: las horas aparecen al elegir el día, el resumen aparece y crece con `animateContentSize` y el total cambia con `AnimatedContent`.
- En Perfil: cambio animado entre "ver perfil" y "editar perfil" (`AnimatedVisibility`).
- Al validar un QR la tarjeta de la reserva tiembla mientras el teléfono vibra.

## Estructura del proyecto
```
com.example.myapp1
├── ui
│   ├── screen        Pantallas (Catálogo, Agendar, Perfil, Login, Registro, Escanear, Cómo llegar...)
│   ├── navigation    NavGraph con las rutas y la barra inferior
│   ├── components    Header y Footer
│   └── theme         Colores (Paleta.kt) y tema
├── viewmodel         LoginViewModel, RegisterViewModel, AgendaViewModel, PerfilViewModel
├── model             Estado de cada formulario (LoginModel, RegisterModel, AgendaModel, PerfilModel)
├── data              Room (entities, DAO, AppDatabase) y TokenDataStore (sesión y rol)
├── util              Notificaciones, vibración y QR
└── network           Retrofit (para el backend en la siguiente etapa)
```

## Cómo ejecutar
1. Clonar el repositorio:
   ```
   git clone https://github.com/lugrossolli-ux/EASYHAIR.git
   ```
2. Abrir la carpeta del proyecto en **Android Studio**.
3. Esperar a que termine la sincronización de Gradle.
4. Ejecutar en un emulador o celular con **Android 7.0 (API 24) o superior**.
5. Para probar el rol de staff, registrarse con un correo que termine en `@easyhair.cl`.
6. Para probar el escáner en el emulador: en *Extended controls → Camera* se puede poner una imagen del QR en la escena virtual.

> En Android 13 o superior la app pide permiso de notificaciones al entrar a Agendar, y permiso de ubicación al abrir "Cómo llegar".

## Trabajo colaborativo
- Planificación en **Trello**: https://trello.com/b/M5Qf1Xa1/easyhair (épicas y tareas en Por hacer / En progreso / Testing / Terminado).
- Usamos **Git Flow**: la rama `main` tiene las versiones entregadas, `desarrollo` es donde se junta todo, y cada tarea se hace en su propia rama `tarea/...`.
- Cada tarea se sube con un **Pull Request** hacia `desarrollo`, y el compañero lo revisa y lo aprueba antes del merge.

### Ramas y quién las hizo
| Rama | Qué se hizo | Integrante |
|---|---|---|
| `tarea/pantallas-navegacion` | Pantallas base y navegación | Luis Grossoli |
| `tarea/agenda` | Agendar hora: servicio, día y hora | Franco Sepúlveda |
| `tarea/perfil` | Perfil con datos del usuario y validación | Franco Sepúlveda |
| `tarea/gps` | Cómo llegar con GPS, varios servicios en la agenda, errores por campo en login y registro | Luis Grossoli |
| `arregloshome` | Imágenes del catálogo, botón Cómo llegar y cambios estéticos | Luis Grossoli |
| `tarea/notificaciones` | Notificación y vibración al agendar | Franco Sepúlveda |
| `tarea/qr` | QR de la reserva, escáner con cámara y rol staff | Franco Sepúlveda |
| `tarea/mejorar-perfil` | Editar perfil (nombre, correo y contraseña) | Franco Sepúlveda |
| `tarea/animaciones` y `tarea/animaciones-pantallas` | Animaciones en Escanear, Perfil, Catálogo, Agendar y cambio de pestaña | Franco Sepúlveda |
| `tarea/readme` | Este README | Franco Sepúlveda |

## Próximos pasos
- Backend con microservicios en **Spring Boot** (login con token firmado y roles desde el servidor).
- Portal web para la administradora: precios, historial de reservas, inventario y ganancias.
