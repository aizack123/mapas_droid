package com.gunar.uta.ui.chofer

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import android.location.Location
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.google.firebase.firestore.*
import com.gunar.uta.R
import com.gunar.uta.data.*
import kotlinx.android.synthetic.main.activity_main_map.*
import kotlinx.android.synthetic.main.item_marker.view.*
import java.util.*
import java.util.EventListener
import kotlin.collections.ArrayList
import kotlin.collections.HashMap

class MainMapActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnPolylineClickListener,
    GoogleMap.OnPolygonClickListener {


    private lateinit var mMap: GoogleMap
    var positionList: ArrayList<LatLng> = arrayListOf()

    var polyline: Polyline? = null

    //ubicacion en vivo
    private lateinit var fusedLocationClient: FusedLocationProviderClient


    override fun onPolygonClick(p0: Polygon?) {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }


    override fun onPolylineClick(p0: Polyline?) {

    }

    private var db: FirebaseFirestore = FirebaseFirestore.getInstance()

    private var pairDataSin: PairData<Sindicato>? = null
    private var sindicato: Sindicato? = null

    private var pairDataCho: PairData<Chofer>? = null
    private var chofer: Chofer? = null

    private var pairDataLiv: PairData<Live>? = null
    private var live: Live? = null

    private var checkedlist: ArrayList<PairData<Ruta>> = ArrayList()

    private var servicio = false

    private var tipo = ""

    private var userId: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main_map)

        generateBitmapDescriptorFromVector(this, R.drawable.ic_user)

        FirebaseFirestore.getInstance().clearPersistence();

        val mapFragment = supportFragmentManager
            .findFragmentById(com.gunar.uta.R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        askPermissions()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    // Got last known location. In some rare situations this can be null.
                    if (location != null) {
                        val latlang = LatLng(location!!.latitude, location!!.longitude)
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latlang, 15.5f))
                    } else {
                        val latlang = LatLng(-16.5161771, -68.1204335)
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latlang, 15.5f))
                    }

                }
        } else {
            finish()
        }

        card_close.setOnClickListener {
            card.visibility = View.INVISIBLE
            polyline!!.remove()
        }

        edit.setOnClickListener {
            finish()
        }

        getLocationUpdates()
