package edu.marinValeria.appdummy.data.datasource.remote.dto

import com.google.gson.annotations.SerializedName

// R11: DTO con todas las propiedades nullable (Open Library omite los campos que no tiene)
data class LibroDto(
    @SerializedName("key") val key: String? = null,
    @SerializedName("title") val title: String? = null,
    @SerializedName("author_name") val authorName: List<String>? = null,
    @SerializedName("first_publish_year") val firstPublishYear: Int? = null,
    @SerializedName("isbn") val isbn: List<String>? = null,
    @SerializedName("cover_i") val coverId: Int? = null
)