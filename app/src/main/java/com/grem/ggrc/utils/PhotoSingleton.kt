package com.grem.ggrc.utils

import com.grem.ggrc.db.entities.InspectionEntity

object PhotoSingleton {
    var inspectionEntity: InspectionEntity? = null
    fun init(data: InspectionEntity) {
        inspectionEntity = data
    }
}