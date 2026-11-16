package com.excuselab.app.feature.generator

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.excuselab.app.core.components.AbsurdityMeter
import com.excuselab.app.core.components.CategoryBadge
import com.excuselab.app.core.components.ExcuseLabTopBar
import com.excuselab.app.core.components.PrimaryActionButton
import com.excuselab.app.core.components.TonalActionButton
import com.excuselab.app.core.components.pressScale
import com.excuselab.app.core.designsystem.ExcuseLabTheme
import com.excuselab.app.core.util.ExcuseActions
import com.excuselab.app.di.AppViewModelProvider
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.ExcuseRecord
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
    fun notify(message: String) {
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(message)
        }
    }

    // Shake the card whenever the absurdity climbs or escalates.
    val shake = remember { Animatable(0f) }
    LaunchedEffect(state.absurdity, state.escalations) {
        if (state.excuse == null) return@LaunchedEffect
        for (target in listOf(-4f, 4f, -3f, 3f, -1.5f, 0f)) {
            shake.animateTo(target, tween(durationMillis = 45))
        }
    }

    Scaffold(
        topBar = {
            ExcuseLabTopBar(title = state.category.title, onBack = onBack) {
                val favorite = state.excuse?.isFavorite == true
                IconButton(onClick = viewModel::toggleFavorite, enabled = state.excuse != null && !state.isGenerating) {
                    Icon(
                        if (favorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = if (favorite) "Remove from favorites" else "Save to favorites",
                        tint = if (favorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
        ) {
            SettingsSummary(state)
            Spacer(Modifier.height(16.dp))

            ExcuseStage(
                state = state,
                modifier = Modifier.graphicsLayer { rotationZ = shake.value },
            )

            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                PrimaryActionButton(
                    text = "Again",
                    emoji = "🔄",
                    onClick = viewModel::generateAgain,
                    enabled = !state.isGenerating,
                    modifier = Modifier.weight(1f),
                )
                MakeItWorseButton(
                    isMax = state.isMaxAbsurdity,
                    enabled = !state.isGenerating,
                    onClick = viewModel::makeItWorse,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(12.dp))
            val excuse = state.excuse
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TonalActionButton(
                    text = if (excuse?.isFavorite == true) "Saved" else "Save",
                    emoji = if (excuse?.isFavorite == true) "💖" else "🤍",
                    onClick = {
                        val wasFavorite = excuse?.isFavorite == true
                        viewModel.toggleFavorite()
                        notify(if (wasFavorite) "Removed from favorites" else "Saved to favorites")
                    },
                    enabled = excuse != null && !state.isGenerating,
                    modifier = Modifier.weight(1f),
                )
                TonalActionButton(
                    text = "Copy",
                    emoji = "📋",
                    onClick = {
                        excuse?.let {
                            ExcuseActions.copy(context, it.text)
                            notify("Copied to clipboard")
                        }
                    },
                    enabled = excuse != null,
                    modifier = Modifier.weight(1f),
                )
                TonalActionButton(
                    text = "Share",
                    emoji = "📤",
                    onClick = { excuse?.let { ExcuseActions.share(context, it.text) } },
                    enabled = excuse != null,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsSummary(state: GeneratorUiState) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        CategoryBadge(state.category, size = 40.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(state.tone.label, style = MaterialTheme.typography.titleSmall)
            Text(
                "Level ${state.absurdity} · ${Absurdity.label(state.absurdity)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        AbsurdityMeter(state.absurdity, dotSize = 10.dp)
    }
}

/** The excuse card with animated transitions between results and a rubber stamp for the level. */
@Composable
private fun ExcuseStage(state: GeneratorUiState, modifier: Modifier = Modifier) {
    val accent = ExcuseLabTheme.accent(state.category.accentIndex)
    val chaos = state.absurdity >= 4
    val container by animateColorAsState(
        if (chaos) MaterialTheme.colorScheme.primaryContainer else accent.container,
        animationSpec = tween(400),
        label = "stageColor",
    )
    val content = if (chaos) MaterialTheme.colorScheme.onPrimaryContainer else accent.content

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = container, contentColor = content),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 300.dp),
    ) {
        Box(Modifier.fillMaxWidth().padding(24.dp)) {
            AnimatedContent(
                targetState = state.excuse,
                contentKey = { it?.text },
                transitionSpec = {
                    (slideInVertically(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)) { it / 3 } +
                        fadeIn(tween(220)) + scaleIn(initialScale = 0.92f))
                        .togetherWith(slideOutVertically(tween(180)) { -it / 4 } + fadeOut(tween(150)))
                },
                label = "excuse",
            ) { excuse ->
                if (excuse == null) LoadingExcuse() else ExcuseBody(excuse, state)
            }
        }
    }
}

@Composable
private fun ExcuseBody(excuse: ExcuseRecord, state: GeneratorUiState) {
    Column(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.Top) {
            Text("“", fontSize = 72.sp, lineHeight = 72.sp, modifier = Modifier.weight(1f).height(56.dp))
            LevelStamp(state)
        }
        Text(
            excuse.text,
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        )
    }
}

@Composable
private fun LevelStamp(state: GeneratorUiState) {
    val label = when {
        state.escalations > 0 -> "Beyond nonsense ×${state.escalations}"
        else -> Absurdity.label(state.absurdity)
    }
    Surface(
        shape = MaterialTheme.shapes.small,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
        contentColor = if (state.absurdity >= 4) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.rotate(-6f),
    ) {
        Text(
            label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun LoadingExcuse() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxWidth().heightIn(min = 250.dp),
    ) {
        CircularProgressIndicator(modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(16.dp))
        Text("Mixing questionable chemicals…", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun MakeItWorseButton(isMax: Boolean, enabled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.large,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp, vertical = 18.dp),
        modifier = modifier.heightIn(min = 60.dp).pressScale(interaction),
    ) {
        Text("🔥", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.width(8.dp))
        Text(if (isMax) "Even worse" else "Make it worse", style = MaterialTheme.typography.titleMedium, maxLines = 1)
    }
}
