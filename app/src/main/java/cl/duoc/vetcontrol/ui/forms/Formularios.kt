package cl.duoc.vetcontrol.ui.forms

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import cl.duoc.vetcontrol.datos.Cliente
import cl.duoc.vetcontrol.datos.Mascota
import cl.duoc.vetcontrol.datos.Producto
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta
import cl.duoc.vetcontrol.ui.components.SelectorSimple
import cl.duoc.vetcontrol.utilidades.pesos

/** Formularios separados de las pantallas/listados; envían eventos, no guardan directamente. */
@Composable
fun FormularioCliente(guardando: Boolean, aviso: String, guardar: (String, String, String) -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    SeccionTarjeta("Registrar dueño") {
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(correo, { correo = it }, label = { Text("Correo") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(telefono, { telefono = it }, label = { Text("Celular chileno") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth())
        Button(onClick = { guardar(nombre, correo, telefono) }, enabled = !guardando,
            modifier = Modifier.fillMaxWidth()) { Text("Guardar dueño") }
        if (aviso.isNotBlank()) Text(aviso)
    }
}

@Composable
fun FormularioMascota(
    clientes: List<Cliente>, guardando: Boolean, aviso: String,
    guardar: (String, String, Int) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var especie by rememberSaveable { mutableStateOf("") }
    var clienteId by rememberSaveable { mutableStateOf<Int?>(null) }
    val elegido = clienteId?.takeIf { id -> clientes.any { it.id == id } }
        ?: clientes.firstOrNull()?.id
    SeccionTarjeta("Registrar mascota") {
        SelectorSimple("Dueño", clientes.map { it.id to it.nombre }, elegido) { clienteId = it }
        OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre de la mascota") },
            modifier = Modifier.fillMaxWidth())
        OutlinedTextField(especie, { especie = it }, label = { Text("Especie") },
            modifier = Modifier.fillMaxWidth())
        Button(onClick = { elegido?.let { guardar(nombre, especie, it) } },
            enabled = elegido != null && !guardando, modifier = Modifier.fillMaxWidth()) {
            Text("Guardar mascota")
        }
        if (aviso.isNotBlank()) Text(aviso)
    }
}

@Composable
fun FormularioConsulta(
    clientes: List<Cliente>, mascotas: List<Mascota>, servicios: List<Producto>,
    guardando: Boolean, aviso: String, guardar: (Int, Int, Int) -> Unit
) {
    var clienteId by rememberSaveable { mutableStateOf<Int?>(null) }
    var mascotaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var servicioId by rememberSaveable { mutableStateOf<Int?>(null) }
    val elegido = clienteId?.takeIf { id -> clientes.any { it.id == id } }
        ?: clientes.firstOrNull()?.id
    val mascotasDelDueno = mascotas.filter { it.clienteId == elegido }
    val mascotaElegida = mascotaId?.takeIf { id -> mascotasDelDueno.any { it.id == id } }
        ?: mascotasDelDueno.firstOrNull()?.id
    val servicioElegido = servicioId?.takeIf { id -> servicios.any { it.id == id } }
        ?: servicios.firstOrNull()?.id
    SeccionTarjeta("Registrar consulta") {
        SelectorSimple("Dueño", clientes.map { it.id to it.nombre }, elegido) {
            clienteId = it
            mascotaId = null
        }
        SelectorSimple("Mascota", mascotasDelDueno.map { it.id to it.nombre }, mascotaElegida) {
            mascotaId = it
        }
        SelectorSimple("Servicio", servicios.map { it.id to "${it.nombre} · ${pesos(it.precio)}" },
            servicioElegido) { servicioId = it }
        Button(onClick = {
            if (elegido != null && mascotaElegida != null && servicioElegido != null) {
                guardar(elegido, mascotaElegida, servicioElegido)
            }
        }, enabled = !guardando && elegido != null && mascotaElegida != null && servicioElegido != null,
            modifier = Modifier.fillMaxWidth()) { Text("Registrar consulta") }
        if (aviso.isNotBlank()) Text(aviso)
    }
}
