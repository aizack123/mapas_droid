package com.gunar.uta.ui.add

import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.QueryDocumentSnapshot
import com.google.firebase.firestore.SetOptions
import com.gunar.uta.R
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Sindicato
import com.gunar.uta.data.Static.Companion.RESULT_DATA
import com.gunar.uta.data.Static.Companion.RESULT_STATUS
import com.gunar.uta.ui.detail.DetailSindicatoActivity
import kotlinx.android.synthetic.main.activity_add_sindicato.*
import kotlinx.android.synthetic.main.activity_add_sindicato.addButton
import kotlinx.android.synthetic.main.activity_add_sindicato.cover
import kotlinx.android.synthetic.main.activity_add_sindicato.titlePage
import java.util.*
import com.scottyab.aescrypt.AESCrypt
import java.security.GeneralSecurityException


class AddSindicatoActivity : AppCompatActivity() {

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private var pairData : PairData<Sindicato>? = null
    private var sindicato : Sindicato? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_sindicato)

        val extras = intent.extras
        if (extras != null){
            pairData = extras.getSerializable("pairData") as PairData<Sindicato>
            sindicato = pairData!!.data

            titlePage.text = "Editar Sindicato"

            etNombreSindicato.setText(sindicato!!.nombre)
            etNumeroSindicato.setText(sindicato!!.numeroTelefono)
            etNombreEncargadoSindicato.setText(sindicato!!.nombreEncargado)
            etDireccionSindicato.setText(sindicato!!.direccion)
            estado.setChecked(sindicato!!.estado!!)
            addButton.text = "Guardar"
        }




        addButton.setOnClickListener {

            var errorStatus = false
            if(etNombreSindicato.text.isEmpty()){
                etNombreSindicato.error = getText(R.string.error_message)
                errorStatus = true
            }
            if(etNumeroSindicato.text.isEmpty()){
                etNumeroSindicato.error = getText(R.string.error_message)
                errorStatus = true
            }
            if(etNombreEncargadoSindicato.text.isEmpty()){
                etNombreEncargadoSindicato.error = getText(R.string.error_message)
                errorStatus = true
            }
            if(etDireccionSindicato.text.isEmpty()){
                etDireccionSindicato.error = getText(R.string.error_message)
                errorStatus = true
            }

            if(errorStatus){
                return@setOnClickListener
            }

            cover.setVisibility(View.VISIBLE)

            var sindicatoBody = Sindicato(
                etNombreSindicato.text.toString().trim(),
                etNumeroSindicato.text.toString().trim(),
                etNombreEncargadoSindicato.text.toString().trim(),
                etDireccionSindicato.text.toString().trim(),
                estado.isChecked,
                if(estado.isChecked) Date() else null,
                null
            )

            if (extras != null){
                if(sindicato!!.estado!! != estado.isChecked){
                    sindicatoBody.fechaInicio = Date()
                }
                else{
                    sindicatoBody.fechaInicio = sindicato!!.fechaInicio
                }
                sindicatoBody.fechaCreacion = sindicato!!.fechaCreacion
                db.collection("sindicato").document(pairData!!.idDoc).set(sindicatoBody, SetOptions.merge()).addOnSuccessListener {
                    Toast.makeText(applicationContext, "Se actualizo", Toast.LENGTH_LONG).show()
                    returnResult(true, null)
                }
            }
            else {
                sindicatoBody.fechaCreacion=Date()
                db.collection("sindicato")
                    .add(sindicatoBody)
                    .addOnSuccessListener { documentReference ->
                        Toast.makeText(this, "Se creo el sindicato ${sindicatoBody!!.nombre}", Toast.LENGTH_LONG).show()
                        val pairData = PairData<Sindicato>(documentReference.id, sindicatoBody)
                        returnResult(false, pairData)
                    }
                    .addOnFailureListener { e ->
                    }
            }
        }
    }



    // call this to return result and close activity
    fun returnResult(statusUpdate: Boolean, data: PairData<Sindicato>?) {
        val data = Intent().apply {
            putExtra(RESULT_STATUS, statusUpdate)
            putExtra(RESULT_DATA, data)
        }
        setResult(RESULT_OK, data)
        finish()
    }


}
