package edu.marinValeria.appdummy.screens.listado

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.marinValeria.appdummy.AppDummyApplication
import edu.marinValeria.appdummy.data.model.Libro
import edu.marinValeria.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import edu.marinValeria.appdummy.data.ObservadorConectividad

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class LibrosViewModel(
    private val repository: LibrosRepository,
    observador: ObservadorConectividad        // R19: sin Context en el ViewModel
) : ViewModel() {
    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _autorSeleccionado = MutableStateFlow(TODOS)
    val autorSeleccionado: StateFlow<String> = _autorSeleccionado.asStateFlow()

    // R7: Flow frío del repositorio -> StateFlow caliente con stateIn + WhileSubscribed(5_000)
    val autores: StateFlow<List<String>> = repository.observarAutores()
        .map { listOf(TODOS) + it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), listOf(TODOS))

    // R7 + R21: la búsqueda se resuelve en SQL (observarPorTitulo) con flatMapLatest y
    // debounce de 300 ms. No se filtra en memoria.
    val uiState: StateFlow<LibrosUiState> = combine(
        _busqueda.debounce { if (it.isEmpty()) 0L else 300L },   // R21: debounce 300 ms
        _autorSeleccionado
    ) { texto, autor -> texto to autor }
        .flatMapLatest { (texto, autor) ->                      // R21: flatMapLatest
            repository.observarPorTitulo(texto, if (autor == TODOS) "" else autor)
        }
        .map<List<Libro>, LibrosUiState> { LibrosUiState.Exito(it) }
        .catch { emit(LibrosUiState.Error(it.message ?: "No se pudieron cargar los libros")) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LibrosUiState.Cargando)

    // Eventos de un solo disparo (Snackbar): SharedFlow con replay = 0
    private val _eventos = MutableSharedFlow<LibrosEvento>(replay = 0, extraBufferCapacity = 1)
    val eventos: SharedFlow<LibrosEvento> = _eventos.asSharedFlow()
    // R19: estado de la conexión para el banner
    val hayConexion: StateFlow<Boolean> = observador.hayConexion
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), true)

    // R21: true mientras se sincroniza (alimenta el indicador del pull-to-refresh)
    private val _estaSincronizando = MutableStateFlow(false)
    val estaSincronizando: StateFlow<Boolean> = _estaSincronizando.asStateFlow()

    init {
        // R18: al abrir la app y cada vez que vuelve la conexión, se refrescan los caducados
        viewModelScope.launch {
            observador.hayConexion.filter { it }.collect { sincronizar() }
        }
    }

    // R18/R21: forzar = true cuando lo pide el usuario con pull-to-refresh
    fun sincronizar(forzar: Boolean = false) {
        if (_estaSincronizando.value) return
        viewModelScope.launch {
            _estaSincronizando.value = true
            try {
                val resultado = repository.sincronizarBiblioteca(forzar)
                if (forzar) {
                    val mensaje = resultado.error?.let { "No se pudo sincronizar: $it" }
                        ?: "Sincronizado: ${resultado.actualizados} actualizados, ${resultado.fallidos} sin cambios"
                    _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))
                }
            } finally {
                _estaSincronizando.value = false
            }
        }
    }
    fun actualizarBusqueda(texto: String) { _busqueda.value = texto }
    fun seleccionarAutor(autor: String) { _autorSeleccionado.value = autor }

    fun toggleFavorito(id: String) {
        viewModelScope.launch {
            repository.toggleFavorito(id)
            val libro = repository.obtenerPorId(id) ?: return@launch
            val mensaje = if (libro.esFavorito) "\"${libro.titulo}\" añadido a favoritos"
            else "\"${libro.titulo}\" eliminado de favoritos"
            _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))
        }
    }

    fun toggleLeido(id: String) {
        viewModelScope.launch {
            repository.toggleLeido(id)
            val libro = repository.obtenerPorId(id) ?: return@launch
            val mensaje = if (libro.leido) "\"${libro.titulo}\" marcado como leído"
            else "\"${libro.titulo}\" marcado como no leído"
            _eventos.emit(LibrosEvento.MostrarSnackbar(mensaje))
        }
    }

    companion object {
        const val TODOS = "Todos"

        // R6: la Factory obtiene el repositorio desde el contenedor de la Application
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                LibrosViewModel(
                    app.container.librosRepository,
                    app.container.observadorConectividad
                )
            }
        }
    }
}