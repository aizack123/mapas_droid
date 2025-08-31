package com.gunar.uta.adapter

import android.content.Context
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.recyclerview.widget.RecyclerView
import com.gunar.uta.R
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Ruta
import kotlinx.android.synthetic.main.activity_detail_sindicato.*
import kotlinx.android.synthetic.main.item_ruta_select.view.*

class RutaSelectAdapter(
    val items: ArrayList<PairData<Ruta>>,
    var contex: Context
) : RecyclerView.Adapter<RutaSelectAdapter.RutaSelectViewHolder>() {

    var onItemClick: ((PairData<Ruta>) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RutaSelectViewHolder {
        return RutaSelectViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_ruta_select, parent, false)
        )
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RutaSelectViewHolder, position: Int) {
        val pairData = items.get(position)
        var ruta = pairData.data

        holder.insignia.text = ruta.insignia

        holder.insignia.setTextColor(ContextCompat.getColor(contex, android.R.color.white))

        val color: Int
        if (ruta!!.color == 1) color = R.color.colorPrimary
        else if (ruta!!.color == 2) color = R.color.red
        else if (ruta!!.color == 3) {
            color = R.color.yellow
            holder.insignia.setTextColor(ContextCompat.getColor(contex, android.R.color.black))
        } else color = R.color.green

        ViewCompat.setBackgroundTintList(
            holder.bgColor,
            ColorStateList.valueOf(ContextCompat.getColor(contex, color))
        )

    }

    inner class RutaSelectViewHolder(view: View) :
        RecyclerView.ViewHolder(view) {
        val insignia = view.insignia as TextView
        val bgColor = view.bgColor as LinearLayout

        init {
            view.setOnClickListener {
                onItemClick?.invoke(items[adapterPosition])
            }
        }
    }

}