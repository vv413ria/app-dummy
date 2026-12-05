package edu.marinValeria.appdummy.data.datasource.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import edu.marinValeria.appdummy.data.model.Libro

// R4: @Database con exportSchema = true (el esquema se exporta a app/schemas)
// R16: versión 2 porque Libro tiene una columna nueva (actualizado_en)
@Database(entities = [Libro::class], version = 2, exportSchema = true)
@TypeConverters(Converters::class) // R3: converters registrados en la base de datos
abstract class AppDatabase : RoomDatabase() {
    abstract fun librosDao(): LibrosDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // R4: instancia única obtenida con getDatabase()
        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "appdummy_database"
                )
                    // Si cambia el esquema, borra y recrea la BD (se explica en el README)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
    }

}