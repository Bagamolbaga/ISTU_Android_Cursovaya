package com.example.cursovaya.data.repository

import com.example.cursovaya.data.api.NetworkClient
import com.example.cursovaya.data.model.CitySearchResponse

class CitySearchRepository {
    suspend fun searchCities(query: String): List<CitySearchResponse> {
        if (query.isBlank()) {
            return emptyList()
        }
        return try {
            val response = NetworkClient.citySearchApi.searchCities(name = query)
            response.results?.map { result ->
                CitySearchResponse(
                    name = result.name,
                    latitude = result.latitude,
                    longitude = result.longitude,
                    country = result.country,
                    region = result.region
                )
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
