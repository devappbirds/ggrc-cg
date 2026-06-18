package com.grem.ggrc.ui.home_screen

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grem.ggrc.model.QrData
import com.grem.ggrc.utils.Constants
import com.grem.ggrc.utils.Resource
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(private val repository: HomeRepository) :
    ViewModel() {

    private val _checkRegNoLiveData by lazy { MutableLiveData<Resource<QrData>>() }
    val checkRegNoLiveData: LiveData<Resource<QrData>>
        get() = _checkRegNoLiveData

    fun checkRegNo(qrData: QrData, token: String) = viewModelScope.launch {
        _checkRegNoLiveData.postValue(Resource.Loading())

        val regNo = qrData.farm?.regNo

        if (regNo != null) {
            val response = repository.checkRegNo(JsonArray().apply {
                add(JsonObject().apply {
                    addProperty("property", "regNo")
                    addProperty("operator", "equal")
                    addProperty("value", regNo)
                })
            }.convertToJsonString(), token)

            if (response.isSuccessful) {
                response.body()?.let {
                    if (it.data.isNotEmpty()) {
                        _checkRegNoLiveData.postValue(
                            Resource.Error(
                                "$regNo is already submitted.",
                                Constants.APP_INSPECTION_ALREADY_SUBMITTED
                            )
                        )
                    } else {
                        _checkRegNoLiveData.postValue(Resource.Success(qrData))
                    }
                }
            } else {
                _checkRegNoLiveData.postValue(Resource.Error(response.message(), response.code()))
            }
        } else {
            _checkRegNoLiveData.postValue(
                Resource.Error(
                    "Something went wrong. - No \"RegNo\" found",
                    -1
                )
            )
        }


        delay(500) //Without delay it skipping Resource.Success
        _checkRegNoLiveData.postValue(null)

    }

}