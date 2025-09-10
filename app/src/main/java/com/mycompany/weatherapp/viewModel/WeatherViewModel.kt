package com.mycompany.weatherapp.viewModel

import androidx.lifecycle.ViewModel
import com.mycompany.weatherapp.repository.WeatherRepository
import com.mycompany.weatherapp.server.ApiClient
import com.mycompany.weatherapp.server.ApiService

class WeatherViewModel(var repository: WeatherRepository = WeatherRepository(ApiClient().getClient().create(ApiService::class.java))): ViewModel() {

    fun loadCurrentWeather(lat: Double, lon: Double, unit: String) = repository.loadCurrentWeather(lat, lon, unit)
    fun loadForecastWeather(lat: Double, lon: Double, unit: String) = repository.loadForecastWeather(lat, lon, unit)
}