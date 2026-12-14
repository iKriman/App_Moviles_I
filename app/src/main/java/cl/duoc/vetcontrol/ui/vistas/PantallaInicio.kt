package cl.duoc.vetcontrol.ui.vistas

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cl.duoc.vetcontrol.R
import cl.duoc.vetcontrol.datos.ResumenSistema
import cl.duoc.vetcontrol.ui.Seccion

/** Pantalla de inicio y acceso a las funciones de la clínica. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    resumen: ResumenSistema?,
    eventoSistema: String,
    enlace: String?,
    irASeccion: (Seccion) -> Unit,
    irAPedidos: () -> Unit,
    irASeguimiento: () -> Unit,
    actualizarDatos: () -> Unit,
    consultarVisitas: () -> Unit,
    visitasCompartibles: List<String>,
    compartir: () -> Unit
) {
    Scaffold(topBar = { CenterAlignedTopAppBar(title = { Text("VetControl") }) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Image(painter = painterResource(R.drawable.ic_vet_logo),
                            contentDescription = "Logotipo VetControl", modifier = Modifier.size(72.dp))
                        Column {
                            Text("Cuidamos a tus mascotas", style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold)
                            Text("Dueños · Mascotas · Consultas", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Text("Resumen en vivo", style = MaterialTheme.typography.titleMedium)
                        Text("Dueños registrados: ${resumen?.totalClientes ?: 0}")
                        Text("Consultas registradas: ${resumen?.totalPedidos ?: 0}")
                        Text("Último dueño: ${resumen?.ultimoCliente ?: "Sin registros"}")
                        Text("Mascotas: ${resumen?.mascotas?.size ?: 0}")
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Tu clínica", style = MaterialTheme.typography.titleMedium)
                    Button(onClick = irAPedidos, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.List, contentDescription = null)
                        Text("  Registrar y ver consultas")
                    }
                    OutlinedButton(onClick = irASeguimiento, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Sync, contentDescription = null)
                        Text("  Seguimiento y avisos")
                    }
                    OutlinedButton(onClick = { irASeccion(Seccion.CLIENTES) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.People, contentDescription = null)
                        Text("  Gestión de dueños")
                    }
                    OutlinedButton(onClick = { irASeccion(Seccion.MASCOTAS) }, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Filled.Pets, contentDescription = null)
                        Text("  Mascotas y servicios")
                    }
                }
            }
            item {
                Card {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Información de la clínica", style = MaterialTheme.typography.titleMedium)
                        Text("Consulta los registros disponibles, revisa los cambios recientes y comparte un resumen.",
                            style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = consultarVisitas, modifier = Modifier.fillMaxWidth()) {
                            Text("Ver consultas disponibles")
                        }
                        OutlinedButton(onClick = actualizarDatos, modifier = Modifier.fillMaxWidth()) {
                            Text("Actualizar información")
                        }
                        Button(onClick = compartir, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Share, contentDescription = null)
                            Text("  Compartir consultas")
                        }
                        if (visitasCompartibles.isNotEmpty()) {
                            Text("Consultas disponibles (${visitasCompartibles.size})",
                                style = MaterialTheme.typography.labelLarge)
                            visitasCompartibles.take(5).forEach { visita ->
                                Text(visita, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        HorizontalDivider()
                        Text(eventoSistema, color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall)
                        if (enlace != null) Text(enlace, color = MaterialTheme.colorScheme.tertiary)
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}
