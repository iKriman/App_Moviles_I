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
import androidx.compose.material3.OutlinedTextField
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

@Composable
fun PantallaMascotas(
    estado: EstadoPantalla,
    guardar: (String, String, Int) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var especie by rememberSaveable { mutableStateOf("") }
    var clienteId by rememberSaveable { mutableStateOf<Int?>(null) }
    val datos = estado.resumen
    val dueños = datos?.clientes.orEmpty()
    val seleccionado = clienteId?.takeIf { id -> dueños.any { it.id == id } }
        ?: dueños.firstOrNull()?.id

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Gestión de mascotas", style = MaterialTheme.typography.headlineSmall)
        SeccionTarjeta("Registrar mascota") {
            SelectorSimple(
                "Dueño", dueños.map { it.id to it.nombre }, seleccionado
            ) { clienteId = it }
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre de la mascota") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(especie, { especie = it }, label = { Text("Especie") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = { seleccionado?.let { guardar(nombre, especie, it) } },
                enabled = seleccionado != null && !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar mascota") }
            Text(estado.aviso, color = MaterialTheme.colorScheme.primary)
        }
        SeccionTarjeta("Mascotas registradas (${datos?.mascotas?.size ?: 0})") {
            datos?.mascotas?.forEach { mascota ->
                val dueño = dueños.firstOrNull { it.id == mascota.clienteId }?.nombre ?: "Sin dueño"
                Text("${mascota.nombre} (${mascota.especie}) · $dueño")
            }
        }
    }
}
