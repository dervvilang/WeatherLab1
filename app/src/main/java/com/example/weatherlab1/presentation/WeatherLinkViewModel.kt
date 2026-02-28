package com.example.weatherlab1.presentation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.weatherlab1.model.City
import com.example.weatherlab1.model.ForecastPeriod

class WeatherLinkViewModel : ViewModel() {

    data class State(
        val selectedCity: City? = null,
        val selectedPeriod: ForecastPeriod? = null
    )

    sealed class Action {
        data class OpenUrl(val url: String) : Action()
        data class Error(val message: String) : Action()
    }

    var state by mutableStateOf(State())
        private set

    fun onCitySelected(city: City) {
        state = state.copy(selectedCity = city)
    }

    fun onPeriodSelected(period: ForecastPeriod) {
        state = state.copy(selectedPeriod = period)
    }

    fun onOpenClicked(): Action {
        val city = state.selectedCity ?: return Action.Error("Выберите город")
        val period = state.selectedPeriod ?: return Action.Error("Выберите период")

        val url = buildUrl(city, period)
        return Action.OpenUrl(url)
    }

    private fun buildUrl(city: City, period: ForecastPeriod): String {
        return "https://www.gismeteo.ru/weather-${city.gismeteoSlug}/${period.path}"
    }
}