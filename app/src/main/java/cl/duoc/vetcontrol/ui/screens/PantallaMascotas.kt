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
import cl.duoc.vetcontrol.datos.Mascota
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta
import cl.duoc.vetcontrol.ui.forms.FormularioMascota

@Composable
fun PantallaMascotas(clientes: List<Cliente>, mascotas: List<Mascota>, guardando: Boolean,
                   aviso: String, guardar: (String, String, Int) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Gestión de mascotas", style = MaterialTheme.typography.headlineSmall) }
        item { FormularioMascota(clientes, guardando, aviso, guardar) }
        item { Text("Mascotas registradas (${mascotas.size})", style = MaterialTheme.typography.titleMedium) }
        items(mascotas, key = { it.id }) { mascota ->
            SeccionTarjeta(mascota.nombre) {
                Text("Especie: ${mascota.especie}")
                Text("Dueño: ${clientes.firstOrNull { it.id == mascota.clienteId }?.nombre ?: "Sin dueño"}")
            }
        }
    }
}
