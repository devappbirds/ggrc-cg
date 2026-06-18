package com.grem.ggrc.ui.entry_screen

import com.grem.ggrc.api.ApiInterface
import com.google.gson.JsonObject
import javax.inject.Inject

class EntranceRepository @Inject constructor(
    private val apiInterface: ApiInterface
) {

    suspend fun login(
        grantType: String,
        scope: String,
        deviceId: String
    ) = apiInterface.login(grantType, scope, deviceId)

    suspend fun registerDevice(jsonObject: JsonObject) = apiInterface.registerDevice(jsonObject)

}