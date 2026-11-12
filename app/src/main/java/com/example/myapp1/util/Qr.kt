package com.example.myapp1.util

import android.graphics.Bitmap
import com.example.myapp1.data.local.entity.ReservaEntity
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder


//texto que va dentro del QR de una reserva
fun textoQr(reserva: ReservaEntity): String =
    "EASYHAIR|${reserva.id}|${reserva.servicio}|${reserva.fecha}|${reserva.hora}"


//convierte el texto en una imagen QR
fun generarQr(texto: String):Bitmap =
    BarcodeEncoder().encodeBitmap(texto, BarcodeFormat.QR_CODE, 400, 400)

//revisa que el QR sea de EasyHair y arma el mensaje con los datos
//si no es valido devolverá null
fun leerQr(texto: String): String? {
    val partes = texto.split("|")
    if (partes.size != 5 || partes[0] != "EASYHAIR"){
        return null
    }
    return "Reserva #${partes[1]}\n${partes[2]}\n${partes[3]} a las ${partes[4]}"
}

//saca el id de la reserva del QR (el segundo campo)
//si el QR no es de EasyHair o el id no es un número, devuelve null
fun idReservaDeQr(texto: String): Long? {
    val partes = texto.split("|")
    if (partes.size != 5 || partes[0] != "EASYHAIR"){
        return null
    }
    return partes[1].toLongOrNull()
}