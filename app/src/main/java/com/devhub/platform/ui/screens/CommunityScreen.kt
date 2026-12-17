package com.devhub.platform.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import com.devhub.platform.model.CommentItem
import com.devhub.platform.model.CommunityPost
import com.devhub.platform.ui.components.AuthorLine
import com.devhub.platform.ui.components.CommentsBottomSheet
import com.devhub.platform.ui.components.EmptyStateCard
import com.devhub.platform.ui.components.OfficialFilterChip
import com.devhub.platform.ui.components.OfficialHeroBanner
import com.devhub.platform.ui.components.OfficialPill
import com.devhub.platform.ui.theme.DevHubColors
import kotlinx.coroutines.flow.Flow

@Composable
fun CommunityScreen(
    posts: List<CommunityPost>,
    isBusy: Boolean,
    observeComments: (String) -> Flow<List<CommentItem>>,
    onCreatePost: (title: String, body: String, topic: String, onSuccess: () -> Unit) -> Unit,
    onUpvotePost: (String) -> Unit,
    onAddComment: (postId: String, body: String, onSuccess: () -> Unit) -> Unit
) {
    var selectedTopic by remember { mutableStateOf("All") }
    var showCreateSheet by remember { mutableStateOf(false) }
    var commentTargetPost by remember { mutableStateOf<CommunityPost?>(null) }

    val topics = listOf("All", "Showcase", "Discussion", "Feedback", "Resources")
    val filtered = remember(posts, selectedTopic) {
        if (selectedTopic == "All") posts else posts.filter { it.topic.equals(selectedTopic, ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OfficialHeroBanner(
                badge = "Developer Community",
                title = "Build & Share Together",
                subtitle = "Showcase projects, exchange feedback, and share developer resources with the DevHub community.",
                trailingAction = {
                    Button(
                        onClick = { showCreateSheet = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DevHubColors.OfficialGold,
                            contentColor = DevHubColors.NavyPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Post", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                topics.forEach { topic ->
                    OfficialFilterChip(
                        label = topic,
                        selected = selectedTopic == topic,
                        onClick = { selectedTopic = topic }
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No community posts yet",
                    subtitle = "Tap 'New Post' to start a discussion or showcase what you're building!"
                )
            }
        } else {
            items(filtered, key = { it.id }) { post ->
                Card(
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
                            AuthorLine(name = post.authorName, timestamp = post.createdAt)
                            OfficialPill(
                                text = post.topic.ifBlank { "Discussion" },
                                backgroundColor = DevHubColors.NavyLightContainer,
                                contentColor = DevHubColors.NavyPrimary
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(post.title, style = MaterialTheme.typography.titleLarge, color = DevHubColors.NavyPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text(post.body, style = MaterialTheme.typography.bodyMedium, color = DevHubColors.NavyText)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onUpvotePost(post.id) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${post.upvotes}")
                            }
                            OutlinedButton(
                                onClick = { commentTargetPost = post },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${post.commentCount} Comments")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        NewCommunityPostSheet(
            isBusy = isBusy,
            onSubmit = { title, body, topic, done -> onCreatePost(title, body, topic, done) },
            onDismiss = { showCreateSheet = false }
        )
    }

    commentTargetPost?.let { post ->
        val comments by observeComments(post.id).collectAsState(initial = emptyList())
        CommentsBottomSheet(
            title = post.title,
            comments = comments,
            onSendComment = { text, done -> onAddComment(post.id, text, done) },
            onDismiss = { commentTargetPost = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewCommunityPostSheet(
    isBusy: Boolean,
    onSubmit: (title: String, body: String, topic: String, onSuccess: () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("Discussion") }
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
                Text("New Community Post", style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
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
                listOf("Showcase", "Discussion", "Feedback", "Resources").forEach { item ->
                    OfficialFilterChip(label = item, selected = topic == item, onClick = { topic = item })
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Post Title (min 3 chars)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = body,
                onValueChange = { body = it },
                label = { Text("Share your update, code tip, or showcase...") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    error = null
                    when {
                        title.trim().length < 3 -> error = "Title must be at least 3 characters."
                        body.trim().length < 5 -> error = "Post body must be at least 5 characters."
                        else -> onSubmit(title, body, topic, onDismiss)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Publish to Community", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
