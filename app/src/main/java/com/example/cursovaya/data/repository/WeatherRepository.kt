package com.example.cursovaya.data.repository

import com.example.cursovaya.data.api.NetworkClient
import com.example.cursovaya.data.local.CityDao
import com.example.cursovaya.data.model.CityEntity
import com.example.cursovaya.data.model.WeatherResponse
import kotlinx.coroutines.flow.Flow

class WeatherRepository(
    private val cityDao: CityDao
) {
    suspend fun getWeatherForecast(latitude: Double, longitude: Double): WeatherResponse {
        return NetworkClient.weatherApi.getWeather(
            latitude = latitude,
            longitude = longitude
        )
    }

    fun getCities(): Flow<List<CityEntity>> {
        return cityDao.getAllCities()
    }

    suspend fun addCity(city: CityEntity) {
        cityDao.insertCity(city)
    }

    suspend fun removeCity(city: CityEntity) {
        cityDao.deleteCity(city)
    }

    suspend fun findCityByName(name: String): CityEntity? {
        return cityDao.getCityByName(name)
    }
}
