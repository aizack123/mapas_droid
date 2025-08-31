package com.gunar.uta.ui.add

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.gunar.uta.R
import com.gunar.uta.data.*
import com.gunar.uta.data.Static.Companion.PASS
import com.scottyab.aescrypt.AESCrypt
import kotlinx.android.synthetic.main.activity_add_chofer.*
import kotlinx.android.synthetic.main.activity_add_chofer.addButton
import kotlinx.android.synthetic.main.activity_add_chofer.cover
import kotlinx.android.synthetic.main.activity_add_chofer.deleteButton
import kotlinx.android.synthetic.main.activity_add_chofer.estado
import kotlinx.android.synthetic.main.activity_add_chofer.titlePage
import kotlinx.android.synthetic.main.activity_add_sindicato.*
import kotlinx.android.synthetic.main.activity_detail_sindicato.*
import kotlinx.android.synthetic.main.activity_login.*
import java.security.GeneralSecurityException
import java.util.*

class AddChoferActivity : AppCompatActivity() {

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private var pairData: PairData<*>? = null
    private var sindicato: Sindicato? = null
    private var chofer: Chofer? = null
    private var idSindicato = ""

    private var update: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_chofer)
        val extras = intent.extras
        if (extras != null) {
            update = extras.getBoolean("update", false)
            if (update) {

                titlePage.text = "Editar Chofer"

                pairData = extras.getSerializable("pairData") as PairData<Chofer>
                chofer = pairData!!.data as Chofer

                etNombreCompleto.setText(chofer!!.nombre)
                etCi.setText(chofer!!.ci)
                etNumeroTelefono.setText(chofer!!.numeroTelefono)
                etUsuario.setText(chofer!!.usuario)
                etPass.setText(chofer!!.password)
                deleteButton.visibility = View.VISIBLE
                estado.setChecked(chofer!!.estado!!)

                addButton.text = "Guardar"
                idSindicato = chofer!!.idSindicato!!

            } else {

                pairData = extras.getSerializable("pairData") as PairData<Sindicato>
                sindicato = pairData!!.data as Sindicato
                idSindicato = pairData!!.idDoc

            }
        }


        deleteButton.setOnClickListener {
            delete()
        }


        addButton.setOnClickListener {

            var errorStatus = false
            if (etNombreCompleto.text.isEmpty()) {
                etNombreCompleto.error = getText(R.string.error_message)
                errorStatus = true
            }
            if (etCi.text.isEmpty()) {
                etCi.error = getText(R.string.error_message)
                errorStatus = true
            }
            if (etNumeroTelefono.text.isEmpty()) {
                etNumeroTelefono.error = getText(R.string.error_message)
                errorStatus = true
            }
            if (etUsuario.text.isEmpty()) {
                etUsuario.error = getText(R.string.error_message)
                errorStatus = true
            }
            if (etPass.text.isEmpty()) {
                etPass.error = getText(R.string.error_message)
                errorStatus = true
            }

            if (errorStatus) {
                return@setOnClickListener
            }

            cover.setVisibility(View.VISIBLE)

            var encryptedPass: String = ""
            try {
                encryptedPass = AESCrypt.encrypt(PASS, etPass.text.toString().trim())
            } catch (e: GeneralSecurityException) {
                //handle error
            }

            var choferBody = Chofer(
                etNombreCompleto.text.toString().trim(),
                etCi.text.toString().trim(),
                etNumeroTelefono.text.toString().trim(),
                etUsuario.text.toString().trim(),
                encryptedPass,
                pairData!!.idDoc,
                estado.isChecked
            )


            if (update) {
                choferBody.idSindicato = chofer!!.idSindicato
                db.collection("chofer").document(pairData!!.idDoc)
                    .set(choferBody, SetOptions.merge())
                    .addOnSuccessListener {
                        Toast.makeText(applicationContext, "Se actualizo", Toast.LENGTH_LONG).show()
                        finish()
                    }
            } else {


                db.collection("chofer")
                    .add(choferBody)
                    .addOnSuccessListener { documentReference ->

                        val live = Live(
                            1,
                            PointMap(0.toDouble(), 0.toDouble()),
                            Date(),
                            false,
                            "",
                            1,
                            idSindicato,
                            "",
                            0,
                            0,
                            ""
                        )
                        db.collection("live").document(documentReference.id)

                            .set(live, SetOptions.merge()).addOnSuccessListener {
                                Toast.makeText(
                                    this,
                                    "Se creo el chofer ${choferBody!!.nombre}",
                                    Toast.LENGTH_LONG
                                ).show()
//                                val pairData = PairData<Chofer>(documentReference.id, choferBody)
                                finish()
                            }


                        //returnResult(false, pairData)
                    }
                    .addOnFailureListener { e ->
                    }
            }

        }

        show_pass_btn.setOnClickListener {
            if (etPass.transformationMethod == PasswordTransformationMethod.getInstance()) {
                etPass.setTransformationMethod(HideReturnsTransformationMethod.getInstance())
            } else {
                etPass.setTransformationMethod(PasswordTransformationMethod.getInstance());
            }
        }

    }


    fun delete() {
        val builder = AlertDialog.Builder(this, R.style.CustomDialogTheme)
        builder.setTitle("Eliminar")
        builder.setMessage("Estas seguro de eliminar ${chofer!!.nombre}?")

        builder.setPositiveButton("Si") { dialog, which ->
            Toast.makeText(
                applicationContext,
                "Se elimino el chofer ${chofer!!.nombre}",
                Toast.LENGTH_LONG
            ).show()
            db.collection("chofer").document(pairData!!.idDoc)
                .delete()
                .addOnSuccessListener {

                    db.collection("live").document(pairData!!.idDoc)
                        .delete()
                        .addOnSuccessListener {
                            finish()
                        }
                }

        }

        builder.setNegativeButton("No") { dialog, which ->
        }

        val dialog: AlertDialog = builder.create()

        dialog.show()
    }


}
