package com.mycompany.weatherapp.activity

import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.WindowManager
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.mycompany.weatherapp.R
import com.mycompany.weatherapp.adapter.CityAdapter
import com.mycompany.weatherapp.databinding.ActivityCityListBinding
import com.mycompany.weatherapp.model.CityResponseApi
import com.mycompany.weatherapp.viewModel.CityViewModel
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CityListActivity : AppCompatActivity() {
    lateinit var binding: ActivityCityListBinding
    private val cityAdapter by lazy {
        CityAdapter()
    }
    private val cityViewModel by viewModels<CityViewModel>()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        window.apply {
            addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
            statusBarColor = Color.TRANSPARENT
        }

        binding.apply {
            cityEditText.addTextChangedListener(object : TextWatcher{
                override fun afterTextChanged(s: Editable?) {
                    progressBar3.visibility = View.VISIBLE
                    cityViewModel.loadCityList(s.toString(), 10).enqueue(object : Callback<CityResponseApi>{
                        override fun onResponse(
                            call: Call<CityResponseApi?>,
                            response: Response<CityResponseApi?>
                        ) {
                            if (response.isSuccessful){
                                val data = response.body()
                                data?.let {
                                    progressBar3.visibility = View.GONE
                                    cityAdapter.differ.submitList(it)
                                    cityRecyclerView.apply {
                                        layoutManager = LinearLayoutManager(this@CityListActivity, LinearLayoutManager.HORIZONTAL, false)
                                        adapter = cityAdapter
                                    }
                                }
                            }
                        }

                        override fun onFailure(
                            call: Call<CityResponseApi?>,
                            t: Throwable
                        ) {
                        }

                    })
                }

                override fun beforeTextChanged(
                    p0: CharSequence?,
                    p1: Int,
                    p2: Int,
                    p3: Int
                ) {
                }

                override fun onTextChanged(
                    p0: CharSequence?,
                    p1: Int,
                    p2: Int,
                    p3: Int
                ) {
                }

            })
        }

    }
}