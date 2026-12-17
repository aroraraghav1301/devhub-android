package com.devhub.platform.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.PersonOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.devhub.platform.ui.theme.DevHubColors

@Composable
fun AuthScreen(
    isBusy: Boolean,
    errorMessage: String?,
    onSignUpEmail: (name: String, email: String, password: String) -> Unit,
    onSignInEmail: (email: String, password: String) -> Unit,
    onGoogleAuth: () -> Unit,
    onContinueAsGuest: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Sign Up, 1 = Sign In
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DevHubColors.CreamBackground)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(16.dp))

        // Official Dark Blue Header Card
        Surface(
            color = DevHubColors.NavyPrimary,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(DevHubColors.OfficialGold, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = null,
                            tint = DevHubColors.NavyPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "DEVHUB OFFICIAL",
                            style = MaterialTheme.typography.labelSmall,
                            color = DevHubColors.OfficialGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Developer Platform",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DevHubColors.PureWhite
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Access curated & built-in developer tools, submit your creations, read engineering blogs, and connect in Community & Q&A.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DevHubColors.WarmCreamSurface.copy(alpha = 0.9f)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = DevHubColors.PureWhite),
            border = BorderStroke(1.dp, DevHubColors.CreamBorder),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = DevHubColors.PureWhite,
                    contentColor = DevHubColors.NavyPrimary,
                    indicator = { tabPositions ->
                        SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                            color = DevHubColors.OfficialGold
                        )
                    }
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            selectedTab = 0
                            localError = null
                        },
                        text = { Text("Sign Up", fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            selectedTab = 1
                            localError = null
                        },
                        text = { Text("Sign In", fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(Modifier.height(16.dp))

                val shownError = localError ?: errorMessage
                if (!shownError.isNullOrBlank()) {
                    Surface(
                        color = DevHubColors.SoftRedBg,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            text = shownError,
                            color = DevHubColors.ErrorCrimson,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (selectedTab == 0) {
                    Text(
                        text = "Create your developer account",
                        style = MaterialTheme.typography.titleMedium,
                        color = DevHubColors.NavyPrimary
                    )
                    Spacer(Modifier.height(10.dp))

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Developer Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                } else {
                    Text(
                        text = "Welcome back, developer",
                        style = MaterialTheme.typography.titleMedium,
                        color = DevHubColors.NavyPrimary
                    )
                    Spacer(Modifier.height(10.dp))
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        localError = null
                        if (selectedTab == 0) {
                            when {
                                name.isBlank() -> localError = "Please enter your developer name."
                                email.isBlank() -> localError = "Please enter a valid email address."
                                password.length < 6 -> localError = "Password must be at least 6 characters."
                                else -> onSignUpEmail(name, email, password)
                            }
                        } else {
                            when {
                                email.isBlank() -> localError = "Please enter your email address."
                                password.isBlank() -> localError = "Please enter your password."
                                else -> onSignInEmail(email, password)
                            }
                        }
                    },
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DevHubColors.NavyPrimary,
                        contentColor = DevHubColors.PureWhite
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    if (isBusy) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = DevHubColors.OfficialGold,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(
                            text = if (selectedTab == 0) "Sign Up with Email" else "Sign In with Email",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f), color = DevHubColors.CreamBorder)
                    Text(
                        text = "  OR  ",
                        style = MaterialTheme.typography.labelSmall,
                        color = DevHubColors.SlateMuted
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f), color = DevHubColors.CreamBorder)
                }
                Spacer(Modifier.height(14.dp))

                // Google Sign-Up / Sign-In explicitly surfaced in BOTH Sign Up and Sign In panels
                Button(
                    onClick = onGoogleAuth,
                    enabled = !isBusy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DevHubColors.SoftGoldContainer,
                        contentColor = DevHubColors.NavyPrimary
                    ),
                    border = BorderStroke(1.dp, DevHubColors.OfficialGold),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = if (selectedTab == 0) "Sign up with Google" else "Sign in with Google",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onContinueAsGuest,
                    enabled = !isBusy,
                    border = BorderStroke(1.dp, DevHubColors.NavySecondary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOutline,
                        contentDescription = null,
                        tint = DevHubColors.NavyPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Continue as Guest",
                        color = DevHubColors.NavyPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
