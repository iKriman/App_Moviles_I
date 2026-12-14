package cl.duoc.vetcontrol.ui.vistas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.vetcontrol.datos.Cliente
import cl.duoc.vetcontrol.datos.ConsultaVisible
import cl.duoc.vetcontrol.datos.EstadoPedido
import cl.duoc.vetcontrol.datos.Mascota
import cl.duoc.vetcontrol.datos.Producto
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta
import cl.duoc.vetcontrol.ui.components.SelectorSimple
import cl.duoc.vetcontrol.utilidades.pesos

@Composable
fun PantallaRegistroConsultas(
    clientes: List<Cliente>, mascotas: List<Mascota>, servicios: List<Producto>,
    consultas: List<ConsultaVisible>, guardando: Boolean, aviso: String,
    registrar: (Int, Int, Int, String) -> Unit,
    cambiarEstado: (Int, EstadoPedido) -> Unit,
    irASeguimiento: () -> Unit
) {
    var clienteId by rememberSaveable { mutableStateOf<Int?>(null) }
    var mascotaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var servicioId by rememberSaveable { mutableStateOf<Int?>(null) }
    var motivo by rememberSaveable { mutableStateOf("Visita veterinaria a domicilio") }
    val elegido = clienteId?.takeIf { id -> clientes.any { it.id == id } } ?: clientes.firstOrNull()?.id
    val mascotasCliente = mascotas.filter { it.clienteId == elegido }
    val mascotaElegida = mascotaId?.takeIf { id -> mascotasCliente.any { it.id == id } }
        ?: mascotasCliente.firstOrNull()?.id
    val servicioElegido = servicioId?.takeIf { id -> servicios.any { it.id == id } }
        ?: servicios.firstOrNull()?.id
    val motivoValido = motivo.trim().length in 3..120

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { Text("Registrar consulta", style = MaterialTheme.typography.headlineSmall) }
        item {
            SeccionTarjeta("Datos de la consulta") {
                SelectorSimple("Dueño", clientes.map { it.id to it.nombre }, elegido) {
                    clienteId = it
                    mascotaId = null
                }
                SelectorSimple("Mascota", mascotasCliente.map { it.id to it.nombre }, mascotaElegida) {
                    mascotaId = it
                }
                SelectorSimple("Servicio", servicios.map { it.id to "${it.nombre} · ${pesos(it.precio)}" },
                    servicioElegido) { servicioId = it }
                OutlinedTextField(
                    value = motivo,
                    onValueChange = { motivo = it },
                    label = { Text("Motivo de la consulta") },
                    supportingText = { Text("${motivo.length}/120 caracteres · mínimo 3") },
                    isError = !motivoValido,
                    singleLine = false,
                    modifier = Modifier.fillMaxWidth()
                )
                Button(
                    onClick = {
                        if (elegido != null && mascotaElegida != null && servicioElegido != null)
                            registrar(elegido, mascotaElegida, servicioElegido, motivo.trim())
                    },
                    enabled = elegido != null && mascotaElegida != null && servicioElegido != null &&
                        motivoValido && !guardando,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Confirmar consulta") }
                if (aviso.isNotBlank()) Text(aviso)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Listado de consultas (${consultas.size})",
                    style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            }
        }
        items(consultas.asReversed(), key = { it.id }) { consulta ->
            SeccionTarjeta("#${consulta.id} · ${consulta.cliente}") {
                Text("${consulta.mascota}: ${consulta.servicio}")
                Text("Motivo: ${consulta.motivo}")
                Text("Estado: ${consulta.estado.etiqueta}")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { cambiarEstado(consulta.id, EstadoPedido.CANCELADA) },
                        enabled = consulta.estado in listOf(EstadoPedido.PENDIENTE, EstadoPedido.EN_CAMINO),
                        modifier = Modifier.weight(1f)) { Text("Cancelar") }
                    OutlinedButton(onClick = {
                        if (consulta.estado == EstadoPedido.PENDIENTE) {
                            cambiarEstado(consulta.id, EstadoPedido.EN_CAMINO)
                        } else {
                            irASeguimiento()
                        }
                    }, enabled = consulta.estado != EstadoPedido.CANCELADA &&
                        consulta.estado != EstadoPedido.FINALIZADA,
                        modifier = Modifier.weight(1f)) { Text("Actualizar") }
                }
            }
        }
    }
}
