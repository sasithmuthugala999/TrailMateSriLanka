package com.trailmate.srilanka.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApi {
    @GET("v1/forecast")
    suspend fun forecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m",
        @Query("timezone") timezone: String = "auto"
    ): WeatherResponse

    companion object {
        fun create(): WeatherApi = Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build().create(WeatherApi::class.java)
    }
}

data class WeatherResponse(val current: CurrentWeather? = null)
data class CurrentWeather(
    val time: String? = null,
    val temperature_2m: Double? = null,
    val relative_humidity_2m: Int? = null,
    val weather_code: Int? = null,
    val wind_speed_10m: Double? = null
)
