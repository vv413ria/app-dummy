package edu.marinValeria.appdummy.data.datasource.remote.dto

import edu.marinValeria.appdummy.data.model.Libro

// R11: funciones de extensión toLibro() y toLibros()
fun LibroDto.toLibro(): Libro? {
    val clave = key ?: return null
    val titulo = title ?: return null
    return Libro(
        id = clave.substringAfterLast('/'),   // "/works/OL21745884W" -> "OL21745884W"
        titulo = titulo,
        autor = authorName?.firstOrNull().orEmpty(),
        year = firstPublishYear,
        isbn = isbn?.firstOrNull { it.length == 13 } ?: isbn?.firstOrNull().orEmpty(),
        cover = coverId?.let { "https://covers.openlibrary.org/b/id/$it-L.jpg" }
    )
}

fun List<LibroDto>.toLibros(): List<Libro> = mapNotNull { it.toLibro() }