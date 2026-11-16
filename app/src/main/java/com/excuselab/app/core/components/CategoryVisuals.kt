package com.excuselab.app.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.excuselab.app.core.designsystem.ExcuseLabTheme
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Category

/** Emoji icon on a tinted squircle, colored by the category's accent. */
@Composable
fun CategoryBadge(category: Category, modifier: Modifier = Modifier, size: Dp = 48.dp) {
    val accent = ExcuseLabTheme.accent(category.accentIndex)
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.32f))
            .background(accent.content.copy(alpha = 0.12f))
            .clearAndSetSemantics { },
    ) {
        Text(category.emoji, fontSize = (size.value * 0.48f).sp)
    }
}

/** Situation tile used on the home screen grid. */
@Composable
fun CategoryCard(category: Category, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val accent = ExcuseLabTheme.accent(category.accentIndex)
    val interaction = remember { MutableInteractionSource() }
    Card(
        onClick = onClick,
        interactionSource = interaction,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = accent.container, contentColor = accent.content),
        modifier = modifier
            .heightIn(min = 132.dp)
            .pressScale(interaction, 0.96f)
            .semantics { contentDescription = "${category.title}. Open situation" },
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.padding(16.dp).heightIn(min = 100.dp),
        ) {
            CategoryBadge(category, size = 44.dp)
            Text(
                category.title,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Five dots showing an absurdity level; filled dots shift from calm to alarming. */
@Composable
fun AbsurdityMeter(level: Int, modifier: Modifier = Modifier, dotSize: Dp = 8.dp) {
    val colors = MaterialTheme.colorScheme
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.clearAndSetSemantics { contentDescription = "Absurdity $level of ${Absurdity.MAX}" },
    ) {
        repeat(Absurdity.MAX) { index ->
            val filled = index < level
            Box(
                Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(
                        when {
                            !filled -> colors.outlineVariant
                            index >= 3 -> colors.primary
                            else -> colors.secondary
                        },
                    ),
            )
        }
    }
}
