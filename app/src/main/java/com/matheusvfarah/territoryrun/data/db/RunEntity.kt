package com.matheusvfarah.territoryrun.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "corridas")
data class RunEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dataMs: Long,
    val distanciaM: Double,
    val duracaoS: Long,
    val areaM2: Double,
    val pontos: Int,
)
