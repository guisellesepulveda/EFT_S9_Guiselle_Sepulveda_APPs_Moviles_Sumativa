package com.example.veterinariaapp.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Producto
import com.example.veterinariaapp.data.model.Usuario
import com.example.veterinariaapp.data.repository.PedidoRepository
import com.example.veterinariaapp.utils.ValidacionesUtils
import kotlinx.coroutines.launch

/** Horario de la cita, relativo al momento del registro. */
enum class HorarioCita(val etiqueta: String, val minutosDesdeAhora: Long) {
    EN_30_MIN("Hoy, en 30 min", 30),
    EN_3_HORAS("Hoy, en 3 horas", 3 * 60),
    MANANA("Mañana", 24 * 60),
    EN_7_DIAS("En 7 días", 7 * 24 * 60)
}

/** Campos del formulario de atención o pedido. */
enum class CampoFormulario { DUENO, TELEFONO, DIRECCION, MASCOTA, ESPECIE, ANTECEDENTES, MOTIVO, SERVICIO, DIAGNOSTICO, INDICACIONES, VETERINARIO }

/**
 * Estado inmutable del formulario. Los errores se calculan en tiempo real a partir de los
 * valores; la UI solo los muestra para los campos ya "tocados" (o tras intentar confirmar).
 */
data class FormularioPedidoUi(
    val nombreDueno: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val nombreMascota: String = "",
    val especie: String = "Perro",
    val antecedentesRelevantes: String = "",
    val motivo: String = "",
    val servicio: Producto? = null,
    val diagnosticoTratamiento: String = "",
    val indicacionesCuidado: String = "",
    val veterinarioAsignado: Usuario? = null,
    val horarioCita: HorarioCita = HorarioCita.MANANA,
    val tocados: Set<CampoFormulario> = emptySet()
) {
    val errores: Map<CampoFormulario, String?>
        get() = mapOf(
            CampoFormulario.DUENO to ValidacionesUtils.errorNombre(nombreDueno, "Nombre del dueño"),
            CampoFormulario.TELEFONO to ValidacionesUtils.errorTelefono(telefono),
            CampoFormulario.DIRECCION to null,
            CampoFormulario.MASCOTA to ValidacionesUtils.errorTextoRequerido(nombreMascota, "Nombre de la mascota", 2),
            CampoFormulario.ESPECIE to ValidacionesUtils.errorTextoRequerido(especie, "Especie / Raza", 3),
            CampoFormulario.ANTECEDENTES to null,
            CampoFormulario.MOTIVO to ValidacionesUtils.errorTextoRequerido(motivo, "Motivo", 5),
            CampoFormulario.SERVICIO to if (servicio == null) "Selecciona un servicio del catálogo." else null,
            CampoFormulario.DIAGNOSTICO to null,
            CampoFormulario.INDICACIONES to null,
            CampoFormulario.VETERINARIO to null
        )

    val esValido: Boolean get() = errores.values.all { it == null }

    /** Error visible para un campo: solo si el usuario ya interactuó con él. */
    fun errorVisible(campo: CampoFormulario): String? =
        if (campo in tocados) errores[campo] else null
}

