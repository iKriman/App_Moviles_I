package cl.duoc.vetcontrol.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.duoc.vetcontrol.ui.screens.PantallaClientes
import cl.duoc.vetcontrol.ui.screens.PantallaConsultas
import cl.duoc.vetcontrol.ui.screens.PantallaMascotas
import cl.duoc.vetcontrol.ui.screens.PantallaResumen
import cl.duoc.vetcontrol.ui.viewmodel.ConsultaViewModel
import cl.duoc.vetcontrol.ui.viewmodel.MainViewModel
import cl.duoc.vetcontrol.ui.viewmodel.RegistroViewModel
import cl.duoc.vetcontrol.ui.viewmodel.VetControlViewModelFactory
import kotlinx.coroutines.delay

enum class Seccion(val titulo: String) {
    RESUMEN("Resumen"),
    CLIENTES("Dueños"),
    MASCOTAS("Mascotas"),
    CONSULTAS("Consultas")
}

/** Vista: únicamente estado visual, navegación, presentación y eventos hacia ViewModels. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaVeterinaria(fabrica: VetControlViewModelFactory, seccionInicial: Seccion = Seccion.RESUMEN) {
    val main: MainViewModel = viewModel(factory = fabrica)
    val registro: RegistroViewModel = viewModel(factory = fabrica)
    val consulta: ConsultaViewModel = viewModel(factory = fabrica)
    val inicio by main.estado.collectAsState()
    val registroUi by registro.estado.collectAsState()
    val datos by consulta.estado.collectAsState()

    var desplegado by remember { mutableStateOf(false) }
    var destino by rememberSaveable { mutableStateOf(seccionInicial) }
    var actual by rememberSaveable { mutableStateOf(seccionInicial) }
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(destino) {
        if (actual != destino) {
            visible = false
            delay(280)
            actual = destino
        }
        visible = true
    }

    BackHandler(enabled = actual != Seccion.RESUMEN || destino != Seccion.RESUMEN) {
        destino = Seccion.RESUMEN
    }

    val cargando = inicio.cargando || registroUi.cargando
    val mensajeCarga = if (registroUi.cargando) "Guardando información..." else inicio.mensajeCarga

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("VetControl · ${actual.titulo}") },
                navigationIcon = {
                    Box {
                        IconButton(onClick = { desplegado = true }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                        }
                        DropdownMenu(expanded = desplegado, onDismissRequest = { desplegado = false }) {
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
        Box(Modifier.fillMaxSize().padding(padding)) {
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(400)),
                exit = fadeOut(tween(250))
            ) {
                when (actual) {
                    Seccion.RESUMEN -> PantallaResumen(
                        resumen = inicio.resumen,
                        aviso = inicio.aviso,
                        cargando = cargando,
                        refrescar = { main.cargarResumen() },
                        navegar = { destino = it }
                    )
                    Seccion.CLIENTES -> PantallaClientes(
                        clientes = datos.clientes,
                        guardando = cargando,
                        aviso = registroUi.aviso,
                        guardar = registro::registrarCliente
                    )
                    Seccion.MASCOTAS -> PantallaMascotas(
                        clientes = datos.clientes,
                        mascotas = datos.mascotas,
                        guardando = cargando,
                        aviso = registroUi.aviso,
                        guardar = registro::registrarMascota
                    )
                    Seccion.CONSULTAS -> PantallaConsultas(
                        clientes = datos.clientes,
                        mascotas = datos.mascotas,
                        servicios = datos.productos,
                        consultas = datos.consultas,
                        guardando = cargando,
                        aviso = registroUi.aviso,
                        guardar = registro::registrarConsulta
                    )
                }
            }
            if (cargando) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.93f)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                        Text(
                            mensajeCarga.ifBlank { "Cargando datos..." },
                            modifier = Modifier.padding(top = 16.dp)
                        )
                    }
                }
            }
        }
    }
}
