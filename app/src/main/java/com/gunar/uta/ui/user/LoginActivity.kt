package com.gunar.uta.ui.user

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.gunar.uta.R
import com.gunar.uta.data.Chofer
import com.gunar.uta.data.Live
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Sindicato
//import com.gunar.uta.data.Static.Companion.PASS
import com.gunar.uta.ui.chofer.SetupChoferActivity
import com.gunar.uta.ui.list.ListSindicatosActivity
//import com.scottyab.aescrypt.AESCrypt
import kotlinx.android.synthetic.main.activity_login.*
import java.security.GeneralSecurityException

class LoginActivity : AppCompatActivity() {
    private lateinit var mAuth: FirebaseAuth;
    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        mAuth = FirebaseAuth.getInstance();

        ok.setOnClickListener {
            login()
        }
    }

    fun login() {
        val admin = user.text.split("@")

        if (user.text.toString() == "") {
            user.error = "Campo obligatorio"
            return
        }
        if (pass.text.toString() == "") {
            pass.error = "Campo obligatorio"
            return
        }

        cover.visibility = View.VISIBLE

        if (admin.size == 2) {
            mAuth.signInWithEmailAndPassword(
                user.text.toString().trim(),
                pass.text.toString().trim()
            ).addOnCompleteListener { task: Task<AuthResult> ->
                if (task.isSuccessful) {
                    // Registro OK
                    val firebaseUser = this.mAuth.currentUser!!
                    var uId = firebaseUser.uid

                    startActivity(Intent(this, ListSindicatosActivity::class.java))
                    finish()

                } else {
                    // Error de registro
                    cover.visibility = View.INVISIBLE
                    Toast.makeText(this, task.exception!!.message, Toast.LENGTH_SHORT).show()
                }
            }
        } else {
            val password = pass.text.toString().trim() // Utiliza el texto sin procesar de la contraseña

            val docRef = db.collection("chofer")
                .whereEqualTo("usuario", user.text.toString().trim())
                .whereEqualTo("password", password)

            docRef.limit(1).get()
                .addOnCompleteListener { it ->
                    if (it.isSuccessful && it.result!!.size() > 0) {
                        val obj = it.result!!.elementAt(0)
                        val chofer = obj.toObject(Chofer::class.java)
                        val pairDataCho = PairData(obj.id, chofer)

                        val sharedPref = applicationContext.getSharedPreferences(
                            getString(R.string.preference_file_key), Context.MODE_PRIVATE
                        )

                        with(sharedPref.edit()) {
                            putString("choferId", obj.id)
                            putString("sindicatoId", chofer.idSindicato)
                            commit()
                        }

                        db.collection("sindicato").document(chofer.idSindicato!!).get()
                            .addOnCompleteListener { task ->
                                if (task.isSuccessful) {
                                    if (task.result!!.data != null) {
                                        val sindicato1 = task.result!!.toObject(Sindicato::class.java)
                                        val pairDataSin = PairData(task.result!!.id, sindicato1)

                                        if (!chofer.estado!! || !sindicato1!!.estado!!) {
                                            alert()
                                        }

                                        if (chofer != null && sindicato1 != null && sindicato1!!.estado!! && chofer!!.estado!!) {
                                            db.collection("live").document(pairDataCho.idDoc).get()
                                                .addOnCompleteListener { liveTask ->
                                                    if (liveTask.isSuccessful) {
                                                        if (liveTask.result!!.data != null) {
                                                            val live1 = liveTask.result!!.toObject(Live::class.java)
                                                            val pairDataLiv = PairData(liveTask.result!!.id, live1)

                                                            val intent =
                                                                Intent(this, SetupChoferActivity::class.java)
                                                            intent.putExtra("pairDataCho", pairDataCho)
                                                            intent.putExtra("pairDataSin", pairDataSin)
                                                            intent.putExtra("pairDataLiv", pairDataLiv)
                                                            startActivity(intent)
                                                            finish()
                                                        }
                                                    }
                                                }
                                        }
                                    }
                                }
                            }

                    } else {
                        cover.visibility = View.INVISIBLE
                        Toast.makeText(this, "Usuario o contraseña incorrectos", Toast.LENGTH_SHORT)
                            .show()
                    }
                }
                .addOnFailureListener { exception ->
                    // Log.d(TAG, "get failed with ", exception)
                }
        }
    }

    fun alert() {
        val builder = AlertDialog.Builder(this, R.style.CustomDialogTheme)
        builder.setTitle("Servicio deshabilitado")
        builder.setMessage("Contactese con el administrador")
        builder.setCancelable(false)
        builder.setPositiveButton("Listo") { dialog, which ->
            finish()
        }
        val dialog: AlertDialog = builder.create()
        dialog.show()

        return
    }

    override fun onBackPressed() { // your code.
        startActivity(Intent(this, SearchRutaActivity::class.java))
        finish()
    }
}
