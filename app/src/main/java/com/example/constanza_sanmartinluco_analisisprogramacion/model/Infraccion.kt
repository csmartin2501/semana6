package com.example.constanza_sanmartinluco_analisisprogramacion.model

data class Infraccion(
    val id: Long,
    val rut: String,
    val local: String,
    val direccion: String,
    val infraccion: String,
    val fecha: Long
)
