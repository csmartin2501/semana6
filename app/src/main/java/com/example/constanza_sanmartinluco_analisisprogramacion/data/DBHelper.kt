package com.example.constanza_sanmartinluco_analisisprogramacion.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

private const val DB_NAME = "infracciones.db"
private const val DB_VERSION = 1

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE ${InfraccionesContract.TABLE} (
                ${android.provider.BaseColumns._ID} INTEGER PRIMARY KEY AUTOINCREMENT,
                ${InfraccionesContract.Columns.RUT} TEXT NOT NULL,
                ${InfraccionesContract.Columns.LOCAL} TEXT NOT NULL,
                ${InfraccionesContract.Columns.DIRECCION} TEXT NOT NULL,
                ${InfraccionesContract.Columns.INFRACCION} TEXT NOT NULL,
                ${InfraccionesContract.Columns.FECHA} INTEGER NOT NULL DEFAULT (strftime('%s','now'))
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, old: Int, new: Int) {
        // Si subes versión, haz ALTER TABLE o recreate según corresponda
    }
}
