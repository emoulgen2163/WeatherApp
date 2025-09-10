package com.mycompany.weatherapp.repository

import com.mycompany.weatherapp.server.ApiService

class CityRepository(val api: ApiService) {

    fun loadCityList(q: String, limit: Int) = api.getCityList(q, limit, "5f971d45c0777e378596d722841d24a7")

}