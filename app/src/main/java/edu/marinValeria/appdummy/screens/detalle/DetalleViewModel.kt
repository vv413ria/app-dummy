package edu.marinValeria.appdummy.screens.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import edu.marinValeria.appdummy.AppDummyApplication
import edu.marinValeria.appdummy.data.model.Libro
import edu.marinValeria.appdummy.data.repository.LibrosRepository
import edu.marinValeria.appdummy.navegacion.Detalle
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class DetalleUiState {
    data object Cargando : DetalleUiState()
    data class Exito(val libro: Libro) : DetalleUiState()
    data object NoEncontrado : DetalleUiState()
}

class DetalleViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: LibrosRepository
) : ViewModel() {

    // El id (ahora String) sale de la ruta con SavedStateHandle
    private val libroId: String = savedStateHandle.toRoute<Detalle>().id

    // R8: el detalle lee de Room con observarPorId(); R7: Flow -> StateFlow con stateIn
    val uiState: StateFlow<DetalleUiState> = repository.observarPorId(libroId)
        .map<Libro?, DetalleUiState> { libro ->
            if (libro != null) DetalleUiState.Exito(libro) else DetalleUiState.NoEncontrado
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DetalleUiState.Cargando)

    fun toggleFavorito() { viewModelScope.launch { repository.toggleFavorito(libroId) } }
    fun toggleLeido() { viewModelScope.launch { repository.toggleLeido(libroId) } }

    companion object {
        // R6: la Factory obtiene el repositorio desde el contenedor
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as AppDummyApplication
                DetalleViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    repository = app.container.librosRepository
                )
            }
        }
    }
}