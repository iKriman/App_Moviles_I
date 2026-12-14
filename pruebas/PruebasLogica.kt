package pruebas.modelo

import cl.duoc.vetcontrol.datos.ClinicaRepository
import cl.duoc.vetcontrol.datos.RepositorioVeterinaria
import cl.duoc.vetcontrol.utilidades.normalizarCelularChileno
import cl.duoc.vetcontrol.utilidades.validarCorreo

fun main() {
    val repo: ClinicaRepository = RepositorioVeterinaria()
    check(repo.resumen().totalClientes == 1)
    check(repo.cambios.value.totalPedidos == 1)
    check(normalizarCelularChileno("944782590") == "+56 9 4478 2590")
    check(normalizarCelularChileno("+56944782590") == "+56 9 4478 2590")
    check(runCatching { normalizarCelularChileno("9--44782590") }.isFailure)
    check(runCatching { validarCorreo("invalido") }.isFailure)

    val nuevo = repo.registrarCliente("Sofía Rojas", "sofia@ejemplo.cl", "944782590")
    check(repo.cambios.value.totalClientes == 2)
    check(repo.cambios.value.ultimoCliente == "Sofía Rojas")
    check(runCatching { repo.registrarCliente("Duplicado", "sofia@ejemplo.cl", "944782590") }.isFailure)

    val mascota = repo.registrarMascota("Nala", "Gata", nuevo.id)
    check(runCatching { repo.registrarPedido(1, mascota.id, 1) }.isFailure)
    val pedido = repo.registrarPedido(nuevo.id, mascota.id, 2)
    check(pedido.id == 2)
    check(repo.cambios.value.totalPedidos == 2)
    check(repo.cambios.value.consultas.last().servicio == "Vacunación")
    println("OK: registros, datos actualizados y validaciones")
}
