package com.devhub.platform.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devhub.platform.data.AuthRepository
import com.devhub.platform.data.PlatformRepository
import com.devhub.platform.model.Answer
import com.devhub.platform.model.BlogPost
import com.devhub.platform.model.CommentItem
import com.devhub.platform.model.CommunityPost
import com.devhub.platform.model.DevTool
import com.devhub.platform.model.Question
import com.devhub.platform.model.ToolRequest
import com.devhub.platform.model.UserProfile
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class DevHubViewModel(
    private val authRepo: AuthRepository = AuthRepository(),
    private val platformRepo: PlatformRepository = PlatformRepository()
) : ViewModel() {

    val currentUser: StateFlow<FirebaseUser?> = authRepo.observeAuthState()
        .stateIn(viewModelScope, SharingStarted.Eagerly, authRepo.currentUser)

    val userProfile: StateFlow<UserProfile?> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(null) else authRepo.observeUserProfile(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val isAdmin: StateFlow<Boolean> = combine(currentUser, userProfile) { user, profile ->
        authRepo.isUserAdmin(user, profile)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val tools: StateFlow<List<DevTool>> = currentUser
        .flatMapLatest { user -> if (user == null) flowOf(emptyList()) else platformRepo.observeTools() }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val myToolRequests: StateFlow<List<ToolRequest>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(emptyList()) else platformRepo.observeMyToolRequests(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val allToolRequests: StateFlow<List<ToolRequest>> = combine(currentUser, isAdmin) { user, admin ->
        user to admin
    }.flatMapLatest { (user, admin) ->
        if (user != null && admin) platformRepo.observeAllToolRequests() else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val blogPosts: StateFlow<List<BlogPost>> = combine(currentUser, isAdmin) { user, admin ->
        user to admin
    }.flatMapLatest { (user, admin) ->
        if (user == null) flowOf(emptyList()) else platformRepo.observeBlogPosts(admin)
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val communityPosts: StateFlow<List<CommunityPost>> = currentUser
        .flatMapLatest { user -> if (user == null) flowOf(emptyList()) else platformRepo.observeCommunityPosts() }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    val questions: StateFlow<List<Question>> = currentUser
        .flatMapLatest { user -> if (user == null) flowOf(emptyList()) else platformRepo.observeQuestions() }
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun resolvedDisplayName(): String {
        val profileName = userProfile.value?.displayName?.takeIf { it.isNotBlank() }
        val authName = currentUser.value?.displayName?.takeIf { it.isNotBlank() }
        val isGuest = currentUser.value?.isAnonymous == true
        return profileName ?: authName ?: if (isGuest) "Guest Developer" else "Developer"
    }

    fun signUpWithEmail(name: String, email: String, password: String) = runAction {
        authRepo.signUpWithEmail(name, email, password)
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not create account" }
    }

    fun signInWithEmail(email: String, password: String) = runAction {
        authRepo.signInWithEmail(email, password)
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Sign in failed" }
    }

    fun signInOrUpWithGoogle(context: Context) = runAction {
        authRepo.signInOrUpWithGoogle(context)
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Google sign-in failed" }
    }

    fun continueAsGuest() = runAction {
        authRepo.continueAsGuest()
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Guest sign-in failed" }
    }

    fun upgradeGuestWithEmail(name: String, email: String, password: String) = runAction {
        authRepo.upgradeGuestWithEmail(name, email, password)
            .onSuccess { _statusMessage.value = "Guest account upgraded successfully!" }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Account upgrade failed" }
    }

    fun updateProfile(displayName: String, bio: String) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        authRepo.updateProfileDetails(uid, displayName, bio)
            .onSuccess { _statusMessage.value = "Profile updated." }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Profile update failed" }
    }

    fun signOut() {
        authRepo.signOut()
    }

    fun submitToolRequest(
        toolName: String,
        tagline: String,
        description: String,
        category: String,
        websiteUrl: String,
        repoUrl: String,
        creatorName: String,
        onSuccess: () -> Unit
    ) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        platformRepo.submitToolRequest(
            toolName = toolName,
            tagline = tagline,
            description = description,
            category = category,
            websiteUrl = websiteUrl,
            repoUrl = repoUrl,
            creatorName = creatorName,
            requesterUid = uid,
            requesterName = resolvedDisplayName()
        ).onSuccess {
            _statusMessage.value = "Tool request submitted for review!"
            onSuccess()
        }.onFailure {
            _statusMessage.value = it.localizedMessage ?: "Could not submit tool request"
        }
    }

    fun addOfficialTool(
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
    ) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        val tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        platformRepo.addOfficialTool(
            name = name,
            tagline = tagline,
            description = description,
            category = category,
            websiteUrl = websiteUrl,
            repoUrl = repoUrl,
            builtInKey = builtInKey,
            creatorName = creatorName.ifBlank { resolvedDisplayName() },
            tags = tags,
            isFeatured = isFeatured,
            adminUid = uid
        ).onSuccess {
            _statusMessage.value = "Developer tool published!"
            onSuccess()
        }.onFailure {
            _statusMessage.value = it.localizedMessage ?: "Failed to add tool"
        }
    }

    fun deleteTool(toolId: String) = runAction {
        platformRepo.deleteTool(toolId)
            .onSuccess { _statusMessage.value = "Tool removed from catalog." }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to remove tool" }
    }

    fun approveToolRequest(request: ToolRequest, note: String) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        platformRepo.approveToolRequest(request, uid, note)
            .onSuccess { _statusMessage.value = "Approved & published '${request.toolName}'!" }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Approval failed" }
    }

    fun rejectToolRequest(requestId: String, note: String) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        platformRepo.rejectToolRequest(requestId, note, uid)
            .onSuccess { _statusMessage.value = "Tool request rejected." }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Rejection failed" }
    }

    fun publishBlogPost(
        title: String,
        summary: String,
        content: String,
        category: String,
        tagsCsv: String,
        onSuccess: () -> Unit
    ) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        val tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        platformRepo.publishBlogPost(
            title = title,
            summary = summary,
            content = content,
            category = category,
            tags = tags,
            authorName = resolvedDisplayName(),
            authorUid = uid
        ).onSuccess {
            _statusMessage.value = "Blog article published!"
            onSuccess()
        }.onFailure {
            _statusMessage.value = it.localizedMessage ?: "Failed to publish blog article"
        }
    }

    fun toggleBlogLike(postId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            platformRepo.toggleBlogLike(postId, uid)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update like" }
        }
    }

    fun observeBlogComments(postId: String): Flow<List<CommentItem>> =
        platformRepo.observeComments("blog_posts", postId)

    fun addBlogComment(postId: String, body: String, onSuccess: () -> Unit) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        platformRepo.addBlogComment(postId, uid, resolvedDisplayName(), body)
            .onSuccess { onSuccess() }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to post comment" }
    }

    fun createCommunityPost(title: String, body: String, topic: String, onSuccess: () -> Unit) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        platformRepo.createCommunityPost(title, body, topic, uid, resolvedDisplayName())
            .onSuccess {
                _statusMessage.value = "Posted to Community!"
                onSuccess()
            }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to publish post" }
    }

    fun toggleCommunityUpvote(postId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            platformRepo.toggleCommunityUpvote(postId, uid)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not upvote" }
        }
    }

    fun observeCommunityComments(postId: String): Flow<List<CommentItem>> =
        platformRepo.observeComments("community_posts", postId)

    fun addCommunityComment(postId: String, body: String, onSuccess: () -> Unit) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        platformRepo.addCommunityComment(postId, uid, resolvedDisplayName(), body)
            .onSuccess { onSuccess() }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to add comment" }
    }

    fun createQuestion(title: String, body: String, tagsCsv: String, onSuccess: () -> Unit) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        val tags = tagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        platformRepo.createQuestion(title, body, tags, uid, resolvedDisplayName())
            .onSuccess {
                _statusMessage.value = "Question posted to Q&A!"
                onSuccess()
            }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to post question" }
    }

    fun toggleQuestionUpvote(questionId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            platformRepo.toggleQuestionUpvote(questionId, uid)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not upvote question" }
        }
    }

    fun observeAnswers(questionId: String): Flow<List<Answer>> =
        platformRepo.observeAnswers(questionId)

    fun addAnswer(questionId: String, body: String, onSuccess: () -> Unit) = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        platformRepo.addAnswer(questionId, uid, resolvedDisplayName(), body)
            .onSuccess { onSuccess() }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to post answer" }
    }

    fun toggleAnswerUpvote(questionId: String, answerId: String) {
        val uid = currentUser.value?.uid ?: return
        viewModelScope.launch {
            platformRepo.toggleAnswerUpvote(questionId, answerId, uid)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not upvote answer" }
        }
    }

    fun acceptAnswer(questionId: String, answerId: String) = runAction {
        platformRepo.acceptAnswer(questionId, answerId)
            .onSuccess { _statusMessage.value = "Marked answer as accepted solution!" }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not accept answer" }
    }

    fun seedStarterContent() = runAction {
        val uid = currentUser.value?.uid ?: return@runAction
        platformRepo.seedStarterContent(uid, resolvedDisplayName())
            .onSuccess { _statusMessage.value = "Starter tools & welcome article ready!" }
            .onFailure { _statusMessage.value = it.localizedMessage ?: "Failed to seed starter content" }
    }

    private fun runAction(block: suspend () -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            try {
                block()
            } finally {
                _isBusy.value = false
            }
        }
    }
}
