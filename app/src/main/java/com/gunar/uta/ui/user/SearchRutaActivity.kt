package com.gunar.uta.ui.user

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.LayoutAnimationController
import android.widget.PopupMenu
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.ethanhua.skeleton.RecyclerViewSkeletonScreen
import com.ethanhua.skeleton.Skeleton
import com.google.android.gms.maps.MapView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.gunar.uta.R
import com.gunar.uta.adapter.RutaAdapter
import com.gunar.uta.adapter.RutaSelectAdapter
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Ruta
import com.gunar.uta.data.Sindicato
import com.gunar.uta.ui.chofer.MainMapActivity
import com.gunar.uta.ui.list.ListSindicatosActivity
import kotlinx.android.synthetic.main.activity_search_ruta.*
import java.util.*
import kotlin.collections.ArrayList


class SearchRutaActivity : AppCompatActivity(), PopupMenu.OnMenuItemClickListener {

    private var flag: Boolean = false

    private var pairData: PairData<Sindicato>? = null
    private var sindicato: Sindicato? = null

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private var listSindicatos: ArrayList<PairData<Sindicato>> = ArrayList()

    private val chekedlist: ArrayList<PairData<Ruta>> = ArrayList()
    private val adapterSelect = RutaSelectAdapter(chekedlist, this)

    private var listRutas: ArrayList<PairData<Ruta>> = ArrayList()
    private var listRutasSearch: ArrayList<PairData<Ruta>> = ArrayList()
    private val adapter = RutaAdapter(listRutasSearch, this, chekedlist, "User", adapterSelect)

    private var keletonScreen: RecyclerViewSkeletonScreen? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_search_ruta)

        search.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(p0: Editable?) {
            }

            override fun beforeTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {
            }

            override fun onTextChanged(p0: CharSequence?, p1: Int, p2: Int, p3: Int) {

                if(p0.toString() != "")
                    searchButton.setImageResource(R.drawable.ic_close)
                else
                    searchButton.setImageResource(R.drawable.ic_search)

                listRutasSearch.clear()
                listRutas.forEach {
                    if (it.data.calles!!.toLowerCase().contains(p0!!.toString().trim().toLowerCase()) || it.data.insignia!!.toLowerCase().contains(p0!!.toString().trim().toLowerCase())) {
                        listRutasSearch.add(it)

                    }
                }

                adapter.notifyDataSetChanged()
            }
        })


        searchButton.setOnClickListener {
            search.setText("")
        }



        options.setOnClickListener {
            val popup = PopupMenu(this, it)
            val inflater: MenuInflater = popup.getMenuInflater()
            inflater.inflate(R.menu.actions, popup.getMenu())
            popup.setOnMenuItemClickListener(this);
            popup.show()
        }


//        val controller = LayoutAnimationController(animation)



        rv.layoutManager = LinearLayoutManager(this) as RecyclerView.LayoutManager?
        rv.adapter = adapter

        keletonScreen = Skeleton.bind(rv)
            .adapter(adapter)
            .load(R.layout.item_skeleton_rutas)
            .show()

        val animation = AnimationUtils.loadLayoutAnimation(rv.context, R.anim.layout_animation_fall_down)

        rv.layoutAnimation = animation
        loadData()

        rvSelect.layoutManager = LinearLayoutManager(
            this,
            LinearLayoutManager.HORIZONTAL,
            false
        ) as RecyclerView.LayoutManager?
        rvSelect.adapter = adapterSelect

        adapter.setView(select, addButton)

        adapter.onItemClick = { pairData1 ->
            var intent = Intent(this, CallesActivity::class.java)
            intent.putExtra("pairData", pairData1)
            startActivity(intent)
        }

        adapterSelect.onItemClick = { pairData1 ->




            adapter.setCurrentRuta(pairData1)

            adapterSelect.notifyDataSetChanged()
            adapter.notifyDataSetChanged()

            if (chekedlist.size > 0) {
                select.visibility = View.VISIBLE
//                addButton.visibility = View.VISIBLE
            } else {
                select.visibility = View.GONE
//                addButton.visibility = View.GONE
            }
        }

        next.setOnClickListener {
//            adapterSelect.notifyDataSetChanged()

            val intent = Intent(this, MainMapActivity::class.java)

            if(chekedlist.size < 1 ){
                Toast.makeText(this, "Seleccione las rutas", Toast.LENGTH_LONG).show()
            }else {
                intent.putExtra("tipo", "usuario")
//                intent.putExtra("rutas", listRutas)

                intent.putExtra("checkedList", chekedlist)

                startActivity(intent)
            }


        }

    }

    fun loadData() {

        var map = HashMap<String, Sindicato?>()


        db.collection("sindicato").get().addOnCompleteListener {
            if (it.isSuccessful) {
                listSindicatos.clear()

                for (documentos: QueryDocumentSnapshot in it.result!!) {
                    val sindicato = documentos.toObject(Sindicato::class.java)

                    map.put(documentos.id, sindicato)

                }

                db.collection("ruta").get().addOnCompleteListener {
                    if (it.isSuccessful) {
                        listRutas.clear()

                        for (documentos: QueryDocumentSnapshot in it.result!!) {
                            val ruta = documentos.toObject(Ruta::class.java)
                            ruta.idSindicato += "|" + map.get(ruta.idSindicato)!!.nombre
                            ruta.idSindicato += "|" + "false"
                            listRutas.add(PairData<Ruta>(documentos.id, ruta))

                        }

                        listRutasSearch.addAll(listRutas)

                        adapter.notifyDataSetChanged()
                        keletonScreen!!.hide()

                        rv.scheduleLayoutAnimation();


                    }
                }
            }
        }


    }


    override fun onMenuItemClick(p0: MenuItem?): Boolean {
        return when (p0!!.itemId) {
            R.id.optionOne -> {
                val intent = Intent(this@SearchRutaActivity, LoginActivity::class.java)
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(p0)
        }
    }

}
