package com.mycompany.weatherapp.adapter

import android.icu.util.Calendar
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.mycompany.weatherapp.databinding.ForecastViewholderBinding
import com.mycompany.weatherapp.model.ForecastResponseApi
import java.text.SimpleDateFormat
import kotlin.math.roundToInt

class ForecastAdapter: RecyclerView.Adapter<ForecastAdapter.ForecastViewHolder>() {

    private val differCallBack = object : DiffUtil.ItemCallback<ForecastResponseApi.Data>(){
        override fun areItemsTheSame(
            oldItem: ForecastResponseApi.Data,
            newItem: ForecastResponseApi.Data
        ): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(
            oldItem: ForecastResponseApi.Data,
            newItem: ForecastResponseApi.Data
        ): Boolean {
            return oldItem == newItem
        }

    }

    val differ = AsyncListDiffer(this, differCallBack)

    class ForecastViewHolder(binding: ForecastViewholderBinding): RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ForecastAdapter.ForecastViewHolder {
        val binding = ForecastViewholderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ForecastViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ForecastAdapter.ForecastViewHolder,
        position: Int
    ) {
        val binding = ForecastViewholderBinding.bind(holder.itemView)
        val forecastData = differ.currentList[position]

        val date = SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse(forecastData.dtTxt.toString())
        val calendar = Calendar.getInstance()
        calendar.time = date

        val dayOfWeek = when(calendar[Calendar.DAY_OF_WEEK]){
            1 -> "Sun"
            2 -> "Mon"
            3 -> "Tue"
            4 -> "Wed"
            5 -> "Thu"
            6 -> "Fri"
            7 -> "Sat"
            else -> "-"
        }

        binding.nameDayText.text = dayOfWeek
        val hour = calendar[java.util.Calendar.HOUR_OF_DAY]
        val amPm = if (hour < 12) "am" else "pm"
        val hour12 = calendar[Calendar.HOUR]
        binding.hourText.text = "$hour12 $amPm"
        binding.tempText.text = forecastData.main?.temp?.let {
            it.roundToInt()
        }.toString() + "°C"
        val icon = when(forecastData.weather?.get(0)?.icon.toString()){
            "01d", "0n" -> "sunny"
            "02d", "02n" -> "cloudy_sunny"
            "03d", "03n" -> "cloudy_sunny"
            "04d", "04n" -> "cloudy"
            "09d", "09n" -> "rainy"
            "10d", "10n" -> "rainy"
            "11d", "11n" -> "storm"
            "13d", "13n" -> "snowy"
            "50d", "50n" -> "windy"
            else -> "sunny"
        }

        val drawableResourceId = binding.root.resources.getIdentifier(icon, "drawable", binding.root.context.packageName)

        Glide.with(binding.root.context).load(drawableResourceId).into(binding.imageView)
    }

    override fun getItemCount(): Int = differ.currentList.size

}