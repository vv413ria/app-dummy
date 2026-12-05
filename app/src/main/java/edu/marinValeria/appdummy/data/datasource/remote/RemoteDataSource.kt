package edu.marinValeria.appdummy.data.datasource.remote

import edu.marinValeria.appdummy.data.datasource.remote.dto.toLibros
import edu.marinValeria.appdummy.data.model.Libro

// R11: ningún DTO sale de aquí; el resto de la app solo ve Libro
class RemoteDataSource(private val api: OpenLibraryApiService) {

    suspend fun buscarPorTitulo(titulo: String): List<Libro> =
        api.buscarPorTitulo(titulo).docs.orEmpty().toLibros()

    suspend fun buscarPorIsbn(isbn: String): Libro? =
        api.buscarPorIsbn("isbn:$isbn").docs.orEmpty().toLibros().firstOrNull()
}