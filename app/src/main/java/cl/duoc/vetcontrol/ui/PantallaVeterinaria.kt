package cl.duoc.vetcontrol.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.vetcontrol.datos.Cliente
import cl.duoc.vetcontrol.datos.Mascota
import cl.duoc.vetcontrol.datos.Producto
import cl.duoc.vetcontrol.utilidades.pesos

@Composable
fun PantallaVeterinaria(modelo: ClinicaViewModel = viewModel()) {
    val estado by modelo.estado.observeAsState()
    val datos = estado?.resumen ?: return

    var nombreDueno by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var mascota by rememberSaveable { mutableStateOf("") }
    var especie by rememberSaveable { mutableStateOf("") }
    var duenoId by rememberSaveable { mutableStateOf(0) }
    var mascotaId by rememberSaveable { mutableStateOf(0) }
    var servicioId by rememberSaveable { mutableStateOf(1) }

    // Valores válidos cuando se incorporan nuevos registros.
    val duenoElegido = datos.clientes.find { it.id == duenoId } ?: datos.clientes.lastOrNull()
    val mascotasDueno = datos.mascotas.filter { it.clienteId == duenoElegido?.id }
    val mascotaElegida = mascotasDueno.find { it.id == mascotaId } ?: mascotasDueno.lastOrNull()

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("VetControl", style = MaterialTheme.typography.headlineMedium)
        Text("Semana 5 · Integrando Kotlin con Android Studio")

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Resumen del sistema", style = MaterialTheme.typography.titleLarge)
                Text("Clientes registrados: ${datos.totalClientes}")
                Text("Pedidos / consultas: ${datos.totalPedidos}")
                Text("Último cliente: ${datos.ultimoCliente}")
            }
        }
        Text(estado?.aviso.orEmpty(), color = MaterialTheme.colorScheme.primary)
        HorizontalDivider()

        Text("1. Registrar dueño (cliente)", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(nombreDueno, { nombreDueno = it }, label = { Text("Nombre del dueño") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(correo, { correo = it }, label = { Text("Correo electrónico") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(telefono, { telefono = it }, label = { Text("Teléfono chileno (+569... o 9...)") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { modelo.agregarCliente(nombreDueno, correo, telefono) }, modifier = Modifier.fillMaxWidth()) {
            Text("Guardar dueño")
        }
        HorizontalDivider()

        Text("2. Registrar mascota", style = MaterialTheme.typography.titleMedium)
        Text("Dueño seleccionado: ${duenoElegido?.nombre ?: "Ninguno"}")
        SelectorDueno(datos.clientes, duenoElegido?.id) { duenoId = it; mascotaId = 0 }
        OutlinedTextField(mascota, { mascota = it }, label = { Text("Nombre de la mascota") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(especie, { especie = it }, label = { Text("Especie (perro, gato, etc.)") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = { duenoElegido?.let { modelo.agregarMascota(mascota, especie, it.id) } },
            enabled = duenoElegido != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Guardar mascota") }
        HorizontalDivider()

        Text("3. Registrar consulta (pedido)", style = MaterialTheme.typography.titleMedium)
        Text("Mascota seleccionada: ${mascotaElegida?.nombre ?: "Ninguna"}")
        SelectorMascota(mascotasDueno, mascotaElegida?.id) { mascotaId = it }
        Text("Servicios disponibles")
        SelectorServicio(datos.catalogo, servicioId) { servicioId = it }
        Button(
            onClick = {
                if (duenoElegido != null && mascotaElegida != null) {
                    modelo.agregarConsulta(duenoElegido.id, mascotaElegida.id, servicioId)
                }
            },
            enabled = duenoElegido != null && mascotaElegida != null,
            modifier = Modifier.fillMaxWidth()
        ) { Text("Registrar consulta") }
        HorizontalDivider()

        Text("Dueños registrados", style = MaterialTheme.typography.titleMedium)
        datos.clientes.forEach { Text("• ${it.nombre} — ${it.correo}") }

        Text("Mascotas registradas", style = MaterialTheme.typography.titleMedium)
        datos.mascotas.forEach { registro ->
            val nombreDuenoMascota = datos.clientes.firstOrNull { it.id == registro.clienteId }?.nombre ?: "Sin dueño"
            Text("• ${registro.nombre} (${registro.especie}) — $nombreDuenoMascota")
        }

        Text("Consultas registradas", style = MaterialTheme.typography.titleMedium)
        datos.consultas.forEach {
            Text("• #${it.id}: ${it.mascota} / ${it.cliente} — ${it.servicio} (${pesos(it.precio)})")
        }
    }
}

@Composable
private fun SelectorDueno(clientes: List<Cliente>, elegido: Int?, seleccionar: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        clientes.forEach { cliente ->
            SelectorBoton(cliente.nombre, cliente.id == elegido) { seleccionar(cliente.id) }
        }
    }
}

@Composable
private fun SelectorMascota(mascotas: List<Mascota>, elegida: Int?, seleccionar: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        mascotas.forEach { mascota ->
            SelectorBoton("${mascota.nombre} · ${mascota.especie}", mascota.id == elegida) { seleccionar(mascota.id) }
        }
    }
}

@Composable
private fun SelectorServicio(productos: List<Producto>, elegido: Int, seleccionar: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        productos.forEach { producto ->
            SelectorBoton("${producto.nombre} · ${pesos(producto.precio)}", producto.id == elegido) {
                seleccionar(producto.id)
            }
        }
    }
}

@Composable
private fun SelectorBoton(titulo: String, elegido: Boolean, accion: () -> Unit) {
    if (elegido) {
        Button(accion, modifier = Modifier.fillMaxWidth()) { Text(titulo) }
    } else {
        OutlinedButton(accion, modifier = Modifier.fillMaxWidth()) { Text(titulo) }
    }
}
