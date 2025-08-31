package com.gunar.uta.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gunar.uta.R
import com.gunar.uta.data.Chofer
import com.gunar.uta.data.PairData
import kotlinx.android.synthetic.main.item_sindicato_list.view.*

class ChoferAdapter (val items: ArrayList<PairData<Chofer>>): RecyclerView.Adapter<ChoferAdapter.ChoferViewHolder>() {

    var onItemClick: ((PairData<Chofer>) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChoferViewHolder {
        return ChoferViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_sindicato_list, parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: ChoferViewHolder, position: Int) {
        val pairData = items.get(position)
        var data = pairData.data

        holder.nombreSindicato.text = data.nombre
        holder.fechaInicioSindicato.text = data.ci


//        holder.
    }

    inner class ChoferViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val nombreSindicato = view.nombreSindicato as TextView
        val fechaInicioSindicato = view.fechaInicioSindicato as TextView

        init {
            view.setOnClickListener {
                onItemClick?.invoke(items[adapterPosition])
            }
        }
    }

}