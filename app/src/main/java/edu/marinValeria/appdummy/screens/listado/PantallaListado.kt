package edu.marinValeria.appdummy.screens.listado

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.marinValeria.appdummy.data.model.Libro
import edu.marinValeria.appdummy.ui.componentes.BannerSinConexion
import edu.marinValeria.appdummy.ui.componentes.CaratulaLibro
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaListado(
    onNavegaADetalle: (String) -> Unit = {},
    onNavegaANuevoLibro: () -> Unit = {},   // R14: el FAB abre la pantalla Añadir libro
    onNavegaAPermisos: () -> Unit = {},
    viewModel: LibrosViewModel = viewModel(factory = LibrosViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val busqueda by viewModel.busqueda.collectAsStateWithLifecycle()
    val autorSeleccionado by viewModel.autorSeleccionado.collectAsStateWithLifecycle()
    val autores by viewModel.autores.collectAsStateWithLifecycle()
    val hayConexion by viewModel.hayConexion.collectAsStateWithLifecycle()             // R19
    val estaSincronizando by viewModel.estaSincronizando.collectAsStateWithLifecycle() // R21
    val snackbarHostState = remember { SnackbarHostState() }
    val gridState = rememberLazyGridState() // el estado del scroll se crea aquí para que sobreviva al cambio de pestaña

    // Escucha los eventos del VM una sola vez (Snackbar)
    LaunchedEffect(Unit) {
        viewModel.eventos.collect { evento ->
            when (evento) {
                is LibrosEvento.MostrarSnackbar -> snackbarHostState.showSnackbar(evento.mensaje)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        // R14: FloatingActionButton que lleva a la pantalla Añadir libro
        floatingActionButton = {
            FloatingActionButton(onClick = onNavegaANuevoLibro) {
                Icon(Icons.Default.Add, contentDescription = "Añadir libro")
            }
        },
        topBar = {
            TopAppBar(
                title = { Text("AppDummy") },
                actions = {
                    IconButton(onClick = onNavegaAPermisos) {
                        Icon(Icons.Default.Settings, contentDescription = "Permisos")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            BannerSinConexion(visible = !hayConexion)             // R20

            PullToRefreshBox(                                      // R21
                isRefreshing = estaSincronizando,
                onRefresh = { viewModel.sincronizar(forzar = true) },
                modifier = Modifier.fillMaxSize()
            ) {
                // Los 3 estados de uiState (R7: viene de un StateFlow creado con stateIn)
                when (val estado = uiState) {

                    LibrosUiState.Cargando -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }

                    is LibrosUiState.Error -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.ErrorOutline,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(estado.mensaje, style = MaterialTheme.typography.bodyLarge)
                        }
                    }

                    is LibrosUiState.Exito -> {
                        Column {
                            // R21: la pantalla solo avisa al ViewModel; la búsqueda se resuelve en SQL
                            OutlinedTextField(
                                value = busqueda,
                                onValueChange = { viewModel.actualizarBusqueda(it) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                placeholder = { Text("Buscar libros...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                trailingIcon = {
                                    AnimatedVisibility(visible = busqueda.isNotEmpty()) {
                                        IconButton(onClick = { viewModel.actualizarBusqueda("") }) {
                                            Icon(Icons.Default.Clear, contentDescription = "Borrar búsqueda")
                                        }
                                    }
                                },
                                singleLine = true
                            )

                            // Filtro por autor
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                items(autores) { autor ->
                                    FilterChip(
                                        selected = autor == autorSeleccionado,
                                        onClick = { viewModel.seleccionarAutor(autor) },
                                        label = { Text(autor) }
                                    )
                                }
                            }

                            if (estado.libros.isEmpty()) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            Icons.Default.SearchOff,
                                            contentDescription = null,
                                            modifier = Modifier.size(64.dp),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Text(
                                            if (busqueda.isBlank()) "Todavía no hay libros. Pulsa + para añadir uno"
                                            else "Sin resultados para \"$busqueda\"",
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            } else {
                                LazyVerticalGrid(
                                    state = gridState,
                                    columns = GridCells.Fixed(2),
                                    contentPadding = PaddingValues(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(estado.libros, key = { it.id }) { libro ->
                                        ItemLibro(
                                            libro = libro,
                                            onClick = onNavegaADetalle,
                                            onToggleLeido = { viewModel.toggleLeido(it) },
                                            onToggleFavorito = { viewModel.toggleFavorito(it) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ItemLibro(
    libro: Libro,
    onClick: (String) -> Unit,
    onToggleLeido: (String) -> Unit,
    onToggleFavorito: (String) -> Unit
) {
    Card(
        onClick = { onClick(libro.id) },
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            Text(
                libro.titulo,
                style = MaterialTheme.typography.titleSmall,
                minLines = 2,                       // siempre ocupa 2 líneas -> tarjetas iguales
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // R13: portada con el componente reutilizable (placeholder y error incluidos)
            CaratulaLibro(
                url = libro.cover,
                descripcion = "Portada de ${libro.titulo}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)   // altura fija: hasta que carga la portada Compose no sabe cuánto mide
            )
            Text(
                text = "${libro.autor} • ${libro.year ?: "s/f"}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = { onToggleLeido(libro.id) }) {
                    Icon(
                        imageVector = if (libro.leido) Icons.Default.BookmarkAdded
                        else Icons.Default.BookmarkBorder,
                        contentDescription = if (libro.leido) "Quitar leído" else "Marcar como leído",
                        tint = if (libro.leido) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onToggleFavorito(libro.id) }) {
                    Icon(
                        imageVector = if (libro.esFavorito) Icons.Default.Favorite
                        else Icons.Default.FavoriteBorder,
                        contentDescription = if (libro.esFavorito) "Quitar favorito" else "Añadir favorito",
                        tint = if (libro.esFavorito) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}