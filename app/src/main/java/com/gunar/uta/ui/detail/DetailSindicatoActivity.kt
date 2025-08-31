package com.gunar.uta.ui.detail

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.FirebaseFirestore
import com.gunar.uta.R
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Sindicato
import com.gunar.uta.data.Static.Companion.REQUEST_RESULT
import com.gunar.uta.data.Static.Companion.RESULT_STATUS
import com.gunar.uta.ui.add.AddSindicatoActivity
import com.gunar.uta.ui.list.ListChoferesActivity
import com.gunar.uta.ui.list.ListRutasActivity
import kotlinx.android.synthetic.main.activity_detail_sindicato.*

class DetailSindicatoActivity : AppCompatActivity() {

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private var pairData : PairData<Sindicato>? = null
    private var sindicato : Sindicato? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_sindicato)

        val extras = intent.extras
        if (extras != null){
            pairData = extras.getSerializable("pairData") as PairData<Sindicato>
            sindicato = pairData!!.data

        }

        titlePage.text = "Sindicato "+sindicato!!.nombre

        goRuta.setOnClickListener {
            goRuta()
        }

        goChofer.setOnClickListener {
            goChofer()
        }

        deleteButton.setOnClickListener {
            delete()
        }

        editButton.setOnClickListener {
            requestResult()
        }
    }

    fun goRuta(){
        val intent = Intent(this, ListRutasActivity::class.java)
        intent.putExtra("pairData", pairData)
        startActivity(intent)
    }

    fun goChofer(){
        val intent = Intent(this, ListChoferesActivity::class.java)
        intent.putExtra("pairData", pairData)
        startActivity(intent)
    }


    fun delete(){
        val builder = AlertDialog.Builder(this, R.style.CustomDialogTheme)
        builder.setTitle("Eliminar")
        builder.setMessage("Estas seguro de eliminar ${sindicato!!.nombre}?")

        builder.setPositiveButton("Si"){dialog, which ->
            Toast.makeText(applicationContext,"Se elimino el sindicato ${sindicato!!.nombre}",Toast.LENGTH_LONG).show()
            db.collection("sindicato").document(pairData!!.idDoc)
                .delete()
                .addOnSuccessListener {
                    finish()
                }

        }

        builder.setNegativeButton("No"){dialog,which ->
        }

        val dialog: AlertDialog = builder.create()

        dialog.show()
    }

    fun update(){
        val intent = Intent(this, AddSindicatoActivity::class.java)
        intent.putExtra("pairData", pairData)
        startActivity(intent)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_RESULT) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                // success
                data.apply {
                    val status = getBooleanExtra(RESULT_STATUS, false)

                    if (status) {
                        finish()
                    }
                }
            } else {
                // fail
            }
        }
    }

    fun requestResult() {
        val intent = Intent(applicationContext, AddSindicatoActivity::class.java)
        intent.putExtra("pairData", pairData)

        startActivityForResult(intent, REQUEST_RESULT)
    }
}
