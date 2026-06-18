package com.grem.ggrc.ui

import android.annotation.SuppressLint
import android.os.Looper
import android.util.Log
import androidx.core.view.isVisible
import androidx.navigation.fragment.NavHostFragment
import com.grem.ggrc.core.BaseActivity
import com.grem.ggrc.databinding.ActivityMainBinding
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.isLocationEnabled
import com.google.android.gms.location.*
import dagger.hilt.android.AndroidEntryPoint
import com.grem.ggrc.R

@AndroidEntryPoint
class MainActivity : BaseActivity<MainViewModel>() {

    private var binding: ActivityMainBinding? = null
    private var navHostFragment: NavHostFragment? = null

    private var fusedLocProviderClient: FusedLocationProviderClient? = null
    private var locationRequest: LocationRequest? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationAvailability(p0: LocationAvailability) {
            super.onLocationAvailability(p0)
            if (!p0.isLocationAvailable) {
                if (isLocationEnabled())
                    vm.setGpsStatus(true)
                else
                    vm.setGpsStatus(p0.isLocationAvailable)
            } else {
                vm.setGpsStatus(p0.isLocationAvailable)
            }
        }

        @SuppressLint("MissingPermission")
        override fun onLocationResult(p0: LocationResult) {
            super.onLocationResult(p0)
            //p0.lastLocation?.let { vm.updateLocation(it) }
            for (location in p0.locations) {
                location?.let { vm.updateLocation(it) }
            }
        }
    }


    override fun getViewModel(): Class<MainViewModel> = MainViewModel::class.java

    override fun addObserver() {

        vm.durationLiveData.observe(this) {
            if (it != null) {
                when (it) {
                    is Resource.Loading -> {

                    }

                    is Resource.Success -> {

                        it.data?.let { duration -> vm.setCleanUpWorker(duration, false) }

                    }

                    is Resource.Error -> {

                        showErrorMessage(it.message)


                    }

                    is Resource.Empty -> {}

                }
            }
        }

    }


    override fun initListener() {

    }

    override fun initView() {

        vm.getDurationSettings()
        vm.getCameraSettings()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding?.root)

        fusedLocProviderClient = LocationServices.getFusedLocationProviderClient(this)

        navHostFragment = supportFragmentManager.findFragmentById(R.id.container) as NavHostFragment

        binding?.toolbar?.apply {
            setTitle("GREM")
            setLeftIcon(R.string.la_leaf)
        }

    }

    @SuppressLint("MissingPermission")
    fun startLocationMonitoring() {
        Log.e("printLog","==========startLocationMonitoring======")
        locationRequest =
            LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5 * 1000 /*5 Seconds*/)
                .setMinUpdateIntervalMillis(5 * 1000)
                .setWaitForAccurateLocation(true)
                .setMinUpdateDistanceMeters(5F)
                .build()
        locationRequest?.let { locationRequest ->
            fusedLocProviderClient?.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.myLooper()
            )
        }
    }

    override fun onDestroy() {
        fusedLocProviderClient?.removeLocationUpdates(locationCallback)
        super.onDestroy()
    }

    fun hideToolbar() {
        binding?.toolbar?.isVisible = false
    }

    fun showToolbar() {
        binding?.toolbar?.isVisible = true
    }


    override fun dismissDialog() {

    }
}





