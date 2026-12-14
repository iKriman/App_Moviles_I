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
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta
import cl.duoc.vetcontrol.ui.forms.FormularioCliente

@Composable
fun PantallaClientes(clientes: List<Cliente>, guardando: Boolean, aviso: String,
                    guardar: (String, String, String) -> Unit) {
    LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item { Text("Gestión de dueños", style = MaterialTheme.typography.headlineSmall) }
        item { FormularioCliente(guardando, aviso, guardar) }
        item { Text("Dueños registrados (${clientes.size})", style = MaterialTheme.typography.titleMedium) }
        items(clientes, key = { it.id }) { cliente ->
            SeccionTarjeta(cliente.nombre) {
                Text(cliente.correo)
                Text(cliente.telefono)
            }
        }
    }
}
