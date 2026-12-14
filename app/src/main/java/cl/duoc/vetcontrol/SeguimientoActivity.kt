package cl.duoc.vetcontrol

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.vetcontrol.datos.EstadoPedido
import cl.duoc.vetcontrol.sistema.AvisosService
import cl.duoc.vetcontrol.ui.vistas.PantallaSeguimiento
import cl.duoc.vetcontrol.ui.viewmodel.SeguimientoViewModel
import cl.duoc.vetcontrol.ui.viewmodel.VetControlViewModelFactory

class SeguimientoActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 802)
        }
        val fabrica = VetControlViewModelFactory((application as VetControlApplication).repositorio)
        setContent {
            MaterialTheme {
                val seguimiento: SeguimientoViewModel = viewModel(factory = fabrica)
                val listado by seguimiento.consultas.collectAsState()
                val aviso by seguimiento.aviso.collectAsState()
                PantallaSeguimiento(listado, aviso) { id, nuevo ->
                    val actualizado = seguimiento.cambiarEstado(id, nuevo)
                    if (actualizado != null && nuevo in listOf(EstadoPedido.EN_CAMINO, EstadoPedido.FINALIZADA)) {
                        AvisosService.iniciar(this, id, nuevo)
                    }
                }
            }
        }
    }
}
