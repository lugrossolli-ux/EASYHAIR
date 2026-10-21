package com.example.myapp1.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

//id del canal donde van las notificaciones de reservas
const val CANAL_RESERVAS= "reservas"

// crea el canal de notificaciones (obligatorio desde Android 8)
fun crearCanal(context: Context){
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
        val canal = NotificationChannel(CANAL_RESERVAS, "Reservas", NotificationManager.IMPORTANCE_HIGH)
        val manager = context.getSystemService(NotificationManager:: class.java)
        manager.createNotificationChannel(canal)
    }
}

//muestra una notificacion con un titulo y un mensaje
fun mostrarNotificacion(context: Context, titulo: String, mensaje: String){
    //desde Android 13 hay que tener el permiso; si no lo dio, no se hace nada
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
        != PackageManager.PERMISSION_GRANTED
    ){
        return
    }

    crearCanal(context)

    val notificacion = NotificationCompat.Builder(context, CANAL_RESERVAS)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle(titulo)
        .setContentText(mensaje)
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(1, notificacion)
}
