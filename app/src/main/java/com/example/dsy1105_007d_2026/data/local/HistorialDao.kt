package com.example.dsy1105_007d_2026.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow
import androidx.room.OnConflictStrategy

@Dao
interface HistorialDao {

    @Insert
    suspend fun insertar(historial: HistorialEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(lista: List<HistorialEntity>)

    @Query("DELETE FROM historial WHERE oportunidadId = :oportunidadId AND id NOT IN (:ids)")
    suspend fun borrarQueNoEstan(oportunidadId: Long, ids: List<Long>)

    @Query("SELECT * FROM historial WHERE oportunidadId = :id ORDER BY id DESC")
    fun getPorOportunidad(id: Long): Flow<List<HistorialEntity>>
}