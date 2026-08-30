package com.example.weatherapplication

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherapplication.databinding.ItemSavedWeatherBinding

class SavedWeatherAdapter(
    private val weatherList: MutableList<SavedWeather>,
    private val onEdit: (SavedWeather) -> Unit,
    private val onDelete: (SavedWeather) -> Unit
) : RecyclerView.Adapter<SavedWeatherAdapter.ViewHolder>() {

    class ViewHolder(
        val binding: ItemSavedWeatherBinding
    ) : RecyclerView.ViewHolder(
        binding.root
    )

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {

        val binding =
            ItemSavedWeatherBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ),
                parent,
                false
            )

        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {

        val weather =
            weatherList[position]

        holder.binding.tvSavedLocation.text =
            weather.location

        holder.binding.tvSavedTemperature.text =
            "${weather.temperature}°C"

        holder.binding.tvSavedCondition.text =
            "Condition: ${weather.condition}"

        holder.binding.tvSavedHumidity.text =
            "Humidity: ${weather.humidity}%"

        holder.binding.tvSavedWind.text =
            "Wind: ${weather.windSpeed} km/h"

        holder.binding.btnEdit.setOnClickListener {
            onEdit(weather)
        }

        holder.binding.btnDelete.setOnClickListener {
            onDelete(weather)
        }
    }

    override fun getItemCount(): Int {

        return weatherList.size
    }
}