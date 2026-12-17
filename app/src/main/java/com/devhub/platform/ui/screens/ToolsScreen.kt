package com.devhub.platform.ui.screens

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.devhub.platform.model.DevTool
import com.devhub.platform.model.ToolRequest
import com.devhub.platform.ui.components.EmptyStateCard
import com.devhub.platform.ui.components.OfficialFilterChip
import com.devhub.platform.ui.components.OfficialHeroBanner
import com.devhub.platform.ui.components.OfficialPill
import com.devhub.platform.ui.theme.DevHubColors
import com.devhub.platform.ui.tools.BuiltInToolType
import com.devhub.platform.ui.tools.BuiltInUtilitySheet

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToolsScreen(
    tools: List<DevTool>,
    myRequests: List<ToolRequest>,
    isAdmin: Boolean,
    isBusy: Boolean,
    defaultCreatorName: String,
    onOpenAdmin: () -> Unit,
    onSubmitToolRequest: (
        toolName: String,
        tagline: String,
        description: String,
        category: String,
        websiteUrl: String,
        repoUrl: String,
        creatorName: String,
        onSuccess: () -> Unit
    ) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var activeBuiltInTool by remember { mutableStateOf<BuiltInToolType?>(null) }
    var selectedTool by remember { mutableStateOf<DevTool?>(null) }
    var showRequestSheet by remember { mutableStateOf(false) }

    val categories = listOf("All", "Built-in", "SDK", "CLI", "API", "UI Kit", "Testing", "DevOps")
    val filteredTools = remember(tools, searchQuery, selectedCategory) {
        tools.filter { tool ->
            val matchesCategory = selectedCategory == "All" || tool.category.equals(selectedCategory, ignoreCase = true)
            val q = searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                tool.name.contains(q, ignoreCase = true) ||
                tool.tagline.contains(q, ignoreCase = true) ||
                tool.creatorName.contains(q, ignoreCase = true) ||
                tool.tags.any { it.contains(q, ignoreCase = true) }
            matchesCategory && matchesQuery
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            OfficialHeroBanner(
                badge = "Official Tools Catalog",
                title = "Developer Tools & Utilities",
                subtitle = "Run built-in utilities offline, explore official platform tools, or submit your own developer tool.",
                trailingAction = {
                    if (isAdmin) {
                        TextButton(onClick = onOpenAdmin) {
                            Icon(
                                Icons.Default.AdminPanelSettings,
                                contentDescription = null,
                                tint = DevHubColors.OfficialGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("Admin", color = DevHubColors.OfficialGold, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search tools or creators...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { showRequestSheet = true },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DevHubColors.OfficialGold,
                        contentColor = DevHubColors.NavyPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Request Tool", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Quick-access offline built-in utilities
        item {
            Column {
                Text(
                    text = "Built-In Quick Utilities",
                    style = MaterialTheme.typography.titleMedium,
                    color = DevHubColors.NavyPrimary
                )
                Spacer(Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(BuiltInToolType.entries) { util ->
                        Card(
                            onClick = { activeBuiltInTool = util },
                            colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
                            border = BorderStroke(1.dp, DevHubColors.CreamBorder),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.width(180.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Icon(
                                    Icons.Default.Build,
                                    contentDescription = null,
                                    tint = DevHubColors.NavyPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    util.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DevHubColors.NavyPrimary
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    util.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DevHubColors.SlateMuted,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }
            }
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

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Platform Tools (${filteredTools.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = DevHubColors.NavyPrimary
                )
                if (myRequests.isNotEmpty()) {
                    OfficialPill(text = "${myRequests.size} Your Request(s)")
                }
            }
        }

        if (filteredTools.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No catalog tools match yet",
                    subtitle = if (isAdmin) {
                        "Open the Admin panel to add your developer tools or seed starter tools."
                    } else {
                        "Tap 'Request Tool' above to submit your developer tool with creator credit!"
                    }
                )
            }
        } else {
            items(filteredTools, key = { it.id }) { tool ->
                Card(
                    onClick = { selectedTool = tool },
                    colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
                    border = BorderStroke(
                        1.dp,
                        if (tool.isFeatured) DevHubColors.OfficialGold else DevHubColors.CreamBorder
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
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OfficialPill(
                                    text = tool.category,
                                    backgroundColor = DevHubColors.NavyLightContainer,
                                    contentColor = DevHubColors.NavyPrimary
                                )
                                if (tool.isFeatured) {
                                    OfficialPill(text = "★ Featured")
                                }
                            }
                            Text(
                                text = "By ${tool.creatorName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DevHubColors.SlateMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = tool.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = DevHubColors.NavyPrimary
                        )
                        if (tool.tagline.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tool.tagline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DevHubColors.SlateMuted
                            )
                        }
                        if (tool.tags.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                tool.tags.filterNot { it.startsWith("builtin:") }.take(5).forEach { tag ->
                                    OfficialPill(
                                        text = "#$tag",
                                        backgroundColor = DevHubColors.WarmCreamSurface,
                                        contentColor = DevHubColors.NavyText
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val builtIn = BuiltInToolType.entries.firstOrNull { it.key == tool.builtInKey }
                            if (builtIn != null) {
                                Button(
                                    onClick = { activeBuiltInTool = builtIn },
                                    colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
                                ) {
                                    Text("Launch Utility")
                                }
                            } else if (tool.websiteUrl.isNotBlank()) {
                                Button(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(tool.websiteUrl)))
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Open Tool")
                                }
                            }
                            OutlinedButton(onClick = { selectedTool = tool }) {
                                Text("Details", color = DevHubColors.NavyPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    activeBuiltInTool?.let { util ->
        BuiltInUtilitySheet(toolType = util, onDismiss = { activeBuiltInTool = null })
    }

    selectedTool?.let { tool ->
        ToolDetailSheet(
            tool = tool,
            onLaunchBuiltIn = { key ->
                selectedTool = null
                activeBuiltInTool = BuiltInToolType.entries.firstOrNull { it.key == key }
            },
            onOpenUrl = { url ->
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                }
            },
            onDismiss = { selectedTool = null }
        )
    }

    if (showRequestSheet) {
        SubmitToolRequestSheet(
            isBusy = isBusy,
            defaultCreatorName = defaultCreatorName,
            onSubmit = { name, tagline, desc, cat, web, repo, creator, done ->
                onSubmitToolRequest(name, tagline, desc, cat, web, repo, creator, done)
            },
            onDismiss = { showRequestSheet = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ToolDetailSheet(
    tool: DevTool,
    onLaunchBuiltIn: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OfficialPill(
                        text = tool.category,
                        backgroundColor = DevHubColors.NavyPrimary,
                        contentColor = DevHubColors.OfficialGold
                    )
                    if (tool.isFeatured) {
                        OfficialPill(text = "Official Featured")
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close")
                }
            }
            Text(tool.name, style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Created by ${tool.creatorName}",
                style = MaterialTheme.typography.labelLarge,
                color = DevHubColors.GoldOnSoft
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = DevHubColors.CreamBorder)
            if (tool.tagline.isNotBlank()) {
                Text(tool.tagline, style = MaterialTheme.typography.titleMedium, color = DevHubColors.NavyText)
                Spacer(Modifier.height(8.dp))
            }
            Text(tool.description, style = MaterialTheme.typography.bodyLarge, color = DevHubColors.NavyText)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (tool.builtInKey.isNotBlank()) {
                    Button(
                        onClick = { onLaunchBuiltIn(tool.builtInKey) },
                        colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
                    ) { Text("Launch Built-In Tool") }
                }
                if (tool.websiteUrl.isNotBlank()) {
                    Button(
                        onClick = { onOpenUrl(tool.websiteUrl) },
                        colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
                    ) { Text("Open Website") }
                }
                if (tool.repoUrl.isNotBlank()) {
                    OutlinedButton(onClick = { onOpenUrl(tool.repoUrl) }) {
                        Text("Source Repo", color = DevHubColors.NavyPrimary)
                    }
                }
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SubmitToolRequestSheet(
    isBusy: Boolean,
    defaultCreatorName: String,
    onSubmit: (
        toolName: String,
        tagline: String,
        description: String,
        category: String,
        websiteUrl: String,
        repoUrl: String,
        creatorName: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var toolName by remember { mutableStateOf("") }
    var creatorName by remember { mutableStateOf(if (defaultCreatorName == "Guest Developer") "" else defaultCreatorName) }
    var tagline by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("SDK") }
    var websiteUrl by remember { mutableStateOf("") }
    var repoUrl by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    val categories = listOf("SDK", "CLI", "API", "UI Kit", "Testing", "DevOps")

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
                Column(modifier = Modifier.weight(1f)) {
                    OfficialPill(text = "COMMUNITY SUBMISSION")
                    Spacer(Modifier.height(6.dp))
                    Text("Request to Add a Developer Tool", style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
                }
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
            }
            Spacer(Modifier.height(10.dp))

            if (localError != null) {
                Surface(color = DevHubColors.SoftRedBg, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(localError!!, color = DevHubColors.ErrorCrimson, modifier = Modifier.padding(12.dp))
                }
                Spacer(Modifier.height(8.dp))
            }

            OutlinedTextField(
                value = toolName,
                onValueChange = { toolName = it },
                label = { Text("Tool Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = creatorName,
                onValueChange = { creatorName = it },
                label = { Text("Creator Name (Who created this tool) *") },
                placeholder = { Text("e.g., Jane Doe / Team DevForge") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = tagline,
                onValueChange = { tagline = it },
                label = { Text("Short Tagline") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Text("Category", style = MaterialTheme.typography.labelLarge, color = DevHubColors.NavyPrimary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    OfficialFilterChip(label = cat, selected = category == cat, onClick = { category = cat })
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = websiteUrl,
                onValueChange = { websiteUrl = it },
                label = { Text("Website / Tool URL (https://...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = repoUrl,
                onValueChange = { repoUrl = it },
                label = { Text("GitHub / Docs Repo URL (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (min 10 chars) *") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            Button(
                onClick = {
                    localError = null
                    when {
                        toolName.trim().length < 2 -> localError = "Tool name must be at least 2 characters."
                        creatorName.trim().length < 2 -> localError = "Please enter the creator's name (at least 2 characters)."
                        description.trim().length < 10 -> localError = "Please provide a description (at least 10 characters)."
                        else -> onSubmit(
                            toolName,
                            tagline,
                            description,
                            category,
                            websiteUrl,
                            repoUrl,
                            creatorName,
                            onDismiss
                        )
                    }
                },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("Submit Tool Request", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(28.dp))
        }
    }
}
