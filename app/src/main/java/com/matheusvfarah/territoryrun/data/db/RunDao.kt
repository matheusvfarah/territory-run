package com.matheusvfarah.territoryrun.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RunDao {
    @Insert
    suspend fun inserir(corrida: RunEntity)

    @Query("SELECT * FROM corridas ORDER BY dataMs DESC")
    fun todas(): Flow<List<RunEntity>>

    @Query("DELETE FROM corridas WHERE id = :id")
    suspend fun apagar(id: Long)
}
