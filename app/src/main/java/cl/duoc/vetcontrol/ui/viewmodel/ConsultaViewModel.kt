package cl.duoc.vetcontrol.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.vetcontrol.datos.Cliente
import cl.duoc.vetcontrol.datos.ClinicaRepository
import cl.duoc.vetcontrol.datos.ConsultaVisible
import cl.duoc.vetcontrol.datos.Mascota
import cl.duoc.vetcontrol.datos.Producto
import cl.duoc.vetcontrol.datos.ResumenSistema
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel de consulta: catálogo de productos y listas de registros, solo lectura. */
data class ConsultaUiState(
    val clientes: List<Cliente> = emptyList(),
    val mascotas: List<Mascota> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val consultas: List<ConsultaVisible> = emptyList()
)

class ConsultaViewModel(private val repositorio: ClinicaRepository) : ViewModel() {
    private val _estado = MutableStateFlow(repositorio.resumen().aVistaConsulta())
    val estado = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            repositorio.cambios.collect { resumen ->
                _estado.value = resumen.aVistaConsulta()
            }
        }
    }
}

private fun ResumenSistema.aVistaConsulta() = ConsultaUiState(
    clientes = clientes,
    mascotas = mascotas,
    productos = catalogo,
    consultas = consultas
)
