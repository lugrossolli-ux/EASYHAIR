# EasyHair — App móvil

Aplicación Android para la peluquería y centro de estética **EasyHair**. Permite a los clientes revisar el catálogo de servicios y agendar horas, recibiendo un token de reserva que el staff verifica y canjea al atenderlos.

Proyecto de la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** (Duoc UC).

## Integrantes
- Franco Sepúlveda
- Luis Grossoli

## Tecnologías
- Kotlin + Jetpack Compose
- Material Design 3
- Arquitectura MVVM
- Room (SQLite) para persistencia local
- Navigation Compose

## Funcionalidades implementadas
- Catálogo de servicios con precios como pantalla principal
- Registro e inicio de sesión de usuarios con persistencia local (Room)
- Inicio de sesión solicitado solo al presionar "Agendar hora"
- Perfil del usuario con cierre de sesión

## En desarrollo
- Agendamiento: selección de servicio, peluquero, fecha y hora
- Token de reserva
- Recursos nativos: ubicación GPS y notificaciones

## Cómo ejecutar
1. Clonar el repositorio.
2. Abrir la carpeta del proyecto en Android Studio.
3. Esperar a que termine la sincronización de Gradle.
4. Ejecutar en un emulador o dispositivo con Android 7.0 (API 24) o superior.
