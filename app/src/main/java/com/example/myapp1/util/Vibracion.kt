package com.example.myapp1.util

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log

//hará que vibre el telefono por los milisegundos indicados
fun vibrar(context: Context, milisegundos: Long){
    //1. obtener el vibrador del telefono
    val vibrador: Vibrator = if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.S){
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator
    }else{
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    //2. vibrar
    if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
        vibrador.vibrate(VibrationEffect.createOneShot(milisegundos, VibrationEffect.DEFAULT_AMPLITUDE))
    }else{
        @Suppress("DEPRECATION")
        vibrador.vibrate(milisegundos)
    }
    Log.d("Vibracion","Vibrando $milisegundos ms")
}