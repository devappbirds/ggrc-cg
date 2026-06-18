package com.grem.ggrc.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.grem.ggrc.model.inspection.Inspection
import com.grem.ggrc.model.inspection.InspectionForm

@Entity(
    tableName = "inspections",
)
data class InspectionEntity(
    @PrimaryKey
    val regNo: String,
    val inspection: Inspection,
    val inspectionForms: ArrayList<InspectionForm>,
    var isSubmitted: Boolean = false,
    var lastLatitude: Double? = null,
    var lastLongitude: Double? = null,
    var savedDateTime: String? = null
)