package com.gunar.uta.ui.user

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Resources
import android.location.Location
import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.*
import com.gunar.uta.R
import com.gunar.uta.adapter.CalleAdapter
import com.gunar.uta.adapter.SindicatoAdapter
import com.gunar.uta.data.PairData
import com.gunar.uta.data.PointMap
import com.gunar.uta.data.Ruta
import com.gunar.uta.data.Sindicato
import kotlinx.android.synthetic.main.activity_calles.*
import kotlinx.android.synthetic.main.activity_calles.rv
import kotlinx.android.synthetic.main.activity_calles.titlePage
import kotlinx.android.synthetic.main.activity_search_ruta.*


class CallesActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnPolylineClickListener,
    GoogleMap.OnPolygonClickListener {

    private lateinit var mMap: GoogleMap
    var polyline: Polyline? = null
    var positionList: ArrayList<LatLng>? = arrayListOf()

    private var pairData: PairData<Ruta>? = null
    private var ruta: Ruta? = null

    private val list: ArrayList<String> = ArrayList()
    private val adapter = CalleAdapter(list)

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_calles)

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        rv.layoutManager = LinearLayoutManager(this) as RecyclerView.LayoutManager?
        rv.adapter = adapter

        val animation = AnimationUtils.loadLayoutAnimation(rv.context, R.anim.layout_animation_fall_down)

        rv.layoutAnimation = animation

        revertButton.setOnClickListener{
            list.reverse()
            adapter.notifyDataSetChanged()
        }

        val extras = intent.extras
        if (extras != null) {
            pairData = extras.getSerializable("pairData") as PairData<Ruta>?
            ruta = pairData!!.data
            val callesList = ruta!!.calles!!.split("-")
            list.addAll(callesList)
            adapter.notifyDataSetChanged()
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

        val geoLine: ArrayList<PointMap>? = ruta!!.geoLine!!
        geoLine!!.forEach {
            positionList!!.add(LatLng(it.latitude!!, it.longitude!!))
        }

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
//
//        if (ActivityCompat.checkSelfPermission(
//                this,
//                Manifest.permission.ACCESS_FINE_LOCATION
//            ) == PackageManager.PERMISSION_GRANTED
//        ) {
//
//            fusedLocationClient.lastLocation
//                .addOnSuccessListener { location: Location? ->
//                    val latlang = LatLng(-16.5034838, -68.137051)
//                    mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latlang, 15.5f))
//                }
//        }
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

        drawLine(positionList!!)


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

        for (latLng in positionList!!) {
            builder.include(latLng)
        }

        val bounds =  builder.build()
        mMap.moveCamera(CameraUpdateFactory.newLatLngBounds(bounds, 200))

    }

    override fun onPolygonClick(p0: Polygon?) {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }


    override fun onPolylineClick(p0: Polyline?) {

    }
}
