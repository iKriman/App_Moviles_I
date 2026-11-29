package cl.duoc.vetcontrol.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.vetcontrol.ui.screens.PantallaClientes
import cl.duoc.vetcontrol.ui.screens.PantallaConsultas
import cl.duoc.vetcontrol.ui.screens.PantallaMascotas
import cl.duoc.vetcontrol.ui.screens.PantallaResumen
import kotlinx.coroutines.delay

enum class Seccion(val titulo: String) {
    RESUMEN("Resumen"),
    CLIENTES("Dueños"),
    MASCOTAS("Mascotas"),
    CONSULTAS("Consultas")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaVeterinaria(modelo: ClinicaViewModel = viewModel()) {
    val estado by modelo.estado.observeAsState(EstadoPantalla())
    var desplegado by remember { mutableStateOf(false) }
    var destino by remember { mutableStateOf(Seccion.RESUMEN) }
    var actual by remember { mutableStateOf(Seccion.RESUMEN) }
    var visible by remember { mutableStateOf(false) }

    // Esperamos a que termine la carga: el Fade In inicial se ve realmente.
    // Al navegar, primero termina el Fade Out y luego aparece la nueva sección.
    LaunchedEffect(destino, estado.cargando) {
        if (estado.cargando) {
            visible = false
        } else {
            if (actual != destino) {
                visible = false
                delay(280)
                actual = destino
            }
            visible = true
        }
    }

    BackHandler(enabled = actual != Seccion.RESUMEN || destino != Seccion.RESUMEN) {
        destino = Seccion.RESUMEN
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("VetControl · ${actual.titulo}") },
                navigationIcon = {
                    Box {
                        IconButton(onClick = { desplegado = true }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                        }
                        DropdownMenu(
                            expanded = desplegado,
                            onDismissRequest = { desplegado = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Resumen") },
                                leadingIcon = { Icon(Icons.Filled.Home, null) },
                                onClick = { desplegado = false; destino = Seccion.RESUMEN }
                            )
                            DropdownMenuItem(
                                text = { Text("Gestión de dueños") },
                                leadingIcon = { Icon(Icons.Filled.People, null) },
                                onClick = { desplegado = false; destino = Seccion.CLIENTES }
                            )
                            DropdownMenuItem(
                                text = { Text("Gestión de mascotas") },
                                leadingIcon = { Icon(Icons.Filled.Pets, null) },
                                onClick = { desplegado = false; destino = Seccion.MASCOTAS }
                            )
                            DropdownMenuItem(
                                text = { Text("Consultas y servicios") },
                                leadingIcon = { Icon(Icons.Filled.MedicalServices, null) },
                                onClick = { desplegado = false; destino = Seccion.CONSULTAS }
                            )
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(animationSpec = tween(durationMillis = 400)),
                exit = fadeOut(animationSpec = tween(durationMillis = 250))
            ) {
                when (actual) {
                    Seccion.RESUMEN -> PantallaResumen(
                        estado = estado,
                        refrescar = { modelo.cargarResumen() },
                        navegar = { destino = it }
                    )
                    Seccion.CLIENTES -> PantallaClientes(
                        estado = estado,
                        guardar = modelo::agregarCliente
                    )
                    Seccion.MASCOTAS -> PantallaMascotas(
                        estado = estado,
                        guardar = modelo::agregarMascota
                    )
                    Seccion.CONSULTAS -> PantallaConsultas(
                        estado = estado,
                        guardar = modelo::agregarConsulta
                    )
                }
            }
            if (estado.cargando) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.93f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Text(
                            text = estado.mensajeCarga.ifBlank { "Cargando datos..." },
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
