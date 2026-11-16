package com.excuselab.app.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.R
import com.excuselab.app.core.components.AbsurdityMeter
import com.excuselab.app.core.components.CategoryBadge
import com.excuselab.app.core.components.CategoryCard
import com.excuselab.app.core.components.PrimaryActionButton
import com.excuselab.app.di.AppViewModelProvider
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.Category
import com.excuselab.app.domain.model.ExcuseRecord
import com.excuselab.app.domain.model.Tone
import androidx.compose.ui.res.stringResource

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
    Scaffold { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 150.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = padding.calculateTopPadding() + 8.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            fullWidth {
                HomeHeader(
                    favoriteCount = state.favoriteCount,
                    onFavoritesClick = onFavoritesClick,
                    onHistoryClick = onHistoryClick,
                    onSettingsClick = onSettingsClick,
                )
            }
            fullWidth {
                HeroCard(
                    tone = state.tone,
                    absurdity = state.absurdity,
                    onSurprise = { onSurprise(viewModel.surpriseCategory(), state.tone, state.absurdity) },
                )
            }
            state.latest?.let { latest ->
                fullWidth { LatestExcuseCard(latest, onClick = { onExcuseClick(latest.id) }) }
            }
            fullWidth {
                Text(
                    "Pick your situation",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(top = 12.dp).semantics { heading() },
                )
            }
            items(state.categories, key = { it.id }) { category ->
                CategoryCard(category, onClick = { onCategoryClick(category) })
            }
        }
    }
}

private fun androidx.compose.foundation.lazy.grid.LazyGridScope.fullWidth(content: @Composable () -> Unit) {
    item(span = { GridItemSpan(maxLineSpan) }) { content() }
}

@Composable
private fun HomeHeader(
    favoriteCount: Int,
    onFavoritesClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text("🧪", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.width(8.dp))
        Text(
            stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        IconButton(onClick = onFavoritesClick) {
            BadgedBox(badge = { if (favoriteCount > 0) Badge { Text(favoriteCount.toString()) } }) {
                Icon(Icons.Filled.Favorite, contentDescription = "Favorites, $favoriteCount saved")
            }
        }
        IconButton(onClick = onHistoryClick) {
            Icon(Icons.AutoMirrored.Filled.List, contentDescription = "History")
        }
        IconButton(onClick = onSettingsClick) {
            Icon(Icons.Filled.Settings, contentDescription = "Settings")
        }
    }
}

@Composable
private fun HeroCard(tone: Tone, absurdity: Int, onSurprise: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(24.dp)) {
            Text(
                "Messed up?\nWe have science.",
                style = MaterialTheme.typography.headlineLarge,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.75f),
            )
            Spacer(Modifier.height(20.dp))
            PrimaryActionButton(
                text = "Surprise me",
                emoji = "🎲",
                onClick = onSurprise,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Random situation · ${tone.label} · ${Absurdity.label(absurdity)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.7f),
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }
}

@Composable
private fun LatestExcuseCard(excuse: ExcuseRecord, onClick: () -> Unit) {
    val category = Categories.byId(excuse.categoryId)
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            CategoryBadge(category, size = 44.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "Your latest excuse",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    AbsurdityMeter(excuse.absurdity, dotSize = 6.dp)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    excuse.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
