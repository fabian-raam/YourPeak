package com.ramirez.yourpeak.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ramirez.yourpeak.data.model.ExclusionAlimentaria
import com.ramirez.yourpeak.data.model.SugerenciaComidaResponse
import com.ramirez.yourpeak.data.repository.NutricionRepository
import com.ramirez.yourpeak.data.repository.ResultadoNutricion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PreferenciasNutricionUiState(
    val exclusiones: List<ExclusionAlimentaria> = emptyList(),
    val cargando: Boolean = true,
    val nombre: String = "",
    val tipo: String = "ALERGIA",
    val guardando: Boolean = false,
    val eliminando: Long? = null,
    val momento: String? = null,
    val sugerencia: SugerenciaComidaResponse? = null,
    val pensando: Boolean = false,
    val error: String? = null,
    val errorIdeas: String? = null
)

/** Alergias y preferencias del cliente e ideas de comida que las respetan. */
class PreferenciasNutricionViewModel(
    private val repository: NutricionRepository,
    private val idUsuario: Long?
) : ViewModel() {
    private val _estado = MutableStateFlow(PreferenciasNutricionUiState())
    val estado: StateFlow<PreferenciasNutricionUiState> = _estado.asStateFlow()

    init { cargar() }

    fun cambiarNombre(valor: String) = _estado.update { it.copy(nombre = valor.take(80), error = null) }
    fun cambiarTipo(tipo: String) = _estado.update { it.copy(tipo = tipo) }
    fun cambiarMomento(momento: String?) = _estado.update { it.copy(momento = momento) }

    private fun cargar() {
        val id = idUsuario ?: return _estado.update { it.copy(cargando = false) }
        viewModelScope.launch {
            when (val resultado = repository.listarExclusiones(id)) {
                is ResultadoNutricion.Exito -> _estado.update { it.copy(exclusiones = resultado.dato, cargando = false) }
                is ResultadoNutricion.Error -> _estado.update { it.copy(cargando = false, error = resultado.mensaje) }
            }
        }
    }

    fun agregar() {
        val id = idUsuario ?: return
        val actual = _estado.value
        val nombre = actual.nombre.trim()
        if (nombre.length < 2) return _estado.update { it.copy(error = "Escribe al menos 2 caracteres.") }
        viewModelScope.launch {
            _estado.update { it.copy(guardando = true, error = null) }
            when (val resultado = repository.agregarExclusion(id, nombre, actual.tipo)) {
                is ResultadoNutricion.Exito -> _estado.update {
                    it.copy(exclusiones = it.exclusiones + resultado.dato, nombre = "", guardando = false, sugerencia = null)
                }
                is ResultadoNutricion.Error -> _estado.update { it.copy(guardando = false, error = resultado.mensaje) }
            }
        }
    }

    fun eliminar(exclusion: ExclusionAlimentaria) {
        val id = idUsuario ?: return
        viewModelScope.launch {
            _estado.update { it.copy(eliminando = exclusion.idExclusion, error = null) }
            when (val resultado = repository.eliminarExclusion(id, exclusion.idExclusion)) {
                is ResultadoNutricion.Exito -> _estado.update {
                    it.copy(exclusiones = it.exclusiones.filterNot { e -> e.idExclusion == exclusion.idExclusion },
                        eliminando = null, sugerencia = null)
                }
                is ResultadoNutricion.Error -> _estado.update { it.copy(eliminando = null, error = resultado.mensaje) }
            }
        }
    }

    fun sugerir() {
        val id = idUsuario ?: return
        viewModelScope.launch {
            _estado.update { it.copy(pensando = true, errorIdeas = null) }
            when (val resultado = repository.sugerir(id, _estado.value.momento)) {
                is ResultadoNutricion.Exito -> _estado.update { it.copy(sugerencia = resultado.dato, pensando = false) }
                is ResultadoNutricion.Error -> _estado.update { it.copy(pensando = false, errorIdeas = resultado.mensaje) }
            }
        }
    }

    companion object {
        fun factory(repository: NutricionRepository, idUsuario: Long?) = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(PreferenciasNutricionViewModel::class.java))
                return PreferenciasNutricionViewModel(repository, idUsuario) as T
            }
        }
    }
}
