package com.excuselab.app.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.BuildConfig
import com.excuselab.app.core.components.ConfirmDialog
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.di.AppViewModelProvider
import com.excuselab.app.domain.model.ThemeMode

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    var confirmClear by rememberSaveable { mutableStateOf(false) }
    Scaffold(topBar = { ExcuseLabTopBar(title = "Settings", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text("Appearance", style = MaterialTheme.typography.titleLarge)
            Column(Modifier.selectableGroup()) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .selectable(selected = mode == themeMode, role = Role.RadioButton, onClick = { viewModel.setThemeMode(mode) })
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == themeMode, onClick = null)
                        Text(mode.label, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }
            HorizontalDivider()
            Text("Your data", style = MaterialTheme.typography.titleLarge)
            Text("Excuses and preferences are saved on this device.")
            OutlinedButton(onClick = { confirmClear = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Clear all saved data", color = MaterialTheme.colorScheme.error)
            }
            HorizontalDivider()
            Text("About", style = MaterialTheme.typography.titleLarge)
            Text("ExcuseLab generates funny excuses using offline templates.")
            Text("Version ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodySmall)
        }
    }
    if (confirmClear) {
        ConfirmDialog(
            title = "Clear all data?",
            message = "Delete history, favorites and preferences? This cannot be undone.",
            confirmLabel = "Delete everything",
            onConfirm = { confirmClear = false; viewModel.clearAllData() },
            onDismiss = { confirmClear = false },
        )
    }
}
