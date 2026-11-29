package cl.duoc.vetcontrol.datos

import cl.duoc.vetcontrol.utilidades.normalizarCelularChileno
import cl.duoc.vetcontrol.utilidades.validarCorreo
import cl.duoc.vetcontrol.utilidades.validarNombre

/** Almacenamiento local en memoria para la actividad. No requiere Internet. */
class RepositorioVeterinaria {
    private var siguienteCliente = 1
    private var siguienteMascota = 1
    private var siguientePedido = 1

    private val clientes = mutableListOf<Cliente>()
    private val mascotas = mutableListOf<Mascota>()
    private val pedidos = mutableListOf<Pedido>()

    private val catalogo = listOf(
        Producto(1, "Consulta general", 18000),
        Producto(2, "Vacunación", 25000),
        Producto(3, "Control preventivo", 15000)
    )

    init {
        val duena = registrarCliente("Camila Pérez", "camila@ejemplo.cl", "944782590")
        val mascota = registrarMascota("Luna", "Perro", duena.id)
        registrarPedido(duena.id, mascota.id, catalogo.first().id)
    }

    @Synchronized
    fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente {
        val nombreLimpio = validarNombre(nombre, "El nombre del dueño")
        val correoLimpio = validarCorreo(correo)
        val telefonoLimpio = normalizarCelularChileno(telefono)
        require(clientes.none { it.correo == correoLimpio }) {
            "Ya existe un dueño registrado con ese correo."
        }
        val cliente = Cliente(siguienteCliente++, nombreLimpio, correoLimpio, telefonoLimpio)
        clientes.add(cliente)
        return cliente
    }

    @Synchronized
    fun registrarMascota(nombre: String, especie: String, clienteId: Int): Mascota {
        require(clientes.any { it.id == clienteId }) { "El dueño seleccionado no existe." }
        val nombreLimpio = validarNombre(nombre, "El nombre de la mascota")
        val especieLimpia = validarNombre(especie, "La especie")
        val mascota = Mascota(siguienteMascota++, nombreLimpio, especieLimpia, clienteId)
        mascotas.add(mascota)
        return mascota
    }

    @Synchronized
    fun registrarPedido(clienteId: Int, mascotaId: Int, productoId: Int): Pedido {
        require(clientes.any { it.id == clienteId }) { "El cliente no existe." }
        require(mascotas.any { it.id == mascotaId && it.clienteId == clienteId }) {
            "Selecciona una mascota perteneciente al dueño."
        }
        require(catalogo.any { it.id == productoId }) { "El servicio no existe." }
        val pedido = Pedido(siguientePedido++, clienteId, mascotaId, productoId)
        pedidos.add(pedido)
        return pedido
    }

    @Synchronized
    fun resumen(): ResumenSistema {
        val consultasVisibles = pedidos.map { pedido ->
            val cliente = clientes.first { it.id == pedido.clienteId }
            val mascota = mascotas.first { it.id == pedido.mascotaId }
            val servicio = catalogo.first { it.id == pedido.productoId }
            ConsultaVisible(pedido.id, cliente.nombre, mascota.nombre, servicio.nombre, servicio.precio)
        }
        return ResumenSistema(
            totalClientes = clientes.size,
            totalPedidos = pedidos.size,
            ultimoCliente = clientes.lastOrNull()?.nombre ?: "Sin clientes",
            clientes = clientes.toList(),
            mascotas = mascotas.toList(),
            consultas = consultasVisibles,
            catalogo = catalogo
        )
    }
}
