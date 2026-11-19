package com.excuselab.app.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.designsystem.ExcuseLabTheme
import com.excuselab.app.di.AppViewModelProvider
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
    viewModel: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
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
            modifier = Modifier.fillMaxSize().padding(padding).testTag("situations"),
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
            }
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
                val accent = ExcuseLabTheme.accent(category.accentIndex)
                Card(
                    onClick = { onCategoryClick(category) },
                    colors = CardDefaults.cardColors(containerColor = accent.container, contentColor = accent.content),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(category.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(category.description, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
