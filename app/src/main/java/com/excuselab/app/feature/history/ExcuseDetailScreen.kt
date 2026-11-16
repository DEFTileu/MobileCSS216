package com.excuselab.app.feature.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.core.components.AbsurdityMeter
import com.excuselab.app.core.components.CategoryBadge
import com.excuselab.app.core.components.EmptyState
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.components.PrimaryActionButton
import com.excuselab.app.core.components.TonalActionButton
import com.excuselab.app.core.designsystem.ExcuseLabTheme
import com.excuselab.app.core.util.ExcuseActions
import com.excuselab.app.di.AppViewModelProvider
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.ExcuseRecord
import kotlinx.coroutines.launch

@Composable
fun ExcuseDetailScreen(
    onBack: () -> Unit,
    onOpenCategory: (String) -> Unit,
    viewModel: ExcuseDetailViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    Scaffold(
        topBar = { ExcuseLabTopBar(title = "Excuse", onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when (val current = state) {
            ExcuseDetailUiState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            ExcuseDetailUiState.NotFound -> EmptyState(
                emoji = "🫥",
                title = "This excuse vanished",
                message = "It was removed from history and favorites. Fitting, honestly.",
                modifier = Modifier.padding(padding).fillMaxSize(),
            )
            is ExcuseDetailUiState.Loaded -> DetailContent(
                excuse = current.excuse,
                snackbar = snackbar,
                onToggleFavorite = viewModel::toggleFavorite,
                onOpenCategory = onOpenCategory,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

@Composable
private fun DetailContent(
    excuse: ExcuseRecord,
    snackbar: SnackbarHostState,
    onToggleFavorite: () -> Unit,
    onOpenCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val category = Categories.byId(excuse.categoryId)
    val accent = ExcuseLabTheme.accent(category.accentIndex)

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Card(
            shape = MaterialTheme.shapes.extraLarge,
            colors = CardDefaults.cardColors(containerColor = accent.container, contentColor = accent.content),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CategoryBadge(category, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(category.title, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.height(20.dp))
                Text(excuse.text, style = MaterialTheme.typography.headlineSmall)
            }
        }

        Spacer(Modifier.height(16.dp))
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                MetaRow("Tone", excuse.tone.label)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                MetaRow("Absurdity", "Level ${excuse.absurdity} · ${Absurdity.label(excuse.absurdity)}") {
                    AbsurdityMeter(excuse.absurdity)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                MetaRow("Created", ExcuseActions.relativeTime(excuse.createdAt))
            }
        }

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TonalActionButton(
                text = if (excuse.isFavorite) "Saved" else "Save",
                emoji = if (excuse.isFavorite) "💖" else "🤍",
                onClick = onToggleFavorite,
                modifier = Modifier.weight(1f),
            )
            TonalActionButton(
                text = "Copy",
                emoji = "📋",
                onClick = {
                    ExcuseActions.copy(context, excuse.text)
                    scope.launch { snackbar.showSnackbar("Copied to clipboard") }
                },
                modifier = Modifier.weight(1f),
            )
            TonalActionButton(
                text = "Share",
                emoji = "📤",
                onClick = { ExcuseActions.share(context, excuse.text) },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(Modifier.height(12.dp))
        PrimaryActionButton(
            text = "New excuse for this",
            emoji = "🧪",
            onClick = { onOpenCategory(category.id) },
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun MetaRow(label: String, value: String, trailing: @Composable () -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyLarge)
        }
        trailing()
    }
}
