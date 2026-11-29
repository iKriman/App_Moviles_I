package cl.duoc.vetcontrol.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vetcontrol.datos.RepositorioVeterinaria
import cl.duoc.vetcontrol.datos.ResumenSistema
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Estado observado por Compose. Los datos y validaciones viven fuera de la UI. */
data class EstadoPantalla(
    val resumen: ResumenSistema? = null,
    val cargando: Boolean = false,
    val mensajeCarga: String = "",
    val aviso: String = ""
)

class ClinicaViewModel : ViewModel() {
    private val repositorio = RepositorioVeterinaria()
    private val _estado = MutableLiveData(EstadoPantalla())
    val estado: LiveData<EstadoPantalla> = _estado

    init {
        cargarResumen("Cargando datos...")
    }

    /** Un indicador visible durante la consulta local; la espera es solo demostrativa. */
    fun cargarResumen(mensaje: String = "Generando resumen...") {
        viewModelScope.launch {
            val previo = _estado.value ?: EstadoPantalla()
            _estado.value = previo.copy(cargando = true, mensajeCarga = mensaje)
            try {
                // El almacenamiento es local: una pausa breve hace observable el indicador.
                delay(1200)
                val resumen = withContext(Dispatchers.Default) {
                    repositorio.resumen()
                }
                _estado.value = EstadoPantalla(
                    resumen = resumen,
                    aviso = "Información actualizada"
                )
            } catch (e: Exception) {
                _estado.value = previo.copy(
                    cargando = false,
                    mensajeCarga = "",
                    aviso = "No se pudo cargar el resumen: ${e.message}"
                )
            }
        }
    }

    private fun registrar(mensajeExito: String, accion: () -> Unit) {
        viewModelScope.launch {
            val anterior = _estado.value ?: EstadoPantalla()
            _estado.value = anterior.copy(
                cargando = true,
                mensajeCarga = "Guardando información..."
            )
            try {
                // No se bloquea la pantalla mientras se actualiza el repositorio.
                withContext(Dispatchers.Default) { accion() }
                val resumen = withContext(Dispatchers.Default) { repositorio.resumen() }
                _estado.value = EstadoPantalla(resumen = resumen, aviso = mensajeExito)
            } catch (e: IllegalArgumentException) {
                _estado.value = anterior.copy(
                    cargando = false,
                    mensajeCarga = "",
                    aviso = "Error: ${e.message}"
                )
            } catch (e: Exception) {
                _estado.value = anterior.copy(
                    cargando = false,
                    mensajeCarga = "",
                    aviso = "Error inesperado al guardar: ${e.message}"
                )
            }
        }
    }

    fun agregarCliente(nombre: String, correo: String, telefono: String) = registrar(
        "Dueño registrado correctamente"
    ) { repositorio.registrarCliente(nombre, correo, telefono) }

    fun agregarMascota(nombre: String, especie: String, clienteId: Int) = registrar(
        "Mascota registrada correctamente"
    ) { repositorio.registrarMascota(nombre, especie, clienteId) }

    fun agregarConsulta(clienteId: Int, mascotaId: Int, productoId: Int) = registrar(
        "Consulta registrada correctamente"
    ) { repositorio.registrarPedido(clienteId, mascotaId, productoId) }
}
