package com.devhub.platform.data

import com.devhub.platform.model.Answer
import com.devhub.platform.model.BlogPost
import com.devhub.platform.model.CommentItem
import com.devhub.platform.model.CommunityPost
import com.devhub.platform.model.DevTool
import com.devhub.platform.model.Question
import com.devhub.platform.model.ToolRequest
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class PlatformRepository(
    private val db: FirebaseFirestore = Firebase.firestore
) {
    private fun normalizeHttpUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ""
        return if (trimmed.startsWith("https://", ignoreCase = true) ||
            trimmed.startsWith("http://", ignoreCase = true)
        ) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun observeTools(): Flow<List<DevTool>> = callbackFlow {
        val reg = db.collection("tools")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(DevTool::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeMyToolRequests(uid: String): Flow<List<ToolRequest>> = callbackFlow {
        val reg = db.collection("tool_requests")
            .whereEqualTo("requesterUid", uid)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(ToolRequest::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAllToolRequests(): Flow<List<ToolRequest>> = callbackFlow {
        val reg = db.collection("tool_requests")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(ToolRequest::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeBlogPosts(isAdmin: Boolean): Flow<List<BlogPost>> = callbackFlow {
        val query = if (isAdmin) {
            db.collection("blog_posts").orderBy("createdAt", Query.Direction.DESCENDING)
        } else {
            db.collection("blog_posts")
                .whereEqualTo("isPublished", true)
                .orderBy("createdAt", Query.Direction.DESCENDING)
        }
        val reg = query.addSnapshotListener { snap, err ->
            if (err != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val list = snap?.documents?.mapNotNull { doc ->
                doc.toObject(BlogPost::class.java)?.copy(id = doc.id)
            }.orEmpty()
            trySend(list)
        }
        awaitClose { reg.remove() }
    }

    fun observeCommunityPosts(): Flow<List<CommunityPost>> = callbackFlow {
        val reg = db.collection("community_posts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(CommunityPost::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeQuestions(): Flow<List<Question>> = callbackFlow {
        val query = db.collection("questions").orderBy("createdAt", Query.Direction.DESCENDING)
        runCatching { query.get(Source.SERVER).await() }.onSuccess { snap ->
            val list = snap.documents.mapNotNull { doc ->
                doc.toObject(Question::class.java)?.copy(id = doc.id)
            }
            trySend(list)
        }
        val reg = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Question::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeComments(collectionName: String, parentId: String): Flow<List<CommentItem>> = callbackFlow {
        val reg = db.collection(collectionName).document(parentId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(CommentItem::class.java)?.copy(id = doc.id)
                }.orEmpty()
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    fun observeAnswers(questionId: String): Flow<List<Answer>> = callbackFlow {
        val query = db.collection("questions").document(questionId)
            .collection("answers").orderBy("createdAt", Query.Direction.ASCENDING)
        runCatching { query.get(Source.SERVER).await() }.onSuccess { snap ->
            val list = snap.documents.mapNotNull { doc ->
                doc.toObject(Answer::class.java)?.copy(id = doc.id)
            }.sortedWith(compareByDescending<Answer> { it.isAccepted }.thenByDescending { it.upvotes })
            trySend(list)
        }
        val reg = query.addSnapshotListener { snap, err ->
                if (err != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snap?.documents?.mapNotNull { doc ->
                    doc.toObject(Answer::class.java)?.copy(id = doc.id)
                }.orEmpty().sortedWith(
                    compareByDescending<Answer> { it.isAccepted }.thenByDescending { it.upvotes }
                )
                trySend(list)
            }
        awaitClose { reg.remove() }
    }

    // --- Developer Tools (Admin) ---

    suspend fun addOfficialTool(
        name: String,
        tagline: String,
        description: String,
        category: String,
        websiteUrl: String,
        repoUrl: String,
        builtInKey: String,
        creatorName: String,
        tags: List<String>,
        isFeatured: Boolean,
        adminUid: String
    ): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val combinedTags = buildList {
            if (builtInKey.isNotBlank()) add("builtin:${builtInKey.trim()}")
            addAll(tags.map { it.trim().take(40) }.filter { it.isNotEmpty() })
        }.distinct().take(10)

        val docRef = db.collection("tools").document()
        val data = hashMapOf(
            "id" to docRef.id,
            "name" to name.trim().take(100),
            "tagline" to tagline.trim().take(160),
            "description" to description.trim().take(5000),
            "category" to category.trim().take(40),
            "creatorName" to creatorName.trim().take(80),
            "tags" to combinedTags,
            "websiteUrl" to normalizeHttpUrl(websiteUrl).take(500),
            "repoUrl" to normalizeHttpUrl(repoUrl).take(500),
            "iconUrl" to "",
            "isFeatured" to isFeatured,
            "createdByUid" to adminUid,
            "createdAt" to now,
            "updatedAt" to now
        )
        docRef.set(data).await()
    }

    suspend fun deleteTool(toolId: String): Result<Unit> = runCatching {
        db.collection("tools").document(toolId).delete().await()
    }

    // --- Tool Requests (Users & Guests) ---

    suspend fun submitToolRequest(
        toolName: String,
        tagline: String,
        description: String,
        category: String,
        websiteUrl: String,
        repoUrl: String,
        creatorName: String,
        requesterUid: String,
        requesterName: String
    ): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val docRef = db.collection("tool_requests").document()
        val data = hashMapOf(
            "id" to docRef.id,
            "requesterUid" to requesterUid,
            "requesterName" to requesterName.trim().take(80),
            "toolName" to toolName.trim().take(100),
            "tagline" to tagline.trim().take(160),
            "description" to description.trim().take(3000),
            "category" to category.trim().take(40),
            "creatorName" to creatorName.trim().take(80),
            "websiteUrl" to normalizeHttpUrl(websiteUrl).take(500),
            "repoUrl" to normalizeHttpUrl(repoUrl).take(500),
            "tags" to listOf(category.trim().lowercase().take(40)).filter { it.isNotEmpty() },
            "status" to "pending",
            "adminNote" to "",
            "createdAt" to now,
            "updatedAt" to now
        )
        docRef.set(data).await()
    }

    suspend fun approveToolRequest(request: ToolRequest, adminUid: String, adminNote: String): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val batch = db.batch()
        val reqRef = db.collection("tool_requests").document(request.id)
        batch.update(
            reqRef,
            mapOf(
                "status" to "approved",
                "adminNote" to adminNote.trim().ifBlank { "Approved and published to DevHub Tools." }.take(1000),
                "reviewedAt" to now,
                "reviewedByUid" to adminUid,
                "updatedAt" to now
            )
        )
        val newToolRef = db.collection("tools").document()
        val toolTags = (request.tags + "community")
            .map { it.trim().take(40) }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(10)
        batch.set(
            newToolRef,
            hashMapOf(
                "id" to newToolRef.id,
                "name" to request.toolName.take(100),
                "tagline" to request.tagline.ifBlank { "Community-contributed developer tool" }.take(160),
                "description" to request.description.take(5000),
                "category" to request.category.ifBlank { "SDK" }.take(40),
                "creatorName" to request.creatorName.take(80),
                "tags" to toolTags,
                "websiteUrl" to normalizeHttpUrl(request.websiteUrl).take(500),
                "repoUrl" to normalizeHttpUrl(request.repoUrl).take(500),
                "iconUrl" to "",
                "isFeatured" to false,
                "createdByUid" to adminUid,
                "createdAt" to now,
                "updatedAt" to now
            )
        )
        batch.commit().await()
    }

    suspend fun rejectToolRequest(requestId: String, adminNote: String, adminUid: String): Result<Unit> = runCatching {
        val now = Timestamp.now()
        db.collection("tool_requests").document(requestId).update(
            mapOf(
                "status" to "rejected",
                "adminNote" to adminNote.trim().ifBlank { "Does not meet catalog guidelines yet." }.take(1000),
                "reviewedAt" to now,
                "reviewedByUid" to adminUid,
                "updatedAt" to now
            )
        ).await()
    }

    // --- Blog ---

    suspend fun publishBlogPost(
        title: String,
        summary: String,
        content: String,
        category: String,
        tags: List<String>,
        authorName: String,
        authorUid: String
    ): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val words = content.trim().split(Regex("\\s+")).size
        val readMinutes = (words / 180).coerceIn(1, 180)
        val docRef = db.collection("blog_posts").document()
        docRef.set(
            hashMapOf(
                "id" to docRef.id,
                "title" to title.trim().take(200),
                "summary" to summary.trim().take(500),
                "content" to content.trim().take(50000),
                "body" to content.trim().take(50000),
                "category" to category.trim().take(60),
                "tags" to tags.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(10),
                "coverImageUrl" to "",
                "authorUid" to authorUid,
                "authorName" to authorName.trim().take(80),
                "isPublished" to true,
                "likeCount" to 0,
                "readTimeMinutes" to readMinutes,
                "publishedAt" to now,
                "createdAt" to now,
                "updatedAt" to now
            )
        ).await()
    }

    suspend fun toggleBlogLike(postId: String, uid: String): Result<Unit> = runCatching {
        val postRef = db.collection("blog_posts").document(postId)
        val likeRef = postRef.collection("likes").document(uid)
        db.runTransaction { tx ->
            val postSnap = tx.get(postRef)
            val likeSnap = tx.get(likeRef)
            val currentLikes = (postSnap.getLong("likeCount") ?: 0L).toInt()
            if (likeSnap.exists()) {
                tx.delete(likeRef)
                tx.update(postRef, "likeCount", (currentLikes - 1).coerceAtLeast(0))
            } else {
                tx.set(likeRef, mapOf("uid" to uid, "createdAt" to Timestamp.now()))
                tx.update(postRef, "likeCount", currentLikes + 1)
            }
        }.await()
    }

    suspend fun addBlogComment(postId: String, authorUid: String, authorName: String, body: String): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val ref = db.collection("blog_posts").document(postId).collection("comments").document()
        ref.set(
            hashMapOf(
                "id" to ref.id,
                "authorUid" to authorUid,
                "authorName" to authorName.trim().take(80),
                "authorPhotoUrl" to "",
                "body" to body.trim().take(2000),
                "createdAt" to now,
                "updatedAt" to now
            )
        ).await()
    }

    // --- Community ---

    suspend fun createCommunityPost(
        title: String,
        body: String,
        topic: String,
        authorUid: String,
        authorName: String
    ): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val ref = db.collection("community_posts").document()
        ref.set(
            hashMapOf(
                "id" to ref.id,
                "authorUid" to authorUid,
                "authorName" to authorName.trim().take(80),
                "authorPhotoUrl" to "",
                "title" to title.trim().take(140),
                "body" to body.trim().take(5000),
                "topic" to topic.trim().take(40),
                "tags" to listOf(topic.trim().lowercase().take(40)).filter { it.isNotEmpty() },
                "upvotes" to 0,
                "commentCount" to 0,
                "createdAt" to now,
                "updatedAt" to now
            )
        ).await()
    }

    suspend fun toggleCommunityUpvote(postId: String, uid: String): Result<Unit> = runCatching {
        val postRef = db.collection("community_posts").document(postId)
        val likeRef = postRef.collection("likes").document(uid)
        db.runTransaction { tx ->
            val postSnap = tx.get(postRef)
            val likeSnap = tx.get(likeRef)
            val current = (postSnap.getLong("upvotes") ?: 0L).toInt()
            if (likeSnap.exists()) {
                tx.delete(likeRef)
                tx.update(postRef, "upvotes", (current - 1).coerceAtLeast(0))
            } else {
                tx.set(likeRef, mapOf("uid" to uid, "createdAt" to Timestamp.now()))
                tx.update(postRef, "upvotes", current + 1)
            }
        }.await()
    }

    suspend fun addCommunityComment(postId: String, authorUid: String, authorName: String, body: String): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val postRef = db.collection("community_posts").document(postId)
        val commentRef = postRef.collection("comments").document()
        db.runTransaction { tx ->
            val postSnap = tx.get(postRef)
            val count = (postSnap.getLong("commentCount") ?: 0L).toInt()
            tx.set(
                commentRef,
                hashMapOf(
                    "id" to commentRef.id,
                    "authorUid" to authorUid,
                    "authorName" to authorName.trim().take(80),
                    "authorPhotoUrl" to "",
                    "body" to body.trim().take(2000),
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
            tx.update(postRef, "commentCount", count + 1)
        }.await()
    }

    // --- Q & A ---

    suspend fun createQuestion(
        title: String,
        body: String,
        tags: List<String>,
        authorUid: String,
        authorName: String
    ): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val ref = db.collection("questions").document()
        ref.set(
            hashMapOf(
                "id" to ref.id,
                "authorUid" to authorUid,
                "authorName" to authorName.trim().take(80),
                "authorPhotoUrl" to "",
                "title" to title.trim().take(160),
                "body" to body.trim().take(6000),
                "tags" to tags.map { it.trim().take(40) }.filter { it.isNotEmpty() }.take(10),
                "isResolved" to false,
                "acceptedAnswerId" to "",
                "answerCount" to 0,
                "upvotes" to 0,
                "createdAt" to now,
                "updatedAt" to now
            )
        ).await()
    }

    suspend fun toggleQuestionUpvote(questionId: String, uid: String): Result<Unit> = runCatching {
        val qRef = db.collection("questions").document(questionId)
        val likeRef = qRef.collection("likes").document(uid)
        db.runTransaction { tx ->
            val qSnap = tx.get(qRef)
            val likeSnap = tx.get(likeRef)
            val current = (qSnap.getLong("upvotes") ?: 0L).toInt()
            if (likeSnap.exists()) {
                tx.delete(likeRef)
                tx.update(qRef, "upvotes", (current - 1).coerceAtLeast(0))
            } else {
                tx.set(likeRef, mapOf("uid" to uid, "createdAt" to Timestamp.now()))
                tx.update(qRef, "upvotes", current + 1)
            }
        }.await()
    }

    suspend fun addAnswer(questionId: String, authorUid: String, authorName: String, body: String): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val qRef = db.collection("questions").document(questionId)
        val ansRef = qRef.collection("answers").document()
        db.runTransaction { tx ->
            val qSnap = tx.get(qRef)
            val count = (qSnap.getLong("answerCount") ?: 0L).toInt()
            tx.set(
                ansRef,
                hashMapOf(
                    "id" to ansRef.id,
                    "authorUid" to authorUid,
                    "authorName" to authorName.trim().take(80),
                    "authorPhotoUrl" to "",
                    "body" to body.trim().take(6000),
                    "isAccepted" to false,
                    "upvotes" to 0,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            )
            tx.update(qRef, "answerCount", count + 1)
        }.await()
    }

    suspend fun toggleAnswerUpvote(questionId: String, answerId: String, uid: String): Result<Unit> = runCatching {
        val ansRef = db.collection("questions").document(questionId).collection("answers").document(answerId)
        val likeRef = ansRef.collection("likes").document(uid)
        db.runTransaction { tx ->
            val ansSnap = tx.get(ansRef)
            val likeSnap = tx.get(likeRef)
            val current = (ansSnap.getLong("upvotes") ?: 0L).toInt()
            if (likeSnap.exists()) {
                tx.delete(likeRef)
                tx.update(ansRef, "upvotes", (current - 1).coerceAtLeast(0))
            } else {
                tx.set(likeRef, mapOf("uid" to uid, "createdAt" to Timestamp.now()))
                tx.update(ansRef, "upvotes", current + 1)
            }
        }.await()
    }

    suspend fun acceptAnswer(questionId: String, answerId: String): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val qRef = db.collection("questions").document(questionId)
        val ansRef = qRef.collection("answers").document(answerId)
        val answers = qRef.collection("answers").get().await()
        val batch = db.batch()
        batch.update(
            qRef,
            mapOf(
                "isResolved" to true,
                "acceptedAnswerId" to answerId,
                "updatedAt" to now
            )
        )
        answers.documents.forEach { answer ->
            batch.update(answer.reference, mapOf("isAccepted" to (answer.id == answerId), "updatedAt" to now))
        }
        batch.commit().await()
    }

    suspend fun seedStarterContent(adminUid: String, adminName: String): Result<Unit> = runCatching {
        val now = Timestamp.now()
        val existingTools = db.collection("tools").limit(1).get().await()
        if (existingTools.isEmpty) {
            val starterTools = listOf(
                Triple(
                    "JSON Studio",
                    "Pretty-print, minify, and validate JSON payloads offline",
                    listOf("builtin:json_formatter", "json", "formatter", "offline")
                ),
                Triple(
                    "JWT & Token Inspector",
                    "Decode JWT headers and claims locally with zero network calls",
                    listOf("builtin:jwt_decoder", "jwt", "auth", "security")
                ),
                Triple(
                    "Base64 & Hash Lab",
                    "Encode/decode Base64 strings and compute SHA-256 checksums",
                    listOf("builtin:base64_codec", "base64", "sha256", "crypto")
                )
            )
            val batch = db.batch()
            starterTools.forEachIndexed { idx, (name, tagline, tags) ->
                val ref = db.collection("tools").document()
                batch.set(
                    ref,
                    hashMapOf(
                        "id" to ref.id,
                        "name" to name,
                        "tagline" to tagline,
                        "description" to "$tagline. Built directly into DevHub Platform for fast mobile developer workflows.",
                        "category" to "Built-in",
                        "creatorName" to adminName.take(80),
                        "tags" to tags,
                        "websiteUrl" to "",
                        "repoUrl" to "",
                        "iconUrl" to "",
                        "isFeatured" to (idx < 2),
                        "createdByUid" to adminUid,
                        "createdAt" to now,
                        "updatedAt" to now
                    )
                )
            }
            batch.commit().await()
        }

        val existingBlog = db.collection("blog_posts").limit(1).get().await()
        if (existingBlog.isEmpty) {
            val ref = db.collection("blog_posts").document()
            val bodyText = "Welcome to the official DevHub Developer Platform!\n\n" +
                "Here you can:\n" +
                "1. Access official & built-in developer tools directly from your Android device.\n" +
                "2. Submit requests to add your own developer tools—complete with creator attribution.\n" +
                "3. Share projects and discussions in the Community feed.\n" +
                "4. Ask technical questions and mark accepted solutions in Q&A.\n\n" +
                "Stay tuned for upcoming releases, SDK tutorials, and engineering deep dives."
            ref.set(
                hashMapOf(
                    "id" to ref.id,
                    "title" to "Welcome to DevHub: Official Developer Platform",
                    "summary" to "Explore curated developer tools, submit your own creations, and connect with engineers in Community and Q&A.",
                    "content" to bodyText,
                    "body" to bodyText,
                    "category" to "Announcement",
                    "tags" to listOf("welcome", "platform", "release"),
                    "coverImageUrl" to "",
                    "authorUid" to adminUid,
                    "authorName" to adminName.take(80),
                    "isPublished" to true,
                    "likeCount" to 0,
                    "readTimeMinutes" to 2,
                    "publishedAt" to now,
                    "createdAt" to now,
                    "updatedAt" to now
                )
            ).await()
        }
    }
}
