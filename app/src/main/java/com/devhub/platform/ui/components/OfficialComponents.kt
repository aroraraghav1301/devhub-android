package com.devhub.platform.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devhub.platform.model.CommentItem
import com.devhub.platform.ui.theme.DevHubColors
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun OfficialHeroBanner(
    badge: String,
    title: String,
    subtitle: String,
    trailingAction: (@Composable RowScope.() -> Unit)? = null
) {
    Surface(
        color = DevHubColors.NavyPrimary,
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = DevHubColors.OfficialGold,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = badge.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = DevHubColors.NavyPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                if (trailingAction != null) {
                    Row(content = trailingAction)
                }
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = DevHubColors.PureWhite
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = DevHubColors.WarmCreamSurface.copy(alpha = 0.88f)
            )
        }
    }
}

@Composable
fun OfficialFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = DevHubColors.PureWhite,
            labelColor = DevHubColors.NavyText,
            selectedContainerColor = DevHubColors.NavyPrimary,
            selectedLabelColor = DevHubColors.OfficialGold
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = DevHubColors.CreamBorder,
            selectedBorderColor = DevHubColors.NavyPrimary
        )
    )
}

@Composable
fun OfficialPill(
    text: String,
    backgroundColor: androidx.compose.ui.graphics.Color = DevHubColors.SoftGoldContainer,
    contentColor: androidx.compose.ui.graphics.Color = DevHubColors.GoldOnSoft
) {
    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(6.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun AuthorLine(
    name: String,
    timestamp: Timestamp?,
    isOfficial: Boolean = false
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(DevHubColors.NavySecondary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "D",
                color = DevHubColors.OfficialGold,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.width(8.dp))
        Text(
            text = name.ifBlank { "Developer" },
            style = MaterialTheme.typography.labelLarge,
            color = DevHubColors.NavyText
        )
        if (isOfficial) {
            Spacer(Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.Verified,
                contentDescription = "Official",
                tint = DevHubColors.OfficialGold,
                modifier = Modifier.size(14.dp)
            )
        }
        val formatted = formatTimestamp(timestamp)
        if (formatted.isNotEmpty()) {
            Text(
                text = " • $formatted",
                style = MaterialTheme.typography.labelSmall,
                color = DevHubColors.SlateMuted
            )
        }
    }
}

@Composable
fun EmptyStateCard(title: String, subtitle: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
        border = BorderStroke(1.dp, DevHubColors.CreamBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = DevHubColors.NavyPrimary)
            Spacer(Modifier.height(6.dp))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = DevHubColors.SlateMuted)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentsBottomSheet(
    title: String,
    comments: List<CommentItem>,
    onSendComment: (String, () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DevHubColors.CreamBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Discussion • $title",
                    style = MaterialTheme.typography.titleLarge,
                    color = DevHubColors.NavyPrimary,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
            HorizontalDivider(color = DevHubColors.CreamBorder)
            Spacer(Modifier.height(10.dp))

            if (comments.isEmpty()) {
                EmptyStateCard(
                    title = "No comments yet",
                    subtitle = "Start the conversation with your feedback or notes."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    comments.forEach { comment ->
                        Surface(
                            color = DevHubColors.PureWhite,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DevHubColors.CreamBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                AuthorLine(name = comment.authorName, timestamp = comment.createdAt)
                                Spacer(Modifier.height(6.dp))
                                Text(comment.body, style = MaterialTheme.typography.bodyMedium, color = DevHubColors.NavyText)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a comment...") },
                    modifier = Modifier.weight(1f),
                    maxLines = 3
                )
                IconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendComment(draft) { draft = "" }
                        }
                    },
                    enabled = draft.isNotBlank()
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = if (draft.isNotBlank()) DevHubColors.NavyPrimary else DevHubColors.SlateMuted
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

fun formatTimestamp(timestamp: Timestamp?): String {
    if (timestamp == null) return ""
    val fmt = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return fmt.format(timestamp.toDate())
}
