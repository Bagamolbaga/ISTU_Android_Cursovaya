package com.example.cursovaya.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.cursovaya.data.model.CityEntity
import com.example.cursovaya.data.model.WeatherResponse
import com.example.cursovaya.viewmodel.WeatherUiState
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherDetailScreen(
    city: CityEntity,
    uiState: WeatherUiState,
    onBack: () -> Unit
) {
    val backgroundColor = if (uiState.weatherData?.current?.is_day == 1) {
        listOf(Color(0xFF4A90E2), Color(0xFF87CEEB)) // Дневное небо
    } else {
        listOf(Color(0xFF1A237E), Color(0xFF3F51B5)) // Ночное небо
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(city.name, color = Color.White) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                ),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(backgroundColor))
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                        color = Color.White
                    )
                }
                uiState.error != null -> {
                    Text(
                        text = "Ошибка: ${uiState.error}",
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp)
                    )
                }
                uiState.weatherData != null -> {
                    WeatherContent(
                        weather = uiState.weatherData,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
fun WeatherContent(
    weather: WeatherResponse,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Текущая погода
        weather.current?.let { current ->
            item {
                CurrentWeatherCard(current)
            }
        }

        // Дополнительная информация о погоде
        weather.current?.let { current ->
            item {
                ExtraWeatherInfo(current, weather.daily)
            }
        }

        // Почасовой прогноз
        weather.hourly?.let { hourly ->
            item {
                Text(
                    text = "Почасовой прогноз",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            item {
                HourlyForecastRow(hourly)
            }
        }

        // Прогноз по дням
        weather.daily?.let { daily ->
            item {
                Text(
                    text = "Прогноз на неделю",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            itemsIndexed(daily.time.take(7)) { index, time ->
                DailyForecastItem(
                    date = time,
                    tempMin = daily.temperature_2m_min[index],
                    tempMax = daily.temperature_2m_max[index],
                    weatherCode = daily.weather_code[index],
                    precipitation = daily.precipitation_sum[index],
                    uvIndex = daily.uv_index_max?.getOrNull(index),
                    sunrise = daily.sunrise?.getOrNull(index),
                    sunset = daily.sunset?.getOrNull(index),
                    precipitationHours = daily.precipitation_hours?.getOrNull(index),
                    windSpeedMax = daily.wind_speed_10m_max?.getOrNull(index)
                )
            }
        }
    }
}

@Composable
fun CurrentWeatherCard(current: com.example.cursovaya.data.model.CurrentWeather) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = getWeatherEmoji(current.weather_code),
                style = MaterialTheme.typography.displayLarge
            )
            Text(
                text = "${current.temperature_2m.toInt()}°",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontWeight = FontWeight.Thin,
                    fontSize = MaterialTheme.typography.displayLarge.fontSize * 1.5f
                ),
                color = Color.White
            )
            Text(
                text = getWeatherDescription(current.weather_code),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            
            // Ощущаемая температура
            current.apparent_temperature?.let { 
                Text(
                    text = "Ощущается как ${it.toInt()}°",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WeatherInfo("Влажность", "${current.relative_humidity_2m.toInt()}%")
                WeatherInfo("Ветер", "${current.wind_speed_10m.toInt()} км/ч")
                current.pressure_msl?.let {
                    WeatherInfo("Давление", "${(it / 1.333).toInt()} мм")
                }
            }
        }
    }
}

@Composable
fun WeatherInfo(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun HourlyForecastRow(hourly: com.example.cursovaya.data.model.HourlyWeather) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(hourly.time.take(24)) { time ->
            val index = hourly.time.indexOf(time)
            val temp = hourly.temperature_2m[index]
            val code = hourly.weather_code[index]
            
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.1f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatHour(time),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Text(
                        text = getWeatherEmoji(code),
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        text = "${temp.toInt()}°",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
fun DailyForecastItem(
    date: String,
    tempMin: Double,
    tempMax: Double,
    weatherCode: Int,
    precipitation: Double,
    uvIndex: Double? = null,
    sunrise: String? = null,
    sunset: String? = null,
    precipitationHours: Double? = null,
    windSpeedMax: Double? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = formatDate(date),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                modifier = Modifier.weight(1.2f)
            )
            Text(
                text = getWeatherEmoji(weatherCode),
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(0.8f),
                textAlign = TextAlign.Center
            )
            Row(
                modifier = Modifier.weight(1.5f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tempMin.toInt()}°",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = "/",
                    modifier = Modifier.padding(horizontal = 4.dp),
                    color = Color.White.copy(alpha = 0.3f)
                )
                Text(
                    text = "${tempMax.toInt()}°",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun ExtraWeatherInfo(current: com.example.cursovaya.data.model.CurrentWeather, daily: com.example.cursovaya.data.model.DailyWeather?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        ),
        shape = MaterialTheme.shapes.extraLarge
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ПОДРОБНОСТИ",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.6f)
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WeatherInfo("ВЛАЖНОСТЬ", "${current.relative_humidity_2m.toInt()}%")
                    current.pressure_msl?.let {
                        WeatherInfo("ДАВЛЕНИЕ", "${(it / 1.333).toInt()} мм")
                    }
                    current.precipitation?.let {
                        WeatherInfo("ОСАДКИ", "${it} мм")
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    daily?.sunrise?.firstOrNull()?.let { sunrise ->
                        WeatherInfo("ВОСХОД", formatHour(sunrise))
                    }
                    daily?.sunset?.firstOrNull()?.let { sunset ->
                        WeatherInfo("ЗАКАТ", formatHour(sunset))
                    }
                    daily?.uv_index_max?.firstOrNull()?.let { uv ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "UV ИНДЕКС", 
                                style = MaterialTheme.typography.labelSmall, 
                                color = Color.White.copy(alpha = 0.6f)
                            )
                            Text(
                                text = "${uv.toInt()}", 
                                style = MaterialTheme.typography.titleMedium, 
                                fontWeight = FontWeight.Bold,
                                color = getUVIndexColor(uv.toInt())
                            )
                        }
                    }
                }

                current.is_day?.let { isDay ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.1f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = if (isDay == 1) "СЕЙЧАС ДЕНЬ ☀️" else "СЕЙЧАС НОЧЬ 🌙",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}


fun getWeatherDescription(code: Int): String {
    return when {
        code == 0 -> "Ясно"
        code in 1..3 -> "Облачно"
        code in 45..48 -> "Туман"
        code in 51..57 -> "Морось"
        code in 61..67 -> "Дождь"
        code in 71..77 -> "Снег"
        code in 80..82 -> "Ливень"
        code in 85..86 -> "Снегопад"
        code in 95..99 -> "Гроза"
        else -> "Неизвестно"
    }
}

fun getWeatherEmoji(code: Int): String {
    return when {
        code == 0 -> "☀️"
        code in 1..3 -> "⛅"
        code in 45..48 -> "🌫️"
        code in 51..67 -> "🌧️"
        code in 71..77 -> "❄️"
        code in 80..86 -> "🌧️"
        code in 95..99 -> "⛈️"
        else -> "🌡️"
    }
}

private val apiTimeFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.getDefault())
private val displayTimeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
private val displayDateFormat = SimpleDateFormat("dd.MM", Locale.getDefault())

fun formatHour(timeStr: String): String {
    return try {
        val date = apiTimeFormat.parse(timeStr.replace(" ", "T"))
        if (date != null) displayTimeFormat.format(date) else timeStr
    } catch (e: Exception) {
        timeStr
    }
}

fun formatDate(dateStr: String): String {
    return try {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)
        if (date != null) displayDateFormat.format(date) else dateStr
    } catch (e: Exception) {
        dateStr
    }
}

fun getUVIndexDescription(index: Int): String {
    return when {
        index in 0..2 -> "Низкий"
        index in 3..5 -> "Умеренный"
        index in 6..7 -> "Высокий"
        index in 8..10 -> "Очень высокий"
        else -> "Критический"
    }
}

@Composable
fun getUVIndexColor(index: Int): androidx.compose.ui.graphics.Color {
    return when {
        index in 0..2 -> androidx.compose.ui.graphics.Color(43, 195, 76) // Green
        index in 3..5 -> androidx.compose.ui.graphics.Color(255, 196, 37) // Yellow
        index in 6..7 -> androidx.compose.ui.graphics.Color(255, 119, 37) // Orange
        index in 8..10 -> androidx.compose.ui.graphics.Color(255, 51, 51) // Red
        else -> androidx.compose.ui.graphics.Color(156, 39, 176) // Purple
    }
}