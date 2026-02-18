package com.hacaton.metroai.data.remote

import com.hacaton.metroai.data.model.DefectApiRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface DefectApi {

    @POST("api/defects")
    suspend fun submitDefect(@Body request: DefectApiRequest): Response<Unit>
}
