package com.example.myapp1.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UsuarioEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val email: String,
    val rol: String
)