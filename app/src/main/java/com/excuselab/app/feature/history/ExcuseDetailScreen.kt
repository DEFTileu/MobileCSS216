package com.excuselab.app.feature.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.core.components.EmptyState
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.util.ExcuseActions
import com.excuselab.app.di.AppViewModelProvider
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
    Scaffold(topBar = { ExcuseLabTopBar(title = "Excuse", onBack = onBack) }) { padding ->
        when (val current = state) {
            ExcuseDetailUiState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            ExcuseDetailUiState.NotFound -> EmptyState(
                emoji = "",
                title = "Excuse not found",
                message = "This excuse has been removed.",
                modifier = Modifier.fillMaxSize().padding(padding),
            )
            is ExcuseDetailUiState.Loaded -> DetailContent(
                excuse = current.excuse,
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
    onToggleFavorite: () -> Unit,
    onOpenCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val category = Categories.byId(excuse.categoryId)
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(category.title, style = MaterialTheme.typography.titleLarge)
        Text("${excuse.tone.label} · Level ${excuse.absurdity}")
        OutlinedCard(Modifier.fillMaxWidth()) {
            Text(excuse.text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(16.dp))
        }
        Text(ExcuseActions.relativeTime(excuse.createdAt), style = MaterialTheme.typography.bodySmall)
        OutlinedButton(onClick = onToggleFavorite, modifier = Modifier.fillMaxWidth()) {
            Text(if (excuse.isFavorite) "Remove from favorites" else "Save to favorites")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = {
                    ExcuseActions.copy(context, excuse.text)
                    scope.launch { snackbar.showSnackbar("Copied to clipboard") }
                },
                modifier = Modifier.weight(1f),
            ) { Text("Copy") }
            OutlinedButton(onClick = { ExcuseActions.share(context, excuse.text) }, modifier = Modifier.weight(1f)) {
                Text("Share")
            }
        }
        Button(onClick = { onOpenCategory(category.id) }, modifier = Modifier.fillMaxWidth()) {
            Text("New excuse for this")
        }
        SnackbarHost(snackbar)
    }
}
