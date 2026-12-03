package com.excuselab.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlin.math.roundToInt
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.designsystem.ExcuseLabTheme
import com.excuselab.app.di.AppViewModelProvider
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.Category
import com.excuselab.app.domain.model.Tone

@Composable
fun HomeScreen(
    onCategoryClick: (Category) -> Unit,
    onSurprise: (Category, Tone, Int) -> Unit,
    onExcuseClick: (Long) -> Unit,
    onFavoritesClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onCameraClick: () -> Unit,
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val weather by viewModel.weather.collectAsStateWithLifecycle()
    Scaffold(
        topBar = {
            ExcuseLabTopBar(title = "ExcuseLab", onBack = null) {
                IconButton(onClick = onFavoritesClick) {
                    Icon(Icons.Default.Favorite, contentDescription = "Favorites, ${state.favoriteCount} saved")
                }
                IconButton(onClick = onHistoryClick) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = "History")
                }
                IconButton(onClick = onSettingsClick) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .testTag("situations"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Choose a situation and generate a funny excuse.", style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = { onSurprise(viewModel.surpriseCategory(), state.tone, state.absurdity) },
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Surprise me") }
                OutlinedButton(onClick = onCameraClick, modifier = Modifier.fillMaxWidth()) { Text("Camera") }
            }
            item { WeatherCard(weather, onRetry = viewModel::refreshWeather) }
            state.latest?.let { latest ->
                item {
                    OutlinedCard(onClick = { onExcuseClick(latest.id) }, modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text("Your latest excuse", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(8.dp))
                            Text(latest.text, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            item { Text("Pick your situation", style = MaterialTheme.typography.titleLarge) }
            items(state.categories, key = { it.id }) { category ->
                SituationCard(
                    category = category,
                    onClick = { onCategoryClick(category) },
                )
            }
        }
    }
}


@Composable
fun WeatherCard(
    state: WeatherState,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedCard(modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("Weather in Astana", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            when (state) {
                WeatherState.Loading -> {
                    Text("Loading weather…")
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
                is WeatherState.Ready -> {
                    Text("${state.celsius.roundToInt()}°C", style = MaterialTheme.typography.headlineMedium)
                    Text(
                        if (state.celsius <= 0) "Freezing outside, a classic reason to be late."
                        else "Nice weather, so the excuse has to be creative.",
                    )
                }
                WeatherState.Empty -> Text("No current weather data is available.")
                WeatherState.Error -> {
                    Text("Could not load the weather.")
                    TextButton(onClick = onRetry) { Text("Retry") }
                }
            }
        }
    }
}

@Composable
fun SituationCard(
    category: Category,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = ExcuseLabTheme.accent(category.accentIndex)

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colors.container,
            contentColor = colors.content,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = category.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = category.description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun WeatherCardPreview() {
    ExcuseLabTheme {
        WeatherCard(state = WeatherState.Ready(-3.4), onRetry = {})
    }
}

@Preview(showBackground = true)
@Composable
fun SituationCardPreview() {
    ExcuseLabTheme {
        SituationCard(category = Categories.all[0], onClick = {})
    }
}
