package edu.marinValeria.appdummy.data.datasource.local

import edu.marinValeria.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow

// R5: envuelve el DAO. Es la ÚNICA clase que conoce LibrosDao
class LocalDataSource(private val dao: LibrosDao) {
    fun observarTodos(): Flow<List<Libro>> = dao.observarTodos()
    fun observarFavoritos(): Flow<List<Libro>> = dao.observarFavoritos()
    fun observarPorId(id: String): Flow<Libro?> = dao.observarPorId(id)
    fun observarPorTitulo(busqueda: String, autor: String = ""): Flow<List<Libro>> =
        dao.observarPorTitulo(busqueda, autor)
    fun observarAutores(): Flow<List<String>> = dao.observarAutores()

    suspend fun obtenerPorId(id: String): Libro? = dao.obtenerPorId(id)
    suspend fun upsertConservandoFavorito(libros: List<Libro>) = dao.upsertConservandoFavorito(libros)
    suspend fun toggleFavorito(id: String) = dao.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = dao.toggleLeido(id)

    suspend fun obtenerCaducados(limite: Long): List<Libro> = dao.obtenerCaducados(limite) // R17
}