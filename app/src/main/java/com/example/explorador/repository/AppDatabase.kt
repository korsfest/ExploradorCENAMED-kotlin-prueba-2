package com.example.explorador.repository

import android.content.Context
import androidx.room.*
import com.example.explorador.model.ProyectoSeguidoEntity

@Dao
interface ProyectoSeguidoDao {
    @Query("SELECT proyectoId FROM proyectos_seguidos")
    suspend fun obtenerIdsSeguidos(): List<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun seguirProyecto(proyecto: ProyectoSeguidoEntity)

    @Query("DELETE FROM proyectos_seguidos WHERE proyectoId = :proyectoId")
    suspend fun dejarDeSeguir(proyectoId: Int)
}

@Database(entities = [ProyectoSeguidoEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun proyectoSeguidoDao(): ProyectoSeguidoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cenamad_local.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}