package com.example.cursovaya.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cursovaya.data.local.AppDatabase
import com.example.cursovaya.data.model.CityEntity
import com.example.cursovaya.data.model.WeatherResponse
import com.example.cursovaya.data.repository.CitySearchRepository
import com.example.cursovaya.data.repository.WeatherRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class WeatherUiState(
    val weatherData: WeatherResponse? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

data class CitySearchUiState(
    val searchQuery: String = "",
    val searchResults: List<com.example.cursovaya.data.model.CitySearchResponse> = emptyList(),
    val isSearching: Boolean = false
)

class WeatherViewModel(
    application: Application,
    private val weatherRepository: WeatherRepository,
    private val citySearchRepository: CitySearchRepository
) : AndroidViewModel(application) {

    private val _weatherState = MutableStateFlow(WeatherUiState())
    val weatherState: StateFlow<WeatherUiState> = _weatherState.asStateFlow()

    private val _searchState = MutableStateFlow(CitySearchUiState())
    val searchState: StateFlow<CitySearchUiState> = _searchState.asStateFlow()

    private val _selectedCity = MutableStateFlow<CityEntity?>(null)
    val selectedCity: StateFlow<CityEntity?> = _selectedCity.asStateFlow()

    private val _citiesTemperature = MutableStateFlow<Map<String, Double>>(emptyMap())
    val citiesTemperature: StateFlow<Map<String, Double>> = _citiesTemperature.asStateFlow()

    init {
        viewModelScope.launch {
            getCities().collect { cities ->
                loadTemperaturesForCities(cities)
            }
        }
    }

    private fun loadTemperaturesForCities(cities: List<CityEntity>) {
        viewModelScope.launch {
            cities.forEach { city ->
                try {
                    val weather = weatherRepository.getWeatherForecast(city.latitude, city.longitude)
                    weather.current?.temperature_2m?.let { temp ->
                        val currentMap = _citiesTemperature.value.toMutableMap()
                        currentMap[city.name] = temp
                        _citiesTemperature.value = currentMap
                    }
                } catch (e: Exception) {
                    // Ignore errors for individual cities
                }
            }
        }
    }

    fun getCities(): Flow<List<CityEntity>> {
        return weatherRepository.getCities()
    }

    fun selectCity(city: CityEntity) {
        _selectedCity.value = city
        loadWeather(city)
    }

    fun loadWeather(city: CityEntity) {
        viewModelScope.launch {
            _weatherState.value = WeatherUiState(isLoading = true)
            try {
                val weather = weatherRepository.getWeatherForecast(
                    city.latitude,
                    city.longitude
                )
                _weatherState.value = WeatherUiState(
                    weatherData = weather,
                    isLoading = false
                )
            } catch (e: Exception) {
                _weatherState.value = WeatherUiState(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }

    fun addCity(city: CityEntity) {
        viewModelScope.launch {
            weatherRepository.addCity(city)
        }
    }

    fun removeCity(city: CityEntity) {
        viewModelScope.launch {
            weatherRepository.removeCity(city)
        }
    }

    private var searchJob: kotlinx.coroutines.Job? = null

    fun searchCities(query: String) {
        _searchState.value = _searchState.value.copy(searchQuery = query)
        
        searchJob?.cancel()
        
        if (query.isBlank()) {
            _searchState.value = _searchState.value.copy(
                searchResults = emptyList(),
                isSearching = false
            )
            return
        }

        _searchState.value = _searchState.value.copy(isSearching = true)
        
        searchJob = viewModelScope.launch {
            try {
                // Задержка, чтобы не спамить API при каждом нажатии клавиши
                kotlinx.coroutines.delay(500)
                val results = citySearchRepository.searchCities(query)
                _searchState.value = _searchState.value.copy(
                    searchResults = results,
                    isSearching = false
                )
            } catch (e: Exception) {
                if (e !is kotlinx.coroutines.CancellationException) {
                    _searchState.value = _searchState.value.copy(
                        searchResults = emptyList(),
                        isSearching = false
                    )
                }
            }
        }
    }

    fun clearSearch() {
        _searchState.value = CitySearchUiState()
    }

    class Factory(private val application: Application) : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(WeatherViewModel::class.java)) {
                val database = AppDatabase.getDatabase(application)
                val weatherRepository = WeatherRepository(database.cityDao())
                val citySearchRepository = CitySearchRepository()
                @Suppress("UNCHECKED_CAST")
                return WeatherViewModel(application, weatherRepository, citySearchRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
