package edu.marinValeria.appdummy.screens.nuevolibro

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.marinValeria.appdummy.ui.componentes.CaratulaLibro

// R14: pantalla Añadir libro (PantallaNuevoLibro). Recibe onVolver, no el NavController
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaNuevoLibro(
    onVolver: () -> Unit,
    viewModel: NuevoLibroViewModel = viewModel(factory = NuevoLibroViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Al guardar, vuelve al listado
    LaunchedEffect(Unit) {
        viewModel.guardado.collect { onVolver() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Añadir libro") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // R15: campo título (la búsqueda se lanza con debounce de 500 ms en el ViewModel)
            OutlinedTextField(
                value = estado.titulo,
                onValueChange = viewModel::onTituloChange,
                label = { Text("Título") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (estado.buscando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            estado.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            // R15: sugerencias en una LazyColumn
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(estado.sugerencias, key = { it.id }) { libro ->
                    ListItem(
                        headlineContent = { Text(libro.titulo) },
                        supportingContent = { Text("${libro.autor} • ${libro.year ?: "s/f"}") },
                        leadingContent = {
                            // R13: portada con el componente reutilizable
                            CaratulaLibro(
                                url = libro.cover,
                                descripcion = "Portada de ${libro.titulo}",
                                modifier = Modifier.size(width = 40.dp, height = 56.dp)
                            )
                        },
                        modifier = Modifier.clickable { viewModel.onSugerenciaClick(libro) }
                    )
                    HorizontalDivider()
                }
            }

            // R15: campo ISBN, normalizado y validado con el dígito de control
            OutlinedTextField(
                value = estado.isbn,
                onValueChange = viewModel::onIsbnChange,
                label = { Text("ISBN-13") },
                singleLine = true,
                isError = estado.isbn.isNotEmpty() && !estado.isbnValido,
                supportingText = {
                    if (estado.isbn.isNotEmpty() && !estado.isbnValido) {
                        Text("ISBN-13 no válido (revisa el dígito de control)")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            // R15: Guardar solo se habilita cuando puedeGuardar es verdadero
            Button(
                onClick = viewModel::guardar,
                enabled = estado.puedeGuardar,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar") }
        }
    }
}