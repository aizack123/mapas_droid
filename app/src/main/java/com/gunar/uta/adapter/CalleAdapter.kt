package com.gunar.uta.adapter;

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.gunar.uta.R
import kotlinx.android.synthetic.main.item_calle_list.view.*

class CalleAdapter (val items:ArrayList<String>): RecyclerView.Adapter<CalleAdapter.CalleViewHolder>() {

//    var onItemClick:((PairData<Sindicato>)->Unit)?=null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CalleViewHolder {
        return CalleViewHolder(
            LayoutInflater.from(parent.context).inflate(
                R.layout.item_calle_list,
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: CalleViewHolder, position: Int) {
        val nombre = items.get(position)

        holder.nombreCalle.text = nombre

    }

    inner

    class CalleViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nombreCalle = view.nombreCalle as TextView

//        init{
//            view.setOnClickListener{
//                onItemClick?.invoke(items[adapterPosition])
//            }
//        }
    }

}