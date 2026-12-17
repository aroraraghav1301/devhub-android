package com.devhub.platform.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devhub.platform.model.BlogPost
import com.devhub.platform.model.CommentItem
import com.devhub.platform.ui.components.AuthorLine
import com.devhub.platform.ui.components.CommentsBottomSheet
import com.devhub.platform.ui.components.EmptyStateCard
import com.devhub.platform.ui.components.OfficialFilterChip
import com.devhub.platform.ui.components.OfficialHeroBanner
import com.devhub.platform.ui.components.OfficialPill
import com.devhub.platform.ui.theme.DevHubColors
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlogScreen(
    posts: List<BlogPost>,
    isAdmin: Boolean,
    isBusy: Boolean,
    observeComments: (String) -> Flow<List<CommentItem>>,
    onToggleLike: (String) -> Unit,
    onAddComment: (postId: String, body: String, onSuccess: () -> Unit) -> Unit,
    onPublishPost: (
        title: String,
        summary: String,
        content: String,
        category: String,
        tagsCsv: String,
        onSuccess: () -> Unit
    ) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var readingPost by remember { mutableStateOf<BlogPost?>(null) }
    var commentsPost by remember { mutableStateOf<BlogPost?>(null) }
    var showPublishSheet by remember { mutableStateOf(false) }

    val categories = listOf("All", "Announcement", "Release", "Tutorial", "Engineering")
    val filtered = remember(posts, selectedCategory) {
        if (selectedCategory == "All") posts else posts.filter { it.category.equals(selectedCategory, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OfficialHeroBanner(
                badge = "Official Blog",
                title = "Engineering & Release Notes",
                subtitle = "Product announcements, SDK deep dives, tutorials, and official developer updates.",
                trailingAction = {
                    if (isAdmin) {
                        Button(
                            onClick = { showPublishSheet = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DevHubColors.OfficialGold,
                                contentColor = DevHubColors.NavyPrimary
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Publish", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    OfficialFilterChip(
                        label = cat,
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No blog articles published yet",
                    subtitle = if (isAdmin) {
                        "Tap 'Publish' above to share your first announcement or tutorial."
                    } else {
                        "Official announcements and tutorials will appear here soon."
                    }
                )
            }
        } else {
            items(filtered, key = { it.id }) { post ->
                Card(
                    onClick = { readingPost = post },
                    colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
                    border = BorderStroke(1.dp, DevHubColors.CreamBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OfficialPill(text = post.category.ifBlank { "Engineering" })
                            Text(
                                text = "${post.readTimeMinutes.coerceAtLeast(1)} min read",
                                style = MaterialTheme.typography.labelSmall,
                                color = DevHubColors.SlateMuted
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(post.title, style = MaterialTheme.typography.titleLarge, color = DevHubColors.NavyPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = post.summary.ifBlank { post.content.take(160) },
                            style = MaterialTheme.typography.bodyMedium,
                            color = DevHubColors.SlateMuted,
                            maxLines = 3
                        )
                        if (post.tags.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                post.tags.take(4).forEach { tag ->
                                    OfficialPill(
                                        text = "#$tag",
                                        backgroundColor = DevHubColors.WarmCreamSurface,
                                        contentColor = DevHubColors.NavyText
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        AuthorLine(
                            name = post.authorName.ifBlank { "DevHub Editorial" },
                            timestamp = post.createdAt,
                            isOfficial = true
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onToggleLike(post.id) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.FavoriteBorder, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${post.likeCount}")
                            }
                            OutlinedButton(
                                onClick = { commentsPost = post },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Comments")
                            }
                            Button(
                                onClick = { readingPost = post },
                                colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("Read")
                            }
                        }
                    }
                }
            }
        }
    }

    readingPost?.let { post ->
        BlogReaderSheet(
            post = post,
            onToggleLike = { onToggleLike(post.id) },
            onOpenComments = {
                readingPost = null
                commentsPost = post
            },
            onDismiss = { readingPost = null }
        )
    }

    commentsPost?.let { post ->
        val comments by observeComments(post.id).collectAsState(initial = emptyList())
        CommentsBottomSheet(
            title = post.title,
            comments = comments,
            onSendComment = { text, done -> onAddComment(post.id, text, done) },
            onDismiss = { commentsPost = null }
        )
    }

    if (showPublishSheet) {
        PublishBlogSheet(
            isBusy = isBusy,
            onPublish = { title, summary, content, cat, tags, done ->
                onPublishPost(title, summary, content, cat, tags, done)
            },
            onDismiss = { showPublishSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BlogReaderSheet(
    post: BlogPost,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DevHubColors.CreamBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OfficialPill(text = post.category.ifBlank { "Engineering" })
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
            Text(post.title, style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
            Spacer(Modifier.height(8.dp))
            AuthorLine(
                name = post.authorName.ifBlank { "DevHub Editorial" },
                timestamp = post.createdAt,
                isOfficial = true
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = DevHubColors.CreamBorder)
            if (post.summary.isNotBlank()) {
                Surface(
                    color = DevHubColors.WarmCreamSurface,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = post.summary,
                        style = MaterialTheme.typography.titleMedium,
                        color = DevHubColors.NavyPrimary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
                Spacer(Modifier.height(12.dp))
            }
            Text(
                text = post.content.ifBlank { post.body },
                style = MaterialTheme.typography.bodyLarge,
                color = DevHubColors.NavyText
            )
            Spacer(Modifier.height(18.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onToggleLike,
                    colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
                ) {
                    Icon(Icons.Default.FavoriteBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Appreciate (${post.likeCount})")
                }
                OutlinedButton(onClick = onOpenComments) {
                    Text("View Comments", color = DevHubColors.NavyPrimary)
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PublishBlogSheet(
    isBusy: Boolean,
    onPublish: (
        title: String,
        summary: String,
        content: String,
        category: String,
        tagsCsv: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var summary by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Announcement") }
    var tagsCsv by remember { mutableStateOf("release, devhub") }
    var error by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DevHubColors.CreamBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Publish Official Blog Post", style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
            if (error != null) {
                Surface(color = DevHubColors.SoftRedBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(error!!, color = DevHubColors.ErrorCrimson, modifier = Modifier.padding(12.dp))
                }
                Spacer(Modifier.height(8.dp))
            }
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Announcement", "Release", "Tutorial", "Engineering").forEach { item ->
                    OfficialFilterChip(label = item, selected = category == item, onClick = { category = item })
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Article Title *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = summary,
                onValueChange = { summary = it },
                label = { Text("Executive Summary") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = tagsCsv,
                onValueChange = { tagsCsv = it },
                label = { Text("Tags (comma separated)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Full Article Body *") },
                minLines = 6,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    error = null
                    when {
                        title.isBlank() -> error = "Title is required."
                        content.isBlank() -> error = "Article body is required."
                        else -> onPublish(title, summary, content, category, tagsCsv, onDismiss)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Publish Article", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
