package edu.marinValeria.appdummy.data.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

// R1: @Entity(tableName = "libros"), clave primaria id: String y columnas en snake_case con @ColumnInfo
@Entity(
    tableName = "libros",
    indices = [Index(value = ["titulo"])]
)
data class Libro(
    @PrimaryKey val id: String,
    val titulo: String = "",
    val autor: String = "",
    val year: Int? = null,
    val isbn: String = "",
    val cover: String? = null,
    @ColumnInfo(name = "es_favorito") val esFavorito: Boolean = false,
    val leido: Boolean = false
)