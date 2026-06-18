package com.grem.ggrc.model.inspection

import com.grem.ggrc.utils.Tools.getMasterItem
import com.google.gson.annotations.SerializedName

data class Item(

	@field:SerializedName("challanQty")
	val challanQty: Double? = null,

	@field:SerializedName("onsiteQty")
	var onsiteQty: Double? = null,

	@field:SerializedName("itemId")
	val id: Int? = null,

	@field:SerializedName("woQty")
	val woQty: Double? = null,

	@field:SerializedName("description")
	val description: String? = id?.let { getMasterItem(it) },

	@field:SerializedName("isHead")
	val isHead: Boolean = false,

	@field:SerializedName("itemSequence")
	val itemSequence : Int = 0,

	@field:SerializedName("comments")
	var comment: String? = null,

	@Transient
	var isDown : Boolean = false

)