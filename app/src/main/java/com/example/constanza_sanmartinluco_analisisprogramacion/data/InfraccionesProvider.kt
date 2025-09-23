package com.example.constanza_sanmartinluco_analisisprogramacion.data

import android.content.ContentProvider
import android.content.ContentUris
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.SQLException
import android.database.sqlite.SQLiteQueryBuilder
import android.net.Uri
import android.provider.BaseColumns

class InfraccionesProvider : ContentProvider() {

    companion object {
        private const val INFRACCIONES = 1
        private const val INFRACCION_ID = 2
        private val matcher = UriMatcher(UriMatcher.NO_MATCH).apply {
            addURI(InfraccionesContract.AUTHORITY, InfraccionesContract.TABLE, INFRACCIONES)
            addURI(InfraccionesContract.AUTHORITY, "${InfraccionesContract.TABLE}/#", INFRACCION_ID)
        }
        private const val MIME_DIR = "vnd.android.cursor.dir/vnd.${InfraccionesContract.AUTHORITY}.${InfraccionesContract.TABLE}"
        private const val MIME_ITEM = "vnd.android.cursor.item/vnd.${InfraccionesContract.AUTHORITY}.${InfraccionesContract.TABLE}"
    }

    private lateinit var helper: DBHelper

    override fun onCreate(): Boolean {
        helper = DBHelper(requireNotNull(context))
        return true
    }

    override fun getType(uri: Uri): String =
        when (matcher.match(uri)) {
            INFRACCIONES -> MIME_DIR
            INFRACCION_ID -> MIME_ITEM
            else -> throw IllegalArgumentException("URI no soportada $uri")
        }

    override fun query(
        uri: Uri, projection: Array<out String>?, selection: String?,
        selectionArgs: Array<out String>?, sortOrder: String?
    ): Cursor {
        val qb = SQLiteQueryBuilder().apply { tables = InfraccionesContract.TABLE }
        when (matcher.match(uri)) {
            INFRACCION_ID -> qb.appendWhere("${BaseColumns._ID}=${uri.lastPathSegment}")
        }
        val db = helper.readableDatabase
        val c = qb.query(db, projection, selection, selectionArgs, null, null, sortOrder)
        c.setNotificationUri(requireNotNull(context).contentResolver, uri)
        return c
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri {
        if (matcher.match(uri) != INFRACCIONES) throw IllegalArgumentException("URI inválida: $uri")
        val db = helper.writableDatabase
        val id = db.insert(InfraccionesContract.TABLE, null, values)
            ?: throw SQLException("Error al insertar")
        val result = ContentUris.withAppendedId(InfraccionesContract.CONTENT_URI, id)
        requireNotNull(context).contentResolver.notifyChange(result, null)
        return result
    }

    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int {
        // Nunca permitimos cambiar el _ID (folio)
        values?.remove(BaseColumns._ID)
        val db = helper.writableDatabase
        val (sel, args) = when (matcher.match(uri)) {
            INFRACCION_ID -> "${BaseColumns._ID}=?" to arrayOf(uri.lastPathSegment!!)
            INFRACCIONES -> selection to selectionArgs
            else -> throw IllegalArgumentException("URI inválida: $uri")
        }
        val rows = db.update(InfraccionesContract.TABLE, values, sel, args)
        if (rows > 0) requireNotNull(context).contentResolver.notifyChange(uri, null)
        return rows
    }

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int {
        val db = helper.writableDatabase
        val (sel, args) = when (matcher.match(uri)) {
            INFRACCION_ID -> "${BaseColumns._ID}=?" to arrayOf(uri.lastPathSegment!!)
            INFRACCIONES -> selection to selectionArgs
            else -> throw IllegalArgumentException("URI inválida: $uri")
        }
        val rows = db.delete(InfraccionesContract.TABLE, sel, args)
        if (rows > 0) requireNotNull(context).contentResolver.notifyChange(uri, null)
        return rows
    }
}
