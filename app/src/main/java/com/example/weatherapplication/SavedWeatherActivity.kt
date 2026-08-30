package com.example.weatherapplication

import android.os.Bundle
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.weatherapplication.databinding.ActivitySavedWeatherBinding

class SavedWeatherActivity : AppCompatActivity() {

    private lateinit var binding:
            ActivitySavedWeatherBinding

    private lateinit var databaseHelper:
            WeatherDatabaseHelper

    private lateinit var adapter:
            SavedWeatherAdapter

    private val weatherList =
        mutableListOf<SavedWeather>()

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        binding =
            ActivitySavedWeatherBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        databaseHelper =
            WeatherDatabaseHelper(this)

        setupRecyclerView()

        loadWeather()
    }

    private fun setupRecyclerView() {

        adapter =
            SavedWeatherAdapter(
                weatherList,

                onEdit = { weather ->
                    showEditDialog(weather)
                },

                onDelete = { weather ->
                    showDeleteDialog(weather)
                }
            )

        binding.recyclerSavedWeather.layoutManager =
            LinearLayoutManager(this)

        binding.recyclerSavedWeather.adapter =
            adapter
    }

    private fun loadWeather() {

        weatherList.clear()

        weatherList.addAll(
            databaseHelper.getAllWeather()
        )

        adapter.notifyDataSetChanged()
    }

    private fun showDeleteDialog(
        weather: SavedWeather
    ) {

        AlertDialog.Builder(this)
            .setTitle("Delete Weather")
            .setMessage(
                "Are you sure you want to delete this record?"
            )
            .setNegativeButton(
                "Cancel",
                null
            )
            .setPositiveButton(
                "Delete"
            ) { _, _ ->

                databaseHelper.deleteWeather(
                    weather.id
                )

                loadWeather()

                Toast.makeText(
                    this,
                    "Weather deleted.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun showEditDialog(
        weather: SavedWeather
    ) {

        val container =
            android.widget.LinearLayout(this)

        container.orientation =
            android.widget.LinearLayout.VERTICAL

        container.setPadding(
            40,
            10,
            40,
            10
        )

        val location =
            EditText(this)

        location.hint =
            "Location"

        location.setText(
            weather.location
        )

        val temperature =
            EditText(this)

        temperature.hint =
            "Temperature"

        temperature.inputType =
            android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL

        temperature.setText(
            weather.temperature.toString()
        )

        val condition =
            EditText(this)

        condition.hint =
            "Condition"

        condition.setText(
            weather.condition
        )

        val humidity =
            EditText(this)

        humidity.hint =
            "Humidity"

        humidity.inputType =
            android.text.InputType.TYPE_CLASS_NUMBER

        humidity.setText(
            weather.humidity.toString()
        )

        val wind =
            EditText(this)

        wind.hint =
            "Wind Speed"

        wind.inputType =
            android.text.InputType.TYPE_CLASS_NUMBER or
                    android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL

        wind.setText(
            weather.windSpeed.toString()
        )

        container.addView(location)
        container.addView(temperature)
        container.addView(condition)
        container.addView(humidity)
        container.addView(wind)

        AlertDialog.Builder(this)
            .setTitle("Edit Weather")
            .setView(container)
            .setNegativeButton(
                "Cancel",
                null
            )
            .setPositiveButton(
                "Update"
            ) { _, _ ->

                val updatedWeather =
                    SavedWeather(
                        id = weather.id,

                        location =
                            location.text
                                .toString(),

                        temperature =
                            temperature.text
                                .toString()
                                .toDoubleOrNull()
                                ?: weather.temperature,

                        condition =
                            condition.text
                                .toString(),

                        humidity =
                            humidity.text
                                .toString()
                                .toIntOrNull()
                                ?: weather.humidity,

                        windSpeed =
                            wind.text
                                .toString()
                                .toDoubleOrNull()
                                ?: weather.windSpeed
                    )

                databaseHelper.updateWeather(
                    updatedWeather
                )

                loadWeather()

                Toast.makeText(
                    this,
                    "Weather updated.",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    override fun onResume() {

        super.onResume()

        if (::adapter.isInitialized) {
            loadWeather()
        }
    }
}