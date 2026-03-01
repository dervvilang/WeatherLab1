package com.example.weatherlab1.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.weatherlab1.OpenBrowserResult
import com.example.weatherlab1.CityRepository
import com.example.weatherlab1.model.ForecastPeriod
import com.example.weatherlab1.openInBrowser
import com.example.weatherlab1.WeatherLinkViewModel
import kotlinx.coroutines.launch

@Composable
fun WeatherLinkScreen(
    vm: WeatherLinkViewModel = viewModel()
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val cities = CityRepository.cities
    val periods = remember { ForecastPeriod.values().toList() }

    var cityExpanded by remember { mutableStateOf(false) }
    var periodExpanded by remember { mutableStateOf(false) }

    val state = vm.state

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Прогноз погоды",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Выберите город и период, а после нажмите кнопку \"Открыть в браузере\".",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Город",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { cityExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = state.selectedCity?.title ?: "Выберите город")
                            }

                            DropdownMenu(
                                expanded = cityExpanded,
                                onDismissRequest = { cityExpanded = false }) {
                                cities.forEach { city ->
                                    DropdownMenuItem(
                                        text = { Text(city.title) },
                                        onClick = {
                                            vm.onCitySelected(city)
                                            cityExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Период",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = { periodExpanded = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(text = state.selectedPeriod?.title ?: "Выберите период")
                            }

                            DropdownMenu(
                                expanded = periodExpanded,
                                onDismissRequest = { periodExpanded = false }
                            ) {
                                periods.forEach { p ->
                                    DropdownMenuItem(
                                        text = { Text(p.title) },
                                        onClick = {
                                            vm.onPeriodSelected(p)
                                            periodExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            when (val action = vm.onOpenClicked()) {
                                is WeatherLinkViewModel.Action.Error -> {
                                    scope.launch { snackbarHostState.showSnackbar(action.message) }
                                }

                                is WeatherLinkViewModel.Action.OpenUrl -> {
                                    when (val result = openInBrowser(context, action.url)) {
                                        OpenBrowserResult.Opened -> {}

                                        is OpenBrowserResult.CopiedToClipboard -> {
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    "Не найдено приложение для открытия ссылки. Ссылка скопирована в буфер обмена."
                                                )
                                            }
                                        }

                                        is OpenBrowserResult.Failed -> {
                                            scope.launch { snackbarHostState.showSnackbar(result.message) }
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Открыть в браузере") }
                }
            }
        }
    }
}