package com.gunar.uta.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.tasks.Task
import com.google.android.gms.tasks.Tasks
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.gunar.uta.R
import com.gunar.uta.data.Chofer
import com.gunar.uta.data.Live
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Sindicato
import com.gunar.uta.ui.chofer.SetupChoferActivity
import com.gunar.uta.ui.list.ListSindicatosActivity
import com.gunar.uta.ui.user.LoginActivity
import com.gunar.uta.ui.user.SearchRutaActivity


class SplashActivity : AppCompatActivity() {

    private var mDelayHandler: Handler? = null
    private val SPLASH_DELAY: Long = 4 //3 seconds

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private val mRunnable: Runnable = Runnable {

        if (!isFinishing) {
//            val currenteUser = FirebaseAuth.getInstance().currentUser

//            if(currenteUser != null){
            val intent = Intent(this, SearchRutaActivity::class.java)
            startActivity(intent)
            finish()
//            }
//            else{
//                val intent = Intent(applicationContext, LoginActivity::class.java)
//                startActivity(intent)
//                finish()
//            }


        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        mDelayHandler = Handler()
        mDelayHandler!!.postDelayed(mRunnable, 1000)

        val sharedPref = applicationContext.getSharedPreferences(
            getString(R.string.preference_file_key), Context.MODE_PRIVATE
        )

        val choferId = sharedPref.getString("choferId", "")
        val sindicatoId = sharedPref.getString("sindicatoId", "")

        if (choferId!!.isNotEmpty()) {
            mDelayHandler!!.removeCallbacks(mRunnable)

            db.collection("chofer").document(choferId).get().addOnCompleteListener {

                if (it.isSuccessful) {
                    if (it.result!!.data != null) {

                        val chofer1 = it.result!!.toObject(Chofer::class.java)
                        chofer = PairData(it.result!!.id, chofer1!!)
                        load()

                    } else {
                        goToLogin()
                    }
                }

            }

            db.collection("live").document(choferId).get().addOnCompleteListener {
                if (it.isSuccessful) {
                    if (it.result!!.data != null) {
                        val live1 = it.result!!.toObject(Live::class.java)
                        live = PairData(it.result!!.id, live1!!)
                        load()
                    }
                }
            }

            db.collection("sindicato").document(sindicatoId!!).get().addOnCompleteListener {

                if (it.isSuccessful) {
                    if (it.result!!.data != null) {

                        val sindicato1 = it.result!!.toObject(Sindicato::class.java)
                        sindicato = PairData(it.result!!.id, sindicato1!!)
                        load()

                    } else {
                        goToLogin()
                    }
                }

            }

//            Tasks.whenAllComplete(task)
//                .addOnCompleteListener { task: Task<List<Task<*>?>?>? -> }
        } else {
            val currenteUser = FirebaseAuth.getInstance().currentUser
            if (currenteUser != null) {
                val intent = Intent(this, ListSindicatosActivity::class.java)
                startActivity(intent)
                finish()
            }
        }


    }

    fun goToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }


    var chofer: PairData<Chofer>? = null
    var sindicato: PairData<Sindicato>? = null
    var live: PairData<Live>? = null

    fun load() {
        if (chofer != null && sindicato != null && live != null) {
            if(!sindicato!!.data.estado!! || !chofer!!.data.estado!!){
                alert()
            }
            else{
                val intent = Intent(this, SetupChoferActivity::class.java)

                intent.putExtra("pairDataCho", chofer)
                intent.putExtra("pairDataSin", sindicato)
                intent.putExtra("pairDataLiv", live)
                startActivity(intent)
                finish()
            }
        }
    }


    fun alert(){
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

    public override fun onDestroy() {
        if (mDelayHandler != null) {
            mDelayHandler!!.removeCallbacks(mRunnable)
        }
        super.onDestroy()
    }
}
