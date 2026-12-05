package edu.marinValeria.appdummy.data.repository

import edu.marinValeria.appdummy.data.datasource.local.LocalDataSource
import edu.marinValeria.appdummy.data.datasource.remote.RemoteDataSource
import edu.marinValeria.appdummy.data.model.Libro
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

class LibrosRepository(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource
) {

    // ─── Lecturas: la UI siempre observa Room (única fuente de verdad) ─────
    fun observarPorTitulo(busqueda: String, autor: String = ""): Flow<List<Libro>> =
        localDataSource.observarPorTitulo(busqueda, autor)          // R21
    fun observarFavoritos(): Flow<List<Libro>> = localDataSource.observarFavoritos()   // R8
    fun observarPorId(id: String): Flow<Libro?> = localDataSource.observarPorId(id)   // R8
    fun observarAutores(): Flow<List<String>> = localDataSource.observarAutores()

    suspend fun obtenerPorId(id: String): Libro? = localDataSource.obtenerPorId(id)
    suspend fun toggleFavorito(id: String) = localDataSource.toggleFavorito(id)
    suspend fun toggleLeido(id: String) = localDataSource.toggleLeido(id)

    // R12 v3: operaciones de red devuelven Result<T>
    suspend fun buscarPorTitulo(titulo: String): Result<List<Libro>> =
        llamadaSegura { remoteDataSource.buscarPorTitulo(titulo) }

    // Guarda en Room conservando el favorito si el libro ya existía
    suspend fun guardarLibro(libro: Libro) =
        localDataSource.upsertConservandoFavorito(listOf(libro))

    // R12 v3: ÚNICO sitio con el try/catch; distingue HttpException (403, 404, 429) de IOException
    private suspend fun <T> llamadaSegura(bloque: suspend () -> T): Result<T> =
        try {
            Result.success(bloque())
        } catch (e: CancellationException) {
            throw e // nunca tragarse la cancelación de una corrutina
        } catch (e: HttpException) {
            val mensaje = when (e.code()) {
                403 -> "Open Library ha bloqueado la petición (403). Espera un poco"
                404 -> "No se ha encontrado en Open Library (404)"
                429 -> "Demasiadas peticiones (429). Espera unos segundos"
                else -> "Error del servidor (${e.code()})"
            }
            Result.failure(Exception(mensaje, e))
        } catch (e: IOException) {
            Result.failure(Exception("Sin conexión o red inestable", e))
        }
}