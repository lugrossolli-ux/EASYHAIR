package com.example.myapp1.model

data class PerfilModel(

   val nombre : String = "",
   val email : String = "",
   val password : String = "",
   val confirmar : String = "",
   val nombreError : String? = null,
   val emailError : String? = null,
   val passwordError : String? = null,
   val confirmarError : String? = null
)
