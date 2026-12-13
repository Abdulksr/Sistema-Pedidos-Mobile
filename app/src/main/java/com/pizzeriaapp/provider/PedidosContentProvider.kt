package com.pizzeriaapp.provider

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.pizzeriaapp.data.repository.PizzeriaRepositoryImpl

class PedidosContentProvider : ContentProvider() {

    companion object {
        const val AUTHORITY = "com.pizzeriaapp.provider"
        val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/pedidos")
        private const val CODE_PEDIDOS = 1

        private val uriMatcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(AUTHORITY, "pedidos", CODE_PEDIDOS)
        }
    }

    override fun onCreate(): Boolean = true

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        if (uriMatcher.match(uri) != CODE_PEDIDOS) return null

        val columnas = arrayOf("_id", "cliente", "estado", "total", "cantidad_pizzas")
        val cursor = MatrixCursor(columnas)

        PizzeriaRepositoryImpl.pedidos.value.orEmpty().forEach { pedido ->
            cursor.addRow(
                arrayOf(
                    pedido.idPedido,
                    pedido.cliente.nombre,
                    pedido.estado,
                    pedido.calcularTotal(),
                    pedido.productos.size
                )
            )
        }
        return cursor
    }

    override fun getType(uri: Uri): String? =
        if (uriMatcher.match(uri) == CODE_PEDIDOS)
            "vnd.android.cursor.dir/vnd.$AUTHORITY.pedidos" else null

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?):
            Int = 0

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0
}