package com.gunar.uta.ui.list

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.maps.model.LatLng
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.gunar.uta.R
import com.gunar.uta.adapter.RutaAdapter
import com.gunar.uta.adapter.SindicatoAdapter
import com.gunar.uta.data.PairData
import com.gunar.uta.data.PointMap
import com.gunar.uta.data.Ruta
import com.gunar.uta.data.Sindicato
import com.gunar.uta.ui.add.AddRutaActivity
import com.gunar.uta.ui.detail.DetailRutaActivity
import com.gunar.uta.ui.detail.DetailSindicatoActivity
import kotlinx.android.synthetic.main.activity_list_rutas.*
import java.util.*
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

class ListRutasActivity : AppCompatActivity() {

    private var pairData : PairData<Sindicato>? = null
    private var sindicato : Sindicato? = null

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val list: ArrayList<PairData<Ruta>> = ArrayList()
    private val adapter = RutaAdapter(list,this, null, "Admin", null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_rutas)

        val extras = intent.extras
        if (extras != null){
            pairData = extras.getSerializable("pairData") as PairData<Sindicato>
            sindicato = pairData!!.data

        }

        titlePage.text = "Rutas del sindicato "+sindicato!!.nombre

        addButton.setOnClickListener {
            addRuta()
        }


        var rv = findViewById(R.id.rv) as RecyclerView
        rv.layoutManager = LinearLayoutManager(this) as RecyclerView.LayoutManager?
        rv.adapter = adapter
        loadData()

        adapter.onItemClick = { pairData1 ->
            val intent = Intent(applicationContext, DetailRutaActivity::class.java)
            intent.putExtra("pairData", pairData1)
//            Toast.makeText(applicationContext, car.placa, Toast.LENGTH_SHORT).show()
            startActivity(intent)
        }


    }

    fun loadData() {
        db.collection("ruta").whereEqualTo("idSindicato", pairData!!.idDoc).get().addOnCompleteListener {
            if (it.isSuccessful) {
                list.clear()

                for (documentos: QueryDocumentSnapshot in it.result!!) {
                    val ruta = documentos.toObject(Ruta::class.java)

                    list.add(PairData<Ruta>(documentos.id, ruta))

                }
                adapter.notifyDataSetChanged()

            }
        }
    }

    fun addRuta(){
        val intent = Intent(this, AddRutaActivity::class.java)
        intent.putExtra("pairData", pairData)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}
