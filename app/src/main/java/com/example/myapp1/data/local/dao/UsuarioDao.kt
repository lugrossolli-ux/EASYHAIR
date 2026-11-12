package com.example.myapp1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.myapp1.data.local.entity.UsuarioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsuarioDao {
    // Guarda el usuario que devuelve el backend (si ya existe, lo reemplaza)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarUsuario(user: UsuarioEntity)

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): UsuarioEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun getUserById(id: Int): UsuarioEntity?

    @Update
    suspend fun actualizarUsuario(user: UsuarioEntity)

    // Para cerrar sesión o cambiar de usuario
    @Query("DELETE FROM users")
    suspend fun borrarTodos()
    @Query("SELECT * FROM users LIMIT 1")
    fun usuarioActual(): Flow<UsuarioEntity?>
}