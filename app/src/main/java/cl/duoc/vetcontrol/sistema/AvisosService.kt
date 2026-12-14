package cl.duoc.vetcontrol.sistema

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import cl.duoc.vetcontrol.MainActivity
import cl.duoc.vetcontrol.VetControlApplication
import cl.duoc.vetcontrol.datos.EstadoPedido
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Servicio iniciado desde una Activity visible. Finaliza tras publicar el aviso. */
class AvisosService : Service() {
    companion object {
        private const val CANAL = "estados_consulta"
        private const val ID_EN_CURSO = 501
        const val EXTRA_ID = "id_consulta"
        const val EXTRA_ESTADO = "estado_consulta"

        fun iniciar(context: Context, id: Int, estado: EstadoPedido) {
            val intent = Intent(context, AvisosService::class.java)
                .putExtra(EXTRA_ID, id)
                .putExtra(EXTRA_ESTADO, estado.name)
            if (Build.VERSION.SDK_INT >= 26) context.startForegroundService(intent)
            else context.startService(intent)
        }
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private lateinit var administrador: NotificationManager

    override fun onCreate() {
        super.onCreate()
        administrador = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            administrador.createNotificationChannel(
                NotificationChannel(CANAL, "Estado de consultas", NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val id = intent?.getIntExtra(EXTRA_ID, -1) ?: -1
        val estado = intent?.getStringExtra(EXTRA_ESTADO)
        // El aviso inicial aparece antes de completar la actualización del estado.
        startForeground(ID_EN_CURSO, crearNotificacion("VetControl", "Actualizando estado de la consulta..."))
        scope.launch {
            delay(1600)
            val registro = (application as VetControlApplication).repositorio
                .resumen().consultas.firstOrNull { it.id == id }
            if (registro != null && registro.estado.name == estado) {
                val mensaje = when (registro.estado) {
                    EstadoPedido.EN_CAMINO -> "El veterinario está en camino para atender a ${registro.mascota}."
                    EstadoPedido.FINALIZADA -> "La atención de ${registro.mascota} ha finalizado."
                    else -> "Consulta #${registro.id}: ${registro.estado.etiqueta}"
                }
                if (Build.VERSION.SDK_INT < 33 || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    try { administrador.notify(1000 + registro.id, crearNotificacion("Consulta #$id", mensaje)) }
                    catch (_: SecurityException) { /* Permiso denegado: no se publica aviso. */ }
                }
            }
            stopSelf(startId)
        }
        return START_NOT_STICKY
    }

    private fun crearNotificacion(titulo: String, mensaje: String): Notification {
        val destino = Intent(this, MainActivity::class.java)
        val pendiente = PendingIntent.getActivity(this, 0, destino,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val constructor = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, CANAL)
        else Notification.Builder(this)
        return constructor.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo).setContentText(mensaje)
            .setContentIntent(pendiente).setAutoCancel(true).build()
    }

    override fun onBind(intent: Intent?): IBinder? = null
    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
