package com.example.android.data

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.create

/** Shares one Retrofit service across the app, creating it on the first access to [api]. */
object ApiClient {
    val api: SmsApi by lazy {
        Retrofit.Builder()
            // In the Android emulator, 10.0.2.2 reaches the development computer's loopback.
            .baseUrl("http://10.0.2.2:8000/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SmsApi::class.java)
    }
}
