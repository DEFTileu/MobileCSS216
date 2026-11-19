package com.excuselab.app.feature.generator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.util.ExcuseActions
import com.excuselab.app.di.AppViewModelProvider
import com.excuselab.app.domain.model.Absurdity
import kotlinx.coroutines.launch

@Composable
fun GeneratorScreen(
    onBack: () -> Unit,
    viewModel: GeneratorViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val excuse = state.excuse
    val canSave = excuse != null && excuse.id > 0 && !state.isGenerating && state.errorMessage == null

    Scaffold(
        topBar = { ExcuseLabTopBar(title = state.category.title, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(state.tone.label, style = MaterialTheme.typography.titleMedium)
            Text("Level ${state.absurdity}: ${Absurdity.label(state.absurdity)}")
            if (state.escalations > 0) Text("Extra twists: ${state.escalations}")
            OutlinedCard(Modifier.fillMaxWidth()) {
                Text(
                    text = excuse?.text ?: "Generating an excuse…",
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            if (state.isGenerating) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Text("Saving to history…", style = MaterialTheme.typography.bodySmall)
            }
            state.errorMessage?.let { error ->
                Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                Button(onClick = viewModel::generateAgain, modifier = Modifier.fillMaxWidth()) { Text("Try again") }
            }
            Button(onClick = viewModel::generateAgain, enabled = !state.isGenerating, modifier = Modifier.fillMaxWidth()) {
                Text("Again")
            }
            OutlinedButton(onClick = viewModel::makeItWorse, enabled = !state.isGenerating, modifier = Modifier.fillMaxWidth()) {
                Text("Make it worse")
            }
            OutlinedButton(onClick = viewModel::toggleFavorite, enabled = canSave, modifier = Modifier.fillMaxWidth()) {
                Text(if (excuse?.isFavorite == true) "Remove from favorites" else "Save to favorites")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(
                    onClick = {
                        excuse?.let {
                            ExcuseActions.copy(context, it.text)
                            scope.launch { snackbar.showSnackbar("Copied to clipboard") }
                        }
                    },
                    enabled = excuse != null,
                    modifier = Modifier.weight(1f),
                ) { Text("Copy") }
                OutlinedButton(
                    onClick = { excuse?.let { ExcuseActions.share(context, it.text) } },
                    enabled = excuse != null,
                    modifier = Modifier.weight(1f),
                ) { Text("Share") }
            }
        }
    }
}
