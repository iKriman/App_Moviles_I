package cl.duoc.vetcontrol.datos

import cl.duoc.vetcontrol.utilidades.normalizarCelularChileno
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class RepositorioVeterinariaTest {
    @Test fun `el registro actualiza los datos observables`() {
        val repo: ClinicaRepository = RepositorioVeterinaria()
        val dueno = repo.registrarCliente("Sofía Rojas", "SOFIA@ejemplo.cl", "+56944782590")
        assertEquals(2, repo.cambios.value.totalClientes)
        assertEquals("Sofía Rojas", repo.cambios.value.ultimoCliente)
        val mascota = repo.registrarMascota("Pepita", "Perro", dueno.id)
        repo.registrarPedido(dueno.id, mascota.id, 2)
        assertEquals(2, repo.cambios.value.totalPedidos)
    }

    @Test fun `no permite duplicar correo ni asignar mascota a otro dueno`() {
        val repo = RepositorioVeterinaria()
        assertThrows(IllegalArgumentException::class.java) {
            repo.registrarCliente("Duplicada", "camila@ejemplo.cl", "944782590")
        }
        val dueno = repo.registrarCliente("Sofía Rojas", "sofia@ejemplo.cl", "944782590")
        assertThrows(IllegalArgumentException::class.java) {
            repo.registrarPedido(dueno.id, 1, 1)
        }
    }

    @Test fun `valida celulares chilenos con ambos formatos`() {
        assertEquals("+56 9 4478 2590", normalizarCelularChileno("944782590"))
        assertEquals("+56 9 4478 2590", normalizarCelularChileno("+56944782590"))
        assertThrows(IllegalArgumentException::class.java) {
            normalizarCelularChileno("9--44782590")
        }
    }
}
