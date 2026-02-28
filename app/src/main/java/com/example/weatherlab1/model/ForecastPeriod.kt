package com.example.weatherlab1.model

enum class ForecastPeriod(val title: String, val path: String) {
    TODAY("Сегодня", ""),
    TOMORROW("Завтра", "tomorrow/"),
    THREE_DAYS("3 дня", "3-days/"),
    TEN_DAYS("10 дней", "10-days/"),
    TWO_WEEKS("2 недели", "2-weeks/"),
    MONTH("Месяц", "month/")
}