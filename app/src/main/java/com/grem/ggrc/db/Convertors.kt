package com.grem.ggrc.db

import androidx.room.TypeConverter
import com.grem.ggrc.model.inspection.Inspection
import com.grem.ggrc.model.inspection.InspectionForm
import com.grem.ggrc.utils.Tools.convertToJsonString
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


class Convertors {

    @TypeConverter
    fun fromInspection(inspection: Inspection) =
        inspection.convertToJsonString()

    @TypeConverter
    fun toInspection(inspectionJson: String): Inspection = Gson().fromJson(
        inspectionJson,
        Inspection::class.java
    )

    @TypeConverter
    fun fromInspectionForms(forms: ArrayList<InspectionForm>) : String =
        forms.convertToJsonString()

    @TypeConverter
    fun toInspectionForms(formsJson: String): ArrayList<InspectionForm> = Gson().fromJson(
        formsJson,
        object : TypeToken<ArrayList<InspectionForm>>() {}.type
    )

/*    @TypeConverter
    fun fromPhotos(photos : ArrayList<Photo>) = photos.convertToJsonString()

    @TypeConverter
    fun toPhotos(photosJson: String): ArrayList<Photo> = Gson().fromJson(
        photosJson,
        object : TypeToken<ArrayList<Photo>>() {}.type
    )*/


}
