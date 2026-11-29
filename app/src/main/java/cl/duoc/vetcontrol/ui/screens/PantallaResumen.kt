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
import cl.duoc.vetcontrol.ui.EstadoPantalla
import cl.duoc.vetcontrol.ui.Seccion
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta
import cl.duoc.vetcontrol.utilidades.pesos

@Composable
fun PantallaResumen(
    estado: EstadoPantalla,
    refrescar: () -> Unit,
    navegar: (Seccion) -> Unit
) {
    val datos = estado.resumen
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Bienvenido a VetControl", style = MaterialTheme.typography.headlineMedium)
        Text("Semana 6 · Animaciones, menú y notificaciones de progreso")
        SeccionTarjeta("Resumen actualizado") {
            Text("Clientes registrados: ${datos?.totalClientes ?: 0}")
            Text("Pedidos / consultas: ${datos?.totalPedidos ?: 0}")
            Text("Último cliente: ${datos?.ultimoCliente ?: "Sin clientes"}")
            Text("Mascotas registradas: ${datos?.mascotas?.size ?: 0}")
            HorizontalDivider()
            Text(estado.aviso, color = MaterialTheme.colorScheme.primary)
            Button(onClick = refrescar, modifier = Modifier.fillMaxWidth()) {
                Text("Generar resumen (ver indicador de progreso)")
            }
        }

        SeccionTarjeta("Accesos rápidos") {
            Button(onClick = { navegar(Seccion.CLIENTES) }, modifier = Modifier.fillMaxWidth()) {
                Text("Registrar dueño")
            }
            Button(onClick = { navegar(Seccion.MASCOTAS) }, modifier = Modifier.fillMaxWidth()) {
                Text("Registrar mascota")
            }
            Button(onClick = { navegar(Seccion.CONSULTAS) }, modifier = Modifier.fillMaxWidth()) {
                Text("Registrar consulta")
            }
        }

        SeccionTarjeta("Últimas consultas") {
            if (datos?.consultas.isNullOrEmpty()) {
                Text("Todavía no hay consultas registradas")
            } else {
                datos!!.consultas.takeLast(5).asReversed().forEach { consulta ->
                    Text(
                        "#${consulta.id} · ${consulta.mascota} (${consulta.cliente}) · " +
                        "${consulta.servicio} ${pesos(consulta.precio)}"
                    )
                }
            }
        }
    }
}
