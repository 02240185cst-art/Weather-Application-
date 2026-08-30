package com.example.weatherapplication

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.example.weatherapplication.databinding.ActivityMainBinding
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.firebase.auth.FirebaseAuth
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.Locale

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var fusedLocationClient:
            FusedLocationProviderClient

    private lateinit var databaseHelper:
            WeatherDatabaseHelper

    private lateinit var auth:
            FirebaseAuth

    private var currentLocation = "Unknown"

    private var currentTemperature = 0.0

    private var currentCondition = "Unknown"

    private var currentHumidity = 0

    private var currentWindSpeed = 0.0

    private var temperatureUnit = "C"

    private val preferences by lazy {

        getSharedPreferences(
            "weather_preferences",
            MODE_PRIVATE
        )
    }

    private val retrofit =
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .addConverterFactory(
                GsonConverterFactory.create()
            )
            .build()

    private val weatherApi =
        retrofit.create(
            WeatherApiService::class.java
        )

    override fun onCreate(
        savedInstanceState: Bundle?
    ) {

        super.onCreate(savedInstanceState)

        binding =
            ActivityMainBinding.inflate(
                layoutInflater
            )

        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        databaseHelper =
            WeatherDatabaseHelper(this)

        fusedLocationClient =
            LocationServices
                .getFusedLocationProviderClient(this)

        temperatureUnit =
            preferences.getString(
                "temperature_unit",
                "C"
            ) ?: "C"

        updateUnitButton()

        setupButtons()

        requestLocation()
    }

    private fun setupButtons() {

        binding.btnRefresh.setOnClickListener {

            requestLocation()
        }

        binding.btnSave.setOnClickListener {

            saveWeather()
        }

        binding.btnShare.setOnClickListener {

            shareWeather()
        }

        binding.btnSaved.setOnClickListener {

            startActivity(
                Intent(
                    this,
                    SavedWeatherActivity::class.java
                )
            )
        }

        binding.btnUnit.setOnClickListener {

            toggleTemperatureUnit()
        }

        binding.btnLogout.setOnClickListener {

            logout()
        }
    }

    private fun requestLocation() {

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST
            )

            return
        }

        showLoading()

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->

                if (location != null) {

                    getLocationName(
                        location.latitude,
                        location.longitude
                    )

                    getWeather(
                        location.latitude,
                        location.longitude
                    )

                } else {

                    showError(
                        "Unable to get current location."
                    )
                }
            }
            .addOnFailureListener {

                showError(
                    "Location service failed."
                )
            }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {

        super.onRequestPermissionsResult(
            requestCode,
            permissions,
            grantResults
        )

        if (
            requestCode ==
            LOCATION_PERMISSION_REQUEST
        ) {

            if (
                grantResults.isNotEmpty() &&
                grantResults[0] ==
                PackageManager.PERMISSION_GRANTED
            ) {

                requestLocation()

            } else {

                showError(
                    "Location permission is required to display weather."
                )
            }
        }
    }

    private fun getLocationName(
        latitude: Double,
        longitude: Double
    ) {

        try {

            val geocoder =
                Geocoder(
                    this,
                    Locale.getDefault()
                )

            val addresses =
                geocoder.getFromLocation(
                    latitude,
                    longitude,
                    1
                )

            currentLocation =
                addresses
                    ?.firstOrNull()
                    ?.locality
                    ?: addresses
                        ?.firstOrNull()
                        ?.adminArea
                        ?: "Unknown Location"

            binding.tvLocation.text =
                "📍 $currentLocation"

        } catch (e: Exception) {

            currentLocation =
                "Unknown Location"

            binding.tvLocation.text =
                "📍 Unknown Location"
        }
    }

    private fun getWeather(
        latitude: Double,
        longitude: Double
    ) {

        weatherApi
            .getCurrentWeather(
                latitude,
                longitude
            )
            .enqueue(
                object :
                    Callback<WeatherResponse> {

                    override fun onResponse(
                        call: Call<WeatherResponse>,
                        response:
                        Response<WeatherResponse>
                    ) {

                        if (!response.isSuccessful) {

                            showError(
                                "Weather service failed."
                            )

                            return
                        }

                        val data =
                            response.body()

                        if (data == null) {

                            showError(
                                "No weather data received."
                            )

                            return
                        }

                        currentTemperature =
                            data.current.temperature_2m

                        currentHumidity =
                            data.current
                                .relative_humidity_2m

                        currentWindSpeed =
                            data.current
                                .wind_speed_10m

                        currentCondition =
                            getWeatherCondition(
                                data.current.weather_code
                            )

                        displayWeather()

                        hideLoading()
                    }

                    override fun onFailure(
                        call: Call<WeatherResponse>,
                        t: Throwable
                    ) {

                        showError(
                            "Unable to connect. Check your Internet connection."
                        )
                    }
                }
            )
    }

    private fun displayWeather() {

        val displayTemperature =
            if (temperatureUnit == "F") {

                celsiusToFahrenheit(
                    currentTemperature
                )

            } else {

                currentTemperature
            }

        val symbol =
            if (temperatureUnit == "F") {
                "°F"
            } else {
                "°C"
            }

        binding.tvTemperature.text =
            String.format(
                Locale.getDefault(),
                "%.1f%s",
                displayTemperature,
                symbol
            )

        binding.tvCondition.text =
            currentCondition

        binding.tvHumidity.text =
            "Humidity: $currentHumidity%"

        binding.tvWind.text =
            String.format(
                Locale.getDefault(),
                "Wind Speed: %.1f km/h",
                currentWindSpeed
            )
    }

    private fun getWeatherCondition(
        code: Int
    ): String {

        return when (code) {

            0 ->
                "Clear Sky"

            1, 2, 3 ->
                "Partly Cloudy"

            45, 48 ->
                "Foggy"

            51, 53, 55 ->
                "Drizzle"

            61, 63, 65 ->
                "Rain"

            71, 73, 75 ->
                "Snow"

            80, 81, 82 ->
                "Rain Showers"

            95 ->
                "Thunderstorm"

            96, 99 ->
                "Thunderstorm with Hail"

            else ->
                "Unknown"
        }
    }

    private fun saveWeather() {

        if (currentLocation == "Unknown") {

            Toast.makeText(
                this,
                "Weather information is not available.",
                Toast.LENGTH_SHORT
            ).show()

            return
        }

        val weather =
            SavedWeather(
                id = 0,
                location = currentLocation,
                temperature = currentTemperature,
                condition = currentCondition,
                humidity = currentHumidity,
                windSpeed = currentWindSpeed
            )

        val result =
            databaseHelper.insertWeather(
                weather
            )

        if (result != -1L) {

            Toast.makeText(
                this,
                "Weather saved successfully.",
                Toast.LENGTH_SHORT
            ).show()

        } else {

            Toast.makeText(
                this,
                "Failed to save weather.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun shareWeather() {

        val symbol =
            if (temperatureUnit == "F")
                "°F"
            else
                "°C"

        val temperature =
            if (temperatureUnit == "F") {

                celsiusToFahrenheit(
                    currentTemperature
                )

            } else {

                currentTemperature
            }

        val message = """
            Weather Application

            Location: $currentLocation
            Temperature: ${
            String.format(
                Locale.getDefault(),
                "%.1f",
                temperature
            )
        }$symbol

            Condition: $currentCondition
            Humidity: $currentHumidity%
            Wind Speed: ${
            String.format(
                Locale.getDefault(),
                "%.1f",
                currentWindSpeed
            )
        } km/h
        """.trimIndent()

        val intent =
            Intent(Intent.ACTION_SEND).apply {

                type = "text/plain"

                putExtra(
                    Intent.EXTRA_TEXT,
                    message
                )
            }

        startActivity(
            Intent.createChooser(
                intent,
                "Share Weather"
            )
        )
    }

    private fun toggleTemperatureUnit() {

        temperatureUnit =
            if (temperatureUnit == "C") {
                "F"
            } else {
                "C"
            }

        preferences
            .edit()
            .putString(
                "temperature_unit",
                temperatureUnit
            )
            .apply()

        updateUnitButton()

        displayWeather()
    }

    private fun updateUnitButton() {

        binding.btnUnit.text =
            if (temperatureUnit == "C") {
                "Temperature: °C"
            } else {
                "Temperature: °F"
            }
    }

    private fun celsiusToFahrenheit(
        celsius: Double
    ): Double {

        return (celsius * 9 / 5) + 32
    }

    private fun showLoading() {

        binding.progressBar.visibility =
            View.VISIBLE

        binding.tvError.visibility =
            View.GONE
    }

    private fun hideLoading() {

        binding.progressBar.visibility =
            View.GONE
    }

    private fun showError(
        message: String
    ) {

        binding.progressBar.visibility =
            View.GONE

        binding.tvError.visibility =
            View.VISIBLE

        binding.tvError.text =
            message
    }

    private fun logout() {

        auth.signOut()

        startActivity(
            Intent(
                this,
                LoginActivity::class.java
            )
        )

        finish()
    }

    companion object {

        private const val
                LOCATION_PERMISSION_REQUEST = 100
    }
}