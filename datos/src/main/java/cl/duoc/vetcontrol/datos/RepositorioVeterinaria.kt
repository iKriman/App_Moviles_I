package cl.duoc.vetcontrol.datos

import cl.duoc.vetcontrol.utilidades.normalizarCelularChileno
import cl.duoc.vetcontrol.utilidades.validarCorreo
import cl.duoc.vetcontrol.utilidades.validarNombre
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Fuente de datos local. No tiene referencias a Android, ViewModels ni Composables. */
class RepositorioVeterinaria : ClinicaRepository {
    private var siguienteCliente = 2
    private var siguienteMascota = 2
    private var siguientePedido = 2

    private val clientes = mutableListOf(
        Cliente(1, "Camila Pérez", "camila@ejemplo.cl", "+56 9 4478 2590")
    )
    private val mascotas = mutableListOf(Mascota(1, "Luna", "Perro", 1))
    private val pedidos = mutableListOf(Pedido(1, 1, 1, 1))
    private val catalogo = listOf(
        Producto(1, "Consulta general", 18000),
        Producto(2, "Vacunación", 25000),
        Producto(3, "Control preventivo", 15000)
    )

    private val _cambios = MutableStateFlow(construirResumen())
    override val cambios = _cambios.asStateFlow()

    @Synchronized
    override fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente {
        val nombreLimpio = validarNombre(nombre, "El nombre del dueño")
        val correoLimpio = validarCorreo(correo)
        val telefonoLimpio = normalizarCelularChileno(telefono)
        require(clientes.none { it.correo == correoLimpio }) {
            "Ya existe un dueño registrado con ese correo."
        }
        val cliente = Cliente(siguienteCliente++, nombreLimpio, correoLimpio, telefonoLimpio)
        clientes.add(cliente)
        publicarCambios()
        return cliente
    }

    @Synchronized
    override fun registrarMascota(nombre: String, especie: String, clienteId: Int): Mascota {
        require(clientes.any { it.id == clienteId }) { "El dueño seleccionado no existe." }
        val nombreLimpio = validarNombre(nombre, "El nombre de la mascota")
        val especieLimpia = validarNombre(especie, "La especie")
        val mascota = Mascota(siguienteMascota++, nombreLimpio, especieLimpia, clienteId)
        mascotas.add(mascota)
        publicarCambios()
        return mascota
    }

    @Synchronized
    override fun registrarPedido(clienteId: Int, mascotaId: Int, productoId: Int, motivo: String): Pedido {
        require(clientes.any { it.id == clienteId }) { "El cliente no existe." }
        require(mascotas.any { it.id == mascotaId && it.clienteId == clienteId }) {
            "Selecciona una mascota perteneciente al dueño."
        }
        require(catalogo.any { it.id == productoId }) { "El servicio no existe." }
        val motivoLimpio = motivo.trim()
        require(motivoLimpio.length in 3..120) { "El motivo debe tener entre 3 y 120 caracteres." }
        val pedido = Pedido(siguientePedido++, clienteId, mascotaId, productoId, motivo = motivoLimpio)
        pedidos.add(pedido)
        publicarCambios()
        return pedido
    }

    @Synchronized
    override fun cambiarEstadoPedido(id: Int, nuevoEstado: EstadoPedido): Pedido {
        val index = pedidos.indexOfFirst { it.id == id }
        require(index >= 0) { "La consulta #$id no existe." }
        val anterior = pedidos[index]
        require(anterior.estado.permite(nuevoEstado)) {
            "Transición no permitida: ${anterior.estado.etiqueta} → ${nuevoEstado.etiqueta}"
        }
        val actualizado = anterior.copy(estado = nuevoEstado)
        pedidos[index] = actualizado
        publicarCambios()
        return actualizado
    }

    @Synchronized
    override fun resumen(): ResumenSistema = construirResumen()

    private fun publicarCambios() {
        _cambios.value = construirResumen()
    }

    private fun construirResumen(): ResumenSistema {
        val consultas = pedidos.map { pedido ->
            val cliente = clientes.first { it.id == pedido.clienteId }
            val mascota = mascotas.first { it.id == pedido.mascotaId }
            val servicio = catalogo.first { it.id == pedido.productoId }
            ConsultaVisible(pedido.id, cliente.nombre, mascota.nombre, servicio.nombre,
                servicio.precio, pedido.estado, pedido.motivo)
        }
        return ResumenSistema(
            totalClientes = clientes.size,
            totalPedidos = pedidos.size,
            ultimoCliente = clientes.lastOrNull()?.nombre ?: "Sin clientes",
            clientes = clientes.toList(),
            mascotas = mascotas.toList(),
            consultas = consultas,
            catalogo = catalogo.toList()
        )
    }
}
