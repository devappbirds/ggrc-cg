package com.grem.ggrc.model.inspection

import com.google.gson.annotations.SerializedName

data class PastInspection(

    @field:SerializedName("farm")
    val farm: Farm,

    @field:SerializedName("localSubmissionTime")
    val submissionTime: String,

    @field:SerializedName("photos")
    val photos: ArrayList<Photo>? = null
)

