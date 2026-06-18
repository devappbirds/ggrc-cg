package com.grem.ggrc.ui

import android.app.Application
import android.icu.util.Calendar
import android.location.Location
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.grem.ggrc.model.settings.Duration
import com.grem.ggrc.utils.Constants.CLEAN_UP_TAG
import com.grem.ggrc.utils.Constants.DEFAULT_DURATION
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.SessionManager
import com.grem.ggrc.utils.Tools
import com.grem.ggrc.utils.Tools.cleanUpResources
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.grem.ggrc.utils.Tools.exportSubmittedData
import com.grem.ggrc.utils.Tools.localToGMT
import com.grem.ggrc.worker.CleanUpWorker
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.joda.time.DateTime
import org.joda.time.format.DateTimeFormat
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: MainRepository,
    private val sessionManager: SessionManager,
    private val workManager: WorkManager,
    private val application: Application
) : ViewModel() {

    private val _gpsUpdateLastTime by lazy { MutableLiveData<Long>() }

    val gpsUpdateLastTime: LiveData<Long>
        get() = _gpsUpdateLastTime

    private val _gpsStatusLiveData by lazy { MutableLiveData<Boolean>() }

    val gpsStatusLiveData: LiveData<Boolean>
        get() = _gpsStatusLiveData

    private val _locationLiveData by lazy { MutableLiveData<Location>() }
    val locationLiveData: LiveData<Location>
        get() = _locationLiveData

    fun setGpsStatus(isEnable: Boolean) {
        _gpsStatusLiveData.value = isEnable
    }

    fun updateLocation(location: Location) {
        var updatedLocation = location
        updatedLocation.latitude = Tools.reformatLatLong(updatedLocation.latitude)
        updatedLocation.longitude = Tools.reformatLatLong(updatedLocation.longitude)
        _locationLiveData.value = updatedLocation
        _gpsUpdateLastTime.value = System.currentTimeMillis()
        Log.e("printLog Current Lat Lng: Time", "${updatedLocation.time}")
        Log.e("printLog Current Lat Lng: ", "${updatedLocation.latitude} ${updatedLocation.longitude}")
        Log.e("printLog Current Lat Lng Accuracy: ", "${updatedLocation.accuracy}")
    }

    private val _durationLiveData by lazy { MutableLiveData<Resource<Duration>>() }
    val durationLiveData: LiveData<Resource<Duration>>
        get() = _durationLiveData

    private val _cameraLiveData by lazy { MutableLiveData<Resource<Boolean>>() }
    val cameraLiveData: LiveData<Resource<Boolean>>
        get() = _cameraLiveData

    fun getDurationSettings() = viewModelScope.launch {
        _durationLiveData.postValue(Resource.Loading())
        val json = sessionManager.getDuration().first()
        delay(500)
        try {
            if (json != null) {
                val duration = Gson().fromJson(json, Duration::class.java)
                _durationLiveData.postValue(Resource.Success(duration))
            } else {
                _durationLiveData.postValue(Resource.Success(DEFAULT_DURATION))
            }

        } catch (jse: JsonSyntaxException) {
            _durationLiveData.postValue(Resource.Error(jse.message, -1))
        }
    }

    fun getCameraSettings() = viewModelScope.launch {
        val isDefault = sessionManager.getCamera().first()
        if (isDefault != null) {
            _cameraLiveData.postValue(Resource.Success(isDefault))
        } else {
            _cameraLiveData.postValue(Resource.Error("-", -1))
        }
    }

    fun setDurationSetting(duration: Duration) = viewModelScope.launch {
        sessionManager.setDuration(duration.convertToJsonString())
        _durationLiveData.postValue(Resource.Success(duration))
    }

    fun setCameraSetting(isDefault: Boolean) = viewModelScope.launch {
        sessionManager.setCamera(isDefault)
        _cameraLiveData.postValue(Resource.Success(isDefault))
    }

    fun setCleanUpWorker(duration: Duration, rescheduleWorker: Boolean) {
        if (rescheduleWorker) {
            //workManager.cancelUniqueWork(CLEAN_UP_TAG)
            workManager.enqueueUniquePeriodicWork(
                CLEAN_UP_TAG,
                ExistingPeriodicWorkPolicy.REPLACE,
                PeriodicWorkRequestBuilder<CleanUpWorker>(
                    duration.value.toLong(),
                    duration.timeUnit
                ).build()
            )
        } else {

            workManager.enqueueUniquePeriodicWork(
                CLEAN_UP_TAG,
                ExistingPeriodicWorkPolicy.KEEP,
                PeriodicWorkRequestBuilder<CleanUpWorker>(
                    duration.value.toLong(),
                    duration.timeUnit
                ).build()
            )


        }


    }


    private val _cleanUpLogLiveData by lazy { MutableLiveData<Resource<String>>() }
    val cleanUpLogLiveData: LiveData<Resource<String>>
        get() = _cleanUpLogLiveData


    private val _exportLiveData by lazy { MutableLiveData<Resource<String>>() }
    val exportLiveData: LiveData<Resource<String>>
        get() = _exportLiveData

    fun getCleanUpLog() = viewModelScope.launch {
        val log = sessionManager.getCleanUpLog().first()
        if (log != null) {
            _cleanUpLogLiveData.postValue(Resource.Success(log))
        } else {
            _cleanUpLogLiveData.postValue(Resource.Error("-", -1))
        }
    }


    fun cleanUpResources() = viewModelScope.launch {
        _cleanUpLogLiveData.postValue(Resource.Loading())

        application.applicationContext.cleanUpResources(repository.getInspectionsDao(),sessionManager,true)
        sessionManager.setCleanUpLog(
            DateTimeFormat.forPattern("dd/MM/yyyy hh:mm a")
                .print(DateTime(Calendar.getInstance().time)).localToGMT()
        )
        delay(500)
        getCleanUpLog()
    }

    fun exportSubmittedData(regNo: String) = viewModelScope.launch {
        _exportLiveData.postValue(Resource.Loading())
        delay(500)
        _exportLiveData.postValue(
            Resource.Success(
                application.applicationContext.exportSubmittedData(
                    regNo
                )
            )
        )
    }

}