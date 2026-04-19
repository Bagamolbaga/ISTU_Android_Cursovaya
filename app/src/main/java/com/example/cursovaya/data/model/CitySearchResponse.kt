package com.example.cursovaya.data.model

import kotlinx.serialization.Serializable

@Serializable
data class CitySearchResponse(
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String,
    val region: String? = null
)
