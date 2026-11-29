package cl.duoc.vetcontrol.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.vetcontrol.ui.EstadoPantalla
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta
import cl.duoc.vetcontrol.ui.components.SelectorSimple
import cl.duoc.vetcontrol.utilidades.pesos

@Composable
fun PantallaConsultas(
    estado: EstadoPantalla,
    guardar: (Int, Int, Int) -> Unit
) {
    var clienteId by rememberSaveable { mutableStateOf<Int?>(null) }
    var mascotaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var servicioId by rememberSaveable { mutableStateOf<Int?>(null) }
    val datos = estado.resumen
    val dueños = datos?.clientes.orEmpty()
    val elegido = clienteId?.takeIf { id -> dueños.any { it.id == id } }
        ?: dueños.firstOrNull()?.id
    val mascotas = datos?.mascotas.orEmpty().filter { it.clienteId == elegido }
    val mascotaElegida = mascotaId?.takeIf { id -> mascotas.any { it.id == id } }
        ?: mascotas.firstOrNull()?.id
    val servicios = datos?.catalogo.orEmpty()
    val servicioElegido = servicioId?.takeIf { id -> servicios.any { it.id == id } }
        ?: servicios.firstOrNull()?.id

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Consultas y servicios", style = MaterialTheme.typography.headlineSmall)
        SeccionTarjeta("Registrar nueva consulta") {
            SelectorSimple("Dueño", dueños.map { it.id to it.nombre }, elegido) {
                clienteId = it
                mascotaId = null
            }
            SelectorSimple("Mascota", mascotas.map { it.id to it.nombre }, mascotaElegida) {
                mascotaId = it
            }
            SelectorSimple(
                "Servicio", servicios.map { it.id to "${it.nombre} · ${pesos(it.precio)}" },
                servicioElegido
            ) { servicioId = it }
            Button(
                onClick = {
                    if (elegido != null && mascotaElegida != null && servicioElegido != null) {
                        guardar(elegido, mascotaElegida, servicioElegido)
                    }
                },
                enabled = elegido != null && mascotaElegida != null && servicioElegido != null && !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Registrar consulta") }
            Text(estado.aviso, color = MaterialTheme.colorScheme.primary)
        }
        SeccionTarjeta("Historial de consultas (${datos?.totalPedidos ?: 0})") {
            datos?.consultas?.asReversed()?.forEach { consulta ->
                Text("#${consulta.id} · ${consulta.mascota} / ${consulta.cliente}")
                Text("${consulta.servicio} · ${pesos(consulta.precio)}")
            }
        }
    }
}
