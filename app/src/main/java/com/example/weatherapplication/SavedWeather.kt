package com.example.weatherapplication

data class SavedWeather(
    val id: Int,
    val location: String,
    val temperature: Double,
    val condition: String,
    val humidity: Int,
    val windSpeed: Double
)