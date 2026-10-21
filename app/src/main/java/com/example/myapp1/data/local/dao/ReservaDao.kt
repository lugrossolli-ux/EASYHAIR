package com.example.myapp1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.myapp1.data.local.entity.ReservaEntity

@Dao
interface ReservaDao {
    // guardar una nueva reserva
    @Insert
    suspend fun insertarReserva(reserva: ReservaEntity)

    // horas ocupadas de un día
    @Query("SELECT hora FROM reservas WHERE fecha = :fecha")
    suspend fun horasOcupadas(fecha: String): List<String>

    // reservas del usuario
    @Query("SELECT * FROM reservas WHERE usuarioId = :usuarioId ORDER BY id DESC")
    suspend fun reservasDeUsuario(usuarioId: Int): List<ReservaEntity>
}
