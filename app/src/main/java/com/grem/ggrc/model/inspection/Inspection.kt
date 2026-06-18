package com.grem.ggrc.model.inspection

import com.google.gson.annotations.SerializedName

data class Inspection(

	@field:SerializedName("uploadId")
	val uploadId: String? = null,

	@field:SerializedName("tpiaCode")
	val tpiaCode: String? = null,

	@field:SerializedName("farm")
	val farm: Farm? = null,

	@field:SerializedName("inspection")
	val details: InspectionDetails? = null
)




data class InspectionDetails(

	@field:SerializedName("apkVersion")
	val apkVersion: String? = null,

	@field:SerializedName("trials")
	val trials: List<Trial>? = null,

	@field:SerializedName("farmerPhoneNumber")
	var farmerPhoneNumber: String? = null,

	@field:SerializedName("items")
	val items: List<Item>? = null,

	@field:SerializedName("photos")
	val photos: MutableList<Photo>? = null
)
