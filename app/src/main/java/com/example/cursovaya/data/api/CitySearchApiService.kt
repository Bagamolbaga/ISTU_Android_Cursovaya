package com.example.cursovaya.data.api

import com.example.cursovaya.data.model.CitySearchResponse
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

interface CitySearchApiService {
    @GET("v1/search")
    suspend fun searchCities(
        @Query("name") name: String,
        @Query("count") count: Int = 10,
        @Query("language") language: String = "ru",
        @Query("format") format: String = "json"
    ): GeocodingResponse
}

@Serializable
data class GeocodingResponse(
    val results: List<GeocodingResult>? = null
)

@Serializable
data class GeocodingResult(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String
)
//<-- 404 Not Found https://api.open-meteo.com/forecast?latitude=55.75222&longitude=37.61556&hourly=temperature_2m%2Cweather_code&daily=temperature_2m_max%2Ctemperature_2m_min%2Cweather_code%2Cprecipitation_sum&current=temperature_2m%2Crelative_humidity_2m%2Cwind_speed_10m%2Cweather_code&forecast_days=16&timezone=auto (350ms)