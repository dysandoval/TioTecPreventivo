package com.example.tiotecpreventivo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [HistorialEvaluacionEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun historialEvaluacionDao(): HistorialEvaluacionDao

    companion object {
        private val Migracion1A2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE historial_evaluaciones ADD COLUMN espacioLocal TEXT")
            }
        }

        @Volatile
        private var instancia: AppDatabase? = null

        fun obtenerInstancia(context: Context): AppDatabase {
            return instancia ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "tiotec_preventivo_database"
                ).addMigrations(Migracion1A2).build().also { baseDeDatos ->
                    instancia = baseDeDatos
                }
            }
        }
    }
}