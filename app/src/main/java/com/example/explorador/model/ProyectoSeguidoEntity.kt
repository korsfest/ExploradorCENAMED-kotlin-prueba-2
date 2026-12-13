package com.example.explorador.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "proyectos_seguidos")
data class ProyectoSeguidoEntity(
    @PrimaryKey val proyectoId: Int,
    val titulo: String,
    val lineaNombre: String,
    val fechaSeguimiento: Long = System.currentTimeMillis()
)