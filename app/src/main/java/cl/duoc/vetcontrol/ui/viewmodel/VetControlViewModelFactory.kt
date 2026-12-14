package cl.duoc.vetcontrol.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import cl.duoc.vetcontrol.datos.ClinicaRepository

/** Crea los controladores de estado con el repositorio compartido. */
class VetControlViewModelFactory(
    private val repositorio: ClinicaRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(MainViewModel::class.java) -> MainViewModel(repositorio) as T
        modelClass.isAssignableFrom(RegistroViewModel::class.java) -> RegistroViewModel(repositorio) as T
        modelClass.isAssignableFrom(ConsultaViewModel::class.java) -> ConsultaViewModel(repositorio) as T
        modelClass.isAssignableFrom(SeguimientoViewModel::class.java) -> SeguimientoViewModel(repositorio) as T
        else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
    }
}
