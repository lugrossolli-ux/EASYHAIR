package com.example.myapp1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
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

    // ---------- caché de las reservas que devuelve la API ----------

    // guarda (o reemplaza) las reservas que llegaron de la API
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarReservas(reservas: List<ReservaEntity>)

    // últimas reservas guardadas del usuario (las más nuevas primero)
    @Query("SELECT * FROM reservas WHERE usuarioId = :usuarioId ORDER BY fecha DESC, hora DESC")
    suspend fun reservasGuardadas(usuarioId: Int): List<ReservaEntity>

    @Query("DELETE FROM reservas WHERE usuarioId = :usuarioId")
    suspend fun borrarDeUsuario(usuarioId: Int)

    // para cerrar sesión
    @Query("DELETE FROM reservas")
    suspend fun borrarTodas()
}