package edu.marinValeria.appdummy.navegacion

import kotlinx.serialization.Serializable

// R11: cada destino es una clase o un objeto, no un String,
//así el compilador comprueba los argumentos y no hay errores de tecleo.

@Serializable
data object Inicio

@Serializable
data object Listado



@Serializable
data class Detalle(val id: String)   // v3 ahora String: las claves de Open Library son alfanuméricas
@Serializable
data object Favoritos
// R14 v3: la pantalla Añadir libro tiene su propia ruta de navegación
@Serializable
data object NuevoLibro

@Serializable
data object Permisos