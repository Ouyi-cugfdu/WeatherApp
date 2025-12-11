package com.liuxiaoyu.WeatherApp

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherService {
    @GET("v3/weather/weatherInfo")
    suspend fun getWeather(
        @Query("city") cityCode: String,
        @Query("extensions") extensions: String = "all",
        @Query("key") apiKey: String
    ): Response<WeatherResponse>
}