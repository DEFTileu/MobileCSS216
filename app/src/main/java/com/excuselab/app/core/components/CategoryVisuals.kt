package com.excuselab.app.core.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.excuselab.app.core.designsystem.ExcuseLabTheme
import com.excuselab.app.domain.model.Absurdity
import com.excuselab.app.domain.model.Category

@Composable
fun CategoryBadge(category: Category, modifier: Modifier = Modifier, size: Dp = 40.dp) {
    val accent = ExcuseLabTheme.accent(category.accentIndex)
    Box(
        modifier = modifier.size(size).clip(RoundedCornerShape(8.dp))
            .background(accent.container).clearAndSetSemantics { },
        contentAlignment = Alignment.Center,
    ) {
        Text(category.title.take(1), color = accent.content, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
fun AbsurdityMeter(level: Int, modifier: Modifier = Modifier, dotSize: Dp = 8.dp) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.clearAndSetSemantics { contentDescription = "Absurdity $level of ${Absurdity.MAX}" },
    ) {
        repeat(Absurdity.MAX) { index ->
            Box(Modifier.size(dotSize).background(
                if (index < level) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(2.dp),
            ))
        }
    }
}
