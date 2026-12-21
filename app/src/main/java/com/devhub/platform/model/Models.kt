package com.devhub.platform.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName

data class UserProfile(
    val uid: String = "",
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val bio: String = "",
    val role: String = "user",
    @get:PropertyName("isAnonymous") val isAnonymous: Boolean = false,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class DevTool(
    val id: String = "",
    val name: String = "",
    val tagline: String = "",
    val description: String = "",
    val category: String = "SDK",
    val creatorName: String = "",
    val tags: List<String> = emptyList(),
    val websiteUrl: String = "",
    val repoUrl: String = "",
    val iconUrl: String = "",
    @get:PropertyName("isFeatured") val isFeatured: Boolean = false,
    val createdByUid: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val builtInKey: String
        get() = tags.firstOrNull { it.startsWith("builtin:") }?.removePrefix("builtin:") ?: ""
}

data class ToolRequest(
    val id: String = "",
    val requesterUid: String = "",
    val requesterName: String = "",
    val toolName: String = "",
    val tagline: String = "",
    val description: String = "",
    val category: String = "SDK",
    val creatorName: String = "",
    val websiteUrl: String = "",
    val repoUrl: String = "",
    val tags: List<String> = emptyList(),
    val status: String = "pending",
    val adminNote: String? = null,
    val reviewedAt: Timestamp? = null,
    val reviewedByUid: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class BlogPost(
    val id: String = "",
    val title: String = "",
    val summary: String = "",
    val content: String = "",
    val body: String = "",
    val category: String = "Engineering",
    val tags: List<String> = emptyList(),
    val coverImageUrl: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    @get:PropertyName("isPublished") val isPublished: Boolean = true,
    val likeCount: Int = 0,
    val readTimeMinutes: Int = 3,
    val publishedAt: Timestamp? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class CommunityPost(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String = "",
    val title: String = "",
    val body: String = "",
    val topic: String = "Discussion",
    val tags: List<String> = emptyList(),
    val upvotes: Int = 0,
    val commentCount: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class CommentItem(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String = "",
    val body: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class Question(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String = "",
    val title: String = "",
    val body: String = "",
    val tags: List<String> = emptyList(),
    @get:PropertyName("isResolved") val isResolved: Boolean = false,
    val acceptedAnswerId: String = "",
    val answerCount: Int = 0,
    val upvotes: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)

data class Answer(
    val id: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhotoUrl: String = "",
    val body: String = "",
    @get:PropertyName("isAccepted") val isAccepted: Boolean = false,
    val upvotes: Int = 0,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
)
