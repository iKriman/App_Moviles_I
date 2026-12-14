package cl.duoc.vetcontrol.datos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class EstadosConsultaTest {
    @Test fun `registro y cambios de estado publican datos correctos`() {
        val repositorio = RepositorioVeterinaria()
        val consulta = repositorio.registrarPedido(1, 1, 1, "Visita domiciliaria")
        assertEquals(EstadoPedido.PENDIENTE, consulta.estado)
        assertEquals(EstadoPedido.EN_CAMINO,
            repositorio.cambiarEstadoPedido(consulta.id, EstadoPedido.EN_CAMINO).estado)
        assertEquals(EstadoPedido.FINALIZADA,
            repositorio.cambiarEstadoPedido(consulta.id, EstadoPedido.FINALIZADA).estado)
        assertEquals(EstadoPedido.FINALIZADA,
            repositorio.resumen().consultas.last().estado)
    }

    @Test fun `no permite transiciones invalidas ni motivos vacios`() {
        val repositorio = RepositorioVeterinaria()
        val consulta = repositorio.registrarPedido(1, 1, 1)
        assertThrows(IllegalArgumentException::class.java) {
            repositorio.cambiarEstadoPedido(consulta.id, EstadoPedido.FINALIZADA)
        }
        assertThrows(IllegalArgumentException::class.java) {
            repositorio.registrarPedido(1, 1, 1, " ")
        }
    }
}
