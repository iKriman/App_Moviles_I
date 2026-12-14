package cl.duoc.vetcontrol.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.vetcontrol.datos.Cliente
import cl.duoc.vetcontrol.datos.ConsultaVisible
import cl.duoc.vetcontrol.datos.Mascota
import cl.duoc.vetcontrol.datos.Producto
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta
import cl.duoc.vetcontrol.ui.forms.FormularioConsulta
import cl.duoc.vetcontrol.utilidades.pesos

@Composable
fun PantallaConsultas(clientes: List<Cliente>, mascotas: List<Mascota>, servicios: List<Producto>,
                     consultas: List<ConsultaVisible>, guardando: Boolean, aviso: String,
                     guardar: (Int, Int, Int) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Consultas y servicios", style = MaterialTheme.typography.headlineSmall) }
        item { FormularioConsulta(clientes, mascotas, servicios, guardando, aviso, guardar) }
        item { Text("Historial de consultas (${consultas.size})", style = MaterialTheme.typography.titleMedium) }
        items(consultas.asReversed(), key = { it.id }) { consulta ->
            SeccionTarjeta("Consulta #${consulta.id}") {
                Text("${consulta.mascota} · ${consulta.cliente}")
                Text("${consulta.servicio} · ${pesos(consulta.precio)}")
                Text("Estado: ${consulta.estado.etiqueta}")
            }
        }
    }
}
