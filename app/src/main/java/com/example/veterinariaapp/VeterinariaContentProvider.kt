package com.example.veterinariaapp

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import androidx.core.net.toUri
import com.example.veterinariaapp.data.model.EstadoAtencion
import com.example.veterinariaapp.data.model.Pedido
import com.example.veterinariaapp.data.repository.VeterinariaServiceLocator
import kotlinx.coroutines.runBlocking

/**
 * Content Provider que comparte las atenciones y pedidos con otras aplicaciones (p. ej. una app externa
 * de gestión). Protegido por permisos propios definidos en el manifest:
 *
 * - Lectura: `com.example.veterinariaapp.permission.READ_PEDIDOS` (dangerous: el usuario debe concederlo).
 * - Escritura: `com.example.veterinariaapp.permission.WRITE_PEDIDOS` (signature: solo apps firmadas igual).
 *
 * URIs:
 * - `content://com.example.veterinariaapp.provider/pedidos`     → todas las atenciones
 * - `content://com.example.veterinariaapp.provider/pedidos/#`   → una atención específica
 */
class VeterinariaContentProvider : ContentProvider() {

    private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
        addURI(AUTHORITY, RUTA_PEDIDOS, CODIGO_PEDIDOS)
        addURI(AUTHORITY, "$RUTA_PEDIDOS/#", CODIGO_PEDIDO_ID)
    }

    private val repositorio get() = VeterinariaServiceLocator.repositorioCompartido

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor {
        val pedidos: List<Pedido> = when (uriMatcher.match(uri)) {
            CODIGO_PEDIDOS -> runBlocking { repositorio.obtenerPedidos() }
            CODIGO_PEDIDO_ID -> listOfNotNull(
                runBlocking { repositorio.obtenerPedidoPorId(ContentUris.parseId(uri).toInt()) }
            )
            else -> throw IllegalArgumentException("URI no soportada: $uri")
        }

        val columnas = projection?.map { it }?.toTypedArray() ?: COLUMNAS_DEFECTO
        val cursor = MatrixCursor(columnas, pedidos.size)
        pedidos.forEach { pedido ->
            cursor.addRow(columnas.map { valorColumna(pedido, it) })
        }
        cursor.setNotificationUri(context?.contentResolver, uri)
        return cursor
    }

    private fun valorColumna(pedido: Pedido, columna: String): Any? = when (columna) {
        COL_ID -> pedido.id
        COL_DUENO -> pedido.cliente.nombreDueno
        COL_TELEFONO -> pedido.cliente.telefono
        COL_DIRECCION -> pedido.cliente.direccion
        COL_MASCOTA -> pedido.mascota.nombre
        COL_ESPECIE -> pedido.mascota.especie
        COL_ANTECEDENTES -> pedido.mascota.antecedentesRelevantes
        COL_VETERINARIO -> pedido.veterinarioAsignado?.nombre ?: "Sin asignar"
        COL_MOTIVO -> pedido.motivoConsulta
        COL_DIAGNOSTICO -> pedido.diagnosticoTratamiento
        COL_INDICACIONES -> pedido.indicacionesCuidado
        COL_ESTADO -> pedido.estado.name
        COL_TOTAL -> pedido.calcularTotal()
        else -> throw IllegalArgumentException("Columna desconocida: $columna")
    }

    override fun getType(uri: Uri): String = when (uriMatcher.match(uri)) {
        CODIGO_PEDIDOS -> MIME_LISTA
        CODIGO_PEDIDO_ID -> MIME_ITEM
        else -> throw IllegalArgumentException("URI no soportada: $uri")
    }

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int {
        if (uriMatcher.match(uri) != CODIGO_PEDIDO_ID) {
            throw IllegalArgumentException("Solo se puede actualizar un pedido por su ID: $uri")
        }
        val valor = values?.getAsString(COL_ESTADO)
            ?: throw IllegalArgumentException("Falta la columna '$COL_ESTADO'")
        if (values.size() != 1) {
            throw IllegalArgumentException("Solo se puede modificar la columna '$COL_ESTADO'")
        }
        val nuevoEstado = EstadoAtencion.entries.firstOrNull {
            it.name.equals(valor, ignoreCase = true) || it.etiqueta.equals(valor, ignoreCase = true)
        } ?: throw IllegalArgumentException("Estado inválido: $valor")

        val id = ContentUris.parseId(uri).toInt()
        val actualizado = runBlocking {
            if (repositorio.obtenerPedidoPorId(id) == null) {
                false
            } else {
                repositorio.actualizarEstadoPedido(id, nuevoEstado)
                true
            }
        }
        if (!actualizado) return 0
        context?.contentResolver?.notifyChange(uri, null)
        return 1
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri =
        throw UnsupportedOperationException("Los registros se realizan desde la aplicación")

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        if (uriMatcher.match(uri) != CODIGO_PEDIDO_ID) {
            throw IllegalArgumentException("Solo se puede eliminar un registro especificando su ID en la URI: $uri")
        }
        val id = ContentUris.parseId(uri).toInt()
        val eliminado = runBlocking { repositorio.eliminarPedido(id) }
        if (eliminado) {
            context?.contentResolver?.notifyChange(CONTENT_URI, null)
            return 1
        }
        return 0
    }

    companion object {
        const val AUTHORITY = "com.example.veterinariaapp.provider"
        const val RUTA_PEDIDOS = "pedidos"
        private const val CODIGO_PEDIDOS = 1
        private const val CODIGO_PEDIDO_ID = 2

        val CONTENT_URI: Uri = "content://$AUTHORITY/$RUTA_PEDIDOS".toUri()
        fun uriPedido(id: Int): Uri = ContentUris.withAppendedId(CONTENT_URI, id.toLong())

        const val MIME_LISTA = "vnd.android.cursor.dir/vnd.$AUTHORITY.$RUTA_PEDIDOS"
        const val MIME_ITEM = "vnd.android.cursor.item/vnd.$AUTHORITY.$RUTA_PEDIDOS"

        const val COL_ID = "_id"
        const val COL_DUENO = "nombre_dueno"
        const val COL_TELEFONO = "telefono"
        const val COL_DIRECCION = "direccion"
        const val COL_MASCOTA = "nombre_mascota"
        const val COL_ESPECIE = "especie_raza"
        const val COL_ANTECEDENTES = "antecedentes_mascota"
        const val COL_VETERINARIO = "veterinario_asignado"
        const val COL_MOTIVO = "motivo"
        const val COL_DIAGNOSTICO = "diagnostico_tratamiento"
        const val COL_INDICACIONES = "indicaciones_cuidado"
        const val COL_ESTADO = "estado"
        const val COL_TOTAL = "total_clp"

        val COLUMNAS_DEFECTO = arrayOf(
            COL_ID, COL_DUENO, COL_TELEFONO, COL_DIRECCION, COL_MASCOTA, COL_ESPECIE, COL_ANTECEDENTES, COL_VETERINARIO, COL_MOTIVO, COL_DIAGNOSTICO, COL_INDICACIONES, COL_ESTADO, COL_TOTAL
        )
    }
}
