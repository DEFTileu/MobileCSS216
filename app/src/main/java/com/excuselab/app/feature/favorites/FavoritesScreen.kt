package com.excuselab.app.feature.favorites

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.core.components.EmptyState
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.components.ExcuseListItem
import com.excuselab.app.core.util.ExcuseActions
import com.excuselab.app.di.AppViewModelProvider
import kotlinx.coroutines.launch

@Composable
fun FavoritesScreen(
    onBack: () -> Unit,
    onOpenExcuse: (Long) -> Unit,
    onStartGenerating: () -> Unit,
    viewModel: FavoritesViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()
    var menuOpen by rememberSaveable { mutableStateOf(false) }
    val resolver = context.applicationContext.contentResolver
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri == null) viewModel.cancelExport() else viewModel.export { resolver.openOutputStream(uri, "wt") }
    }
    LaunchedEffect(viewModel) { viewModel.messages.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        topBar = {
            ExcuseLabTopBar(title = "Favorites", onBack = onBack) {
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "More options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Export favorites") },
                            enabled = !state.isLoading && state.favorites.isNotEmpty() && !isExporting,
                            onClick = {
                                menuOpen = false
                                if (viewModel.startExport()) {
                                    try {
                                        exportLauncher.launch("excuselab-favorites.txt")
                                    } catch (e: ActivityNotFoundException) {
                                        viewModel.cancelExport()
                                        scope.launch { snackbar.showSnackbar("Couldn't export favorites") }
                                    }
                                }
                            },
                        )
                    }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        when {
            state.isLoading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            state.favorites.isEmpty() -> EmptyState(
                title = "No favorites yet",
                message = "Save an excuse to find it here later.",
                actionLabel = "Make an excuse",
                onAction = onStartGenerating,
                modifier = Modifier.padding(padding).fillMaxSize(),
            )
            else -> LazyColumn(
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = padding.calculateTopPadding() + 8.dp, bottom = padding.calculateBottomPadding() + 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(state.favorites, key = { it.id }) { excuse ->
                    ExcuseListItem(
                        excuse = excuse,
                        onOpen = { onOpenExcuse(excuse.id) },
                        onCopy = {
                            ExcuseActions.copy(context, excuse.text)
                            scope.launch { snackbar.showSnackbar("Copied to clipboard") }
                        },
                        onShare = { ExcuseActions.share(context, excuse.text) },
                        onRemove = {
                            viewModel.remove(excuse.id)
                            scope.launch {
                                snackbar.currentSnackbarData?.dismiss()
                                val result = snackbar.showSnackbar(
                                    message = "Removed from favorites",
                                    actionLabel = "Undo",
                                    duration = SnackbarDuration.Long,
                                )
                                if (result == SnackbarResult.ActionPerformed) viewModel.undoRemove(excuse)
                            }
                        },
                        modifier = Modifier,
                    )
                }
            }
        }
    }
}
