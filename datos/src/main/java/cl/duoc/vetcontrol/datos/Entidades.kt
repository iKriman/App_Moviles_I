package cl.duoc.vetcontrol.datos

/** VetControl: un cliente es un dueño, un pedido es una consulta o visita veterinaria. */
data class Cliente(val id: Int, val nombre: String, val correo: String, val telefono: String)
data class Mascota(val id: Int, val nombre: String, val especie: String, val clienteId: Int)
data class Producto(val id: Int, val nombre: String, val precio: Int) {
    init { require(precio > 0) { "El precio del servicio debe ser positivo." } }
}

enum class EstadoPedido(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    EN_CAMINO("Veterinario en camino"),
    FINALIZADA("Atención finalizada"),
    CANCELADA("Cancelada");

    fun permite(destino: EstadoPedido): Boolean = when (this) {
        PENDIENTE -> destino == EN_CAMINO || destino == CANCELADA
        EN_CAMINO -> destino == FINALIZADA || destino == CANCELADA
        FINALIZADA, CANCELADA -> false
    }
}

data class Pedido(
    val id: Int,
    val clienteId: Int,
    val mascotaId: Int,
    val productoId: Int,
    val estado: EstadoPedido = EstadoPedido.PENDIENTE,
    val motivo: String = "Consulta general"
)

data class ConsultaVisible(
    val id: Int,
    val cliente: String,
    val mascota: String,
    val servicio: String,
    val precio: Int,
    val estado: EstadoPedido = EstadoPedido.PENDIENTE,
    val motivo: String = "Consulta general"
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
