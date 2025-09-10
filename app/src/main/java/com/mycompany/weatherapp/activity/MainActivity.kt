package com.mycompany.weatherapp.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.graphics.RenderEffect
import android.icu.util.Calendar
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.view.ViewOutlineProvider
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.request.target.ViewTarget
import com.github.matteobattilana.weather.PrecipType
import com.mycompany.weatherapp.R
import com.mycompany.weatherapp.adapter.ForecastAdapter
import com.mycompany.weatherapp.databinding.ActivityMainBinding
import com.mycompany.weatherapp.model.CurrentResponseApi
import com.mycompany.weatherapp.model.ForecastResponseApi
import com.mycompany.weatherapp.viewModel.WeatherViewModel
import eightbitlab.com.blurview.BlurView
import eightbitlab.com.blurview.RenderScriptBlur
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {
    lateinit var binding: ActivityMainBinding
    private val weatherViewModel: WeatherViewModel by viewModels()
    private val calendar by lazy {
        Calendar.getInstance()
    }
    private val forecastAdapter by lazy {
        ForecastAdapter()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.apply {
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = Color.TRANSPARENT
        }

        binding.apply {

            var lat = intent.getDoubleExtra("lat", 0.0)
            var lon = intent.getDoubleExtra("lon", 0.0)
            var name = intent.getStringExtra("name")

            if (lat == 0.0){
                lat = 51.50
                lon = -0.12
                name = "London"
            }

            addCity.setOnClickListener {
                startActivity(Intent(this@MainActivity, CityListActivity::class.java))
            }
            cityText.text = name
            progressBar.visibility = View.VISIBLE
            weatherViewModel.loadCurrentWeather(lat, lon, "metric").enqueue(object : Callback<CurrentResponseApi> {
                @SuppressLint("SetTextI18n")
                override fun onResponse(
                    call: Call<CurrentResponseApi?>,
                    response: Response<CurrentResponseApi?>
                ) {
                    if (response.isSuccessful){
                        val data = response.body()
                        progressBar.visibility = View.GONE
                        detailLayout.visibility = View.VISIBLE
                        data?.let { api ->
                            statusText.text = api.weather?.get(0)?.main ?: "-"
                            windText.text = api.wind?.speed.let {
                                it!!.roundToInt().toString()
                            } + "Km"
                            currentTempText.text = api.main?.temp.let {
                                it!!.roundToInt().toString()
                            } + "°C"
                            maxTempText.text = api.main?.tempMax.let {
                                it!!.roundToInt().toString()
                            } + "°C"
                            minTempText.text = api.main?.tempMin.let {
                                it!!.roundToInt().toString()
                            } + "°C"
                            humidityText.text = api.main?.humidity.toString() + "%"

                            val drawable = if(isNight()) R.drawable.night else setDynamicallyWallpaper(api.weather?.get(0)?.icon ?: "-")
                            backgroundImage.setImageResource(drawable)
                            setEffect(api.weather?.get(0)?.icon ?: "-")
                        }
                    }
                }

                override fun onFailure(
                    call: Call<CurrentResponseApi?>,
                    t: Throwable
                ) {
                    Toast.makeText(this@MainActivity, "$t", Toast.LENGTH_SHORT).show()
                }

            })

            var radius = 10f
            val decorView = window.decorView
            val rootView = decorView.findViewById(android.R.id.content) as ViewGroup?
            val windowBackground = decorView.background

            rootView?.let { root ->
                blurView.setupWith(root, RenderScriptBlur(this@MainActivity)).setFrameClearDrawable(windowBackground).setBlurRadius(radius)
                blurView.outlineProvider = ViewOutlineProvider.BACKGROUND
                blurView.clipToOutline = true
            }

            weatherViewModel.loadForecastWeather(lat, lon, "metric").enqueue(object : Callback<ForecastResponseApi>{
                override fun onResponse(
                    call: Call<ForecastResponseApi?>,
                    response: Response<ForecastResponseApi?>
                ) {
                    if (response.isSuccessful){
                        val data = response.body()
                        blurView.visibility = View.VISIBLE
                        data?.let {
                            forecastAdapter.differ.submitList(it.list)
                            forecastView.apply {
                                layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
                                adapter = forecastAdapter
                            }
                        }
                    }
                }

                override fun onFailure(
                    call: Call<ForecastResponseApi?>,
                    t: Throwable
                ) {
                    TODO("Not yet implemented")
                }

            })

        }
    }

    private fun isNight(): Boolean = calendar[Calendar.HOUR_OF_DAY] >= 18

    private fun setDynamicallyWallpaper(icon: String): Int{
        return when(icon.dropLast(1)){
            "01" -> {
                initWeatherView(PrecipType.CLEAR)
                R.drawable.sunny_background
            }
            "02", "03", "04" -> {
                initWeatherView(PrecipType.CLEAR)
                R.drawable.cloudy_background
            }
            "09", "10", "11" -> {
                initWeatherView(PrecipType.CLEAR)
                R.drawable.rainy_background
            }
            "13" -> {
                initWeatherView(PrecipType.CLEAR)
                R.drawable.snowy_background
            }
            "50" -> {
                initWeatherView(PrecipType.CLEAR)
                R.drawable.foggy_background
            }

            else -> 0
        }
    }

    private fun setEffect(icon: String){
        when(icon.dropLast(1)){
            "01" -> {
                initWeatherView(PrecipType.CLEAR)
            }
            "02", "03", "04" -> {
                initWeatherView(PrecipType.CLEAR)
            }
            "09", "10", "11" -> {
                initWeatherView(PrecipType.CLEAR)
            }
            "13" -> {
                initWeatherView(PrecipType.CLEAR)
            }
            "50" -> {
                initWeatherView(PrecipType.CLEAR)
            }
        }
    }

    private fun initWeatherView(type: PrecipType){
        binding.weatherView.apply {
            setWeatherData(type)
            angle = -20
            emissionRate = 100.0f
        }
    }
}