//        startLocationUpdates()


        live = Live(1, PointMap(0.toDouble(), 0.toDouble()), Date(), true, "", 1, "", "", 0, 0)


        val extras = intent.extras
        if (extras != null) {

            tipo = extras.getString("tipo")!!
            checkedlist = extras.getSerializable("checkedList") as ArrayList<PairData<Ruta>>


            if (tipo == "chofer") {
                pairDataSin = extras.getSerializable("pairDataSin") as PairData<Sindicato>
                sindicato = pairDataSin!!.data

                pairDataCho = extras.getSerializable("pairDataCho") as PairData<Chofer>
                chofer = pairDataCho!!.data

                pairDataLiv = extras.getSerializable("pairDataLiv") as PairData<Live>
                live = pairDataLiv!!.data

                capacidad.text = live!!.pasajeros!!.toString()

                setStatusLive(pairDataCho!!.idDoc, false)

            } else {

                message_back.visibility = View.GONE

                live!!.tipo = 2
//                live!!.linea = ""
//                live!!.color = null
//                live!!.idSindicato = ""
//                live!!.idRuta = ""
//                live!!.capacidad = null
//                live!!.pasajeros = null


                live!!.esperando = checkedlist.map { it.idDoc } as ArrayList<String>


                val sharedPref = applicationContext.getSharedPreferences(
                    getString(R.string.preference_file_key), Context.MODE_PRIVATE
                )

                userId = sharedPref.getString("userId", "")





                if (userId == "" && tipo != "chofer") {
                    magic.isEnabled = false
                    cover.visibility = View.VISIBLE

                    var hashMap = HashMap<String, Any>()
                    hashMap.put("estado", false)
                    hashMap.put("ubicacion", PointMap(0.toDouble(), 0.toDouble()))
                    hashMap.put("esperando", checkedlist.map { it.idDoc } as ArrayList<String>)



                    db.collection("live")
                        .add(hashMap)
                        .addOnSuccessListener { documentReference ->
                            cover.visibility = View.GONE
                            with(sharedPref.edit()) {
                                putString("userId", documentReference.id)
                                commit()
                                magic.isEnabled = true
                                userId = documentReference.id
                            }

                        }
                        .addOnFailureListener { e ->
                        }
                } else {
                    setStatusLive(userId!!, false)
                }
            }
        }


        magic.setOnClickListener {

            if (tipo == "chofer") {
                if (!servicio) {
                    getLocationUpdates()
                    startLocationUpdates()
                    colorTint(it, R.color.red)
                    message_back.setBackgroundColor(ContextCompat.getColor(this, R.color.green))
                    message.text = "Los usuarios ya pueden verte"
                    buttons.visibility = View.VISIBLE
                    magic_text.text = "Detener el servicio"
                    magic_icon.setImageResource(R.drawable.ic_close)
                    servicio = true

                } else {
//                getLocationUpdates()
//                startLocationUpdates()
                    stopLocationUpdates()
                    colorTint(it, R.color.colorPrimary)
                    message_back.setBackgroundColor(ContextCompat.getColor(this, R.color.black))
                    message.text = "Los usuarios no pueden saber donde estas"
                    buttons.visibility = View.GONE
                    magic_text.text = "Iniciar el servicio"
                    magic_icon.setImageResource(R.drawable.ic_auto)
                    servicio = false



                    setStatusLive(pairDataCho!!.idDoc, false)
                }
            } else {
                if (!servicio) {
                    getLocationUpdates()
                    startLocationUpdates()
                    colorTint(it, R.color.red)
                    magic_text.text = "Detener el servicio"
                    magic_icon.setImageResource(R.drawable.ic_close)
                    servicio = true

                } else {
                    stopLocationUpdates()
                    colorTint(it, R.color.colorPrimary)
                    magic_text.text = "Iniciar el servicio"
                    magic_icon.setImageResource(R.drawable.ic_auto)
                    servicio = false

                    setStatusLive(userId!!, false)
                }
            }


        }

        loadData()

        capacidad_high.setOnClickListener {
            updatePasajer(1, it)
        }

        capacidad_low.setOnClickListener {
            updatePasajer(-1, it)
        }

    }

    fun updatePasajer(value: Int, view: View) {
        val statusLive = HashMap<String, Int>()

        if((live!!.pasajeros!! == 0 && value < 0) || (live!!.pasajeros!! == live!!.capacidad && value > 0)){

            return
        }

        if (live!!.pasajeros!! <= live!!.capacidad!! && live!!.pasajeros!! >= 0) {
            view.isEnabled = false
            statusLive.put("pasajeros", live!!.pasajeros!! + value)

            db.collection("live").document(pairDataCho!!.idDoc)
                .set(statusLive, SetOptions.merge()).addOnSuccessListener { snap ->
                    view.isEnabled = true
                    live!!.pasajeros = live!!.pasajeros!! + value
                    capacidad.text = live!!.pasajeros.toString()


                    val registro = HashMap<String, Any>()
                    registro.put("tipo", value)
                    registro.put("ubicacion", live!!.ubicacion!!)
                    registro.put("fecha", Date())
                    registro.put("idChofer", pairDataCho!!.idDoc)
                    registro.put("idRuta", checkedlist[0].idDoc)

                    db.collection("registro")
                        .add(registro)
                        .addOnSuccessListener { documentReference ->
//                                finish()
                        }
                        .addOnFailureListener { e ->
                        }
                }
        }
    }


    private val nuevo = HashMap<String, Live>()
    private var anterior = HashMap<String, Live>()
    var markerList = HashMap<String, Marker>()


    fun updateMarkers() {

        nuevo.forEach {

            var icon: BitmapDescriptor
            if (it.value.tipo == 1) {
                icon = BitmapDescriptorFactory.fromBitmap(getMarkerBitmapFromView(it.value))
            } else {
                icon = userIcon!!
            }

            if (anterior[it.key] == null) {
                //dibujar nuevo

                addNewMarker(
                    LatLng(it.value.ubicacion!!.latitude!!, it.value.ubicacion!!.longitude!!),
                    it.key,
                    it.value,
                    icon
                )

            } else {

                if (markerList[it.key] != null) {
                    markerList[it.key]!!.setIcon(
                        icon
                    )
                    MarkerAnimation.animateMarkerToGB(
                        markerList[it.key]!!,
                        LatLng(it.value.ubicacion!!.latitude!!, it.value.ubicacion!!.longitude!!),
                        LatLngInterpolator.Spherical()
                    )
                }

            }
        }

        anterior.clear()
        anterior.putAll(nuevo)
    }

    fun addNewMarker(latLng: LatLng, key: String, live: Live, icon: BitmapDescriptor) {

        var options = MarkerOptions()
        if (live.tipo == 1) {
            options = MarkerOptions()
                .position(
                    latLng
                )
                .anchor(0.4f, 0.5f)
                .icon(icon)
        } else {
            options = MarkerOptions()
                .position(
                    latLng
                )
                .anchor(0.5f, 0.5f)
                .icon(icon)
        }


        var m: Marker = mMap.addMarker(options)
        m.tag = live.idRuta

        markerList.put(key, m)

    }

    var listener: ListenerRegistration? = null

