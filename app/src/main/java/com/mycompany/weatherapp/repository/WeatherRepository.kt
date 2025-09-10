package com.mycompany.weatherapp.repository

import com.mycompany.weatherapp.server.ApiService

class WeatherRepository(val api: ApiService) {

    fun loadCurrentWeather(lat: Double, lon: Double, unit: String) = api.getCurrentWeather(lat, lon, unit, "5f971d45c0777e378596d722841d24a7")

    fun loadForecastWeather(lat: Double, lon: Double, unit: String) = api.getForecastWeather(lat, lon, unit, "5f971d45c0777e378596d722841d24a7")

}