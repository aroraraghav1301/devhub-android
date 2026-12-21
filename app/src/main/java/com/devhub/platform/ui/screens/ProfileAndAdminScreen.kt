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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.devhub.platform.model.DevTool
import com.devhub.platform.model.ToolRequest
import com.devhub.platform.model.UserProfile
import com.devhub.platform.ui.components.EmptyStateCard
import com.devhub.platform.ui.components.OfficialFilterChip
import com.devhub.platform.ui.components.OfficialHeroBanner
import com.devhub.platform.ui.components.OfficialPill
import com.devhub.platform.ui.theme.DevHubColors
import com.devhub.platform.ui.tools.BuiltInToolType
import com.google.firebase.auth.FirebaseUser

@Composable
fun ProfileAndAdminScreen(
    user: FirebaseUser,
    profile: UserProfile?,
    isAdmin: Boolean,
    isBusy: Boolean,
    myRequests: List<ToolRequest>,
    allRequests: List<ToolRequest>,
    tools: List<DevTool>,
    onUpdateProfile: (displayName: String, bio: String) -> Unit,
    onUpgradeGuestEmail: (name: String, email: String, password: String) -> Unit,
    onGoogleUpgradeOrLink: () -> Unit,
    onSignOut: () -> Unit,
    onAddOfficialTool: (
        name: String,
        tagline: String,
        description: String,
        category: String,
        websiteUrl: String,
        repoUrl: String,
        builtInKey: String,
        creatorName: String,
        tagsCsv: String,
        isFeatured: Boolean,
        onSuccess: () -> Unit
    ) -> Unit,
    onDeleteTool: (String) -> Unit,
    onApproveRequest: (ToolRequest, String) -> Unit,
    onRejectRequest: (String, String) -> Unit,
    onSeedStarterContent: () -> Unit
) {
    val isGuest = user.isAnonymous
    var editName by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: user.displayName ?: "Developer") }
    var editBio by remember(profile?.bio) { mutableStateOf(profile?.bio ?: "") }

    // Guest Upgrade state
    var upName by remember { mutableStateOf("") }
    var upEmail by remember { mutableStateOf("") }
    var upPassword by remember { mutableStateOf("") }

    // Admin Add Tool form state
    var showAddToolForm by remember { mutableStateOf(false) }
    var toolName by remember { mutableStateOf("") }
    var toolTagline by remember { mutableStateOf("") }
    var toolCategory by remember { mutableStateOf("SDK") }
    var toolCreator by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "DevHub") }
    var toolWebsite by remember { mutableStateOf("") }
    var toolRepo by remember { mutableStateOf("") }
    var toolBuiltInKey by remember { mutableStateOf("") }
    var toolTags by remember { mutableStateOf("official, sdk") }
    var toolDesc by remember { mutableStateOf("") }
    var toolFeatured by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            OfficialHeroBanner(
                badge = when {
                    isAdmin -> "Platform Admin"
                    isGuest -> "Guest Session"
                    else -> "Verified Member"
                },
                title = profile?.displayName?.ifBlank { "Developer" } ?: (user.displayName ?: "Developer"),
                subtitle = if (isGuest) {
                    "Browsing as Guest. Upgrade anytime to keep your profile & contributions permanently."
                } else {
                    user.email ?: "Signed in with Firebase"
                },
                trailingAction = {
                    OutlinedButton(
                        onClick = onSignOut,
                        border = BorderStroke(1.dp, DevHubColors.OfficialGold),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Logout, contentDescription = null, tint = DevHubColors.OfficialGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sign Out", color = DevHubColors.OfficialGold)
                    }
                }
            )
        }

        // Guest Upgrade Banner
        if (isGuest) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DevHubColors.SoftGoldContainer),
                    border = BorderStroke(1.dp, DevHubColors.OfficialGold),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            "Upgrade Your Guest Account",
                            style = MaterialTheme.typography.titleLarge,
                            color = DevHubColors.NavyPrimary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Link your current guest session to Google or Email/Password without losing your requests or posts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DevHubColors.GoldOnSoft
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onGoogleUpgradeOrLink,
                            enabled = !isBusy,
                            colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Link / Sign up with Google", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = upName,
                            onValueChange = { upName = it },
                            label = { Text("Developer Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = upEmail,
                            onValueChange = { upEmail = it },
                            label = { Text("Email") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(6.dp))
                        OutlinedTextField(
                            value = upPassword,
                            onValueChange = { upPassword = it },
                            label = { Text("Password (min 6 chars)") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                if (upEmail.isNotBlank() && upPassword.length >= 6) {
                                    onUpgradeGuestEmail(upName, upEmail, upPassword)
                                }
                            },
                            enabled = !isBusy && upEmail.isNotBlank() && upPassword.length >= 6,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Link with Email & Password", color = DevHubColors.NavyPrimary)
                        }
                    }
                }
            }
        } else {
            // Profile editor for signed-up users
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
                    border = BorderStroke(1.dp, DevHubColors.CreamBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Developer Profile", style = MaterialTheme.typography.titleLarge, color = DevHubColors.NavyPrimary)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = editBio,
                            onValueChange = { editBio = it },
                            label = { Text("Bio / Tech Stack") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = { onUpdateProfile(editName, editBio) },
                            enabled = !isBusy && editName.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary)
                        ) {
                            Text("Save Profile")
                        }
                    }
                }
            }
        }

        // My Submitted Tool Requests
        item {
            Text(
                text = "Your Tool Requests (${myRequests.size})",
                style = MaterialTheme.typography.titleLarge,
                color = DevHubColors.NavyPrimary
            )
        }
        if (myRequests.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No tool requests submitted",
                    subtitle = "Request to add your developer tool from the Tools tab and track approval status here."
                )
            }
        } else {
            items(myRequests, key = { "my_${it.id}" }) { req ->
                ToolRequestStatusCard(request = req)
            }
        }

        // ADMIN CONSOLE
        if (isAdmin) {
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = DevHubColors.CreamBorder)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = DevHubColors.NavyPrimary)
                        Spacer(Modifier.width(8.dp))
                        Text("Admin Console", style = MaterialTheme.typography.headlineMedium, color = DevHubColors.NavyPrimary)
                    }
                    OutlinedButton(onClick = onSeedStarterContent, enabled = !isBusy) {
                        Text("Seed Starter Data", color = DevHubColors.NavyPrimary)
                    }
                }
            }

            // Add Official Tool Section
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
                    border = BorderStroke(1.dp, DevHubColors.NavyPrimary.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Add Developer Tool", style = MaterialTheme.typography.titleLarge, color = DevHubColors.NavyPrimary)
                            Button(
                                onClick = { showAddToolForm = !showAddToolForm },
                                colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.OfficialGold, contentColor = DevHubColors.NavyPrimary)
                            ) {
                                Text(if (showAddToolForm) "Hide Form" else "+ Add Tool", fontWeight = FontWeight.Bold)
                            }
                        }

                        if (showAddToolForm) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = toolName,
                                onValueChange = { toolName = it },
                                label = { Text("Tool Name *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = toolCreator,
                                onValueChange = { toolCreator = it },
                                label = { Text("Creator Name *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = toolTagline,
                                onValueChange = { toolTagline = it },
                                label = { Text("Short Tagline") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Category", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("SDK", "CLI", "API", "UI Kit", "Testing", "DevOps", "Built-in").forEach { cat ->
                                    OfficialFilterChip(label = cat, selected = toolCategory == cat, onClick = { toolCategory = cat })
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = toolWebsite,
                                onValueChange = { toolWebsite = it },
                                label = { Text("Tool / Website URL (https://...)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = toolRepo,
                                onValueChange = { toolRepo = it },
                                label = { Text("Repository URL (optional)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            Text("Optional Built-In Utility Binding", style = MaterialTheme.typography.labelLarge)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OfficialFilterChip(label = "None", selected = toolBuiltInKey == "", onClick = { toolBuiltInKey = "" })
                                BuiltInToolType.entries.forEach { util ->
                                    OfficialFilterChip(
                                        label = util.title,
                                        selected = toolBuiltInKey == util.key,
                                        onClick = { toolBuiltInKey = util.key }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = toolTags,
                                onValueChange = { toolTags = it },
                                label = { Text("Tags (comma separated)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = toolDesc,
                                onValueChange = { toolDesc = it },
                                label = { Text("Tool Description *") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(checked = toolFeatured, onCheckedChange = { toolFeatured = it })
                                Text("Feature this tool on the Tools catalog")
                            }
                            Button(
                                onClick = {
                                    if (toolName.isNotBlank() && toolDesc.isNotBlank()) {
                                        onAddOfficialTool(
                                            toolName,
                                            toolTagline,
                                            toolDesc,
                                            toolCategory,
                                            toolWebsite,
                                            toolRepo,
                                            toolBuiltInKey,
                                            toolCreator,
                                            toolTags,
                                            toolFeatured
                                        ) {
                                            toolName = ""
                                            toolTagline = ""
                                            toolWebsite = ""
                                            toolRepo = ""
                                            toolDesc = ""
                                            showAddToolForm = false
                                        }
                                    }
                                },
                                enabled = !isBusy && toolName.isNotBlank() && toolDesc.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.NavyPrimary),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Publish Tool to Catalog", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // Pending Tool Requests Queue
            val pendingRequests = allRequests.filter { it.status.trim().equals("pending", ignoreCase = true) }
            item {
                Text(
                    text = "Pending Tool Requests (${pendingRequests.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = DevHubColors.NavyPrimary
                )
            }
            if (pendingRequests.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "No pending requests",
                        subtitle = "Community tool submissions waiting for your approval will appear here."
                    )
                }
            } else {
                items(pendingRequests, key = { "adm_${it.id}" }) { req ->
                    AdminReviewRequestCard(
                        request = req,
                        isBusy = isBusy,
                        onApprove = { note -> onApproveRequest(req, note) },
                        onReject = { note -> onRejectRequest(req.id, note) }
                    )
                }
            }

            // Manage Published Tools
            if (tools.isNotEmpty()) {
                item {
                    Text(
                        text = "Manage Published Tools (${tools.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = DevHubColors.NavyPrimary
                    )
                }
                items(tools, key = { "adm_tool_${it.id}" }) { tool ->
                    Surface(
                        color = DevHubColors.PureWhite,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DevHubColors.CreamBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(tool.name, fontWeight = FontWeight.SemiBold, color = DevHubColors.NavyPrimary)
                                Text("${tool.category} • By ${tool.creatorName}", style = MaterialTheme.typography.labelSmall, color = DevHubColors.SlateMuted)
                            }
                            IconButton(onClick = { onDeleteTool(tool.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Delete tool", tint = DevHubColors.ErrorCrimson)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolRequestStatusCard(request: ToolRequest) {
    val (bg, fg) = when (request.status) {
        "approved" -> DevHubColors.SoftGreenBg to DevHubColors.SuccessGreen
        "rejected" -> DevHubColors.SoftRedBg to DevHubColors.ErrorCrimson
        else -> DevHubColors.SoftGoldContainer to DevHubColors.GoldOnSoft
    }
    Card(
        colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
        border = BorderStroke(1.dp, DevHubColors.CreamBorder),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(request.toolName, style = MaterialTheme.typography.titleMedium, color = DevHubColors.NavyPrimary)
                OfficialPill(text = request.status.uppercase(), backgroundColor = bg, contentColor = fg)
            }
            Spacer(Modifier.height(4.dp))
            Text("Creator: ${request.creatorName}", style = MaterialTheme.typography.labelLarge, color = DevHubColors.SlateMuted)
            if (!request.adminNote.isNullOrBlank()) {
                Spacer(Modifier.height(6.dp))
                Text("Reviewer note: ${request.adminNote}", style = MaterialTheme.typography.bodyMedium, color = DevHubColors.NavyText)
            }
        }
    }
}

@Composable
private fun AdminReviewRequestCard(
    request: ToolRequest,
    isBusy: Boolean,
    onApprove: (String) -> Unit,
    onReject: (String) -> Unit
) {
    var note by remember { mutableStateOf("") }
    Card(
        colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
        border = BorderStroke(1.dp, DevHubColors.OfficialGold),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OfficialPill(text = request.category.ifBlank { "SDK" })
                Text("Creator: ${request.creatorName}", style = MaterialTheme.typography.labelLarge, color = DevHubColors.NavyPrimary)
            }
            Spacer(Modifier.height(8.dp))
            Text(request.toolName, style = MaterialTheme.typography.titleLarge, color = DevHubColors.NavyPrimary)
            if (request.tagline.isNotBlank()) {
                Text(request.tagline, style = MaterialTheme.typography.bodyMedium, color = DevHubColors.SlateMuted)
            }
            Spacer(Modifier.height(6.dp))
            Text(request.description, style = MaterialTheme.typography.bodyMedium, color = DevHubColors.NavyText)
            if (request.websiteUrl.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text("URL: ${request.websiteUrl}", style = MaterialTheme.typography.labelSmall, color = DevHubColors.NavySecondary)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Review Note (optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { onApprove(note) },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(containerColor = DevHubColors.SuccessGreen),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Approve & Publish")
                }
                OutlinedButton(
                    onClick = { onReject(note) },
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, DevHubColors.ErrorCrimson),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Close, contentDescription = null, tint = DevHubColors.ErrorCrimson, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reject", color = DevHubColors.ErrorCrimson)
                }
            }
        }
    }
}
