import cl.duoc.vetcontrol.datos.RepositorioVeterinaria
import cl.duoc.vetcontrol.utilidades.normalizarCelularChileno

fun main() {
    check(normalizarCelularChileno("944782590") == "+56 9 4478 2590")
    check(normalizarCelularChileno("+56944782590") == "+56 9 4478 2590")
    check(normalizarCelularChileno("+56 9 4478 2590") == "+56 9 4478 2590")
    try { normalizarCelularChileno("+56 ((9)) 4478--2590"); error("Debio fallar") }
    catch (e: IllegalArgumentException) { /* caso correcto */ }
    val repo = RepositorioVeterinaria()
    check(repo.resumen().totalClientes == 1)
    check(repo.resumen().totalPedidos == 1)
    val cliente = repo.registrarCliente("Ignacio", "ignacio@example.cl", "944782590")
    check(repo.resumen().totalClientes == 2)
    check(repo.resumen().ultimoCliente == "Ignacio")
    try { repo.registrarCliente("Ignacio", "ignacio@example.cl", "944782590"); error("Debio rechazar duplicado") }
    catch (e: IllegalArgumentException) { /* caso correcto */ }
    val pet = repo.registrarMascota("Rocky", "Perro", cliente.id)
    repo.registrarPedido(cliente.id, pet.id, 2)
    check(repo.resumen().totalPedidos == 2)
    check(repo.resumen().consultas.last().mascota == "Rocky")
    println("OK: pruebas de validacion y datos dinamicos aprobadas")
}
