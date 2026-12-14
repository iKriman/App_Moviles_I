package cl.duoc.vetcontrol.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vetcontrol.datos.ClinicaRepository
import cl.duoc.vetcontrol.datos.ResumenSistema
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Estado de presentación de la pantalla inicial. */
data class InicioUiState(
    val resumen: ResumenSistema? = null,
    val cargando: Boolean = false,
    val mensajeCarga: String = "",
    val aviso: String = ""
)

class MainViewModel(private val repositorio: ClinicaRepository) : ViewModel() {
    private val _estado = MutableStateFlow(InicioUiState(resumen = repositorio.resumen()))
    val estado = _estado.asStateFlow()

    init {
        // El repositorio es la fuente de verdad: cualquier registro actualiza el resumen.
        viewModelScope.launch {
            repositorio.cambios.collect { resumen ->
                _estado.value = _estado.value.copy(resumen = resumen)
            }
        }
        cargarResumen("Cargando datos...")
    }

    fun cargarResumen(mensaje: String = "Generando resumen...") {
        // La marca se cambia ANTES de lanzar la corrutina para impedir doble clic.
        if (_estado.value.cargando) return
        _estado.value = _estado.value.copy(cargando = true, mensajeCarga = mensaje)
        viewModelScope.launch {
            try {
                delay(400) // Evita que el indicador de actualización parpadee demasiado rápido.
                val datos = withContext(Dispatchers.Default) { repositorio.resumen() }
                _estado.value = _estado.value.copy(resumen = datos, aviso = "Información actualizada")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(aviso = "No se pudo cargar: ${e.message}")
            } finally {
                _estado.value = _estado.value.copy(cargando = false, mensajeCarga = "")
            }
        }
    }
}