class RegistroViewModel(
    private val pedidoRepository: PedidoRepository,
    private val reloj: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val _formulario = MutableLiveData(FormularioPedidoUi())
    val formulario: LiveData<FormularioPedidoUi> = _formulario

    private val _registrando = MutableLiveData(false)
    val registrando: LiveData<Boolean> = _registrando

    private val _errorFormulario = MutableLiveData<String?>(null)
    val errorFormulario: LiveData<String?> = _errorFormulario

    private val actual: FormularioPedidoUi get() = _formulario.value ?: FormularioPedidoUi()

    private fun actualizar(campo: CampoFormulario, cambio: FormularioPedidoUi.() -> FormularioPedidoUi) {
        _formulario.value = actual.cambio().let { it.copy(tocados = it.tocados + campo) }
        if (_errorFormulario.value != null) _errorFormulario.value = null
    }

    fun onNombreDuenoChange(valor: String) = actualizar(CampoFormulario.DUENO) { copy(nombreDueno = valor) }
    fun onTelefonoChange(valor: String) = actualizar(CampoFormulario.TELEFONO) { copy(telefono = valor) }
    fun onDireccionChange(valor: String) = actualizar(CampoFormulario.DIRECCION) { copy(direccion = valor) }
    fun onNombreMascotaChange(valor: String) = actualizar(CampoFormulario.MASCOTA) { copy(nombreMascota = valor) }
    fun onEspecieChange(valor: String) = actualizar(CampoFormulario.ESPECIE) { copy(especie = valor) }
    fun onAntecedentesChange(valor: String) = actualizar(CampoFormulario.ANTECEDENTES) { copy(antecedentesRelevantes = valor) }
    fun onMotivoChange(valor: String) = actualizar(CampoFormulario.MOTIVO) { copy(motivo = valor) }
    fun onServicioChange(producto: Producto) = actualizar(CampoFormulario.SERVICIO) { copy(servicio = producto) }
    fun onDiagnosticoChange(valor: String) = actualizar(CampoFormulario.DIAGNOSTICO) { copy(diagnosticoTratamiento = valor) }
    fun onIndicacionesChange(valor: String) = actualizar(CampoFormulario.INDICACIONES) { copy(indicacionesCuidado = valor) }
    fun onVeterinarioChange(veterinario: Usuario?) = actualizar(CampoFormulario.VETERINARIO) { copy(veterinarioAsignado = veterinario) }
    fun onHorarioCitaChange(horario: HorarioCita) {
        _formulario.value = actual.copy(horarioCita = horario)
    }

    /** Selecciona un servicio por defecto sin marcar el campo como tocado. */
    fun preseleccionarServicio(producto: Producto?) {
        if (actual.servicio == null && producto != null) {
            _formulario.value = actual.copy(servicio = producto)
        }
    }

    fun preseleccionarVeterinario(veterinario: Usuario?) {
        if (actual.veterinarioAsignado == null && veterinario != null) {
            _formulario.value = actual.copy(veterinarioAsignado = veterinario)
        }
    }

    fun registrarPedido(onExito: (Pedido) -> Unit = {}) {
        val form = actual
        if (!form.esValido) {
            // Muestra todos los errores pendientes.
            _formulario.value = form.copy(tocados = CampoFormulario.entries.toSet())
            _errorFormulario.value = "Revisa los campos marcados antes de confirmar."
            return
        }
        viewModelScope.launch {
            _registrando.value = true
            try {
                val pedido = pedidoRepository.registrarClienteYConsulta(
                    nombreDueno = form.nombreDueno,
                    telefono = form.telefono,
                    direccion = form.direccion,
                    nombreMascota = form.nombreMascota,
                    especie = form.especie,
                    antecedentesRelevantes = form.antecedentesRelevantes,
                    motivo = form.motivo,
                    productoSeleccionado = form.servicio,
                    diagnosticoTratamiento = form.diagnosticoTratamiento,
                    indicacionesCuidado = form.indicacionesCuidado,
                    veterinarioAsignado = form.veterinarioAsignado,
                    fechaHoraCita = reloj() + form.horarioCita.minutosDesdeAhora * 60_000L
                )
                _errorFormulario.value = null
                _formulario.value = FormularioPedidoUi(servicio = form.servicio, veterinarioAsignado = form.veterinarioAsignado)
                onExito(pedido)
            } catch (e: IllegalArgumentException) {
                _errorFormulario.value = e.message
            } catch (e: Exception) {
                _errorFormulario.value = "No se pudo registrar la atención médica: ${e.message}"
            } finally {
                _registrando.value = false
            }
        }
    }
}
