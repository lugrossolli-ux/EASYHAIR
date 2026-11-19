# Documentación EasyHair

Diagramas del proyecto EasyHair (DSY1105 – Desarrollo de Aplicaciones Móviles, Duoc UC).
Cada diagrama está como imagen (`.png`) y como código Mermaid (`.mmd`) para poder editarlo.

- App Android: este repositorio
- Backend (microservicios): `Sepu5/easyhair-backend`
- Backend en la nube: `http://54.152.113.142/api/` (AWS EC2, IP elástica)
- Documentación de la API (Swagger): `http://54.152.113.142/swagger-ui.html`

## 1. Arquitectura

![Arquitectura](01-arquitectura.png)

- La app usa **MVVM**: las pantallas (Compose) hablan con los ViewModels, y estos llaman a la API con **Retrofit** y guardan la sesión y la caché en **Room (SQLite)**.
- Todas las peticiones entran por el **gateway** (puerto 80 en AWS), que valida el **token JWT** y reenvía a cada microservicio. Las rutas públicas son login, registro y ver el catálogo.
- Hay **6 microservicios Spring Boot**, cada uno en su propio **contenedor Docker**, y se levantan juntos con **docker compose** en una instancia **EC2 t3.medium** con IP elástica.
- La base de datos es una sola **PostgreSQL en Supabase**, separada en **un esquema por microservicio** (cada servicio solo usa sus tablas).
- Los servicios se comunican entre ellos por HTTP: reservas pide un peluquero libre a catálogo y avisa a finanzas cuando se atiende una reserva; inventario avisa a finanzas cuando se registra una compra.

## 2. Modelo de datos

![Modelo de datos](02-modelo-datos.png)

| Esquema | Tablas | Microservicio |
|---|---|---|
| autenticacion | usuarios | auth-service |
| catalogo | servicios, peluqueros | catalogo-service |
| reservas | reservas, bloqueos | reservas-service |
| inventario | materiales, consumos, compras | inventario-service |
| finanzas | movimientos | finanzas-service |

- Las líneas **continuas** son claves foráneas reales (dentro del mismo esquema).
- Las líneas **punteadas** son referencias por id entre esquemas distintos: como cada microservicio tiene su propia base, no hay FK entre ellos; por eso se guardan también algunos nombres (por ejemplo `nombre_cliente` o `nombre_material`) para no tener que consultar otro servicio.
- La contraseña se guarda encriptada con **BCrypt**. El rol es `STAFF` si el correo termina en `@easyhair.cl`; si no, `CLIENTE`.

## 3. Flujo de una reserva (cliente → staff → finanzas)

![Flujo de una reserva](03-flujo-reserva.png)

1. El cliente inicia sesión, ve las horas libres y agenda (con un peluquero o "sin preferencia").
2. La reserva queda **PENDIENTE** y la app muestra su **código QR**.
3. El día de la cita el staff escanea el QR con la cámara, ve la reserva y la marca como **ATENDIDA**.
4. reservas-service registra automáticamente el **ingreso** en finanzas.

Estados de una reserva: `PENDIENTE` → `ATENDIDA` / `CANCELADA` / `NO_ASISTIO`. Solo las pendientes se pueden cancelar o reprogramar.

## 4. Flujo de insumos (staff → administradora → inventario y finanzas)

![Flujo de insumos](04-flujo-insumos.png)

1. El staff registra el material que usó (cantidad, reserva opcional y comentario). Queda **PENDIENTE**.
2. La administradora lo **aprueba** o **rechaza**. Al aprobar se descuenta el stock (si no alcanza, responde 409).
3. Cuando se compra material, se suma el stock y se registra el **egreso** en finanzas.

## 5. Navegación de la app por rol

![Navegación por rol](05-navegacion-app.png)

- **Sin sesión:** catálogo, detalle de servicio y "Cómo llegar". Al agendar se pide iniciar sesión.
- **Cliente:** Catálogo · Agendar hora (con Mis reservas, QR, reprogramar y cancelar) · Perfil.
- **Staff:** Catálogo · Agenda de hoy (No asistió, Mis ventas, Mis turnos) · Escanear QR · Insumos · Perfil.

Recursos nativos: GPS ("Cómo llegar"), notificaciones y vibración (al agendar), cámara y vibración (escanear QR).

## 6. Arquitectura del proyecto Android (MVVM por rol)

![Arquitectura de la app](06-arquitectura-app.png)

- **Vista (ui):** pantallas en Jetpack Compose con Material 3. `NavGraph` muestra unas u otras según el rol (CLIENTE o STAFF).
- **ViewModel:** cada pantalla tiene su `ViewModel` con un `uiState` (`mutableStateOf`). Ahí está la lógica, las validaciones y las llamadas a datos.
- **Model:** clases de estado de cada pantalla (`LoginModel`, `AgendaModel`, `StaffModel`, etc.).
- **Datos locales:** Room (SQLite) guarda el usuario y las reservas como caché; DataStore guarda el token JWT.
- **Datos remotos:** Retrofit (`RetrofitClient` + `ApiService`) llama al gateway en AWS.
- **Recursos nativos (util):** notificaciones, vibración, QR con ZXing, cámara y GPS para "Cómo llegar".
