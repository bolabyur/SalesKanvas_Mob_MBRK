package com.mhyddnn.mubarokappmobile.feature.visit.data

import com.mhyddnn.mubarokappmobile.core.network.ApiResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Baca butuh `visit:read`, buat & ubah status `visit:write`.
 * Ubah status TIDAK lewat sini — selalu lewat antrean SyncWorker.
 */
interface VisitApi {

    @GET("visit")
    suspend fun getVisits(
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 10,
        @Query("search") search: String? = null,
    ): Response<ApiResponse<VisitPageDto>>

    @GET("visit/{id}")
    suspend fun getVisit(@Path("id") id: Int): Response<ApiResponse<VisitDto>>

    /** Key yang sama dipakai online & antrean → kiriman ulang tidak membuat data dobel. */
    @POST("visit")
    suspend fun createVisit(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body body: CreateVisitRequest,
    ): Response<ApiResponse<VisitDto>>

    /** Endpoint master yang sudah ada. */
    @GET("master/market-area")
    suspend fun getMarketAreas(): Response<ApiResponse<List<VisitOptionDto>>>
}