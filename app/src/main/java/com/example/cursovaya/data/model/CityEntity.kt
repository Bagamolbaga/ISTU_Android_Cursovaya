package com.example.cursovaya.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cities")
data class CityEntity(
    @PrimaryKey
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val country: String
)
