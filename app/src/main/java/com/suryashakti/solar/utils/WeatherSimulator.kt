package com.suryashakti.solar.utils

import kotlin.random.Random

object WeatherSimulator {

    const val SUNNY = "Sunny"
    const val CLOUDY = "Cloudy"
    const val PARTLY_CLOUDY = "Partly Cloudy"

    /**
     * Simulates daily generation based on weather condition.
     * Uses random variation.
     */
    fun simulateDailyGeneration(weather: String, panelCapacityKw: Float): Float {
        val peakHours = when (weather) {
            SUNNY -> 5.5f + Random.nextFloat() // 5.5 - 6.5 hrs
            PARTLY_CLOUDY -> 3.0f + Random.nextFloat() * 2 // 3 - 5 hrs
            else -> 1.0f + Random.nextFloat() * 1.5f // 1 - 2.5 hrs
        }
        return panelCapacityKw * peakHours
    }

    /**
     * Provides a stable estimate for UI display (average values).
     */
    fun estimateDailyGeneration(weather: String, panelCapacityKw: Float): Float {
        val avgPeakHours = when (weather) {
            SUNNY -> 6.2f
            PARTLY_CLOUDY -> 4.0f
            else -> 1.8f
        }
        return panelCapacityKw * avgPeakHours
    }

    /**
     * Returns emoji for weather condition
     */
    fun getWeatherEmoji(weather: String): String {
        return when (weather) {
            SUNNY -> "☀️"
            PARTLY_CLOUDY -> "⛅"
            else -> "☁️"
        }
    }
}
