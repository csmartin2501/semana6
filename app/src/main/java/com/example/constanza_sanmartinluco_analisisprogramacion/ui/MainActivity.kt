package com.example.constanza_sanmartinluco_analisisprogramacion.ui

import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.constanza_sanmartinluco_analisisprogramacion.data.InfraccionesContract
import com.example.constanza_sanmartinluco_analisisprogramacion.databinding.ActivityMainBinding
import com.example.constanza_sanmartinluco_analisisprogramacion.model.Infraccion

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private val adapter = InfraccionAdapter(
        onEditar = { abrirEditor(it.id) },
        onCompartir = { compartirTexto(it) }
    )

    override fun onResume() {
        super.onResume()
        cargarLista()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        b.rvInfracciones.layoutManager = LinearLayoutManager(this)
        b.rvInfracciones.adapter = adapter

        b.fabAdd.setOnClickListener { abrirEditor(-1) }
    }

    private fun abrirEditor(id: Long) {
        startActivity(Intent(this, EditInfraccionActivity::class.java).apply {
            if (id >= 0) putExtra("id", id)
        })
    }

    private fun compartirTexto(i: Infraccion) {
        val texto = """
            Folio: ${i.id}
            Inspector: ${i.rut}
            Local: ${i.local}
            Dirección: ${i.direccion}
            Infracción: ${i.infraccion}
        """.trimIndent()
        startActivity(Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto),
            "Compartir infracción"
        ))
    }

    private fun cargarLista() {
        val cols = arrayOf(
            android.provider.BaseColumns._ID,
            InfraccionesContract.Columns.RUT,
            InfraccionesContract.Columns.LOCAL,
            InfraccionesContract.Columns.DIRECCION,
            InfraccionesContract.Columns.INFRACCION,
            InfraccionesContract.Columns.FECHA
        )
        val c: Cursor? = contentResolver.query(
            InfraccionesContract.CONTENT_URI, cols, null, null,
            "${android.provider.BaseColumns._ID} DESC"
        )
        val list = buildList {
            c?.use {
                val idxId = it.getColumnIndexOrThrow(android.provider.BaseColumns._ID)
                val idxRut = it.getColumnIndexOrThrow(InfraccionesContract.Columns.RUT)
                val idxLoc = it.getColumnIndexOrThrow(InfraccionesContract.Columns.LOCAL)
                val idxDir = it.getColumnIndexOrThrow(InfraccionesContract.Columns.DIRECCION)
                val idxInf = it.getColumnIndexOrThrow(InfraccionesContract.Columns.INFRACCION)
                val idxFec = it.getColumnIndexOrThrow(InfraccionesContract.Columns.FECHA)
                while (it.moveToNext()) {
                    add(
                        Infraccion(
                            id = it.getLong(idxId),
                            rut = it.getString(idxRut),
                            local = it.getString(idxLoc),
                            direccion = it.getString(idxDir),
                            infraccion = it.getString(idxInf),
                            fecha = it.getLong(idxFec)
                        )
                    )
                }
            }
        }
        adapter.submit(list)
    }
}
