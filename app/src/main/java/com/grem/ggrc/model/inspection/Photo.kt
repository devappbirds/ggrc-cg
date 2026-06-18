package com.grem.ggrc.model.inspection

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Photo(
    @field:SerializedName("filename")
    var filename: String? = null,

    @field:SerializedName("filePath")
    var filePath: String? = null,

    @field:SerializedName("latitude")
    var latitude: Double = 0.0,

    @field:SerializedName("photoType")
    var photoType: Int? = null,

    @field:SerializedName("id")
    var id: String? = null,

    @field:SerializedName("fileId")
    var fileId: String? = null,

    @field:SerializedName("longitude")
    var longitude: Double = 0.0,

    @field:SerializedName("timestamp")
    var timestamp: String? = null,

    @Transient var fileExist: Boolean = false,

    @Transient var isUploaded: Boolean = false

) : Parcelable