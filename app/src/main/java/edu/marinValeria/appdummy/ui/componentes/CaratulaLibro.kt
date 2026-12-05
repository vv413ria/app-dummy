package edu.marinValeria.appdummy.ui.componentes

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil3.compose.AsyncImage
import edu.marinValeria.appdummy.R

// R13: componente reutilizable que carga la portada (Covers API) con placeholder y error
@Composable
fun CaratulaLibro(
    url: String?,
    descripcion: String,
    modifier: Modifier = Modifier
) {
    AsyncImage(
        model = url,
        contentDescription = descripcion,
        contentScale = ContentScale.Crop,
        placeholder = painterResource(R.drawable.nocover), // mientras carga
        error = painterResource(R.drawable.nocover),       // si falla la descarga
        fallback = painterResource(R.drawable.nocover),    // si la url es null
        modifier = modifier
    )
}