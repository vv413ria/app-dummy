package edu.marinValeria.appdummy.data.datasource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import edu.marinValeria.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

// R2: lecturas reactivas con Flow (SIN suspend) y escrituras suspend
@Dao
interface LibrosDao {

    // ─── R2: lecturas reactivas ───────────────────────────────────────────
    @Query("SELECT * FROM libros ORDER BY year DESC")
    fun observarTodos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE es_favorito = 1 ORDER BY titulo ASC")
    fun observarFavoritos(): Flow<List<Libro>>

    @Query("SELECT * FROM libros WHERE id = :id")
    fun observarPorId(id: String): Flow<Libro?>

    // R21: la búsqueda se resuelve en SQL (autor vacío = todos los autores)
    @Query(
        """SELECT * FROM libros
           WHERE titulo LIKE '%' || :busqueda || '%'
             AND (:autor = '' OR autor = :autor)
           ORDER BY year DESC"""
    )
    fun observarPorTitulo(busqueda: String, autor: String): Flow<List<Libro>>

    // Para los chips de filtro por autor del listado
    @Query("SELECT DISTINCT autor FROM libros WHERE autor != '' ORDER BY autor ASC")
    fun observarAutores(): Flow<List<String>>

    // ─── Lecturas puntuales (suspend) ─────────────────────────────────────
    @Query("SELECT * FROM libros WHERE id = :id")
    suspend fun obtenerPorId(id: String): Libro?

    // R17: libros cuya última sincronización es anterior al límite
    @Query("SELECT * FROM libros WHERE actualizado_en < :limite")
    suspend fun obtenerCaducados(limite: Long): List<Libro>

    // ─── R2: escrituras suspend ───────────────────────────────────────────
    // IGNORE: si el libro ya existe no lo toca. Devuelve -1 por cada fila ignorada
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarIgnorando(libros: List<Libro>): List<Long>

    // Actualiza SOLO los campos que vienen de la API (no toca es_favorito ni leido)
    // R16: también actualiza actualizado_en
    @Query(
        """UPDATE libros SET titulo = :titulo, autor = :autor, year = :year,
           isbn = :isbn, cover = :cover, actualizado_en = :actualizadoEn WHERE id = :id"""
    )
    suspend fun actualizarDesdeRed(
        id: String, titulo: String, autor: String, year: Int?, isbn: String,
        cover: String?, actualizadoEn: Long
    )

    @Query("UPDATE libros SET es_favorito = NOT es_favorito WHERE id = :id")
    suspend fun toggleFavorito(id: String)

    @Query("UPDATE libros SET leido = NOT leido WHERE id = :id")
    suspend fun toggleLeido(id: String)

    // R2: upsert que conserva el favorito. @Transaction = todo o nada
    @Transaction
    suspend fun upsertConservandoFavorito(libros: List<Libro>) {
        val resultados = insertarIgnorando(libros)
        libros.forEachIndexed { index, libro ->
            if (resultados[index] == -1L) {
                actualizarDesdeRed(
                    id = libro.id,
                    titulo = libro.titulo,
                    autor = libro.autor,
                    year = libro.year,
                    isbn = libro.isbn,
                    cover = libro.cover,
                    actualizadoEn = libro.actualizadoEn
                )
            }
        }
    }
}