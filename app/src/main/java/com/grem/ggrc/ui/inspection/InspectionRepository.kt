package com.grem.ggrc.ui.inspection

import com.grem.ggrc.api.ApiInterface
import com.grem.ggrc.db.AppDatabase
import com.grem.ggrc.model.inspection.Inspection
import com.grem.ggrc.model.inspection.TraceData
import okhttp3.MultipartBody
import javax.inject.Inject

class InspectionRepository @Inject constructor(
    private val apiInterface: ApiInterface,
    private val database: AppDatabase

) {

    fun getInspectionsDao() = database.getInspectionsDao()

    suspend fun uploadPhoto(
        token: String,
        uploadId: MultipartBody.Part,
        typeId: MultipartBody.Part,
        regNo: MultipartBody.Part,
        farmerPhoto: MultipartBody.Part
    ) = apiInterface.uploadPhoto(token, uploadId, typeId, regNo, farmerPhoto)

    suspend fun submitInspection(token: String, inspection: Inspection) =
        apiInterface.submitInspection(token, inspection)

    suspend fun traceData(token: String, traceData: TraceData) =
        apiInterface.traceData(token, traceData)

    suspend fun getCompletedInspections(
        inspectorJson: String, token: String,
        sortBy: String,
        embed: String,
        page: String?
    ) =
        apiInterface.getCompletedInspections(inspectorJson, token, sortBy, embed, page)


}