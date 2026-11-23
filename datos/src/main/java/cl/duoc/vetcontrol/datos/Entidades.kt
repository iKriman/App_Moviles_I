package cl.duoc.vetcontrol.datos

/** Clientes = dueños; Productos = servicios; Pedidos = consultas veterinarias. */
data class Cliente(val id: Int, val nombre: String, val correo: String, val telefono: String)
data class Mascota(val id: Int, val nombre: String, val especie: String, val clienteId: Int)
data class Producto(val id: Int, val nombre: String, val precio: Int) {
    init { require(precio > 0) { "El precio del servicio debe ser positivo." } }
}
data class Pedido(val id: Int, val clienteId: Int, val mascotaId: Int, val productoId: Int)

data class ConsultaVisible(
    val id: Int,
    val cliente: String,
    val mascota: String,
    val servicio: String,
    val precio: Int
)

data class ResumenSistema(
    val totalClientes: Int,
    val totalPedidos: Int,
    val ultimoCliente: String,
    val clientes: List<Cliente>,
    val mascotas: List<Mascota>,
    val consultas: List<ConsultaVisible>,
    val catalogo: List<Producto>
)
