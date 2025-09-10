package com.mycompany.weatherapp.viewModel

import androidx.lifecycle.ViewModel
import com.mycompany.weatherapp.repository.CityRepository
import com.mycompany.weatherapp.repository.WeatherRepository
import com.mycompany.weatherapp.server.ApiClient
import com.mycompany.weatherapp.server.ApiService

class CityViewModel(var repository: CityRepository = CityRepository(ApiClient().getClient().create(ApiService::class.java))): ViewModel() {

    fun loadCityList(q: String, limit: Int) = repository.loadCityList(q, limit)
}