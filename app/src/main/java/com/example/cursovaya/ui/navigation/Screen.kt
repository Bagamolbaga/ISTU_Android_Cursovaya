package com.example.cursovaya.ui.navigation

sealed class Screen(val route: String) {
    object CityList : Screen("city_list")
    object CitySearch : Screen("city_search")
    object WeatherDetail : Screen("weather_detail/{cityName}") {
        fun createRoute(cityName: String) = "weather_detail/$cityName"
    }
}
