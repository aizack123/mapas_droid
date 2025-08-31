package com.gunar.uta.ui.list

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.gunar.uta.R
import com.gunar.uta.adapter.ChoferAdapter
import com.gunar.uta.adapter.RutaAdapter
import com.gunar.uta.data.Chofer
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Ruta
import com.gunar.uta.data.Sindicato
import com.gunar.uta.data.Static.Companion.PASS
import com.gunar.uta.ui.add.AddChoferActivity
import com.scottyab.aescrypt.AESCrypt
import kotlinx.android.synthetic.main.activity_list_choferes.*
import java.security.GeneralSecurityException

class ListChoferesActivity : AppCompatActivity() {

    private var pairData : PairData<Sindicato>? = null
    private var data : Sindicato? = null

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val list: ArrayList<PairData<Chofer>> = ArrayList()
    private val adapter = ChoferAdapter(list)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_choferes)

        val extras = intent.extras
        if (extras != null){
            pairData = extras.getSerializable("pairData") as PairData<Sindicato>
            data = pairData!!.data

        }

        titlePage.text = "Choferes del sindicato "+data!!.nombre

        addButton.setOnClickListener {
            add()
        }


        var rv = findViewById(R.id.rv) as RecyclerView
        rv.layoutManager = LinearLayoutManager(this) as RecyclerView.LayoutManager?
        rv.adapter = adapter
        loadData()

        adapter.onItemClick = { pairData1 ->
            val intent = Intent(applicationContext, AddChoferActivity::class.java)
            intent.putExtra("pairData", pairData1)
            intent.putExtra("update", true)
//            Toast.makeText(applicationContext, car.placa, Toast.LENGTH_SHORT).show()
            startActivity(intent)
        }


    }

    fun loadData() {
        db.collection("chofer").whereEqualTo("idSindicato", pairData!!.idDoc).get().addOnCompleteListener {
            if (it.isSuccessful) {
                list.clear()

                for (documentos: QueryDocumentSnapshot in it.result!!) {
                    val chofer = documentos.toObject(Chofer::class.java)

                    // To Decrypt
                    val password = PASS
                    try {
                        chofer.password = AESCrypt.decrypt(password, chofer.password)
                    } catch (e: GeneralSecurityException) {
                    }

                    list.add(PairData<Chofer>(documentos.id, chofer))

                }
                adapter.notifyDataSetChanged()

            }
        }
    }

    fun add(){
        val intent = Intent(this, AddChoferActivity::class.java)
        intent.putExtra("pairData", pairData)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        loadData()
    }
}
