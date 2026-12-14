package cl.duoc.vetcontrol.ui.vistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.vetcontrol.datos.ConsultaVisible
import cl.duoc.vetcontrol.datos.EstadoPedido
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta

/** Lista dinámica de visitas: cambia estados mediante eventos al ViewModel. */
@Composable
fun PantallaSeguimiento(
    consultas: List<ConsultaVisible>, aviso: String,
    actualizar: (Int, EstadoPedido) -> Unit
) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Seguimiento de visitas", style = MaterialTheme.typography.headlineSmall) }
        item { Text("Revisa el avance de las visitas veterinarias y actualiza su estado.") }
        if (aviso.isNotBlank()) item { Text(aviso, color = MaterialTheme.colorScheme.primary) }
        items(consultas.asReversed(), key = { it.id }) { consulta ->
            SeccionTarjeta("Consulta #${consulta.id}") {
                Text("${consulta.mascota} · Dueño: ${consulta.cliente}")
                Text(consulta.servicio)
                Text("Estado actual: ${consulta.estado.etiqueta}")
                if (consulta.estado == EstadoPedido.PENDIENTE) {
                    Button(onClick = { actualizar(consulta.id, EstadoPedido.EN_CAMINO) },
                        modifier = Modifier.fillMaxWidth()) { Text("Marcar veterinario en camino") }
                }
                if (consulta.estado == EstadoPedido.EN_CAMINO) {
                    Button(onClick = { actualizar(consulta.id, EstadoPedido.FINALIZADA) },
                        modifier = Modifier.fillMaxWidth()) { Text("Marcar visita finalizada") }
                }
                if (consulta.estado in listOf(EstadoPedido.PENDIENTE, EstadoPedido.EN_CAMINO)) {
                    OutlinedButton(onClick = { actualizar(consulta.id, EstadoPedido.CANCELADA) },
                        modifier = Modifier.fillMaxWidth()) { Text("Cancelar consulta") }
                }
            }
        }
    }
}
