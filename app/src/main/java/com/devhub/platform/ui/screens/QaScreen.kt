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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.ThumbUp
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
import com.devhub.platform.model.Answer
import com.devhub.platform.model.Question
import com.devhub.platform.ui.components.AuthorLine
import com.devhub.platform.ui.components.EmptyStateCard
import com.devhub.platform.ui.components.OfficialFilterChip
import com.devhub.platform.ui.components.OfficialHeroBanner
import com.devhub.platform.ui.components.OfficialPill
import com.devhub.platform.ui.theme.DevHubColors
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QaScreen(
    questions: List<Question>,
    currentUid: String,
    isAdmin: Boolean,
    isBusy: Boolean,
    observeAnswers: (String) -> Flow<List<Answer>>,
    onCreateQuestion: (title: String, body: String, tagsCsv: String, onSuccess: () -> Unit) -> Unit,
    onUpvoteQuestion: (String) -> Unit,
    onAddAnswer: (questionId: String, body: String, onSuccess: () -> Unit) -> Unit,
    onUpvoteAnswer: (questionId: String, answerId: String) -> Unit,
    onAcceptAnswer: (questionId: String, answerId: String) -> Unit
) {
    var filter by remember { mutableStateOf("All") }
    var showAskSheet by remember { mutableStateOf(false) }
    var selectedQuestion by remember { mutableStateOf<Question?>(null) }

    val filtered = remember(questions, filter) {
        when (filter) {
            "Open" -> questions.filter { !it.isResolved }
            "Resolved" -> questions.filter { it.isResolved }
            else -> questions
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OfficialHeroBanner(
                badge = "Developer Q & A",
                title = "Questions & Answers",
                subtitle = "Ask technical questions, share debugging insights, and mark accepted solutions.",
                trailingAction = {
                    Button(
                        onClick = { showAskSheet = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DevHubColors.OfficialGold,
                            contentColor = DevHubColors.NavyPrimary
                        ),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Ask", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Open", "Resolved").forEach { item ->
                    OfficialFilterChip(label = item, selected = filter == item, onClick = { filter = item })
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No questions in this view",
                    subtitle = "Tap 'Ask' to get help from fellow developers and platform maintainers."
                )
            }
        } else {
            items(filtered, key = { it.id }) { question ->
                Card(
                    onClick = { selectedQuestion = question },
                    colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
                    border = BorderStroke(
                        1.dp,
                        if (question.isResolved) DevHubColors.SuccessGreen.copy(alpha = 0.5f) else DevHubColors.CreamBorder
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (question.isResolved) {
                                OfficialPill(
                                    text = "✓ Resolved",
                                    backgroundColor = DevHubColors.SoftGreenBg,
                                    contentColor = DevHubColors.SuccessGreen
                                )
                            } else {
                                OfficialPill(text = "Open Question")
                            }
                            Text(
                                text = "${question.answerCount} answer(s)",
                                style = MaterialTheme.typography.labelSmall,
                                color = DevHubColors.SlateMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(question.title, style = MaterialTheme.typography.titleLarge, color = DevHubColors.NavyPrimary)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = question.body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = DevHubColors.SlateMuted,
                            maxLines = 3
                        )
                        if (question.tags.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                question.tags.take(4).forEach { tag ->
                                    OfficialPill(
                                        text = "#$tag",
                                        backgroundColor = DevHubColors.WarmCreamSurface,
                                        contentColor = DevHubColors.NavyText
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        AuthorLine(name = question.authorName, timestamp = question.createdAt)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onUpvoteQuestion(question.id) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${question.upvotes}")
                            }
                            Button(
                                onClick = { selectedQuestion = question },
                                colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Default.QuestionAnswer, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("View & Answer")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAskSheet) {
        AskQuestionSheet(
            isBusy = isBusy,
            onSubmit = { title, body, tags, done -> onCreateQuestion(title, body, tags, done) },
            onDismiss = { showAskSheet = false }
        )
    }

    selectedQuestion?.let { question ->
        // Keep latest snapshot from live questions list if updated
        val latest = questions.firstOrNull { it.id == question.id } ?: question
        val answers by observeAnswers(latest.id).collectAsState(initial = emptyList())
        QuestionDetailSheet(
            question = latest,
            answers = answers,
            canAccept = latest.authorUid == currentUid || isAdmin,
            onAddAnswer = { body, done -> onAddAnswer(latest.id, body, done) },
            onUpvoteAnswer = { answerId -> onUpvoteAnswer(latest.id, answerId) },
            onAcceptAnswer = { answerId -> onAcceptAnswer(latest.id, answerId) },
            onDismiss = { selectedQuestion = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AskQuestionSheet(
    isBusy: Boolean,
    onSubmit: (title: String, body: String, tagsCsv: String, onSuccess: () -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var tagsCsv by remember { mutableStateOf("kotlin, firebase") }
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
                Text("Ask a Technical Question", style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
            if (error != null) {
                Surface(color = DevHubColors.SoftRedBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(error!!, color = DevHubColors.ErrorCrimson, modifier = Modifier.padding(12.dp))
                }
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Question Title (min 5 chars) *") },
                singleLine = true,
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
                value = body,
                onValueChange = { body = it },
                label = { Text("Describe the problem, context, and what you tried (min 10 chars) *") },
                minLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    error = null
                    when {
                        title.trim().length < 5 -> error = "Title must be at least 5 characters."
                        body.trim().length < 10 -> error = "Question details must be at least 10 characters."
                        else -> onSubmit(title, body, tagsCsv, onDismiss)
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Post Question", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuestionDetailSheet(
    question: Question,
    answers: List<Answer>,
    canAccept: Boolean,
    onAddAnswer: (String, () -> Unit) -> Unit,
    onUpvoteAnswer: (String) -> Unit,
    onAcceptAnswer: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var answerDraft by remember { mutableStateOf("") }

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
                if (question.isResolved) {
                    OfficialPill(
                        text = "✓ Resolved",
                        backgroundColor = DevHubColors.SoftGreenBg,
                        contentColor = DevHubColors.SuccessGreen
                    )
                } else {
                    OfficialPill(text = "Open Question")
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
            Text(question.title, style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
            Spacer(Modifier.height(6.dp))
            AuthorLine(name = question.authorName, timestamp = question.createdAt)
            Spacer(Modifier.height(10.dp))
            Text(question.body, style = MaterialTheme.typography.bodyLarge, color = DevHubColors.NavyText)
            HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp), color = DevHubColors.CreamBorder)

            Text(
                text = "Answers (${answers.size})",
                style = MaterialTheme.typography.titleLarge,
                color = DevHubColors.NavyPrimary
            )
            Spacer(Modifier.height(8.dp))

            if (answers.isEmpty()) {
                EmptyStateCard(
                    title = "No answers yet",
                    subtitle = "Share your solution below to help solve this question."
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    answers.forEach { ans ->
                        Surface(
                            color = if (ans.isAccepted) DevHubColors.SoftGreenBg.copy(alpha = 0.45f) else DevHubColors.PureWhite,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                1.dp,
                                if (ans.isAccepted) DevHubColors.SuccessGreen else DevHubColors.CreamBorder
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                if (ans.isAccepted) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = DevHubColors.SuccessGreen,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Accepted Solution",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = DevHubColors.SuccessGreen
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                }
                                AuthorLine(name = ans.authorName, timestamp = ans.createdAt)
                                Spacer(Modifier.height(6.dp))
                                Text(ans.body, style = MaterialTheme.typography.bodyMedium, color = DevHubColors.NavyText)
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onUpvoteAnswer(ans.id) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Default.ThumbUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("${ans.upvotes}")
                                    }
                                    if (canAccept && !ans.isAccepted) {
                                        Button(
                                            onClick = { onAcceptAnswer(ans.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                                        ) {
                                            Text("Accept Answer")
                                        }
                                    }
                                }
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
                    value = answerDraft,
                    onValueChange = { answerDraft = it },
                    placeholder = { Text("Write your answer (min 2 chars)...") },
                    modifier = Modifier.weight(1f),
                    maxLines = 4
                )
                IconButton(
                    onClick = {
                        if (answerDraft.trim().length >= 2) {
                            onAddAnswer(answerDraft) { answerDraft = "" }
                        }
                    },
                    enabled = answerDraft.trim().length >= 2
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Submit Answer",
                        tint = if (answerDraft.trim().length >= 2) DevHubColors.NavyPrimary else DevHubColors.SlateMuted
                    )
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
