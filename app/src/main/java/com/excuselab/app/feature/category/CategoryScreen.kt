package com.excuselab.app.feature.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.designsystem.ExcuseLabTheme
import com.excuselab.app.di.AppViewModelProvider
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Tone
import kotlin.math.roundToInt

@Composable
fun CategoryScreen(
    onBack: () -> Unit,
    onGenerate: (route: String) -> Unit,
    viewModel: CategoryViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(topBar = { ExcuseLabTopBar(title = state.category.title, onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(state.category.description, style = MaterialTheme.typography.bodyLarge)
            Text("Pick a tone", style = MaterialTheme.typography.titleMedium)
            Column(Modifier.selectableGroup()) {
                Tone.entries.forEach { tone ->
                    ToneOption(
                        tone = tone,
                        selected = state.tone == tone,
                        onClick = { viewModel.setTone(tone) },
                    )
                }
            }
            Text("How absurd?", style = MaterialTheme.typography.titleMedium)
            Text("Level ${state.absurdity}: ${Absurdity.label(state.absurdity)}")
            Slider(
                value = state.absurdity.toFloat(),
                onValueChange = { viewModel.setAbsurdity(it.roundToInt()) },
                valueRange = Absurdity.MIN.toFloat()..Absurdity.MAX.toFloat(),
                steps = Absurdity.MAX - Absurdity.MIN - 1,
                modifier = Modifier.semantics { contentDescription = "Absurdity level" },
            )
            Button(onClick = { onGenerate(viewModel.generateRoute()) }, modifier = Modifier.fillMaxWidth()) {
                Text("Generate Excuse")
            }
        }
    }
}


@Composable
fun ToneOption(
    tone: Tone,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // The whole row is clickable. The radio button shares the row's action.
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Column(modifier = Modifier.padding(start = 12.dp)) {
            Text(text = tone.label, style = MaterialTheme.typography.bodyLarge)
            Text(text = tone.blurb, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ToneOptionPreview() {
    ExcuseLabTheme {
        ToneOption(tone = Tone.CASUAL, selected = true, onClick = {})
    }
}
