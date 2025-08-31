package com.gunar.uta.ui.add

import android.app.Activity
import android.content.Intent
import android.content.res.ColorStateList
import android.content.res.Resources
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMap.OnMapLoadedCallback
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.gunar.uta.R
import com.gunar.uta.data.PairData
import com.gunar.uta.data.PointMap
import com.gunar.uta.data.Ruta
import com.gunar.uta.data.Sindicato
import com.gunar.uta.data.Static.Companion.REQUEST_RESULT
import com.gunar.uta.data.Static.Companion.RESULT_DATA
import com.gunar.uta.data.Static.Companion.RESULT_STATUS
import kotlinx.android.synthetic.main.activity_add_ruta.*


class AddRutaActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnPolylineClickListener,
    GoogleMap.OnPolygonClickListener {


    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private lateinit var mMap: GoogleMap
    var polyline: Polyline? = null
    var positionList: ArrayList<LatLng>? = arrayListOf()

    var currentColor: Int = 1

    private var pairData: PairData<*>? = null
    private var sindicato: Sindicato? = null
    private var ruta: Ruta? = null

    private var update: Boolean = false


    override fun onPolygonClick(p0: Polygon?) {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }


    override fun onPolylineClick(p0: Polyline?) {

    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_ruta)

        val mapFragment = supportFragmentManager
            .findFragmentById(com.gunar.uta.R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        val extras = intent.extras
        if (extras != null) {

            update = extras.getBoolean("update", false)
            if (update) {
                pairData = extras.getSerializable("pairData") as PairData<Ruta>
                ruta = pairData!!.data as Ruta
                etInsignia.setText(ruta!!.insignia)
                etCalles.setText(ruta!!.calles)

                if (ruta!!.color == 1) {
                    colorTint(btnBlueBG, android.R.color.white)
                    currentColor = 1
                } else if (ruta!!.color == 2) {
                    colorTint(btnRedBG, android.R.color.white)
                    currentColor = 2
                } else if (ruta!!.color == 3) {
                    colorTint(btnYellowBG, android.R.color.white)
                    currentColor = 3
                } else {
                    colorTint(btnGreenBG, android.R.color.white)
                    currentColor = 4
                }

                val geoLine: ArrayList<PointMap>? = ruta!!.geoLine!!
                geoLine!!.forEach {
                    positionList!!.add(LatLng(it.latitude!!, it.longitude!!))
                }
                addButton.text = "Guardar"
                titlePage.text = "Editar Ruta"

            } else {
                pairData = extras.getSerializable("pairData") as PairData<Sindicato>
                sindicato = pairData!!.data as Sindicato
                colorTint(btnBlueBG, android.R.color.white)
            }


        }





        addButton.setOnClickListener {


            var errorStatus = false
            if(etInsignia.text.isEmpty()){
                etInsignia.error = getText(R.string.error_message)
                errorStatus = true
            }
            if(etCalles.text.isEmpty()){
                etCalles.error = getText(R.string.error_message)
                errorStatus = true
            }
            if(positionList!!.isEmpty()){
                Toast.makeText(this, "Selecciona la ruta de la linea", Toast.LENGTH_LONG).show()
                errorStatus = true
            }

            if(errorStatus){
                return@setOnClickListener
            }

            var geoList: ArrayList<PointMap> = arrayListOf()

            positionList!!.forEach { geoList.add(PointMap(it.latitude, it.longitude)) }

            val rutaUp =
                Ruta(etInsignia.text.toString().trim(), etCalles.text.toString().trim(), geoList!!, currentColor, pairData!!.idDoc)

            if (update) {
                rutaUp.idSindicato = ruta!!.idSindicato
                db.collection("ruta").document(pairData!!.idDoc).set(rutaUp, SetOptions.merge()).addOnSuccessListener {
                    Toast.makeText(applicationContext, "Se actualizo", Toast.LENGTH_LONG).show()
                    returnResult(true)
                }
            } else {
                db.collection("ruta")
                    .add(rutaUp)
                    .addOnSuccessListener { documentReference ->
                        Toast.makeText(this, "Se creo el la ruta ${rutaUp!!.insignia}", Toast.LENGTH_LONG).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                    }
            }
            cover.setVisibility(View.VISIBLE)

        }


        addRutaButton.setOnClickListener {
            requestResult()
        }

        btnBlueBG.setOnClickListener {
            colorTint(it, android.R.color.white)
            transparentTint(it)
        }

        btnRedBG.setOnClickListener {
            colorTint(it, android.R.color.white)
            transparentTint(it)
            currentColor = 2
        }

        btnYellowBG.setOnClickListener {
            colorTint(it, android.R.color.white)
            transparentTint(it)
            currentColor = 3
        }

        btnGreenBG.setOnClickListener {
            colorTint(it, android.R.color.white)
            transparentTint(it)
            currentColor = 4
        }
    }

    fun colorTint(view: View, color: Int) {
        ViewCompat.setBackgroundTintList(
            view,
            ColorStateList.valueOf(ContextCompat.getColor(this, color))
        )
    }

    fun transparentTint(currentBtn: View) {
        var btnColors: MutableList<View> = arrayListOf(btnBlueBG, btnRedBG, btnYellowBG, btnGreenBG)
        btnColors.map {
            if (currentBtn != it) colorTint(it, android.R.color.transparent)
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == REQUEST_RESULT) {
            if (resultCode == Activity.RESULT_OK && data != null) {
                // success
                data.apply {
                    val data = getSerializableExtra(RESULT_DATA) as ArrayList<LatLng>?

                    if (data != null) {

                        mMap.setOnMapLoadedCallback(OnMapLoadedCallback {
                            drawLine(data)
                        })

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
        startActivityForResult(
            AddMapActivity.newInstance(
                applicationContext
            ), REQUEST_RESULT
        )
    }

    override fun onMapReady(googleMap: GoogleMap) {

        try {
            val success = googleMap.setMapStyle(
                MapStyleOptions.loadRawResourceStyle(
                    this, R.raw.style_json
                )
            )

            if (!success) {
            }
        } catch (e: Resources.NotFoundException) {
        }

        mMap = googleMap

        if (update) drawLine(positionList!!)
    }


    fun drawLine(positionList: ArrayList<LatLng>) {
        this.positionList = positionList
        if (polyline != null)
            polyline!!.remove()


        var polylineOption = PolylineOptions()
            .clickable(false)
            .addAll(positionList)
            .color(ContextCompat.getColor(this, R.color.colorPrimary))
            .geodesic(true)
            .width(16f)

        polyline = mMap.addPolyline(
            polylineOption
        )


        var builder = LatLngBounds.Builder()

//        for (latLng in positionList!!) {
//            builder.include(latLng)
//        }

        builder.include(positionList[0])
        builder.include(positionList[positionList.size-1])

        val bounds =  builder.build()
        mMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 10))

    }


    // call this to return result and close activity
    fun returnResult(statusUpdate: Boolean) {
        val data = Intent().apply {
            putExtra(RESULT_STATUS, statusUpdate)
        }
        setResult(RESULT_OK, data)
        finish()
    }
}
