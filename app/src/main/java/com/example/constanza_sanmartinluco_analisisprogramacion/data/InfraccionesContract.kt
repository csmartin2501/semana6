package com.example.constanza_sanmartinluco_analisisprogramacion.data

import android.net.Uri
import android.provider.BaseColumns

object InfraccionesContract {
    const val AUTHORITY = "com.tu_paquete.provider.infracciones"
    private const val SCHEME = "content"
    const val TABLE = "infracciones"

    val CONTENT_URI: Uri = Uri.Builder()
        .scheme(SCHEME)
        .authority(AUTHORITY)
        .appendPath(TABLE)
        .build()

    object Columns : BaseColumns {
        const val RUT = "rut_inspector"
        const val LOCAL = "local"
        const val DIRECCION = "direccion"
        const val INFRACCION = "infraccion"
        const val FECHA = "fecha"
        // _ID viene de BaseColumns._ID  -> será el FOLIO
    }
}
