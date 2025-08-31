package com.gunar.uta.ui.chofer

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ethanhua.skeleton.RecyclerViewSkeletonScreen
import com.ethanhua.skeleton.Skeleton
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.gunar.uta.R
import com.gunar.uta.adapter.RutaAdapter
import com.gunar.uta.data.*
import com.gunar.uta.ui.list.ListSindicatosActivity
import com.gunar.uta.ui.user.CallesActivity
import com.gunar.uta.ui.user.SearchRutaActivity
import kotlinx.android.synthetic.main.activity_setup_chofer.*


class SetupChoferActivity : AppCompatActivity(), PopupMenu.OnMenuItemClickListener {

    private var pairDataCho: PairData<Chofer>? = null
    private var pairDataSin: PairData<Sindicato>? = null
    private var pairDataLiv: PairData<Live>? = null


    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val chekedlist: ArrayList<PairData<Ruta>> = ArrayList()

    private val listRutas: ArrayList<PairData<Ruta>> = ArrayList()

    private val adapter = RutaAdapter(listRutas, this, chekedlist, "Chofer", null)

    private var keletonScreen: RecyclerViewSkeletonScreen? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_setup_chofer)

        val extras = intent.extras
        if (extras != null) {
            pairDataCho = extras.getSerializable("pairDataCho") as PairData<Chofer>
            pairDataSin = extras.getSerializable("pairDataSin") as PairData<Sindicato>
            pairDataLiv = extras.getSerializable("pairDataLiv") as PairData<Live>

        }

        capacidad.setText(pairDataLiv!!.data.capacidad!!.toString())
        placa.setText(pairDataLiv!!.data.placa!!)

        message.text = "Hola ${pairDataCho!!.data.nombre} selecciona tu linea:"
        options.setOnClickListener {
            val popup = PopupMenu(this, it)
            val inflater: MenuInflater = popup.getMenuInflater()
            inflater.inflate(R.menu.logout, popup.getMenu())
            popup.setOnMenuItemClickListener(this);
            popup.show()
        }

        rv.layoutManager = LinearLayoutManager(this) as RecyclerView.LayoutManager?
        rv.adapter = adapter

        keletonScreen = Skeleton.bind(rv)
            .adapter(adapter)
            .load(R.layout.item_skeleton_rutas)
            .show()

        val animation =
            AnimationUtils.loadLayoutAnimation(rv.context, R.anim.layout_animation_fall_down)

        rv.layoutAnimation = animation
        loadData()

//        adapter.setView(select, addButton)

        adapter.onItemClick = { pairData1 ->
            var intent = Intent(this, CallesActivity::class.java)
            intent.putExtra("pairData", pairData1)
            startActivity(intent)
        }

        next.setOnClickListener {
            update()
        }
    }

    fun update() {

        var errorStatus = false
        if (capacidad.text.isEmpty()) {
            capacidad.error = getText(R.string.error_message)
            errorStatus = true
        } else {
            if (capacidad.text.toString() == "0") {
                capacidad.error = "Debe ser mayor a 0"
                errorStatus = true
            }
        }

        if (placa.text.isEmpty()) {
            placa.error = getText(R.string.error_message)
            errorStatus = true
        }

        if (errorStatus) {
            return
        }

        if (chekedlist.size > 0) {
            cover.visibility = View.VISIBLE
            var hash = HashMap<String, Any>()

            if(pairDataLiv!!.data.capacidad != capacidad.text.toString().toInt()){
                hash.put("pasajeros", 0)
                pairDataLiv!!.data.pasajeros = 0
                hash.put("capacidad", capacidad.text.toString().toInt())
                pairDataLiv!!.data.capacidad = capacidad.text.toString().toInt()

            }
            pairDataLiv!!.data.placa = placa.text.toString()
            pairDataLiv!!.data.linea = chekedlist[0].data.insignia!!
            pairDataLiv!!.data.color = chekedlist[0].data.color!!
            pairDataLiv!!.data.idRuta = chekedlist[0].idDoc




            hash.put("placa", placa.text.toString())

            hash.put("color", chekedlist[0].data.color!!)
            hash.put("linea", chekedlist[0].data.insignia!!)
            hash.put("color", chekedlist[0].data.color!!)
            hash.put("idRuta", chekedlist[0].idDoc)

            db.collection("live").document(pairDataCho!!.idDoc)
                .set(hash, SetOptions.merge()).addOnSuccessListener {
                    updateData()
                }


        } else {
            Toast.makeText(this, "Seleccione una ruta", Toast.LENGTH_SHORT).show()
        }

    }


    fun updateData() {

        cover.visibility = View.GONE
        var intent = Intent(this, MainMapActivity::class.java)

        intent.putExtra("tipo", "chofer")
        intent.putExtra("rutas", listRutas)

        intent.putExtra("pairDataCho", pairDataCho)
        intent.putExtra("pairDataSin", pairDataSin)
        intent.putExtra("pairDataLiv", pairDataLiv)

        intent.putExtra("checkedList", chekedlist)

        startActivity(intent)
    }


    fun loadData() {

        db.collection("ruta").whereEqualTo("idSindicato", pairDataSin!!.idDoc).get()
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    listRutas.clear()

                    for (documentos: QueryDocumentSnapshot in it.result!!) {
                        val ruta = documentos.toObject(Ruta::class.java)

                        listRutas.add(PairData<Ruta>(documentos.id, ruta))


                    }

                    if (listRutas.size < 4) {
                        val params: LinearLayout.LayoutParams =
                            rv.layoutParams as LinearLayout.LayoutParams
                        params.height = ViewGroup.LayoutParams.WRAP_CONTENT
                        params.weight = 0f
//                        recyclerview.setLayoutParams(params)
                    }
                    adapter.notifyDataSetChanged()
                    keletonScreen!!.hide()

                    rv.scheduleLayoutAnimation();


                }
            }


    }


    override fun onMenuItemClick(p0: MenuItem?): Boolean {
        return when (p0!!.itemId) {
            R.id.optionOne -> {

                val sharedPref = applicationContext.getSharedPreferences(
                    getString(R.string.preference_file_key), Context.MODE_PRIVATE
                )

                with(sharedPref.edit()) {
                    putString("choferId", "")
                    putString("sindicatoId", "")
                    commit()
                }

                val intent = Intent(this, SearchRutaActivity::class.java)
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(p0)
        }
    }
}
