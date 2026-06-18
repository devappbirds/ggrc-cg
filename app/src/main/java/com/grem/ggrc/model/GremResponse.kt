package com.grem.ggrc.model

import com.google.gson.annotations.SerializedName

data class GremResponse<T>(

    @field:SerializedName("data")
    val data: ArrayList<T> = arrayListOf(),

    @field:SerializedName("errors")
    val errors: ArrayList<Error> = arrayListOf()
)

data class Error(
    @field:SerializedName("errorMessage")
    val errorMessage: String? = null,
    @field:SerializedName("request")
    val request: String? = null
)