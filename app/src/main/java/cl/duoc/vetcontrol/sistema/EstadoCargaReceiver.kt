package cl.duoc.vetcontrol.sistema

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import cl.duoc.vetcontrol.VetControlApplication

/** Informa de la conexión del dispositivo a la corriente. */
class EstadoCargaReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_POWER_CONNECTED) {
            val mensaje = "El dispositivo se ha conectado a la corriente."
            Log.i("VetControlBroadcast", mensaje)
            context.getSharedPreferences("vetcontrol_eventos", Context.MODE_PRIVATE)
                .edit().putString("ultimo_evento", mensaje).apply()
            (context.applicationContext as? VetControlApplication)?.mensajeSistema?.value = mensaje
        }
    }
}
