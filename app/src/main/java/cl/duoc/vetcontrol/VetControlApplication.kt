package cl.duoc.vetcontrol

import android.app.Application
import cl.duoc.vetcontrol.datos.ClinicaRepository
import cl.duoc.vetcontrol.datos.RepositorioVeterinaria
import kotlinx.coroutines.flow.MutableStateFlow

class VetControlApplication : Application() {
    val repositorio: ClinicaRepository by lazy { RepositorioVeterinaria() }
    val mensajeSistema = MutableStateFlow("Sin novedades recientes")
}
