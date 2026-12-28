package com.example.android.data

import com.example.android.models.SmsMessage
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Gson maps the JSON fields named "status" and "received" to these Kotlin properties.
data class HealthResponse( val status: String)
data class UploadResponse( val received: SmsMessage)

/** Retrofit implements these HTTP calls. Call the suspend functions from a coroutine. */
interface SmsApi {
    @GET("/api/health/")
    suspend fun health(): HealthResponse

    // Each POST sends one SmsMessage as its JSON body.
    @POST("api/messages/")
    suspend fun uploadMessages(
        @Body message: SmsMessage
    ): UploadResponse
}
