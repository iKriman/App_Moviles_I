package cl.duoc.vetcontrol.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cl.duoc.vetcontrol.datos.ResumenSistema
import cl.duoc.vetcontrol.ui.Seccion
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta
import cl.duoc.vetcontrol.utilidades.pesos

@Composable
fun PantallaResumen(resumen: ResumenSistema?, aviso: String, cargando: Boolean,
                  refrescar: () -> Unit, navegar: (Seccion) -> Unit) {
    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Bienvenido a VetControl", style = MaterialTheme.typography.headlineMedium)
        Text("Gestión de dueños, mascotas y consultas")
        SeccionTarjeta("Resumen actualizado") {
            Text("Clientes registrados: ${resumen?.totalClientes ?: 0}")
            Text("Consultas registradas: ${resumen?.totalPedidos ?: 0}")
            Text("Último dueño: ${resumen?.ultimoCliente ?: "Sin clientes"}")
            Text("Mascotas registradas: ${resumen?.mascotas?.size ?: 0}")
            HorizontalDivider()
            if (aviso.isNotBlank()) Text(aviso, color = MaterialTheme.colorScheme.primary)
            Button(onClick = refrescar, enabled = !cargando, modifier = Modifier.fillMaxWidth()) {
                Text("Actualizar resumen")
            }
        }
        SeccionTarjeta("Accesos rápidos") {
            Button(onClick = { navegar(Seccion.CLIENTES) }, modifier = Modifier.fillMaxWidth()) { Text("Registrar dueño") }
            Button(onClick = { navegar(Seccion.MASCOTAS) }, modifier = Modifier.fillMaxWidth()) { Text("Registrar mascota") }
            Button(onClick = { navegar(Seccion.CONSULTAS) }, modifier = Modifier.fillMaxWidth()) { Text("Registrar consulta") }
        }
        SeccionTarjeta("Últimas consultas") {
            val recientes = resumen?.consultas?.takeLast(5)?.asReversed().orEmpty()
            if (recientes.isEmpty()) Text("Todavía no hay consultas registradas")
            recientes.forEach { c ->
                Text("#${c.id} · ${c.mascota} (${c.cliente}) · ${c.servicio} ${pesos(c.precio)}")
            }
        }
    }
}
