package cl.duoc.vetcontrol.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vetcontrol.datos.ClinicaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class RegistroUiState(
    val cargando: Boolean = false,
    val aviso: String = ""
)

/** Recibe eventos de formularios; la validación y el almacenamiento viven en el modelo. */
class RegistroViewModel(private val repositorio: ClinicaRepository) : ViewModel() {
    private val _estado = MutableStateFlow(RegistroUiState())
    val estado = _estado.asStateFlow()

    private fun ejecutar(mensaje: String, accion: () -> Unit) {
        if (_estado.value.cargando) return // Evita registros simultáneos y dobles pulsaciones.
        _estado.value = _estado.value.copy(cargando = true, aviso = "Guardando información...")
        viewModelScope.launch {
            try {
                withContext(Dispatchers.Default) { accion() }
                _estado.value = _estado.value.copy(aviso = mensaje)
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                _estado.value = _estado.value.copy(aviso = "Error: ${e.message}")
            } catch (e: Exception) {
                _estado.value = _estado.value.copy(aviso = "Error inesperado: ${e.message}")
            } finally {
                _estado.value = _estado.value.copy(cargando = false)
            }
        }
    }

    fun registrarCliente(nombre: String, correo: String, telefono: String) =
        ejecutar("Dueño registrado correctamente") {
            repositorio.registrarCliente(nombre, correo, telefono)
        }

    fun registrarMascota(nombre: String, especie: String, clienteId: Int) =
        ejecutar("Mascota registrada correctamente") {
            repositorio.registrarMascota(nombre, especie, clienteId)
        }

    fun registrarConsulta(clienteId: Int, mascotaId: Int, productoId: Int, motivo: String = "Consulta general") =
        ejecutar("Consulta registrada correctamente") {
            repositorio.registrarPedido(clienteId, mascotaId, productoId, motivo)
        }
}