//    var query = null

    fun loadData() {

        var query: Query? = null

        var beginningDate = Date(System.currentTimeMillis() - 3 * 60 * 1000)
//        Toast.makeText(this, beginningDate.toString(), Toast.LENGTH_SHORT).show()


        if (tipo == "chofer") {
            query = db.collection("live").whereArrayContains("esperando", live!!.idRuta!!)
                .whereGreaterThan("fecha", beginningDate).whereEqualTo("estado", true)
        } else {
            query =
                db.collection("live").whereIn("idRuta", live!!.esperando as MutableList<out Any>)
                    .whereGreaterThan("fecha", beginningDate).whereEqualTo("estado", true)
        }



        listener = query!!.addSnapshotListener { value, e ->


            if (e != null) {
                Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()

                val clipboard: ClipboardManager =
                    getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip: ClipData = ClipData.newPlainText("haha", e.message)
                clipboard.setPrimaryClip(clip)
//                Log.w(TAG, "Listen failed.", e)
                return@addSnapshotListener
            }

            nuevo.clear()

            for (documento: QueryDocumentSnapshot in value!!) {
                val live = documento.toObject(Live::class.java)
                if (live.estado!!) {
//                        if (live.estado!! && live.idChofer != pairDataCho!!.idDoc) {
                    nuevo.put(documento.id, live)

                }


            }


            val anteriorBackup = HashMap<String, Live>()
            anteriorBackup.putAll(anterior)
            //si existia pero ya no
            anteriorBackup.forEach {
                if (nuevo[it.key] == null && markerList[it.key] != null) {
                    markerList[it.key]!!.remove()
                    markerList.remove(it.key)
                    anterior.remove(it.key)
                }
            }

            updateMarkers()

//            Toast.makeText(this, "hola", Toast.LENGTH_SHORT).show()

        }


    }


    fun setStatusLive(id: String, value: Boolean) {


        val statusLive = HashMap<String, Boolean>()
        statusLive.put("estado", value)

        db.collection("live").document(id)
            .set(statusLive, SetOptions.merge()).addOnSuccessListener {
//                Toast.makeText(applicationContext, "Se actualizo", Toast.LENGTH_LONG).show()
            }
    }

    fun colorTint(view: View, color: Int) {
        ViewCompat.setBackgroundTintList(
            view,
            ColorStateList.valueOf(ContextCompat.getColor(this, color))
        )
    }


    private lateinit var locationRequest: LocationRequest
    private lateinit var locationCallback: LocationCallback


    /**
     * call this method in onCreate
     * onLocationResult call when location is changed
     */
    private fun getLocationUpdates() {

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        locationRequest = LocationRequest()
        locationRequest.interval = 8000
        locationRequest.fastestInterval = 5000
        locationRequest.smallestDisplacement = 20f // 170 m = 0.1 mile
        locationRequest.priority =
            LocationRequest.PRIORITY_HIGH_ACCURACY //set according to your app function
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult?) {
                locationResult ?: return

                if (locationResult.locations.isNotEmpty() && servicio) {


                    val location = locationResult.lastLocation

                    var hash = HashMap<String, Any>()

                    hash.put("ubicacion", PointMap(location.latitude, location.longitude))
                    hash.put("fecha", Date())
                    hash.put("estado", true)

                    var id = ""
                    if (tipo == "chofer") {
                        hash.put("tipo", 1)
                        id = pairDataCho!!.idDoc
                    } else {
                        hash.put("tipo", 2)
                        hash.put("esperando", live!!.esperando!!)
                        id = userId!!
                    }



                    db.collection("live").document(id)
                        .set(hash, SetOptions.merge()).addOnSuccessListener {
//                        Toast.makeText(applicationContext, "Se actualizo", Toast.LENGTH_LONG).show()
                        }

                }


            }
        }
    }

    //start location updates
    private fun startLocationUpdates() {
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            null /* Looper */
        )
    }

    // stop location updates
    private fun stopLocationUpdates() {
        fusedLocationClient.removeLocationUpdates(locationCallback)
    }


    private val REQUEST_ALL_PERMISSION = 2

    private fun askPermissions() {
        val PERMISSIONS = arrayOf<String>(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (!hasPermissions(this, *PERMISSIONS)) {

            ActivityCompat.requestPermissions(this, PERMISSIONS, REQUEST_ALL_PERMISSION)
        }
    }

    fun hasPermissions(context: Context?, vararg permissions: String): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) {
            return true
        }
        if (context != null && permissions != null) {
            for (permission in permissions) {
                if (ActivityCompat.checkSelfPermission(
                        context,
                        permission
                    ) != PackageManager.PERMISSION_GRANTED
                ) {
                    return false
                }
            }
        }
        return true
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            if (ContextCompat.checkSelfPermission(
                    Objects.requireNonNull<FragmentActivity>(this),
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {

                mMap.isMyLocationEnabled = true

            }
        }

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

        // Add a marker in Sydney and move the camera
        val sydney = LatLng(-34.0, 151.0)
        mMap.moveCamera(CameraUpdateFactory.newLatLng(sydney))


        mMap.setOnMarkerClickListener { marker ->
            val idRuta = marker.tag as String

            drawLine(idRuta)
            //Using position get Value from arraylist
            false
        }

        mMap.setOnMapClickListener { latLng ->

//            val options = MarkerOptions()
//                .title("hola")
//                .position(
//                    latLng
//                )
//
//            positionList.add(latLng)
//
//            markerList.add(mMap.addMarker(options))
//
//            drawLine(googleMap, latLng)

        }
    }


    var currentRuta: PairData<Ruta>? = null

    fun drawLine(idRuta: String) {

        checkedlist.forEach {
            if (it.idDoc == idRuta) {

                currentRuta = it
                val ruta = currentRuta!!.data

                card.visibility = View.VISIBLE
                val color: Int
                if (ruta.color == 1) color = R.color.colorPrimary
                else if (ruta.color == 2) color = R.color.red
                else if (ruta.color == 3) {
                    color = R.color.yellow
                    colorTint(card_linea, android.R.color.black)
                } else color = R.color.green


                colorTint(card_back, color)

                card_calles.text = ruta.calles
                card_linea.text = ruta.insignia

                if (polyline != null) {
                    polyline!!.remove()
                }
                polyline = mMap.addPolyline(
                    PolylineOptions()
                        .clickable(false)
                        .addAll(it.data.geoLine!!.map { pointMap ->
                            LatLng(
                                pointMap.latitude!!,
                                pointMap.longitude!!
                            )
                        })
                        .color(ContextCompat.getColor(this, R.color.colorPrimary))
                        .geodesic(true)
                        .width(16f)
                )

                mMap.setOnPolylineClickListener(this)
                mMap.setOnPolygonClickListener(this)

                return
            }
        }
//
//            val location = CameraUpdateFactory.newLatLngZoom(
//                latLng, googleMap.cameraPosition.zoom
//            )
//            mMap.animateCamera(location)
//


    }
