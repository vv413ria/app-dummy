package edu.marinValeria.appdummy.data.datasource.remote

import edu.marinValeria.appdummy.data.datasource.remote.dto.BusquedaResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

// R9: funciones suspend para buscar en search.json por título y por ISBN
interface OpenLibraryApiService {

    @GET("search.json?fields=key,title,author_name,first_publish_year,isbn,cover_i&limit=10")
    suspend fun buscarPorTitulo(@Query("title") titulo: String): BusquedaResponseDto

    // consulta = "isbn:9788418037016"
    @GET("search.json?fields=key,title,author_name,first_publish_year,isbn,cover_i&limit=10")
    suspend fun buscarPorIsbn(@Query("q") consulta: String): BusquedaResponseDto
}