package com.gunar.uta.ui.list

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.PopupMenu
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.gunar.uta.R
import com.gunar.uta.adapter.SindicatoAdapter
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Sindicato
import com.gunar.uta.data.Static.Companion.REQUEST_RESULT
import com.gunar.uta.data.Static.Companion.RESULT_DATA
import com.gunar.uta.data.Static.Companion.RESULT_STATUS
import com.gunar.uta.ui.add.AddSindicatoActivity
import com.gunar.uta.ui.detail.DetailSindicatoActivity
import com.gunar.uta.ui.user.LoginActivity
import com.gunar.uta.ui.user.SearchRutaActivity
import kotlinx.android.synthetic.main.activity_list_sindicatos.*
import kotlinx.android.synthetic.main.activity_list_sindicatos.addButton
import kotlinx.android.synthetic.main.activity_list_sindicatos.options
import kotlinx.android.synthetic.main.activity_search_ruta.*
import java.util.*
import kotlin.collections.ArrayList

class ListSindicatosActivity : AppCompatActivity(), PopupMenu.OnMenuItemClickListener {

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val list: ArrayList<PairData<Sindicato>> = ArrayList()
    private val adapter = SindicatoAdapter(list)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_sindicatos)

        addButton.setOnClickListener {
            requestResult()
        }

        var rv = findViewById(R.id.rv_sindicato) as RecyclerView
        rv.layoutManager = LinearLayoutManager(this) as RecyclerView.LayoutManager?

        rv.adapter = adapter

        options.setOnClickListener {
            val popup = PopupMenu(this, it)
            val inflater: MenuInflater = popup.getMenuInflater()
            inflater.inflate(R.menu.logout, popup.getMenu())
            popup.setOnMenuItemClickListener(this);
            popup.show()
        }

        loadData()

        adapter.onItemClick = { pairData ->
            val intent = Intent(applicationContext, DetailSindicatoActivity::class.java)
            intent.putExtra("pairData", pairData)
//            Toast.makeText(applicationContext, car.placa, Toast.LENGTH_SHORT).show()
            startActivity(intent)
        }


    }

    fun loadData() {
        db.collection("sindicato").get().addOnCompleteListener {
            if (it.isSuccessful) {
                list.clear()
                for (documento: QueryDocumentSnapshot in it.result!!) {

                    val sindicato = documento.toObject(Sindicato::class.java)

//                    if (pId != null && pLatLng != null && plist != null && pImgURL != null && pStartTime != null && pEndingTime !=  null && pPrice != null && pStreet != null && pCantidad != null && pCantidadReservada != null){
                    list.add(PairData<Sindicato>(documento.id, sindicato))
//                    }
                }
                adapter.notifyDataSetChanged()

            }
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_RESULT) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                // success
                data.apply {
                    val status = getBooleanExtra(RESULT_STATUS, false)
                    val data = getSerializableExtra(RESULT_DATA) as PairData<Sindicato>

                    if (status) {
                        list.add(data)
                        adapter.notifyDataSetChanged()
                    }
                    // do something
                }
            } else {
                // fail
            }
        }
    }

    fun requestResult() {
        val intent = Intent(applicationContext, AddSindicatoActivity::class.java)
        startActivityForResult(intent, REQUEST_RESULT)
    }

    override fun onResume() {
        super.onResume()

        loadData()
    }

    override fun onMenuItemClick(p0: MenuItem?): Boolean {
        return when (p0!!.itemId) {
            R.id.optionOne -> {

                FirebaseAuth.getInstance().signOut()

                val intent = Intent(this, SearchRutaActivity::class.java)
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(p0)
        }
    }
}
