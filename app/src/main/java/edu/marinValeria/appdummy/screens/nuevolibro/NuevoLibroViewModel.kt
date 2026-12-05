package edu.marinValeria.appdummy.screens.nuevolibro

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import edu.marinValeria.appdummy.AppDummyApplication
import edu.marinValeria.appdummy.data.model.Libro
import edu.marinValeria.appdummy.data.repository.LibrosRepository
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// R14: NuevoLibroViewModel
@OptIn(FlowPreview::class)
class NuevoLibroViewModel(private val repository: LibrosRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(NuevoLibroUiState())
    val uiState: StateFlow<NuevoLibroUiState> = _uiState.asStateFlow()

    // Evento de un solo disparo: avisa a la pantalla de que ya se guardó (para volver atrás)
    private val _guardado = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val guardado: SharedFlow<Unit> = _guardado.asSharedFlow()

    private val consultaTitulo = MutableStateFlow("")

    init {
        // R15: el campo título lanza la búsqueda con un debounce de 500 ms
        // (no se hace una petición por cada tecla). collectLatest cancela la búsqueda anterior
        viewModelScope.launch {
            consultaTitulo
                .debounce(500)
                .map { it.trim() }
                .distinctUntilChanged()
                .collectLatest { texto ->
                    if (texto.length < 3) {
                        _uiState.update { it.copy(sugerencias = emptyList(), buscando = false, error = null) }
                        return@collectLatest
                    }
                    _uiState.update { it.copy(buscando = true, error = null) }
                    // R12: el repositorio devuelve Result<T>
                    repository.buscarPorTitulo(texto)
                        .onSuccess { lista ->
                            _uiState.update { it.copy(sugerencias = lista, buscando = false) }
                        }
                        .onFailure { e ->
                            _uiState.update { it.copy(buscando = false, error = e.message) }
                        }
                }
        }
    }

    fun onTituloChange(texto: String) {
        _uiState.update { it.copy(titulo = texto, seleccionado = null) }
        consultaTitulo.value = texto
    }

    // R15: el ISBN se normaliza mientras se escribe
    fun onIsbnChange(texto: String) {
        _uiState.update { it.copy(isbn = Isbn.normalizar(texto)) }
    }

    fun onSugerenciaClick(libro: Libro) {
        _uiState.update {
            it.copy(
                titulo = libro.titulo,
                isbn = Isbn.normalizar(libro.isbn),
                seleccionado = libro,
                sugerencias = emptyList()
            )
        }
    }

    fun guardar() {
        val estado = _uiState.value
        if (!estado.puedeGuardar) return
        viewModelScope.launch {
            // Si viene de una sugerencia se conserva su id de Open Library; si no, id manual
            val base = estado.seleccionado ?: Libro(id = "manual-${estado.isbn}")
            repository.guardarLibro(base.copy(titulo = estado.titulo.trim(), isbn = estado.isbn))
            _guardado.emit(Unit)
        }
    }

    companion object {
        // R6: la Factory obtiene el repositorio desde el contenedor
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                NuevoLibroViewModel(app.container.librosRepository)
            }
        }
    }
}