package com.example.veterinariaapp.utils

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Validaciones reutilizables.
 *
 * Las funciones `error*` son puras y devuelven el mensaje de error (o `null` si el valor es
 * válido): la UI las usa para validar en tiempo real y los modelos las usan en sus `init`
 * a través de las funciones `validar*`, que lanzan [IllegalArgumentException].
 */
object ValidacionesUtils {

    private val REGEX_TELEFONO = Regex("""^\+?\d{8,12}$""")
    private val REGEX_NOMBRE = Regex("""^[\p{L} .'-]+$""")

    fun errorTextoRequerido(valor: String, campo: String, minimo: Int = 1): String? = when {
        valor.isBlank() -> "El campo '$campo' no puede estar vacío."
        valor.trim().length < minimo -> "El campo '$campo' debe tener al menos $minimo caracteres."
        else -> null
    }

    fun errorNombre(valor: String, campo: String = "Nombre"): String? =
        errorTextoRequerido(valor, campo, minimo = 3)
            ?: if (!REGEX_NOMBRE.matches(valor.trim())) {
                "El campo '$campo' solo admite letras y espacios."
            } else {
                null
            }

    fun errorTelefono(telefono: String): String? = when {
        telefono.isBlank() -> "El campo 'Teléfono' no puede estar vacío."
        !REGEX_TELEFONO.matches(telefono.trim().replace(" ", "")) ->
            "Teléfono inválido: usa entre 8 y 12 dígitos (ej. +56912345678)."
        else -> null
    }

    fun validarTextoNoVacio(valor: String, campo: String) {
        errorTextoRequerido(valor, campo)?.let { throw IllegalArgumentException(it) }
    }

    fun validarTelefono(telefono: String) {
        errorTelefono(telefono)?.let { throw IllegalArgumentException(it) }
    }

    fun validarMontoPositivo(monto: Int, campo: String) {
        require(monto > 0) { "El campo '$campo' debe ser mayor a 0." }
    }

    fun formatearClp(monto: Int): String {
        val formato = NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CL"))
        return "$ ${formato.format(monto)}"
    }

    /** Fecha y hora de una cita, por ejemplo "18-12-2026 15:30". */
    fun formatearFechaHora(millis: Long, zona: TimeZone = TimeZone.getDefault()): String =
        SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.forLanguageTag("es-CL"))
            .apply { timeZone = zona }
            .format(Date(millis))
}
