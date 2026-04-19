package com.example.cursovaya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.cursovaya.ui.screens.CityListScreen
import com.example.cursovaya.ui.screens.CitySearchScreen
import com.example.cursovaya.ui.screens.WeatherDetailScreen
import com.example.cursovaya.ui.theme.CursovayaTheme
import com.example.cursovaya.viewmodel.WeatherViewModel
import com.example.cursovaya.data.model.CityEntity

class MainActivity : ComponentActivity() {
    private val viewModel: WeatherViewModel by viewModels {
        WeatherViewModel.Factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CursovayaTheme {
                WeatherApp(viewModel)
            }
        }
    }
}

enum class AppScreen {
    CITY_LIST,
    CITY_SEARCH,
    WEATHER_DETAIL
}

@Composable
fun WeatherApp(viewModel: WeatherViewModel) {
    var currentScreen by remember { mutableStateOf(AppScreen.CITY_LIST) }
    var detailCity by remember { mutableStateOf<CityEntity?>(null) }

    val cities by viewModel.getCities().collectAsStateWithLifecycle(initialValue = emptyList())
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val searchState by viewModel.searchState.collectAsStateWithLifecycle()
    val citiesTemperature by viewModel.citiesTemperature.collectAsStateWithLifecycle()

    fun navigateToDetail(city: CityEntity) {
        detailCity = city
        viewModel.selectCity(city)
        currentScreen = AppScreen.WEATHER_DETAIL
    }

    fun navigateBack() {
        detailCity = null
        currentScreen = AppScreen.CITY_LIST
    }

    when (currentScreen) {
        AppScreen.CITY_SEARCH -> {
            CitySearchScreen(
                searchQuery = searchState.searchQuery,
                searchResults = searchState.searchResults,
                isSearching = searchState.isSearching,
                onQueryChange = { viewModel.searchCities(it) },
                onCitySelected = { searchResult ->
                    val city = CityEntity(
                        name = searchResult.name,
                        latitude = searchResult.latitude,
                        longitude = searchResult.longitude,
                        country = searchResult.country
                    )
                    viewModel.addCity(city)
                    viewModel.clearSearch()
                    navigateToDetail(city)
                },
                onBack = {
                    viewModel.clearSearch()
                    currentScreen = AppScreen.CITY_LIST
                }
            )
        }
        AppScreen.WEATHER_DETAIL -> {
            detailCity?.let { city ->
                WeatherDetailScreen(
                    city = city,
                    uiState = weatherState,
                    onBack = { navigateBack() }
                )
            }
        }
        AppScreen.CITY_LIST -> {
            CityListScreen(
                cities = cities,
                cityTemperatures = citiesTemperature,
                onCitySelected = { city -> navigateToDetail(city) },
                onAddCityClick = { currentScreen = AppScreen.CITY_SEARCH },
                onDeleteCity = { city -> viewModel.removeCity(city) }
            )
        }
    }
}
