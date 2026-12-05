package edu.marinValeria.appdummy.data.datasource.remote.dto

import com.google.gson.annotations.SerializedName

// R11: respuesta de search.json (propiedades nullable)
data class BusquedaResponseDto(
    @SerializedName("numFound") val numFound: Int? = null,
    @SerializedName("docs") val docs: List<LibroDto>? = null
)