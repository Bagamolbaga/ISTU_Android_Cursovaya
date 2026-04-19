package com.example.cursovaya.data.model

import kotlinx.serialization.Serializable

@Serializable
data class WeatherResponse(
    val latitude: Double,
    val longitude: Double,
    val timezone: String,
    val current: CurrentWeather? = null,
    val hourly: HourlyWeather? = null,
    val daily: DailyWeather? = null
)

@Serializable
data class CurrentWeather(
    val time: String,
    val temperature_2m: Double,
    val relative_humidity_2m: Double,
    val wind_speed_10m: Double,
    val weather_code: Int,
    val is_day: Int? = null,
    val uv_index: Double? = null,
    val apparent_temperature: Double? = null,
    val pressure_msl: Double? = null,
    val precipitation: Double? = null
)

@Serializable
data class HourlyWeather(
    val time: List<String>,
    val temperature_2m: List<Double>,
    val weather_code: List<Int>
)

@Serializable
data class DailyWeather(
    val time: List<String>,
    val temperature_2m_max: List<Double>,
    val temperature_2m_min: List<Double>,
    val weather_code: List<Int>,
    val precipitation_sum: List<Double>,
    val uv_index_max: List<Double>? = null,
    val sunrise: List<String>? = null,
    val sunset: List<String>? = null,
    val precipitation_hours: List<Double>? = null,
    val wind_speed_10m_max: List<Double>? = null
)
