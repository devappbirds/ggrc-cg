package com.grem.ggrc.model.inspection

import com.grem.ggrc.utils.Constants.INSPECTION_TYPE_DRIP
import com.grem.ggrc.utils.Constants.INSPECTION_TYPE_MINI_SPRINKLER
import com.grem.ggrc.utils.Constants.INSPECTION_TYPE_SPRINKLER
import com.google.gson.annotations.SerializedName

data class Farm(

	@field:SerializedName("regNo")
	var regNo: String? = null,

	@field:SerializedName("supplierName")
	var supplierName: String? = null,

	@field:SerializedName("applicationType")
	var applicationType: String? = null,

	@field:SerializedName("district")
	var district: String? = null,

	@field:SerializedName("taluka")
	var taluka: String? = null,

	@field:SerializedName("village")
	var village: String? = null,

	@field:SerializedName("farmerName")
	var farmerName: String? = null,

	var skipTrialRun : Boolean = false,

	var tpiaCode : String? = null
){
	fun getApplicationTypeName() = when(applicationType){
		INSPECTION_TYPE_SPRINKLER -> {
			"Sprinkler"
		}
		INSPECTION_TYPE_MINI_SPRINKLER -> {
			"Mini Sprinkler"
		}
		INSPECTION_TYPE_DRIP -> {
			"Drip"
		}
		else -> {
			applicationType
		}
	}
}