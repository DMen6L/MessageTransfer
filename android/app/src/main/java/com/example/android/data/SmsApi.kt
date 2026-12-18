package com.example.android.data

import com.example.android.models.SmsMessage
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

data class HealthResponse( val status: String)
data class UploadResponse( val received: SmsMessage)

interface SmsApi {
    @GET("/api/health/")
    suspend fun health(): HealthResponse

    @POST("api/messages/")
    suspend fun uploadMessages(
        @Body message: SmsMessage
    ): UploadResponse
}