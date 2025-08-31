package com.gunar.uta.ui.detail

import android.app.Activity
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.gunar.uta.R
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Ruta
import com.gunar.uta.data.Sindicato
import com.gunar.uta.data.Static.Companion.REQUEST_RESULT
import com.gunar.uta.data.Static.Companion.RESULT_STATUS
import com.gunar.uta.ui.add.AddRutaActivity
import com.gunar.uta.ui.add.AddSindicatoActivity
import com.gunar.uta.ui.list.ListRutasActivity
import kotlinx.android.synthetic.main.activity_detail_ruta.*
import kotlinx.android.synthetic.main.activity_detail_sindicato.*
import kotlinx.android.synthetic.main.activity_detail_sindicato.deleteButton
import kotlinx.android.synthetic.main.activity_detail_sindicato.editButton
import kotlinx.android.synthetic.main.activity_detail_sindicato.titlePage

class DetailRutaActivity : AppCompatActivity() {

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private var pairData : PairData<Ruta>? = null
    private var ruta : Ruta? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_ruta)


        val extras = intent.extras
        if (extras != null){
            pairData = extras.getSerializable("pairData") as PairData<Ruta>
            ruta = pairData!!.data

        }

        var color :Int
        if(ruta!!.color == 1 ) color=R.color.colorPrimary
        else if(ruta!!.color == 2 ) color=R.color.red
        else if(ruta!!.color == 3 ) {
            color=R.color.yellow
            titlePage.setTextColor(ContextCompat.getColor(this, R.color.blackUTA))
        }
        else color=R.color.green

        letrero.setBackgroundColor(ContextCompat.getColor(this, color))
        titlePage.text = ruta!!.insignia
        calles.text = ruta!!.calles


        deleteButton.setOnClickListener {
            delete()
        }

        editButton.setOnClickListener {
            requestResult()
        }
    }

    fun delete(){
        val builder = AlertDialog.Builder(this, R.style.CustomDialogTheme)
        builder.setTitle("Eliminar")
        builder.setMessage("Estas seguro de eliminar ${ruta!!.insignia}?")

        builder.setPositiveButton("Si"){dialog, which ->
            Toast.makeText(applicationContext,"Se elimino a ${ruta!!.insignia}", Toast.LENGTH_LONG).show()
            db.collection("ruta").document(pairData!!.idDoc)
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
        val intent = Intent(applicationContext, AddRutaActivity::class.java)
        intent.putExtra("pairData", pairData)
        intent.putExtra("update", true)
        startActivityForResult(intent, REQUEST_RESULT)
    }
}
