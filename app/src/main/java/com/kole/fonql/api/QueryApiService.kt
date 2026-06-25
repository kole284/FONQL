package com.kole.fonql.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface QueryApiService {
    @POST("api/query")
    suspend fun executeQuery(@Body request: QueryRequest): Response<QueryResponse>
}
