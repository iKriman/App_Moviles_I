package cl.duoc.vetcontrol.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vetcontrol.datos.RepositorioVeterinaria
import cl.duoc.vetcontrol.datos.ResumenSistema
import kotlinx.coroutines.launch

/** La UI observa LiveData; los datos del dominio quedan en el módulo :datos. */
data class EstadoPantalla(val resumen: ResumenSistema, val aviso: String)

class ClinicaViewModel : ViewModel() {
    private val repositorio = RepositorioVeterinaria()
    private val mutableEstado = MutableLiveData(
        EstadoPantalla(repositorio.resumen(), "Datos iniciales cargados")
    )
    val estado: LiveData<EstadoPantalla> = mutableEstado

    private fun operar(exito: String, accion: () -> Unit) {
        viewModelScope.launch {
            val mensaje = try {
                accion()
                exito
            } catch (e: IllegalArgumentException) {
                "Error: ${e.message}"
            }
            mutableEstado.value = EstadoPantalla(repositorio.resumen(), mensaje)
        }
    }

    fun agregarCliente(nombre: String, correo: String, telefono: String) = operar(
        "Dueño registrado correctamente"
    ) { repositorio.registrarCliente(nombre, correo, telefono) }

    fun agregarMascota(nombre: String, especie: String, clienteId: Int) = operar(
        "Mascota registrada correctamente"
    ) { repositorio.registrarMascota(nombre, especie, clienteId) }

    fun agregarConsulta(clienteId: Int, mascotaId: Int, productoId: Int) = operar(
        "Consulta registrada correctamente"
    ) { repositorio.registrarPedido(clienteId, mascotaId, productoId) }
}
