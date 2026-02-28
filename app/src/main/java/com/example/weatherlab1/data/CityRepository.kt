package com.example.weatherlab1.data

import com.example.weatherlab1.model.City

object CityRepository {
    val cities: List<City> = listOf(
        City("Москва", "moscow-4368"),
        City("Санкт-Петербург", "saint-petersburg-4079"),
        City("Нижний Новгород", "nizhny-novgorod-4355"),
        City("Ростов-на-Дон", "rostov-na-donu-5110"),
        City("Белгород", "belgorod-5039"),
        City("Калининград", "kaliningrad-4225")
    )
}