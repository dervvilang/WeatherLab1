package com.example.weatherlab1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.weatherlab1.ui.WeatherLinkScreen
import com.example.weatherlab1.ui.theme.WeatherLab1Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            WeatherLab1Theme {
                WeatherLinkScreen()
            }
        }
    }
}