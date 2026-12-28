package com.example.data.remote

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class RemotePnrPassenger(
    val number: Int? = null,
    val bookingStatus: String? = null,
    val currentStatus: String? = null,
    val coach: String? = null,
    val berth: String? = null,
)

@JsonClass(generateAdapter = true)
data class RemotePnrResponse(
    val pnrNumber: String? = null,
    val trainNumber: String? = null,
    val trainName: String? = null,
    val fromStation: String? = null,
    val toStation: String? = null,
    val dateOfJourney: String? = null,
    val travelClass: String? = null,
    val chartPrepared: Boolean? = null,
    val passengers: List<RemotePnrPassenger>? = null,
)

@JsonClass(generateAdapter = true)
data class RemoteLiveStatusResponse(
    val trainNumber: String? = null,
    val trainName: String? = null,
    val currentStationCode: String? = null,
    val currentStationName: String? = null,
    val delayMinutes: Int? = null,
    val message: String? = null,
    val updatedAt: String? = null,
)

interface RailwayApiService {
    @GET("pnr-status")
    suspend fun getPnrStatus(
        @Header("X-API-Key") apiKey: String,
        @Query("pnr") pnrNumber: String,
    ): RemotePnrResponse

    @GET("live-train-status")
    suspend fun getLiveTrainStatus(
        @Header("X-API-Key") apiKey: String,
        @Query("trainNo") trainNumber: String,
        @Query("startDay") startDayOffset: Int,
    ): RemoteLiveStatusResponse
}

object RailwayApiConfig {
    val apiKey: String
        get() = BuildConfig.RAILWAY_API_KEY.trim()

    val baseUrl: String
        get() = BuildConfig.RAILWAY_API_BASE_URL.trim()

    val isConfigured: Boolean
        get() = apiKey.isNotEmpty() &&
            !apiKey.equals("MY_RAILWAY_API_KEY", ignoreCase = true) &&
            !baseUrl.equals("UNCONFIGURED", ignoreCase = true) &&
            (baseUrl.startsWith("https://") || baseUrl.startsWith("http://"))

    fun createService(): RailwayApiService? {
        if (!isConfigured) return null
        val normalizedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        val logging = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        return Retrofit.Builder()
            .baseUrl(normalizedUrl)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(RailwayApiService::class.java)
    }
}
