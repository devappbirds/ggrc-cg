package com.grem.ggrc.ui

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.grem.ggrc.R
import com.grem.ggrc.databinding.ActivityMapsBinding
import com.grem.ggrc.model.inspection.Photo
import com.grem.ggrc.utils.Tools.isInternetAvailable
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import de.mateware.snacky.Snacky


class MapsActivity : AppCompatActivity(), OnMapReadyCallback {
    private var mMap: GoogleMap? = null
    private var binding: ActivityMapsBinding? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding?.root)
        binding?.toolbar?.apply {
            setTitle("Verify Location")
            setLeftIcon(R.string.la_caret_left)
            setLeftIconClick { finish() }
        }
        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment?
        mapFragment!!.getMapAsync(this)
        binding?.llNext?.setOnClickListener {
            if (isInternetAvailable()) {
                setResult(RESULT_OK)
                finish()
            } else {
                Snacky.builder().setView(binding!!.root)
                    .setText(getString(R.string.validation_not_possible_as_internet_is_not_available_click_skip_to_continue))
                    .setDuration(Snacky.LENGTH_SHORT).error().show()
            }
        }
        binding?.llBack?.setOnClickListener {
            finish()
        }
        binding?.llSkip?.setOnClickListener {
            setResult(RESULT_OK)
            finish()
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap
        mMap!!.mapType = GoogleMap.MAP_TYPE_SATELLITE
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return
        }
        mMap!!.isMyLocationEnabled = true
        mMap!!.clear()
        if (intent != null && intent.hasExtra("lat") && intent.hasExtra("long")) {


            var photoList: ArrayList<Photo> = arrayListOf()
            photoList = intent.getParcelableArrayListExtra("photoList")!!
            if (photoList != null && photoList.isNotEmpty()) {
                Log.e(
                    "printLog",
                    "=======previous======latitude==============" + photoList.last().latitude
                )
                Log.e(
                    "printLog",
                    "=======previous======longitude==============" + photoList.last().longitude
                )
                createMarker(photoList.last().latitude, photoList.last().longitude, "", "")
            }
            val latLng =
                LatLng(intent.getDoubleExtra("lat", 0.0), intent.getDoubleExtra("long", 0.0))
            Log.e(
                "printLog",
                "======current=======latitude==============" + intent.getDoubleExtra("lat", 0.0)
            )
            Log.e(
                "printLog",
                "======current=======longitude==============" + intent.getDoubleExtra("long", 0.0)
            )
            /*mMap!!.addMarker(
                MarkerOptions().position(latLng)
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN))
            )*/
            mMap!!.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 18F))
        }
    }

    private fun createMarker(lat: Double, lon: Double, title: String, snippet: String) {
        mMap?.addMarker(
            MarkerOptions().position(LatLng(lat, lon))
        )
    }

    public override fun onResume() {
        super.onResume()
        registerReceiver(
            networkStateReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION)
        )
    }

    public override fun onPause() {
        unregisterReceiver(networkStateReceiver)
        super.onPause()
    }

    private val networkStateReceiver: BroadcastReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            if (!isInternetAvailable()) {
                Snacky.builder().setView(binding!!.root)
                    .setText(getString(R.string.validation_not_possible_as_internet_is_not_available_click_skip_to_continue))
                    .setDuration(Snacky.LENGTH_SHORT).error().show()
                binding?.llSkip?.visibility = View.VISIBLE
            } else {
                binding?.llSkip?.visibility = View.GONE
            }
        }
    }
}