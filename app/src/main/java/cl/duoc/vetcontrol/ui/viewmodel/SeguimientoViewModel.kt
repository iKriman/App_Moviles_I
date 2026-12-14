package cl.duoc.vetcontrol.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vetcontrol.datos.ClinicaRepository
import cl.duoc.vetcontrol.datos.ConsultaVisible
import cl.duoc.vetcontrol.datos.EstadoPedido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

/** Eventos de seguimiento y mensajes de error; el repositorio valida las transiciones. */
class SeguimientoViewModel(private val repositorio: ClinicaRepository) : ViewModel() {
    private val _consultas = MutableStateFlow(repositorio.resumen().consultas)
    val consultas = _consultas.asStateFlow()

    private val _aviso = MutableStateFlow("")
    val aviso = _aviso.asStateFlow()
    private var actualizando = false

    init {
        viewModelScope.launch {
            repositorio.cambios.collect { _consultas.value = it.consultas }
        }
    }

    /** Retorna el registro actualizado si la operación fue válida. */
    fun cambiarEstado(id: Int, nuevo: EstadoPedido): ConsultaVisible? {
        if (actualizando) return null
        actualizando = true
        return try {
            repositorio.cambiarEstadoPedido(id, nuevo)
            _aviso.value = "Consulta #$id: ${nuevo.etiqueta}"
            repositorio.resumen().consultas.firstOrNull { it.id == id }
        } catch (e: IllegalArgumentException) {
            _aviso.value = e.message ?: "No se pudo actualizar el estado."
            null
        } finally {
            actualizando = false
        }
    }
}
