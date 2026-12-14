package cl.duoc.vetcontrol

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.vetcontrol.ui.vistas.PantallaRegistroConsultas
import cl.duoc.vetcontrol.ui.viewmodel.ConsultaViewModel
import cl.duoc.vetcontrol.ui.viewmodel.RegistroViewModel
import cl.duoc.vetcontrol.ui.viewmodel.SeguimientoViewModel
import cl.duoc.vetcontrol.datos.EstadoPedido
import cl.duoc.vetcontrol.sistema.AvisosService
import cl.duoc.vetcontrol.ui.viewmodel.VetControlViewModelFactory

class PedidosActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 803)
        }
        val fabrica = VetControlViewModelFactory((application as VetControlApplication).repositorio)
        setContent {
            MaterialTheme {
                val registro: RegistroViewModel = viewModel(factory = fabrica)
                val consulta: ConsultaViewModel = viewModel(factory = fabrica)
                val seguimiento: SeguimientoViewModel = viewModel(factory = fabrica)
                val ui by consulta.estado.collectAsState()
                val guardar by registro.estado.collectAsState()
                PantallaRegistroConsultas(
                    ui.clientes, ui.mascotas, ui.productos, ui.consultas,
                    guardando = guardar.cargando,
                    aviso = guardar.aviso,
                    registrar = registro::registrarConsulta,
                    cambiarEstado = { id, nuevo ->
                        val actualizado = seguimiento.cambiarEstado(id, nuevo)
                        if (actualizado != null && nuevo == EstadoPedido.EN_CAMINO) {
                            AvisosService.iniciar(this, id, nuevo)
                        }
                    },
                    irASeguimiento = { startActivity(Intent(this, SeguimientoActivity::class.java)) }
                )
            }
        }
    }
}
