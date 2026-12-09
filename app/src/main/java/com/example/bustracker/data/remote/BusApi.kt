package com.example.bustracker.data.remote

import com.example.bustracker.data.local.BusEntity
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET

/** One bus as it arrives in the JSON file from the server. */
@Serializable
data class BusDto(
    val id: String,
    val route: String,
    val destination: String,
    @SerialName("next_stop") val nextStop: String,
    @SerialName("eta_minutes") val etaMinutes: Int,
    val capacity: Int,
    val passengers: Int,
    @SerialName("image_url") val imageUrl: String
)

fun BusDto.toEntity() = BusEntity(
    id = id,
    route = route,
    destination = destination,
    nextStop = nextStop,
    etaMinutes = etaMinutes,
    capacity = capacity,
    passengers = passengers,
    imageUrl = imageUrl
)

/** GET <server>/buses.json */
interface BusApiService {
    @GET("buses.json")
    suspend fun getBuses(): List<BusDto>
}

object BusApi {
    private val json = Json { ignoreUnknownKeys = true }

    /** The server address can be changed in Settings, so Retrofit is built from the saved address. */
    fun create(baseUrl: String): BusApiService {
        val fixedUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
        return Retrofit.Builder()
            .baseUrl(fixedUrl)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(BusApiService::class.java)
    }
}
