package edu.marinValeria.appdummy.screens.nuevolibro

import edu.marinValeria.appdummy.data.model.Libro

// R14: estado de la pantalla Añadir libro
data class NuevoLibroUiState(
    val titulo: String = "",
    val isbn: String = "",
    val sugerencias: List<Libro> = emptyList(),
    val seleccionado: Libro? = null,
    val buscando: Boolean = false,
    val error: String? = null
) {
    // R15: el ISBN se valida con el dígito de control (Isbn.esValido13)
    val isbnValido: Boolean get() = Isbn.esValido13(isbn)

    // R15: el botón Guardar solo se habilita cuando puedeGuardar es verdadero
    val puedeGuardar: Boolean get() = titulo.isNotBlank() && isbnValido
}

// R15: validación del ISBN-13
object Isbn {
    // normaliza el ISBN (quita guiones y espacios, deja solo dígitos, máx. 13)
    fun normalizar(texto: String): String = texto.filter { it.isDigit() }.take(13)

    // valida con el dígito de control (pesos 1 y 3 alternos; la suma total debe ser múltiplo de 10)
    fun esValido13(isbn: String): Boolean {
        val n = normalizar(isbn)
        if (n.length != 13) return false
        val suma = n.take(12).mapIndexed { i, c -> c.digitToInt() * if (i % 2 == 0) 1 else 3 }.sum()
        return (10 - suma % 10) % 10 == n[12].digitToInt()
    }
}