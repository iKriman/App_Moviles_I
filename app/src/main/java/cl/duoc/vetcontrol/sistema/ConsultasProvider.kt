package cl.duoc.vetcontrol.sistema

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import cl.duoc.vetcontrol.VetControlApplication

/** ContentProvider de solo lectura. Expone una vista limitada de consultas, nunca teléfonos. */
class ConsultasProvider : ContentProvider() {
    companion object {
        const val AUTHORITY = "cl.duoc.vetcontrol.consultas"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/consultas")
        private val COLUMNAS = arrayOf("_id", "mascota", "servicio", "estado", "precio")
    }

    override fun onCreate() = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        require(uri.pathSegments.firstOrNull() == "consultas" && uri.pathSegments.size in 1..2) {
            "Ruta no admitida: $uri"
        }
        val listado = (context?.applicationContext as VetControlApplication)
            .repositorio.resumen().consultas
        val idSolicitado = uri.pathSegments.getOrNull(1)?.let { segmento ->
            requireNotNull(segmento.toIntOrNull()) { "Identificador de consulta inválido." }
        }
        val cursor = MatrixCursor(COLUMNAS)
        listado.filter { idSolicitado == null || it.id == idSolicitado }.forEach {
            cursor.addRow(arrayOf(it.id, it.mascota, it.servicio, it.estado.etiqueta, it.precio))
        }
        return cursor
    }

    override fun getType(uri: Uri): String = when (uri.pathSegments.size) {
        1 -> "vnd.android.cursor.dir/vnd.$AUTHORITY.consulta"
        else -> "vnd.android.cursor.item/vnd.$AUTHORITY.consulta"
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? =
        throw UnsupportedOperationException("Proveedor de solo lectura")
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Proveedor de solo lectura")
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException("Proveedor de solo lectura")
}
