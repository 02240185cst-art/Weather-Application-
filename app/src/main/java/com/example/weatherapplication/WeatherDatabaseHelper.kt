package com.example.weatherapplication

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class WeatherDatabaseHelper(
    context: Context
) : SQLiteOpenHelper(
    context,
    DATABASE_NAME,
    null,
    DATABASE_VERSION
) {

    override fun onCreate(db: SQLiteDatabase) {

        db.execSQL(
            """
            CREATE TABLE weather (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                location TEXT NOT NULL,
                temperature REAL,
                condition TEXT,
                humidity INTEGER,
                windSpeed REAL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        db.execSQL(
            "DROP TABLE IF EXISTS weather"
        )

        onCreate(db)
    }

    fun insertWeather(
        weather: SavedWeather
    ): Long {

        val values = ContentValues()

        values.put(
            "location",
            weather.location
        )

        values.put(
            "temperature",
            weather.temperature
        )

        values.put(
            "condition",
            weather.condition
        )

        values.put(
            "humidity",
            weather.humidity
        )

        values.put(
            "windSpeed",
            weather.windSpeed
        )

        return writableDatabase.insert(
            "weather",
            null,
            values
        )
    }

    fun getAllWeather(): MutableList<SavedWeather> {

        val list = mutableListOf<SavedWeather>()

        val cursor =
            readableDatabase.rawQuery(
                "SELECT * FROM weather ORDER BY id DESC",
                null
            )

        cursor.use {

            while (it.moveToNext()) {

                list.add(
                    SavedWeather(
                        id = it.getInt(
                            it.getColumnIndexOrThrow("id")
                        ),

                        location = it.getString(
                            it.getColumnIndexOrThrow("location")
                        ),

                        temperature = it.getDouble(
                            it.getColumnIndexOrThrow("temperature")
                        ),

                        condition = it.getString(
                            it.getColumnIndexOrThrow("condition")
                        ),

                        humidity = it.getInt(
                            it.getColumnIndexOrThrow("humidity")
                        ),

                        windSpeed = it.getDouble(
                            it.getColumnIndexOrThrow("windSpeed")
                        )
                    )
                )
            }
        }

        return list
    }

    fun updateWeather(
        weather: SavedWeather
    ) {

        val values = ContentValues()

        values.put(
            "location",
            weather.location
        )

        values.put(
            "temperature",
            weather.temperature
        )

        values.put(
            "condition",
            weather.condition
        )

        values.put(
            "humidity",
            weather.humidity
        )

        values.put(
            "windSpeed",
            weather.windSpeed
        )

        writableDatabase.update(
            "weather",
            values,
            "id = ?",
            arrayOf(weather.id.toString())
        )
    }

    fun deleteWeather(id: Int) {

        writableDatabase.delete(
            "weather",
            "id = ?",
            arrayOf(id.toString())
        )
    }

    companion object {

        private const val DATABASE_NAME =
            "weather.db"

        private const val DATABASE_VERSION = 1
    }
}