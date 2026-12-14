package cl.duoc.vetcontrol.sistema

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import cl.duoc.vetcontrol.VetControlApplication

/** Atiende las solicitudes de actualización de información local. */
class SincronizacionReceiver : BroadcastReceiver() {
    companion object { const val ACTION = "cl.duoc.vetcontrol.SINCRONIZAR" }

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == ACTION) {
            val app = context.applicationContext as VetControlApplication
            val resumen = app.repositorio.resumen()
            app.mensajeSistema.value =
                "Información actualizada: ${resumen.totalClientes} dueños y ${resumen.totalPedidos} consultas."
        }
    }
}

/** CONNECTIVITY_ACTION se escucha con registro dinámico (no en AndroidManifest). */
class WifiReceiver(private val comunicar: (String) -> Unit) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != ConnectivityManager.CONNECTIVITY_ACTION) return
        val conexion = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val capacidades = conexion.getNetworkCapabilities(conexion.activeNetwork)
        val enWifi = capacidades?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        comunicar(if (enWifi) "Conexión Wi-Fi disponible" else "Sin conexión Wi-Fi")
    }
}
