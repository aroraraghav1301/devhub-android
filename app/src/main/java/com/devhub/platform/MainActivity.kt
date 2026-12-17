package com.devhub.platform

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devhub.platform.ui.DevHubViewModel
import com.devhub.platform.ui.components.OfficialPill
import com.devhub.platform.ui.screens.AuthScreen
import com.devhub.platform.ui.screens.BlogScreen
import com.devhub.platform.ui.screens.CommunityScreen
import com.devhub.platform.ui.screens.ProfileAndAdminScreen
import com.devhub.platform.ui.screens.QaScreen
import com.devhub.platform.ui.screens.ToolsScreen
import com.devhub.platform.ui.theme.DevHubColors
import com.devhub.platform.ui.theme.DevHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevHubTheme {
                DevHubRoot()
            }
        }
    }
}

private enum class PlatformTab(val label: String, val icon: ImageVector) {
    TOOLS("Tools", Icons.Default.Build),
    COMMUNITY("Community", Icons.Default.Forum),
    BLOG("Blog", Icons.AutoMirrored.Filled.Article),
    QA("Q & A", Icons.Default.QuestionAnswer),
    PROFILE("Profile", Icons.Default.Person)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DevHubRoot(vm: DevHubViewModel = viewModel()) {
    val context = LocalContext.current
    val currentUser by vm.currentUser.collectAsState()
    val userProfile by vm.userProfile.collectAsState()
    val isAdmin by vm.isAdmin.collectAsState()
    val isBusy by vm.isBusy.collectAsState()
    val statusMessage by vm.statusMessage.collectAsState()

    val tools by vm.tools.collectAsState()
    val myRequests by vm.myToolRequests.collectAsState()
    val allRequests by vm.allToolRequests.collectAsState()
    val blogPosts by vm.blogPosts.collectAsState()
    val communityPosts by vm.communityPosts.collectAsState()
    val questions by vm.questions.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by remember { mutableIntStateOf(0) }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            if (currentUser != null) {
                snackbarHostState.showSnackbar(msg)
                vm.clearStatusMessage()
            }
        }
    }

    if (currentUser == null) {
        AuthScreen(
            isBusy = isBusy,
            errorMessage = statusMessage,
            onSignUpEmail = { name, email, pass ->
                vm.clearStatusMessage()
                vm.signUpWithEmail(name, email, pass)
            },
            onSignInEmail = { email, pass ->
                vm.clearStatusMessage()
                vm.signInWithEmail(email, pass)
            },
            onGoogleAuth = {
                vm.clearStatusMessage()
                vm.signInOrUpWithGoogle(context)
            },
            onContinueAsGuest = {
                vm.clearStatusMessage()
                vm.continueAsGuest()
            }
        )
        return
    }

    val activeUser = currentUser!!

    Scaffold(
        containerColor = DevHubColors.CreamBackground,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = DevHubColors.NavyPrimary,
                    titleContentColor = DevHubColors.PureWhite
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "DEVHUB",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = DevHubColors.OfficialGold
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "PLATFORM",
                            style = MaterialTheme.typography.labelLarge,
                            color = DevHubColors.PureWhite
                        )
                        if (activeUser.isAnonymous) {
                            Spacer(Modifier.width(8.dp))
                            OfficialPill(text = "GUEST")
                        } else if (isAdmin) {
                            Spacer(Modifier.width(8.dp))
                            OfficialPill(text = "ADMIN")
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = DevHubColors.PureWhite,
                tonalElevation = 0.dp
            ) {
                PlatformTab.entries.forEachIndexed { idx, tab ->
                    val selected = selectedTab == idx
                    NavigationBarItem(
                        selected = selected,
                        onClick = { selectedTab = idx },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = DevHubColors.NavyPrimary,
                            selectedTextColor = DevHubColors.NavyPrimary,
                            indicatorColor = DevHubColors.SoftGoldContainer,
                            unselectedIconColor = DevHubColors.SlateMuted,
                            unselectedTextColor = DevHubColors.SlateMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (activeUser.isAnonymous) {
                Surface(
                    color = DevHubColors.SoftGoldContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Guest Mode active — upgrade anytime in Profile to save your account.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DevHubColors.GoldOnSoft,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                when (PlatformTab.entries[selectedTab]) {
                    PlatformTab.TOOLS -> ToolsScreen(
                        tools = tools,
                        myRequests = myRequests,
                        isAdmin = isAdmin,
                        isBusy = isBusy,
                        defaultCreatorName = vm.resolvedDisplayName(),
                        onOpenAdmin = { selectedTab = PlatformTab.PROFILE.ordinal },
                        onSubmitToolRequest = vm::submitToolRequest
                    )

                    PlatformTab.COMMUNITY -> CommunityScreen(
                        posts = communityPosts,
                        isBusy = isBusy,
                        observeComments = vm::observeCommunityComments,
                        onCreatePost = vm::createCommunityPost,
                        onUpvotePost = vm::toggleCommunityUpvote,
                        onAddComment = vm::addCommunityComment
                    )

                    PlatformTab.BLOG -> BlogScreen(
                        posts = blogPosts,
                        isAdmin = isAdmin,
                        isBusy = isBusy,
                        observeComments = vm::observeBlogComments,
                        onToggleLike = vm::toggleBlogLike,
                        onAddComment = vm::addBlogComment,
                        onPublishPost = vm::publishBlogPost
                    )

                    PlatformTab.QA -> QaScreen(
                        questions = questions,
                        currentUid = activeUser.uid,
                        isAdmin = isAdmin,
                        isBusy = isBusy,
                        observeAnswers = vm::observeAnswers,
                        onCreateQuestion = vm::createQuestion,
                        onUpvoteQuestion = vm::toggleQuestionUpvote,
                        onAddAnswer = vm::addAnswer,
                        onUpvoteAnswer = vm::toggleAnswerUpvote,
                        onAcceptAnswer = vm::acceptAnswer
                    )

                    PlatformTab.PROFILE -> ProfileAndAdminScreen(
                        user = activeUser,
                        profile = userProfile,
                        isAdmin = isAdmin,
                        isBusy = isBusy,
                        myRequests = myRequests,
                        allRequests = allRequests,
                        tools = tools,
                        onUpdateProfile = vm::updateProfile,
                        onUpgradeGuestEmail = vm::upgradeGuestWithEmail,
                        onGoogleUpgradeOrLink = { vm.signInOrUpWithGoogle(context) },
                        onSignOut = vm::signOut,
                        onAddOfficialTool = vm::addOfficialTool,
                        onDeleteTool = vm::deleteTool,
                        onApproveRequest = vm::approveToolRequest,
                        onRejectRequest = vm::rejectToolRequest,
                        onSeedStarterContent = vm::seedStarterContent
                    )
                }
            }
        }
    }
}
