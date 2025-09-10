package com.mycompany.weatherapp.adapter

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.AsyncListDiffer
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.mycompany.weatherapp.activity.MainActivity
import com.mycompany.weatherapp.databinding.CityViewholderBinding
import com.mycompany.weatherapp.databinding.ForecastViewholderBinding
import com.mycompany.weatherapp.model.CityResponseApi

class CityAdapter: RecyclerView.Adapter<CityAdapter.CityViewHolder>() {

    class CityViewHolder(binding: CityViewholderBinding): RecyclerView.ViewHolder(binding.root)

    val differCallback = object : DiffUtil.ItemCallback<CityResponseApi.CityResponseApiItem>(){
        override fun areItemsTheSame(
            oldItem: CityResponseApi.CityResponseApiItem,
            newItem: CityResponseApi.CityResponseApiItem
        ): Boolean {
            return oldItem == newItem
        }

        override fun areContentsTheSame(
            oldItem: CityResponseApi.CityResponseApiItem,
            newItem: CityResponseApi.CityResponseApiItem
        ): Boolean {
            return oldItem == newItem
        }

    }

    val differ = AsyncListDiffer(this, differCallback)

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CityViewHolder {
        val binding = CityViewholderBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CityViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CityViewHolder, position: Int) {
        val binding = CityViewholderBinding.bind(holder.itemView)
        val cityData = differ.currentList[position]
        binding.cityNameText.text = cityData.name

        binding.root.setOnClickListener {
            val intent = Intent(binding.root.context, MainActivity::class.java)
            intent.putExtra("lat", cityData.lat)
            intent.putExtra("lon", cityData.lon)
            intent.putExtra("name", cityData.name)
            binding.root.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = differ.currentList.size
}