package com.gunar.uta.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gunar.uta.R
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Sindicato
import kotlinx.android.synthetic.main.item_sindicato_list.view.*

class SindicatoAdapter (val items: ArrayList<PairData<Sindicato>>): RecyclerView.Adapter<SindicatoAdapter.SindicatoViewHolder>() {

    var onItemClick: ((PairData<Sindicato>) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SindicatoViewHolder {
        return SindicatoViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.item_sindicato_list, parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: SindicatoViewHolder, position: Int) {
        val pairData = items.get(position)
        var sindicato = pairData.data
        var message: String

        if(sindicato.fechaInicio!= null){
            val dateIni = sindicato.fechaInicio!!.day.toString() +"/"+ sindicato.fechaInicio!!.month.toString() +"/20"+ sindicato.fechaInicio!!.year.toString().substring(1,3)

            if(!sindicato.estado!!){
                message = "Se suspendio el servicio el: " + dateIni
            }
            else{
                message = "Inicio de servicio: " + dateIni
            }

        }
        else{
            message = "Aun no inicio"
        }

        holder.nombreSindicato.text = pairData.data.nombre
        holder.fechaInicioSindicato.text = message.toString()


//        holder.
    }

    inner class SindicatoViewHolder(view: View): RecyclerView.ViewHolder(view) {
        val nombreSindicato = view.nombreSindicato as TextView
        val fechaInicioSindicato = view.fechaInicioSindicato as TextView

        init {
            view.setOnClickListener {
                onItemClick?.invoke(items[adapterPosition])
            }
        }
    }

}