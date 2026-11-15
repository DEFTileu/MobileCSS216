package com.excuselab.app.core.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.excuselab.app.core.util.ExcuseActions
import com.excuselab.app.domain.model.Categories
import com.excuselab.app.domain.model.ExcuseRecord

@Composable
fun ExcuseListItem(
    excuse: ExcuseRecord,
    onOpen: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleFavorite: (() -> Unit)? = null,
    onRemove: (() -> Unit)? = null,
) {
    OutlinedCard(onClick = onOpen, modifier = modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(Categories.byId(excuse.categoryId).title, style = MaterialTheme.typography.titleMedium)
            Text(
                "${excuse.tone.label} · Level ${excuse.absurdity} · ${ExcuseActions.relativeTime(excuse.createdAt)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                excuse.text,
                modifier = Modifier.padding(vertical = 12.dp),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onCopy) { Text("Copy") }
                IconButton(onClick = onShare) { Icon(Icons.Default.Share, contentDescription = "Share excuse") }
                Spacer(Modifier.weight(1f))
                onToggleFavorite?.let { toggle ->
                    IconButton(onClick = toggle) {
                        Icon(
                            if (excuse.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (excuse.isFavorite) "Remove from favorites" else "Save to favorites",
                        )
                    }
                }
                onRemove?.let { remove ->
                    IconButton(onClick = remove) { Icon(Icons.Default.Delete, contentDescription = "Remove from favorites") }
                }
            }
        }
    }
}
