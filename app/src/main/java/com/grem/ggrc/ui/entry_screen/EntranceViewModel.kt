package com.grem.ggrc.ui.entry_screen

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grem.ggrc.model.login.LoginError
import com.grem.ggrc.model.login.User
import com.grem.ggrc.utils.Constants.ACCOUNT_LOCKED
import com.grem.ggrc.utils.Resource
import com.google.gson.Gson
import com.google.gson.JsonObject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EntranceViewModel @Inject constructor(private val repository: EntranceRepository) :
    ViewModel() {


    private val _userDataLive by lazy { MutableLiveData<Resource<User>>() }
    val userDataLive: LiveData<Resource<User>>
        get() {
            return _userDataLive
        }

    @Suppress("BlockingMethodInNonBlockingContext")
    private fun login(
        grantType: String,
        scope: String,
        deviceId: String
    ) = viewModelScope.launch {
        _userDataLive.postValue(Resource.Loading())
        val response = repository.login(grantType, scope, deviceId)
        if (response.isSuccessful) {

            response.body()?.let {
                _userDataLive.postValue(Resource.Success(it))
            }

        } else {
            try {
                val errorJson = response.errorBody()?.string()

                val errorBody = Gson().fromJson(errorJson, LoginError::class.java)

                if (errorBody.error == ACCOUNT_LOCKED) {
                    _userDataLive.postValue(
                        Resource.Error(
                            errorBody.errorDescription,
                            response.code()
                        )
                    )
                } else {
                   register(grantType, scope, deviceId)
                }
            } catch (e: Exception) {
                _userDataLive.postValue(Resource.Error(e.message, response.code()))
            }


        }
    }

    private fun register(grantType: String, scope: String, deviceId: String) = viewModelScope.launch {
        _userDataLive.postValue(Resource.Loading())

        val response = repository.registerDevice(JsonObject().apply {
            addProperty("deviceId", deviceId)
            addProperty("deviceImei", "null")
        })

        if (response.isSuccessful) {
            userLogin(grantType, scope, deviceId)
        } else {
            _userDataLive.postValue(Resource.Error(response.message(), response.code()))

        }
    }

     fun userLogin(grantType: String, scope: String, deviceId: String) {
         Log.e("printLog","====grantType===="+grantType);
         Log.e("printLog","====scope===="+scope);
         Log.e("printLog","====deviceId===="+deviceId);
        login(grantType, scope, deviceId)
    }
}