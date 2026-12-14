package cl.duoc.vetcontrol

import android.content.ClipData
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.vetcontrol.sistema.ConsultasProvider
import cl.duoc.vetcontrol.sistema.EstadoCargaReceiver
import cl.duoc.vetcontrol.sistema.SincronizacionReceiver
import cl.duoc.vetcontrol.sistema.WifiReceiver
import cl.duoc.vetcontrol.ui.vistas.PantallaInicio
import cl.duoc.vetcontrol.ui.viewmodel.MainViewModel
import cl.duoc.vetcontrol.ui.viewmodel.VetControlViewModelFactory

/** Entrada principal de VetControl. */
class MainActivity : ComponentActivity() {
    private val enlaceExterno = mutableStateOf<String?>(null)
    private var wifiReceiver: WifiReceiver? = null
    private var cargaReceiver: EstadoCargaReceiver? = null
    private val visitasCompartibles = mutableStateOf<List<String>>(emptyList())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        procesarEnlace(intent)
        val app = application as VetControlApplication
        val fabrica = VetControlViewModelFactory(app.repositorio)
        setContent {
            MaterialTheme {
                val inicio: MainViewModel = viewModel(factory = fabrica)
                val ui by inicio.estado.collectAsState()
                val evento by app.mensajeSistema.collectAsState()
                PantallaInicio(
                    resumen = ui.resumen,
                    eventoSistema = evento,
                    enlace = enlaceExterno.value,
                    irASeccion = { seccion ->
                        startActivity(Intent(this, GestionActivity::class.java)
                            .putExtra(GestionActivity.EXTRA_SECCION, seccion.name))
                    },
                    irAPedidos = { startActivity(Intent(this, PedidosActivity::class.java)) },
                    irASeguimiento = { startActivity(Intent(this, SeguimientoActivity::class.java)) },
                    visitasCompartibles = visitasCompartibles.value,
                    actualizarDatos = {
                        sendBroadcast(Intent(SincronizacionReceiver.ACTION).setPackage(packageName))
                    },
                    consultarVisitas = {
                        val visitas = contentResolver.query(ConsultasProvider.CONTENT_URI,
                            null, null, null, null)?.use { cursor ->
                            val id = cursor.getColumnIndexOrThrow("_id")
                            val mascota = cursor.getColumnIndexOrThrow("mascota")
                            val servicio = cursor.getColumnIndexOrThrow("servicio")
                            val estado = cursor.getColumnIndexOrThrow("estado")
                            buildList {
                                while (cursor.moveToNext()) {
                                    add("#${cursor.getInt(id)} · ${cursor.getString(mascota)} · " +
                                        "${cursor.getString(servicio)} · ${cursor.getString(estado)}")
                                }
                            }
                        }.orEmpty()
                        visitasCompartibles.value = visitas
                        app.mensajeSistema.value = if (visitas.isEmpty())
                            "Aún no hay consultas para mostrar."
                        else "Se encontraron ${visitas.size} consultas."
                    },
                    compartir = { compartirResumen() }
                )
            }
        }
    }

    private fun compartirResumen() {
        val repo = (application as VetControlApplication).repositorio
        val texto = buildString {
            appendLine("VetControl - resumen de consultas")
            repo.resumen().consultas.forEach {
                appendLine("#${it.id} | ${it.mascota} | ${it.servicio} | ${it.estado.etiqueta}")
            }
        }
        val compartir = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, texto)
            // Comparte la URI del proveedor con acceso temporal solo al receptor elegido.
            clipData = ClipData.newUri(contentResolver, "Consultas VetControl", ConsultasProvider.CONTENT_URI)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(compartir, "Compartir consultas"))
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarEnlace(intent)
    }

    private fun procesarEnlace(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW && intent.data?.scheme == "vetcontrol") {
            enlaceExterno.value = intent.data?.lastPathSegment?.let { "Consulta #$it solicitada desde un enlace. Revísala en Consultas." }
        }
    }

    @Suppress("DEPRECATION")
    override fun onStart() {
        super.onStart()
        val app = application as VetControlApplication
        val eventoPrevio = getSharedPreferences("vetcontrol_eventos", MODE_PRIVATE)
            .getString("ultimo_evento", null)
        if (eventoPrevio != null) app.mensajeSistema.value = eventoPrevio
        val receptor = WifiReceiver { app.mensajeSistema.value = it }
        wifiReceiver = receptor
        registerReceiver(receptor, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
        val receptorCarga = EstadoCargaReceiver()
        cargaReceiver = receptorCarga
        registerReceiver(receptorCarga, IntentFilter(Intent.ACTION_POWER_CONNECTED))
        // Ejecuta una comprobación inicial aunque el sistema no emita el evento de inmediato.
        receptor.onReceive(this, Intent(ConnectivityManager.CONNECTIVITY_ACTION))
    }

    override fun onStop() {
        wifiReceiver?.let { unregisterReceiver(it) }
        cargaReceiver?.let { unregisterReceiver(it) }
        wifiReceiver = null
        cargaReceiver = null
        super.onStop()
    }
}
