import cl.duoc.vetcontrol.datos.RepositorioVeterinaria
import cl.duoc.vetcontrol.utilidades.normalizarCelularChileno
import cl.duoc.vetcontrol.utilidades.validarCorreo

fun main() {
    val repo = RepositorioVeterinaria()
    check(repo.resumen().totalClientes == 1)
    check(repo.resumen().totalPedidos == 1)
    check(normalizarCelularChileno("944782590") == "+56 9 4478 2590")
    check(normalizarCelularChileno("+56944782590") == "+56 9 4478 2590")
    check(normalizarCelularChileno("+56 9 4478 2590") == "+56 9 4478 2590")
    check(runCatching { normalizarCelularChileno("9--44782590") }.isFailure)
    check(runCatching { validarCorreo("mal correo") }.isFailure)

    val cliente = repo.registrarCliente("Sofia Rojas", "sofia@ejemplo.cl", "+56944782590")
    check(cliente.id != repo.resumen().clientes.first().id)
    check(repo.resumen().totalClientes == 2)
    check(repo.resumen().ultimoCliente == "Sofia Rojas")
    check(runCatching { repo.registrarCliente("Otra persona", "sofia@ejemplo.cl", "944782590") }.isFailure)
    check(repo.resumen().totalClientes == 2)

    val mascota = repo.registrarMascota("Nala", "Gata", cliente.id)
    check(mascota.clienteId == cliente.id)
    check(runCatching { repo.registrarPedido(1, mascota.id, 1) }.isFailure)
    val pedido = repo.registrarPedido(cliente.id, mascota.id, 2)
    check(pedido.id != repo.resumen().consultas.first().id)
    check(repo.resumen().totalPedidos == 2)
    check(repo.resumen().consultas.last().servicio == "Vacunación")
    println("OK: validaciones, clientes únicos, mascotas, pedidos, resumen actualizado")
}
