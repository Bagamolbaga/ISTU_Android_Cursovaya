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
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(city.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                }
            )
        }
    ) { padding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Ошибка: ${uiState.error}",
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            uiState.weatherData != null -> {
                WeatherContent(
                    weather = uiState.weatherData,
                    modifier = Modifier.padding(padding)
                )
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
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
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
                    fontWeight = FontWeight.Bold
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
                    text = "Прогноз на 16 дней",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
            itemsIndexed(daily.time) { index, time ->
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
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${current.temperature_2m.toInt()}°C",
                style = MaterialTheme.typography.displayLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = getWeatherDescription(current.weather_code),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            
            // Ощущаемая температура
            current.apparent_temperature?.let { 
                Text(
                    text = "Ощущается как ${it.toInt()}°C",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WeatherInfo("Влажность", "${current.relative_humidity_2m.toInt()}%")
                WeatherInfo("Ветер", "${current.wind_speed_10m.toInt()} км/ч")
                current.pressure_msl?.let {
                    WeatherInfo("Давление", "${(it / 1.333).toInt()} мм рт. ст.")
                }
            }
            
            // UV индекс
            current.uv_index?.let {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "UV индекс: ${it.toInt()}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text(
                        text = getUVIndexDescription(it.toInt()),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = getUVIndexColor(it.toInt())
                    )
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
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold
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
            
            Card {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatHour(time),
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "${temp.toInt()}°",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                    Text(
                        text = getWeatherEmoji(code),
                        style = MaterialTheme.typography.bodyLarge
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
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = formatDate(date),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = getWeatherEmoji(weatherCode),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "${tempMin.toInt()}° / ${tempMax.toInt()}°",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                sunrise?.let {
                    Text(
                        text = "☀️ ${formatHour(sunrise)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                sunset?.let {
                    Text(
                        text = "🌙 ${formatHour(sunset)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                precipitationHours?.let {
                    Text(
                        text = "🌧️ ${it.toInt()}ч",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                windSpeedMax?.let {
                    Text(
                        text = "💨 ${it.toInt()} км/ч",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
            
            uvIndex?.let {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.Start
                ) {
                    Text(
                        text = "UV: ${it.toInt()} ",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = getUVIndexDescription(it.toInt()),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = getUVIndexColor(it.toInt())
                    )
                }
            }
        }
    }
}

@Composable
fun ExtraWeatherInfo(current: com.example.cursovaya.data.model.CurrentWeather, daily: com.example.cursovaya.data.model.DailyWeather?) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Дополнительно",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Сетка 2x3 или 2x4 для параметров
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WeatherInfo("Влажность", "${current.relative_humidity_2m.toInt()}%")
                    current.pressure_msl?.let {
                        WeatherInfo("Давление", "${(it / 1.333).toInt()}\nмм рт.ст.")
                    }
                    current.precipitation?.let {
                        WeatherInfo("Осадки", "${it} мм")
                    }
                }
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    daily?.sunrise?.firstOrNull()?.let { sunrise ->
                        WeatherInfo("Восход", formatHour(sunrise))
                    }
                    daily?.sunset?.firstOrNull()?.let { sunset ->
                        WeatherInfo("Закат", formatHour(sunset))
                    }
                    daily?.uv_index_max?.firstOrNull()?.let { uv ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "UV индекс", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(text = "${uv.toInt()} (${getUVIndexDescription(uv.toInt())})", 
                                style = MaterialTheme.typography.bodyMedium, 
                                fontWeight = FontWeight.Bold,
                                color = getUVIndexColor(uv.toInt()))
                        }
                    }
                }

                current.is_day?.let { isDay ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isDay == 1) "Сейчас день ☀️" else "Сейчас ночь 🌙",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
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