package cl.duoc.vetcontrol.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import cl.duoc.vetcontrol.ui.EstadoPantalla
import cl.duoc.vetcontrol.ui.components.SeccionTarjeta

@Composable
fun PantallaClientes(
    estado: EstadoPantalla,
    guardar: (String, String, String) -> Unit
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Gestión de dueños", style = MaterialTheme.typography.headlineSmall)
        SeccionTarjeta("Registrar cliente") {
            OutlinedTextField(nombre, { nombre = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                correo, { correo = it }, label = { Text("Correo") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                telefono, { telefono = it }, label = { Text("Celular chileno") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { guardar(nombre, correo, telefono) },
                enabled = !estado.cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Guardar dueño") }
            Text(estado.aviso, color = MaterialTheme.colorScheme.primary)
        }
        SeccionTarjeta("Dueños registrados (${estado.resumen?.totalClientes ?: 0})") {
            estado.resumen?.clientes?.forEach { cliente ->
                Text("${cliente.nombre} · ${cliente.correo} · ${cliente.telefono}")
            }
        }
    }
}
