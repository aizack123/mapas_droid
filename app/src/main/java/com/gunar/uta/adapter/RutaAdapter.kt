package com.gunar.uta.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.gunar.uta.R
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Ruta
import kotlinx.android.synthetic.main.item_ruta_list.view.*


class RutaAdapter(
    val items: ArrayList<PairData<Ruta>>,
    var contex: Context,
    var checkedList: ArrayList<PairData<Ruta>>?,
    val type: String?,
    var adapterSelect: RutaSelectAdapter?
) : RecyclerView.Adapter<RutaAdapter.RutaViewHolder>() {

    var currentPair: PairData<Ruta>? = null

    var onItemClick: ((PairData<Ruta>) -> Unit)? = null
    var select: LinearLayout? = null
    var addButton: LinearLayout? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RutaViewHolder {
        return RutaViewHolder(
            LayoutInflater.from(parent.context).inflate(R.layout.item_ruta_list, parent, false),
            checkedList
        )
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RutaViewHolder, position: Int) {
        val pairData = items.get(position)
        var ruta = pairData.data

        holder.insignia.text = ruta.insignia
        holder.calles.text = ruta.calles



        if (type == "Admin") {
            holder.sindicato.visibility = View.GONE
            holder.radioButton.visibility = View.GONE
            holder.verMas.visibility = View.GONE
            holder.iconNext.visibility = View.VISIBLE
        }
        else if(type == "Chofer"){

            holder.sindicato.visibility = View.GONE

            if(!checkedList!!.contains(items[position])){
                holder.radioButton.isChecked = false
            }

            holder.radioButton.setOnClickListener {
                it as RadioButton

                checkedList!!.clear()
                checkedList!!.add(items[position])

                this.notifyDataSetChanged()
            }
        }
        else {
            if (checkedList!!.size > 0)
                select!!.visibility = View.VISIBLE
            else
                select!!.visibility = View.GONE



            holder.radioButton.setOnClickListener {
                it as RadioButton


                val separado = items[position].data.idSindicato!!.split("|")

                if (it.tag == 1) {
                    checkedList!!.remove(items[position])
                    items[position].data.idSindicato =
                        separado[0] + "|" + separado[1] + "|" + "false"
                    it.isChecked = false
                    val t = items[position].data.idSindicato
                    it.tag = 0
                } else {
                    checkedList!!.add(items[position])
                    items[position].data.idSindicato =
                        separado[0] + "|" + separado[1] + "|" + "true"
                    it.isChecked = true
                    val t = items[position].data.idSindicato
                    it.tag = 1
                }
                adapterSelect!!.notifyDataSetChanged()

                if (checkedList!!.size > 0) {
                    select!!.visibility = View.VISIBLE
//                    addButton!!.visibility = View.VISIBLE

//                    var recyclerView = contex.
//                    recyclerView!!.scrollToPosition(items.size - 1)


                } else {
                    select!!.visibility = View.GONE
//                    addButton!!.visibility = View.GONE
                }
            }


            val separado = ruta.idSindicato!!.split("|")
            holder.sindicato.text = separado[1]
            holder.insignia.setTextColor(ContextCompat.getColor(contex, android.R.color.white))
            holder.sindicato.setTextColor(ContextCompat.getColor(contex, android.R.color.white))

            val estado = separado[2]

            var bool = "false"

            if (currentPair != null) {
                if (pairData.idDoc == currentPair!!.idDoc) {
                    holder.radioButton.isChecked = false
                    holder.radioButton.tag = 0
                    bool = "false"
                    ruta.idSindicato = separado[0] + "|" + separado[1] + "|" + bool
//                    holder.calles.text = bool
                    currentPair = null
                }
            } else {
                if (estado == "false") {
                    holder.radioButton.isChecked = false
                    holder.radioButton.tag = 0
                    bool = "false"
//                    holder.calles.text = bool
                } else {
                    holder.radioButton.isChecked = true
                    holder.radioButton.tag = 1
                    bool = "true"
//                    holder.calles.text = bool
                }
            }


        }

        val color: Int
        if (ruta!!.color == 1) color = R.color.colorPrimary
        else if (ruta!!.color == 2) color = R.color.red
        else if (ruta!!.color == 3) {
            color = R.color.yellow
            holder.insignia.setTextColor(ContextCompat.getColor(contex, android.R.color.black))
            holder.sindicato.setTextColor(ContextCompat.getColor(contex, android.R.color.black))
        } else color = R.color.green

        holder.bgColor.setBackgroundColor(ContextCompat.getColor(contex, color))


//        holder.
    }



    // linea magica para arreglar la actualizacion de los radio buttons
    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun setCurrentRuta(current: PairData<Ruta>) {
        currentPair = current
        checkedList!!.remove(current)

    }

    fun setView(view: LinearLayout, button: LinearLayout) {
        select = view
        addButton = button
    }


    inner class RutaViewHolder(view: View, var checkedList: ArrayList<PairData<Ruta>>?) :
        RecyclerView.ViewHolder(view) {
        val insignia = view.insignia as TextView
        val calles = view.calles as TextView
        val sindicato = view.sindicato as TextView
        val verMas = view.verMas as TextView
        val radioButton = view.radioButton
        val bgColor = view.bgColor as LinearLayout
        val iconNext = view.iconNext as ImageView


        init {
            view.setOnClickListener {
                onItemClick?.invoke(items[adapterPosition])
            }

        }
    }
}