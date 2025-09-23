package com.example.constanza_sanmartinluco_analisisprogramacion.ui

import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.provider.BaseColumns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.constanza_sanmartinluco_analisisprogramacion.data.InfraccionesContract
import com.example.constanza_sanmartinluco_analisisprogramacion.databinding.ActivityEditInfraccionBinding

class EditInfraccionActivity : AppCompatActivity() {

    private lateinit var b: ActivityEditInfraccionBinding
    private var editId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityEditInfraccionBinding.inflate(layoutInflater)
        setContentView(b.root)

        editId = intent.getLongExtra("id", -1).takeIf { it >= 0 }
        if (editId != null) cargar(editId!!) else b.tvFolio.text = "Folio: (nuevo)"

        b.btnGuardar.setOnClickListener { guardar() }
    }

    private fun cargar(id: Long) {
        val uri = Uri.withAppendedPath(InfraccionesContract.CONTENT_URI, id.toString())
        val c: Cursor? = contentResolver.query(uri, null, null, null, null)
        c?.use {
            if (it.moveToFirst()) {
                b.tvFolio.text = "Folio: $id"
                b.etRut.setText(it.getString(it.getColumnIndexOrThrow(InfraccionesContract.Columns.RUT)))
                b.etLocal.setText(it.getString(it.getColumnIndexOrThrow(InfraccionesContract.Columns.LOCAL)))
                b.etDireccion.setText(it.getString(it.getColumnIndexOrThrow(InfraccionesContract.Columns.DIRECCION)))
                b.etInfraccion.setText(it.getString(it.getColumnIndexOrThrow(InfraccionesContract.Columns.INFRACCION)))
            }
        }
    }

    private fun guardar() {
        val rut = b.etRut.text.toString().trim()
        val local = b.etLocal.text.toString().trim()
        val dir = b.etDireccion.text.toString().trim()
        val inf = b.etInfraccion.text.toString().trim()
        if (rut.isEmpty() || local.isEmpty() || dir.isEmpty() || inf.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show()
            return
        }

        val cv = ContentValues().apply {
            put(InfraccionesContract.Columns.RUT, rut)
            put(InfraccionesContract.Columns.LOCAL, local)
            put(InfraccionesContract.Columns.DIRECCION, dir)
            put(InfraccionesContract.Columns.INFRACCION, inf)
        }

        if (editId == null) {
            val newUri = contentResolver.insert(InfraccionesContract.CONTENT_URI, cv)
            val folio = newUri?.lastPathSegment ?: "?"
            Toast.makeText(this, "Guardado. Folio asignado: $folio", Toast.LENGTH_LONG).show()
        } else {
            val uri = Uri.withAppendedPath(InfraccionesContract.CONTENT_URI, editId.toString())
            contentResolver.update(uri, cv, null, null)
            Toast.makeText(this, "Actualizado (folio $editId)", Toast.LENGTH_SHORT).show()
        }
        finish()
    }
}
