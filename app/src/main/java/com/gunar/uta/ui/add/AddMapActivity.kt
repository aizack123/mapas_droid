package com.gunar.uta.ui.add

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle

import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.gunar.uta.R
import android.location.Geocoder
import android.location.Address
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.google.android.gms.internal.maps.zzz
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationListener
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.model.*
import java.io.IOException
import com.google.android.gms.maps.model.PolylineOptions
import com.google.android.gms.maps.model.Polyline
import com.google.firebase.firestore.GeoPoint
import com.gunar.uta.data.PairData
import com.gunar.uta.data.Sindicato
import kotlinx.android.synthetic.main.activity_add_map.*
import com.google.android.gms.maps.model.MapStyleOptions
import com.gunar.uta.data.Static.Companion.RESULT_DATA
import java.util.*
import kotlin.collections.ArrayList


class AddMapActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnPolylineClickListener,
    GoogleMap.OnPolygonClickListener {


    override fun onPolygonClick(p0: Polygon?) {
        TODO("not implemented") //To change body of created functions use File | Settings | File Templates.
    }


    override fun onPolylineClick(p0: Polyline?) {

    }

    private lateinit var mMap: GoogleMap
    var positionList: ArrayList<LatLng> = arrayListOf()
    var markerList: MutableList<Marker> = arrayListOf()
    var polyline: Polyline? = null

    //ubicacion en vivo
    private lateinit var fusedLocationClient: FusedLocationProviderClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(com.gunar.uta.R.layout.activity_add_map)
        // Obtain the SupportMapFragment and get notified when the map is ready to be used.
        val mapFragment = supportFragmentManager
            .findFragmentById(com.gunar.uta.R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        addButton.setOnClickListener {

            returnResult(positionList)
        }

        askPermissions()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        ) {

            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    // Got last known location. In some rare situations this can be null.
                    if(location!=null){
                        val latlang = LatLng(location!!.latitude, location!!.longitude)
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latlang, 15.5f))
                    }
                    else{
                        val latlang = LatLng(-16.5161771, -68.1204335)
                        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(latlang, 15.5f))
                    }
                }
        }


    }

    private val REQUEST_ALL_PERMISSION = 2

    private fun askPermissions() {
        val PERMISSIONS = arrayOf<String>(Manifest.permission.ACCESS_FINE_LOCATION)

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
                if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                    return false
                }
            }
        }
        return true
    }

    /**
     * Manipulates the map once available.
     * This callback is triggered when the map is ready to be used.
     * This is where we can add markers or lines, add listeners or move the camera. In this case,
     * we just add a marker near Sydney, Australia.
     * If Google Play services is not installed on the device, the user will be prompted to install
     * it inside the SupportMapFragment. This method will only be triggered once the user has
     * installed Google Play services and returned to the app.
     */
    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        googleMap.setOnPolylineClickListener(this)
        googleMap.setOnPolygonClickListener(this)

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


        deleteButton.setOnClickListener {
            if (markerList.isNotEmpty())
                drawLine(googleMap, null)
            else
                Toast.makeText(this, "No hay mas ubicaciones", Toast.LENGTH_LONG).show()
        }

        mMap.setOnMapClickListener { latLng ->

            val options = MarkerOptions()
                .title("hola")
                .position(
                    latLng
                )

            positionList.add(latLng)

            markerList.add(mMap.addMarker(options))

            drawLine(googleMap, latLng)

        }
    }


    fun drawLine(googleMap: GoogleMap, latLng: LatLng?) {

        if (latLng == null) {
            markerList.last().remove()
            markerList.removeAt(markerList.size - 1)
            positionList.removeAt(positionList.size - 1)
            polyline!!.remove()

        } else {
            val location = CameraUpdateFactory.newLatLngZoom(
                latLng, googleMap.cameraPosition.zoom
            )
            mMap.animateCamera(location)
        }


        if (polyline != null)
            polyline!!.remove()
        polyline = googleMap.addPolyline(
            PolylineOptions()
                .clickable(false)
                .addAll(positionList)
                .color(ContextCompat.getColor(this, R.color.colorPrimary))
                .geodesic(true)
                .width(16f)
        )






    }


    companion object {

        fun newInstance(context: Context) = Intent(context, AddMapActivity::class.java)
    }

    // call this to return result and close activity
    fun returnResult(data: ArrayList<LatLng>?) {
        val data = Intent().apply {
            putExtra(RESULT_DATA, data)
        }
        setResult(RESULT_OK, data)
        finish()
    }

}
