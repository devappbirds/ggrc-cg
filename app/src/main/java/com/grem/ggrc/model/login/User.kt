package com.grem.ggrc.model.login

import com.google.gson.annotations.SerializedName

data class User(

	@field:SerializedName("access_token")
	private val accessToken: String? = null,

	@field:SerializedName(".expires")
	val expires: String? = null,

	@field:SerializedName("inspectorId")
	val inspectorId: String? = null,

	@field:SerializedName("token_type")
	val tokenType: String? = null,

	@field:SerializedName("expires_in")
	val expiresIn: Int? = null,

	@field:SerializedName(".issued")
	val issued: String? = null
){
	fun getAccessToken() = "Bearer $accessToken"
}
