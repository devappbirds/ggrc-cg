package com.grem.ggrc.model.login

import com.google.gson.annotations.SerializedName

data class LoginError(

	@field:SerializedName("error_description")
	val errorDescription: String? = null,

	@field:SerializedName("error")
	val error: String? = null
)
