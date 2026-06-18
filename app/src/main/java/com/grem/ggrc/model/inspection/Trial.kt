package com.grem.ggrc.model.inspection

import com.google.gson.annotations.SerializedName

data class Trial(

	@field:SerializedName("leakageReadingHead")
	var leakageReadingHead: Double? = null,

	@field:SerializedName("pressureOnLateralAtTheEnd1")
	var pressureOnLateralAtTheEnd1: Double? = null,

	@field:SerializedName("grommetSpacing")
	var grommetSpacing: Double? = null,

	@field:SerializedName("pressureOnLateralAtTheEnd2")
	var pressureOnLateralAtTheEnd2: Double? = null,

	@field:SerializedName("pressureOnLateralAtTheEnd3")
	var pressureOnLateralAtTheEnd3: Double? = null,

	@field:SerializedName("grommetCount")
	var grommetCount: Double? = null,

	@field:SerializedName("pressureOnLateralAtTheEnd4")
	var pressureOnLateralAtTheEnd4: Double? = null,

	@field:SerializedName("pressureOnLateralAtTheEnd5")
	var pressureOnLateralAtTheEnd5: Double? = null,

	@field:SerializedName("grommetDistance")
	var grommetDistance: Double? = null,

	@field:SerializedName("pressureOnLateralNearGrommet2")
	var pressureOnLateralNearGrommet2: Double? = null,

	@field:SerializedName("pressureOnLateralNearGrommet3")
	var pressureOnLateralNearGrommet3: Double? = null,

	@field:SerializedName("pressureOnLateralNearGrommet1")
	var pressureOnLateralNearGrommet1: Double? = null,

	@field:SerializedName("lateralSpacing")
	var lateralSpacing: Double? = null,

	@field:SerializedName("leakageReadingSubMain")
	var leakageReadingSubMain: Double? = null,

	@field:SerializedName("pressureOnLateralNearGrommet4")
	var pressureOnLateralNearGrommet4: Double? = null,

	@field:SerializedName("pressureOnLateralNearGrommet5")
	var pressureOnLateralNearGrommet5: Double? = null,

	@field:SerializedName("miniSprinklerRadius")
	var miniSprinklerRadius: Double? = null,

	@field:SerializedName("leakageReadingMain")
	var leakageReadingMain: Double? = null,

	@field:SerializedName("leakageReadingLateral")
	var leakageReadingLateral: Double? = null,

	@field:SerializedName("headerUnitPressureGaugeReading")
	var headerUnitPressureGaugeReading: Double? = null
)
