package com.example.guia6.ejercicio28

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class AdaptadorRegistros(private val registros: List<Registro>) : RecyclerView.Adapter<AdaptadorRegistros.ViewHolder>() {
    class ViewHolder(v: View) : RecyclerView.ViewHolder(v) {
        val titulo: TextView = v.findViewById(android.R.id.text1)
        val detalle: TextView = v.findViewById(android.R.id.text2)
    }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder = ViewHolder(
        LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_2,parent,false)
    )
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val r = registros[position]
        holder.titulo.text = "${r.pasos} pasos · %.2f m/s²".format(r.movimiento)
        holder.detalle.text = "Orientación relativa: %.1f° / %.1f° / %.1f°".format(r.azimut,r.pitch,r.roll)
    }
    override fun getItemCount(): Int = registros.size
}
