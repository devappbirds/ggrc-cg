package com.grem.ggrc.api

import com.grem.ggrc.model.GremResponse
import com.grem.ggrc.model.inspection.*
import com.grem.ggrc.model.login.User
import com.google.gson.JsonObject
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface ApiInterface {

    @FormUrlEncoded
    @POST("token")
    suspend fun login(
        @Field("grant_type") grantType: String,
        @Field("scope") scope: String,
        @Field("username") deviceId: String
    ): Response<User>

    @POST("api/inspectors/register")
    suspend fun registerDevice(@Body jsonObject: JsonObject): Response<String>

    @GET("api/farms")
    suspend fun checkRegNo(
        @Header("X-Filter") regNoJson: String,
        @Header("Authorization") token: String
    ): Response<GremResponse<Farm>>

    @Multipart
    @POST("api/inspections/photos/upload")
    suspend fun uploadPhoto(
        @Header("Authorization") token: String,
        @Part uploadId: MultipartBody.Part,
        @Part typeId: MultipartBody.Part,
        @Part regNo: MultipartBody.Part,
        @Part farmerPhoto: MultipartBody.Part
    ): Response<GremResponse<Photo>>

    @POST("api/inspections/submit")
    suspend fun submitInspection(
        @Header("Authorization") token: String,
        @Body inspection: Inspection
    ): Response<String>

    @POST("api/inspections/tracedata")
    suspend fun traceData(
        @Header("Authorization") token: String,
        @Body inspection: TraceData
    ): Response<String>

    @GET("api/inspections")
    suspend fun getCompletedInspections(
        @Header("X-Filter") regNoJson: String,
        @Header("Authorization") token: String,
        @Query("sort") sortBy : String,
        @Query("embed") embed: String,
        @Query("page") page: String?
    ): Response<GremResponse<PastInspection>>
}