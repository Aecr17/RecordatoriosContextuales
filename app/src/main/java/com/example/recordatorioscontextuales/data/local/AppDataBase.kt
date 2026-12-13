package com.example.recordatorioscontextuales.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [RecordatorioEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun recordatorioDao(): RecordatorioDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(
                database: SupportSQLiteDatabase
            ) {
                database.execSQL("""
                    CREATE TABLE recordatorios_nueva (
                        id INTEGER NOT NULL,
                        titulo TEXT NOT NULL,
                        descripcion TEXT NOT NULL,
                        categoria TEXT NOT NULL,
                        prioridad TEXT NOT NULL,
                        estado TEXT NOT NULL,
                        fechaVencimiento TEXT,
                        latitud REAL,
                        longitud REAL,
                        descripcionUbicacion TEXT,
                        aviso TEXT,
                        sincronizado INTEGER NOT NULL,
                        usuarioUid TEXT NOT NULL,
                        eliminado INTEGER NOT NULL,
                        PRIMARY KEY(id, usuarioUid)
                    )
                """)

                database.execSQL("""
                    INSERT INTO recordatorios_nueva (
                        id, titulo, descripcion, categoria,
                        prioridad, estado, fechaVencimiento,
                        latitud, longitud, descripcionUbicacion,
                        aviso, sincronizado, usuarioUid, eliminado
                    )
                    SELECT
                        id, titulo, descripcion, categoria,
                        prioridad, estado, fechaVencimiento,
                        latitud, longitud, descripcionUbicacion,
                        aviso, sincronizado, '', 0
                    FROM recordatorios
                """)

                database.execSQL(
                    "DROP TABLE recordatorios"
                )

                database.execSQL(
                    "ALTER TABLE recordatorios_nueva RENAME TO recordatorios"
                )
            }
        }

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "recordatorios_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}