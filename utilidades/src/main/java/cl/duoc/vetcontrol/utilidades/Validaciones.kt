package cl.duoc.vetcontrol.utilidades

import java.text.NumberFormat
import java.util.Locale

private val patronCorreo = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
private val patronCelular = Regex("^(?:\\+56\\s?)?9\\s?\\d{4}\\s?\\d{4}$")

fun validarCorreo(correo: String): String {
    val valor = correo.trim().lowercase(Locale.ROOT)
    require(patronCorreo.matches(valor)) { "Ingresa un correo válido (nombre@dominio.cl)." }
    return valor
}

fun normalizarCelularChileno(entrada: String): String {
    val valor = entrada.trim()
    require(patronCelular.matches(valor)) {
        "Ingresa un celular chileno válido, como 944782590 o +56944782590."
    }
    val digitos = valor.filter(Char::isDigit)
    val nacional = if (digitos.startsWith("56")) digitos.drop(2) else digitos
    return "+56 ${nacional[0]} ${nacional.substring(1,5)} ${nacional.substring(5,9)}"
}

fun validarNombre(nombre: String, etiqueta: String): String {
    val valor = nombre.trim()
    require(valor.length in 2..60) { "$etiqueta debe tener entre 2 y 60 caracteres." }
    return valor
}

fun pesos(cantidad: Int): String = NumberFormat.getCurrencyInstance(
    Locale.forLanguageTag("es-CL")
).format(cantidad)
