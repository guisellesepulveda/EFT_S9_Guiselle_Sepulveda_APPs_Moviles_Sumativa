package com.example.veterinariaapp.data.repository

import com.example.veterinariaapp.data.model.Cliente
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Mascota
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.model.Producto
import com.example.veterinariaapp.data.model.Promocion
import com.example.veterinariaapp.data.model.RecordatorioControl
import com.example.veterinariaapp.data.model.Usuario
import com.example.veterinariaapp.utils.ValidacionesUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Repositorio en memoria compartido por las Activities, el Service, el Content Provider
 * y los Broadcast Receivers (todos viven en el mismo proceso).
 *
 * @param latenciaMs latencia simulada de "red"; los tests usan 0.
 */
class VeterinariaRepositoryImpl(
    private val latenciaMs: Long = 300
) : AuthRepository, ClienteRepository, ProductoRepository, PedidoRepository {

    /** Protege las listas: UI, Service y Content Provider pueden acceder desde hilos distintos. */
    private val mutex = Mutex()

    /** Usuarios autorizados (Personal de la Clínica). */
    private val usuariosAutorizados = listOf(
        Usuario(1, "admin", "admin@veterinaria.com", "admin123", "Dr. Roberto Gómez", "Médico Veterinario Jefe"),
        Usuario(2, "carolina", "carolina@veterinaria.com", "vet2025", "Dra. Carolina Silva", "Veterinaria Especialista"),
        Usuario(3, "recepcion", "recepcion@veterinaria.com", "recep123", "Camila Sepúlveda", "Recepcionista")
    )

    private var usuarioSesion: Usuario? = usuariosAutorizados[0] // Sesión iniciada por defecto

    /** Hora de arranque: los datos de ejemplo agendan sus citas relativas a este momento. */
    private val inicio = System.currentTimeMillis()
    private val unaHoraMs = 60 * 60 * 1000L

    private val catalogoInicial = listOf(
        Producto(1, "Consulta General", "Consulta", 18000),
        Producto(2, "Vacuna Sextuple", "Vacuna", 22000),
        Producto(3, "Desparasitacion Interna", "Medicamento", 12000),
        Producto(4, "Alimento Premium 3kg (despacho)", "Alimento", 25000)
    )

    private val promocionesEspeciales = listOf(
        Promocion(1, "20% OFF en Alimento Premium", "Descuento en compras de alimento balanceado de 3kg o superior.", "20% Descuento", "PROMOPET20"),
        Promocion(2, "Desparasitación Interna 2x1", "Trae dos mascotas y paga solo una desparasitación este mes.", "2x1 Promoción", "DESPARA2X1"),
        Promocion(3, "Chequeo Preventivo Dental 15% OFF", "Evaluación de higiene bucal con 15% de descuento adicional.", "15% Descuento", "DENTAL15")
    )

    private val recordatoriosControles = listOf(
        RecordatorioControl(1, 1, "Max", "Refuerzo de Vacuna Séxtuple", "15 de Noviembre", "Recordatorio: Max debe recibir su refuerzo anual de vacuna."),
        RecordatorioControl(2, 2, "Luna", "Control Renal Preventivo", "20 de Noviembre", "Recordatorio: Chequeo clínico renal y toma de exámenes para Luna."),
        RecordatorioControl(3, 3, "Toby", "Desparasitación Semestral", "01 de Diciembre", "Recordatorio: Administración de dosis oral de desparasitante.")
    )

    private val clientes = mutableListOf(
        Cliente(1, "Camila Rojas", "+56911112222", "Av. Providencia 1234, Santiago"),
        Cliente(2, "Matias Soto", "+56933334444", "Calle Los Leones 567, Providencia"),
        Cliente(3, "Diego Munoz", "+56955556666", "Av. Portugal 890, Santiago Centro")
    )

    private val mascotas = mutableListOf(
        Mascota(1, "Max", "Perro - Golden Retriever", "Alérgico a la penicilina. Vacunas al día.", 1),
        Mascota(2, "Luna", "Gato - Siames", "Tratamiento renal preventivo en curso.", 2),
        Mascota(3, "Toby", "Perro - Poodle", "Sensibilidad estomacal a alimentos comerciales.", 3)
    )

    private val pedidos = mutableListOf(
        Pedido(
            id = 101,
            cliente = clientes[0],
            mascota = mascotas[0],
            productos = listOf(catalogoInicial[0], catalogoInicial[2]),
            motivoConsulta = "Control anual y desparasitación",
            diagnosticoTratamiento = "Examen clínico saludable. Se administra desparasitante oral.",
            indicacionesCuidado = "Monitorear apetito y mantener agua fresca limpia.",
            veterinarioAsignado = usuariosAutorizados[0],
            estado = EstadoAtencion.COMPLETADA,
            fechaHoraCita = inicio - 48 * unaHoraMs
        ),
        Pedido(
            id = 102,
            cliente = clientes[1],
            mascota = mascotas[1],
            productos = listOf(catalogoInicial[1]),
            motivoConsulta = "Refuerzo vacuna",
            diagnosticoTratamiento = "Revisión física previa a vacunación óptima.",
            indicacionesCuidado = "Evitar baños y ejercicio intenso por 48 horas.",
            veterinarioAsignado = usuariosAutorizados[1],
            estado = EstadoAtencion.PENDIENTE,
            fechaHoraCita = inicio + 2 * unaHoraMs
        ),
        Pedido(
            id = 103,
            cliente = clientes[2],
            mascota = mascotas[2],
            productos = listOf(catalogoInicial[3]),
            motivoConsulta = "Despacho de alimento a domicilio",
            diagnosticoTratamiento = "Sin diagnóstico médico (Despacho de producto).",
            indicacionesCuidado = "Mantener bolsa de alimento en lugar fresco y seco.",
            veterinarioAsignado = usuariosAutorizados[0],
            estado = EstadoAtencion.PENDIENTE,
            fechaHoraCita = inicio + 5 * unaHoraMs
        )
    )

    private suspend fun simularLatencia(factor: Int = 1) {
        if (latenciaMs > 0) delay(latenciaMs * factor)
    }

    // ---------------------------------------------------------------- AuthRepository

    override suspend fun iniciarSesion(usuarioOEmail: String, clave: String): Usuario? = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock {
            val hallado = usuariosAutorizados.firstOrNull {
                (it.usuario.equals(usuarioOEmail.trim(), ignoreCase = true) ||
                 it.email.equals(usuarioOEmail.trim(), ignoreCase = true)) &&
                 it.password == clave
            }
            if (hallado != null) {
                usuarioSesion = hallado
            }
            hallado
        }
    }

    override suspend fun recuperarPassword(usuarioOEmail: String): String = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock {
            val coincide = usuariosAutorizados.any {
                it.usuario.equals(usuarioOEmail.trim(), ignoreCase = true) ||
                it.email.equals(usuarioOEmail.trim(), ignoreCase = true)
            }
            if (coincide) {
                "Se han enviado las instrucciones de recuperación al correo asociado a '$usuarioOEmail'."
            } else {
                "El usuario o correo '$usuarioOEmail' no se encuentra registrado en el sistema."
            }
        }
    }

    override fun obtenerUsuarioActual(): Usuario? = usuarioSesion

    override fun obtenerVeterinarios(): List<Usuario> = usuariosAutorizados.filter { it.cargo.contains("Veterinari", ignoreCase = true) }

    override fun cerrarSesion() {
        usuarioSesion = null
    }

    // ---------------------------------------------------------------- ClienteRepository CRUD & Promociones

    override suspend fun obtenerClientes(): List<Cliente> = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock { clientes.toList() }
    }

    override suspend fun obtenerClientePorId(clienteId: Int): Cliente? = withContext(Dispatchers.IO) {
        mutex.withLock { clientes.firstOrNull { it.id == clienteId } }
    }

    override suspend fun agregarCliente(nombreDueno: String, telefono: String, direccion: String): Cliente = withContext(Dispatchers.IO) {
        ValidacionesUtils.errorNombre(nombreDueno, "Nombre del dueño")?.let { throw IllegalArgumentException(it) }
        ValidacionesUtils.validarTelefono(telefono)
        simularLatencia()
        mutex.withLock {
            val nuevo = Cliente(
                id = (clientes.maxOfOrNull { it.id } ?: 0) + 1,
                nombreDueno = nombreDueno.trim(),
                telefono = telefono.trim(),
                direccion = direccion.trim().ifBlank { "Sin dirección registrada" }
            )
            clientes.add(nuevo)
            nuevo
        }
    }

    override suspend fun actualizarCliente(clienteId: Int, nombreDueno: String, telefono: String, direccion: String): Boolean = withContext(Dispatchers.IO) {
        ValidacionesUtils.errorNombre(nombreDueno, "Nombre del dueño")?.let { throw IllegalArgumentException(it) }
        ValidacionesUtils.validarTelefono(telefono)
        simularLatencia()
        mutex.withLock {
            val idx = clientes.indexOfFirst { it.id == clienteId }
            if (idx >= 0) {
                clientes[idx] = clientes[idx].copy(
                    nombreDueno = nombreDueno.trim(),
                    telefono = telefono.trim(),
                    direccion = direccion.trim().ifBlank { "Sin dirección registrada" }
                )
                true
            } else false
        }
    }

    override suspend fun eliminarCliente(clienteId: Int): Boolean = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock {
            val borrado = clientes.removeAll { it.id == clienteId }
            if (borrado) {
                mascotas.removeAll { it.clienteId == clienteId }
                pedidos.removeAll { it.cliente.id == clienteId }
            }
            borrado
        }
    }

    override suspend fun obtenerPromociones(): List<Promocion> = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock { promocionesEspeciales.toList() }
    }

    override suspend fun obtenerRecordatoriosPorCliente(clienteId: Int): List<RecordatorioControl> = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock { recordatoriosControles.filter { it.clienteId == clienteId } }
    }

    // ---------------------------------------------------------------- MascotaRepository CRUD

    override suspend fun obtenerMascotas(): List<Mascota> = withContext(Dispatchers.IO) {
        mutex.withLock { mascotas.toList() }
    }

    override suspend fun obtenerMascotasPorCliente(clienteId: Int): List<Mascota> = withContext(Dispatchers.IO) {
        mutex.withLock { mascotas.filter { it.clienteId == clienteId } }
    }

    override suspend fun agregarMascota(
        nombre: String,
        especie: String,
        antecedentesRelevantes: String,
        clienteId: Int
    ): Mascota = withContext(Dispatchers.IO) {
        ValidacionesUtils.validarTextoNoVacio(nombre, "Nombre de la mascota")
        ValidacionesUtils.validarTextoNoVacio(especie, "Especie / Raza")
        simularLatencia()
        mutex.withLock {
            val nueva = Mascota(
                id = (mascotas.maxOfOrNull { it.id } ?: 0) + 1,
                nombre = nombre.trim(),
                especie = especie.trim(),
                antecedentesRelevantes = antecedentesRelevantes.trim().ifBlank { "Sin antecedentes clínicos previos" },
                clienteId = clienteId
            )
            mascotas.add(nueva)
            nueva
        }
    }

    override suspend fun actualizarMascota(
        mascotaId: Int,
        nombre: String,
        especie: String,
        antecedentesRelevantes: String
    ): Boolean = withContext(Dispatchers.IO) {
        ValidacionesUtils.validarTextoNoVacio(nombre, "Nombre de la mascota")
        ValidacionesUtils.validarTextoNoVacio(especie, "Especie / Raza")
        simularLatencia()
        mutex.withLock {
            val idx = mascotas.indexOfFirst { it.id == mascotaId }
            if (idx >= 0) {
                mascotas[idx] = mascotas[idx].copy(
                    nombre = nombre.trim(),
                    especie = especie.trim(),
                    antecedentesRelevantes = antecedentesRelevantes.trim().ifBlank { "Sin antecedentes clínicos previos" }
                )
                true
            } else false
        }
    }

    override suspend fun eliminarMascota(mascotaId: Int): Boolean = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock {
            mascotas.removeAll { it.id == mascotaId }
        }
    }

    override fun obtenerCatalogo(): List<Producto> = catalogoInicial

    // ---------------------------------------------------------------- PedidoRepository

    override suspend fun obtenerPedidos(): List<Pedido> = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock { pedidos.toList() }
    }

    override suspend fun obtenerPedidoPorId(pedidoId: Int): Pedido? = withContext(Dispatchers.IO) {
        mutex.withLock { pedidos.firstOrNull { it.id == pedidoId } }
    }

    override suspend fun obtenerHistorialPorCliente(clienteId: Int): List<Pedido> = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock { pedidos.filter { it.cliente.id == clienteId } }
    }

    override suspend fun registrarClienteYConsulta(
        nombreDueno: String,
        telefono: String,
        direccion: String,
        nombreMascota: String,
        especie: String,
        antecedentesRelevantes: String,
        motivo: String,
        productoSeleccionado: Producto?,
        diagnosticoTratamiento: String,
        indicacionesCuidado: String,
        veterinarioAsignado: Usuario?,
        fechaHoraCita: Long?
    ): Pedido = withContext(Dispatchers.IO) {
        require(productoSeleccionado != null) {
            "Debes seleccionar un producto o servicio del catálogo antes de registrar."
        }
        ValidacionesUtils.errorNombre(nombreDueno, "Nombre del dueño")
            ?.let { throw IllegalArgumentException(it) }
        ValidacionesUtils.validarTextoNoVacio(motivo, "Motivo de consulta")

        simularLatencia()
        mutex.withLock {
            val nuevoCliente = Cliente(
                id = (clientes.maxOfOrNull { it.id } ?: 0) + 1,
                nombreDueno = nombreDueno.trim(),
                telefono = telefono.trim(),
                direccion = direccion.trim().ifBlank { "Sin dirección registrada" }
            )
            val nuevaMascota = Mascota(
                id = (mascotas.maxOfOrNull { it.id } ?: 0) + 1,
                nombre = nombreMascota.trim(),
                especie = especie.trim(),
                antecedentesRelevantes = antecedentesRelevantes.trim().ifBlank { "Sin antecedentes clínicos previos" },
                clienteId = nuevoCliente.id
            )
            val nuevoPedido = Pedido(
                id = (pedidos.maxOfOrNull { it.id } ?: 100) + 1,
                cliente = nuevoCliente,
                mascota = nuevaMascota,
                productos = listOf(productoSeleccionado),
                motivoConsulta = motivo.trim(),
                diagnosticoTratamiento = diagnosticoTratamiento.trim().ifBlank { "Evaluación médica en curso." },
                indicacionesCuidado = indicacionesCuidado.trim().ifBlank { "Seguir indicaciones generales de la clínica." },
                veterinarioAsignado = veterinarioAsignado ?: usuariosAutorizados.firstOrNull(),
                estado = EstadoAtencion.PENDIENTE,
                fechaHoraCita = fechaHoraCita
            )
            clientes.add(nuevoCliente)
            mascotas.add(nuevaMascota)
            pedidos.add(nuevoPedido)
            nuevoPedido
        }
    }

    override suspend fun actualizarEstadoPedido(pedidoId: Int, nuevoEstado: EstadoAtencion) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val idx = pedidos.indexOfFirst { it.id == pedidoId }
                if (idx >= 0) {
                    pedidos[idx] = pedidos[idx].copy(estado = nuevoEstado)
                }
            }
        }
    }

    override suspend fun asignarVeterinario(pedidoId: Int, veterinario: Usuario?): Boolean = withContext(Dispatchers.IO) {
        mutex.withLock {
            val idx = pedidos.indexOfFirst { it.id == pedidoId }
            if (idx >= 0) {
                pedidos[idx] = pedidos[idx].copy(veterinarioAsignado = veterinario)
                true
            } else false
        }
    }

    override suspend fun cancelarPedido(pedidoId: Int) {
        actualizarEstadoPedido(pedidoId, EstadoAtencion.CANCELADA)
    }

    override suspend fun eliminarPedido(pedidoId: Int): Boolean = withContext(Dispatchers.IO) {
        simularLatencia()
        mutex.withLock {
            pedidos.removeAll { it.id == pedidoId }
        }
    }
}

object VeterinariaServiceLocator {
    val repositorioCompartido: VeterinariaRepositoryImpl by lazy {
        VeterinariaRepositoryImpl()
    }
}
