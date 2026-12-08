package com.example.dsy1105_007d_2026.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import androidx.room.OnConflictStrategy

@Dao
interface OportunidadDao {

    @Insert
    suspend fun insertar(oportunidad : OportunidadEntity) : Long

    @Query("SELECT * FROM oportinidades")
    fun getAll() : Flow<List<OportunidadEntity?>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodas(lista: List<OportunidadEntity>)

    @Query("DELETE FROM oportinidades WHERE id NOT IN (:ids)")
    suspend fun borrarQueNoEstan(ids: List<Long>)

    @Update
    suspend fun actualizar(oportunidad : OportunidadEntity)

    @Delete
    suspend fun eliminar(oportunidad : OportunidadEntity)

    @Query("SELECT * FROM oportinidades WHERE id = :id")
    suspend fun obtenerPorId(id : Long) : OportunidadEntity?
}