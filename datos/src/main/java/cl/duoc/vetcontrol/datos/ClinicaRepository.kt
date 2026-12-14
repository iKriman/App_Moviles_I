package cl.duoc.vetcontrol.datos

import kotlinx.coroutines.flow.StateFlow

/** Interfaz compartida: los ViewModels dependen del contrato, no de su implementación. */
interface ClinicaRepository {
    val cambios: StateFlow<ResumenSistema>
    fun resumen(): ResumenSistema
    fun registrarCliente(nombre: String, correo: String, telefono: String): Cliente
    fun registrarMascota(nombre: String, especie: String, clienteId: Int): Mascota
    fun registrarPedido(clienteId: Int, mascotaId: Int, productoId: Int, motivo: String = "Consulta general"): Pedido
    fun cambiarEstadoPedido(id: Int, nuevoEstado: EstadoPedido): Pedido
}
