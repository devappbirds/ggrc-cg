package com.grem.ggrc.ui.home_screen

import com.grem.ggrc.api.ApiInterface
import javax.inject.Inject

class HomeRepository @Inject constructor(
    private val apiInterface: ApiInterface
) {

    suspend fun checkRegNo(regNoJson: String, token: String) =
        apiInterface.checkRegNo(regNoJson, token)




}