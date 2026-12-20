package com.devhub.platform.data

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.devhub.platform.R
import com.devhub.platform.model.UserProfile
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.AuthCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth = Firebase.auth,
    private val db: FirebaseFirestore = Firebase.firestore
) {
    companion object {
        const val OWNER_ADMIN_EMAIL = "raghavarora1301@gmail.com"
    }

    val currentUser: FirebaseUser?
        get() = auth.currentUser

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = callbackFlow {
        val registration = db.collection("users").document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                val profile = snapshot?.toObject(UserProfile::class.java)?.copy(uid = snapshot.id)
                trySend(profile)
            }
        awaitClose { registration.remove() }
    }

    fun isUserAdmin(user: FirebaseUser?, profile: UserProfile?): Boolean {
        if (user == null) return false
        if (profile?.role == "admin") return true
        return user.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
    }

    suspend fun signUpWithEmail(displayName: String, email: String, password: String): Result<FirebaseUser> {
        return runCatching {
            val cleanName = displayName.trim().ifBlank { email.substringBefore("@").ifBlank { "Developer" } }
            val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Sign up failed: missing user")
            user.updateProfile(userProfileChangeRequest { this.displayName = cleanName }).await()
            ensureUserProfile(user, explicitDisplayName = cleanName)
            user
        }
    }

    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> {
        return runCatching {
            val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
            val user = result.user ?: error("Sign in failed: missing user")
            ensureUserProfile(user)
            user
        }
    }

    suspend fun continueAsGuest(): Result<FirebaseUser> {
        return runCatching {
            val result = auth.signInAnonymously().await()
            val user = result.user ?: error("Guest sign-in failed")
            ensureUserProfile(user, explicitDisplayName = "Guest Developer")
            user
        }
    }

    suspend fun signInOrUpWithGoogle(context: Context): Result<FirebaseUser> {
        return runCatching {
            val credentialManager = CredentialManager.create(context)
            val webClientId = context.getString(R.string.default_web_client_id)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setServerClientId(webClientId)
                .setAutoSelectEnabled(false)
                .build()

            // GetGoogleIdOption is preferred when an account is already known on
            // the device. Some devices return "No credentials" for it even with
            // authorizedAccounts=false, so retry with the explicit Google sign-in
            // option, which opens the account chooser for new users as well.
            val credentialResponse = try {
                credentialManager.getCredential(
                    request = GetCredentialRequest.Builder()
                        .addCredentialOption(googleIdOption)
                        .build(),
                    context = context
                )
            } catch (_: Exception) {
                val signInWithGoogleOption = GetSignInWithGoogleOption.Builder(webClientId)
                    .build()
                credentialManager.getCredential(
                    request = GetCredentialRequest.Builder()
                        .addCredentialOption(signInWithGoogleOption)
                        .build(),
                    context = context
                )
            }
            val credential = credentialResponse.credential
            if (credential !is CustomCredential ||
                credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                error("Unexpected credential type returned by Google Sign-In")
            }

            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            val firebaseCredential = GoogleAuthProvider.getCredential(googleIdTokenCredential.idToken, null)
            signInOrLinkCredential(firebaseCredential, googleIdTokenCredential.displayName)
        }
    }

    suspend fun upgradeGuestWithEmail(displayName: String, email: String, password: String): Result<FirebaseUser> {
        return runCatching {
            val current = auth.currentUser ?: error("No active guest session")
            val cleanName = displayName.trim().ifBlank { email.substringBefore("@").ifBlank { "Developer" } }
            val credential = EmailAuthProvider.getCredential(email.trim(), password)
            val linked = current.linkWithCredential(credential).await()
            val user = linked.user ?: error("Failed to upgrade account")
            user.updateProfile(userProfileChangeRequest { this.displayName = cleanName }).await()
            syncUpgradedProfile(user, cleanName)
            user
        }
    }

    private suspend fun signInOrLinkCredential(
        credential: AuthCredential,
        preferredName: String?
    ): FirebaseUser {
        val existing = auth.currentUser
        val authResult = if (existing != null && existing.isAnonymous) {
            try {
                existing.linkWithCredential(credential).await()
            } catch (_: Exception) {
                auth.signInWithCredential(credential).await()
            }
        } else {
            auth.signInWithCredential(credential).await()
        }
        val user = authResult.user ?: error("Google authentication failed")
        ensureUserProfile(user, explicitDisplayName = preferredName)
        return user
    }

    suspend fun updateProfileDetails(uid: String, displayName: String, bio: String): Result<Unit> {
        return runCatching {
            val cleanName = displayName.trim().take(80)
            require(cleanName.isNotEmpty()) { "Display name cannot be empty" }
            val cleanBio = bio.trim().take(500)
            auth.currentUser?.updateProfile(userProfileChangeRequest { this.displayName = cleanName })?.await()
            val now = Timestamp.now()
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "displayName" to cleanName,
                        "bio" to cleanBio,
                        "updatedAt" to now
                    )
                ).await()
            db.collection("users_public").document(uid)
                .update(
                    mapOf(
                        "displayName" to cleanName,
                        "bio" to cleanBio,
                        "updatedAt" to now
                    )
                ).await()
        }
    }

    fun signOut() {
        auth.signOut()
    }

    private suspend fun ensureUserProfile(user: FirebaseUser, explicitDisplayName: String? = null) {
        val docRef = db.collection("users").document(user.uid)
        val publicRef = db.collection("users_public").document(user.uid)
        val snap = docRef.get().await()
        val now = Timestamp.now()
        if (!snap.exists()) {
            val resolvedName = (explicitDisplayName ?: user.displayName)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?: if (user.isAnonymous) "Guest Developer" else (user.email?.substringBefore("@") ?: "Developer")

            val photo = user.photoUrl?.toString()?.takeIf { it.startsWith("http") } ?: ""
            val payload = hashMapOf(
                "uid" to user.uid,
                "displayName" to resolvedName.take(80),
                "email" to (user.email ?: ""),
                "photoUrl" to photo,
                "bio" to "",
                "role" to "user",
                "isAnonymous" to user.isAnonymous,
                "createdAt" to now,
                "updatedAt" to now
            )
            val publicPayload = hashMapOf(
                "uid" to user.uid,
                "displayName" to resolvedName.take(80),
                "photoUrl" to photo,
                "bio" to "",
                "isAnonymous" to user.isAnonymous,
                "createdAt" to now,
                "updatedAt" to now
            )
            val batch = db.batch()
            batch.set(docRef, payload)
            batch.set(publicRef, publicPayload)
            batch.commit().await()
        } else if (!user.isAnonymous && snap.getString("email").isNullOrBlank() && !user.email.isNullOrBlank()) {
            syncUpgradedProfile(user, explicitDisplayName)
        }
    }

    private suspend fun syncUpgradedProfile(user: FirebaseUser, explicitDisplayName: String?) {
        val docRef = db.collection("users").document(user.uid)
        val publicRef = db.collection("users_public").document(user.uid)
        val resolvedName = (explicitDisplayName ?: user.displayName)
            ?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?: (user.email?.substringBefore("@") ?: "Developer")
        val photo = user.photoUrl?.toString()?.takeIf { it.startsWith("http") } ?: ""
        val now = Timestamp.now()
        val batch = db.batch()
        batch.update(
            docRef,
            mapOf(
                "displayName" to resolvedName.take(80),
                "email" to (user.email ?: ""),
                "photoUrl" to photo,
                "updatedAt" to now
            )
        )
        batch.update(
            publicRef,
            mapOf(
                "displayName" to resolvedName.take(80),
                "photoUrl" to photo,
                "updatedAt" to now
            )
        )
        batch.commit().await()
    }
}
