package com.excuselab.app.feature.category

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.core.components.AbsurdityMeter
import com.excuselab.app.core.components.CategoryBadge
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.components.PrimaryActionButton
import com.excuselab.app.core.designsystem.ExcuseLabTheme
import com.excuselab.app.di.AppViewModelProvider
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Tone

@Composable
fun CategoryScreen(
    onBack: () -> Unit,
    onGenerate: (route: String) -> Unit,
    viewModel: CategoryViewModel = viewModel(factory = AppViewModelProvider.Factory),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val accent = ExcuseLabTheme.accent(state.category.accentIndex)

    Scaffold(
        topBar = { ExcuseLabTopBar(title = "", onBack = onBack) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                PrimaryActionButton(
                    text = "Generate Excuse",
                    emoji = "⚗️",
                    onClick = { onGenerate(viewModel.generateRoute()) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
        ) {
            Card(
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = accent.container, contentColor = accent.content),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(24.dp)) {
                    CategoryBadge(state.category, size = 64.dp)
                    Spacer(Modifier.height(16.dp))
                    Text(
                        state.category.title,
                        style = MaterialTheme.typography.headlineLarge,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(state.category.description, style = MaterialTheme.typography.bodyLarge)
                }
            }

            SectionTitle("Pick a tone")
            ToneSelector(selected = state.tone, onSelect = viewModel::setTone)

            SectionTitle("How absurd?")
            AbsurdityPicker(level = state.absurdity, onChange = viewModel::setAbsurdity)
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier
            .padding(top = 28.dp, bottom = 12.dp)
            .semantics { heading() },
    )
}

private val toneEmoji = mapOf(
    Tone.PROFESSIONAL to "👔",
    Tone.CASUAL to "😎",
    Tone.DRAMATIC to "🎭",
    Tone.RIDICULOUS to "🤡",
)

@Composable
private fun ToneSelector(selected: Tone, onSelect: (Tone) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.selectableGroup()) {
        Tone.entries.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { tone ->
                    ToneOption(tone, tone == selected, { onSelect(tone) }, Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ToneOption(tone: Tone, selected: Boolean, onClick: () -> Unit, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(if (selected) colors.primary else colors.surfaceContainerLow, label = "toneBg")
    val content by animateColorAsState(if (selected) colors.onPrimary else colors.onSurface, label = "toneFg")
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content,
        border = if (selected) null else BorderStroke(1.dp, colors.outlineVariant),
        modifier = modifier
            .heightIn(min = 96.dp)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
    ) {
        Column(Modifier.padding(14.dp)) {
            Text(toneEmoji[tone].orEmpty(), style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(6.dp))
            Text(tone.label, style = MaterialTheme.typography.titleSmall)
            Text(tone.blurb, style = MaterialTheme.typography.bodySmall, color = content.copy(alpha = 0.8f))
        }
    }
}

private val absurdityEmoji = listOf("🙂", "🤨", "😵‍💫", "🦆", "🛸")

@Composable
private fun AbsurdityPicker(level: Int, onChange: (Int) -> Unit) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(absurdityEmoji[level - 1], style = MaterialTheme.typography.headlineMedium)
                Column(Modifier.weight(1f).padding(start = 12.dp)) {
                    Text("Level $level", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(Absurdity.label(level), style = MaterialTheme.typography.titleMedium)
                }
                AbsurdityMeter(level)
            }
            Slider(
                value = level.toFloat(),
                onValueChange = { onChange(Math.round(it)) },
                valueRange = Absurdity.MIN.toFloat()..Absurdity.MAX.toFloat(),
                steps = Absurdity.MAX - Absurdity.MIN - 1,
                modifier = Modifier
                    .padding(top = 8.dp)
                    .semantics { stateDescription = "Level $level, ${Absurdity.label(level)}" },
            )
        }
    }
}