//
//    override fun onStop() {
//        super.onStop()
//        if (tipo == "chofer") {
//            setStatusLive(pairDataCho!!.idDoc, false)
//        } else {
//
//        }
//    }


    private fun getMarkerBitmapFromView(live: Live): Bitmap? {

        val customMarkerView: View =
            (getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater).inflate(
                R.layout.item_marker,
                null
            )
        val markerImageView: LinearLayout = customMarkerView.markerBack as LinearLayout

        val color: Int
        if (live.color == 1) color = R.color.colorPrimary
        else if (live.color == 2) color = R.color.red
        else if (live.color == 3) {
            color = R.color.yellow

            customMarkerView.markerText.setTextColor(
                ContextCompat.getColor(
                    this,
                    android.R.color.black
                )
            )
            colorTint(customMarkerView.markerImg, android.R.color.black)
        } else color = R.color.green

        colorTint(customMarkerView.markerBack, color)
        customMarkerView.markerText.text = live.linea

        customMarkerView.markerCap.text =
            live.pasajeros.toString() + " / " + live.capacidad.toString()

//        markerImageView.setImageResource(resId)
        customMarkerView.measure(
            View.MeasureSpec.UNSPECIFIED,
            View.MeasureSpec.UNSPECIFIED
        )
        customMarkerView.layout(
            0,
            0,
            customMarkerView.measuredWidth,
            customMarkerView.measuredHeight
        )
        customMarkerView.buildDrawingCache()
        val returnedBitmap: Bitmap = Bitmap.createBitmap(
            customMarkerView.measuredWidth, customMarkerView.measuredHeight,
            Bitmap.Config.ARGB_8888
        )
        val canvas = Canvas(returnedBitmap)
        canvas.drawColor(Color.WHITE, PorterDuff.Mode.SRC_IN)
        val drawable: Drawable? = customMarkerView.background
        if (drawable != null) drawable.draw(canvas)
        customMarkerView.draw(canvas)
        return returnedBitmap
    }


    override fun onDestroy() {
        if(tipo == "chofer"){
            setStatusLive(pairDataCho!!.idDoc, false)
        }
        else{
            if(userId!="") {
                setStatusLive(userId!!, false)
            }
        }

        super.onDestroy()
    }

    //     stop receiving location update when activity not visible/foreground
    override fun onPause() {
        super.onPause()
        stopLocationUpdates()
//        listener!!.remove()

        //para enviar mi ubicacion
        if(servicio){
            if(tipo == "chofer"){
                setStatusLive(pairDataCho!!.idDoc, false)
            }
            else{
                if(userId!="") {
                    setStatusLive(userId!!, false)
                }
            }
        }

        //para recibir cargar



    }

    // start receiving location update when activity  visible/foreground
    override fun onResume() {
        super.onResume()

        startLocationUpdates()

        if(tipo == "chofer"){
            setStatusLive(pairDataCho!!.idDoc, true)
        }
        else{
            if(userId!=""){
                setStatusLive(userId!!, true)

            }
        }

//        loadData()

    }

    var userIcon: BitmapDescriptor? = null

    private fun generateBitmapDescriptorFromVector(context: Context, vectorResId: Int) {
        var vectorDrawable = ContextCompat.getDrawable(context, vectorResId);
        vectorDrawable!!.setBounds(
            0,
            0,
            vectorDrawable.getIntrinsicWidth(),
            vectorDrawable.getIntrinsicHeight()
        );
        var bitmap = Bitmap.createBitmap(
            vectorDrawable.getIntrinsicWidth(),
            vectorDrawable.getIntrinsicHeight(),
            Bitmap.Config.ARGB_8888
        );
        var canvas = Canvas(bitmap);
        vectorDrawable.draw(canvas);
        userIcon = BitmapDescriptorFactory.fromBitmap(bitmap);
    }
}
