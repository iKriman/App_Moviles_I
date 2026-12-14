package cl.duoc.vetcontrol

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import cl.duoc.vetcontrol.ui.PantallaVeterinaria
import cl.duoc.vetcontrol.ui.Seccion
import cl.duoc.vetcontrol.ui.viewmodel.VetControlViewModelFactory

class GestionActivity : ComponentActivity() {
    companion object { const val EXTRA_SECCION = "seccion_inicial" }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val fabrica = VetControlViewModelFactory((application as VetControlApplication).repositorio)
        val inicial = runCatching {
            Seccion.valueOf(intent.getStringExtra(EXTRA_SECCION) ?: Seccion.RESUMEN.name)
        }.getOrDefault(Seccion.RESUMEN)
        setContent { MaterialTheme { PantallaVeterinaria(fabrica, inicial) } }
    }
}
