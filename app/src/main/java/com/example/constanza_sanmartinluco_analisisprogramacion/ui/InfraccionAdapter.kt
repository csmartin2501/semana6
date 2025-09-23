package com.example.constanza_sanmartinluco_analisisprogramacion.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.constanza_sanmartinluco_analisisprogramacion.databinding.ItemInfraccionBinding
import com.example.constanza_sanmartinluco_analisisprogramacion.model.Infraccion

class InfraccionAdapter(
    private val onEditar: (Infraccion) -> Unit,
    private val onCompartir: (Infraccion) -> Unit
) : RecyclerView.Adapter<InfraccionAdapter.VH>() {

    private val data = mutableListOf<Infraccion>()

    fun submit(list: List<Infraccion>) {
        data.clear(); data.addAll(list); notifyDataSetChanged()
    }

    inner class VH(val b: ItemInfraccionBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemInfraccionBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(b)
    }

    override fun getItemCount() = data.size

    override fun onBindViewHolder(h: VH, p: Int) {
        val item = data[p]
        h.b.tvTitulo.text = "Folio ${item.id} · ${item.local}"
        h.b.tvSub.text = "RUT ${item.rut} • ${item.direccion} • ${item.infraccion}"
        h.b.btnEditar.setOnClickListener { onEditar(item) }
        h.b.btnCompartir.setOnClickListener { onCompartir(item) }
    }
}
