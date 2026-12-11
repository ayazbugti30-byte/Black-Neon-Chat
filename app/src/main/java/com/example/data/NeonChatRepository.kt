package com.example.data

import android.content.Context
import android.os.Build
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import java.security.MessageDigest
import java.security.SecureRandom
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.coroutines.cancellation.CancellationException

class NeonChatRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun requireUserEmail(): String = auth.currentUser?.email ?: ""

    fun observeCurrentUser(uid: String): Flow<UserAccount?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot -> snapshot.toUserAccount() }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw root
                }
        )
    }

    fun observePublicProfiles(): Flow<List<PublicProfile>> = flow {
        val uid = requireUserId()
        val path = "public_profiles"
        emitAll(
            db.collection(path)
                .whereEqualTo("discoverable", true)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toPublicProfile() }
                        .sortedWith(
                            compareByDescending<PublicProfile> { it.hasVerifiedBadge }
                                .thenBy { it.name.lowercase() }
                        )
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    fun observeChats(uid: String): Flow<List<ChatThread>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "chats"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toChatThread() }
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    fun observeBlockedByPeers(uid: String): Flow<Set<String>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "user_blocks"
        emitAll(
            db.collection(path)
                .whereEqualTo("blockedUid", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.getString("blockerUid") }.toSet()
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    fun observeMessages(chatId: String, uid: String): Flow<List<ChatMessage>> = flow {
        require(chatId.isNotBlank() && uid.isNotBlank()) { "ChatId and UID must not be blank" }
        val path = "chats/$chatId/messages"
        emitAll(
            db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toChatMessage() }
                        .sortedWith(
                            compareBy<ChatMessage> { it.createdAt?.seconds ?: Long.MAX_VALUE }
                                .thenBy { it.createdAt?.nanoseconds ?: Int.MAX_VALUE }
                        )
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    fun observeUpdates(): Flow<List<StatusUpdate>> = flow {
        val uid = requireUserId()
        val path = "updates"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toStatusUpdate() }
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    fun observeAllUsersForAdmin(): Flow<List<UserAccount>> = flow {
        val uid = requireUserId()
        val email = requireUserEmail()
        check(OwnerConstants.isOwnerEmail(email)) { "Owner admin access required" }
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toUserAccount() }
                        .sortedWith(
                            compareByDescending<UserAccount> { it.isOwner }
                                .thenByDescending { it.createdAt?.seconds ?: 0L }
                        )
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    fun observeModerationAlerts(): Flow<List<ModerationAlert>> = flow {
        val uid = requireUserId()
        val email = requireUserEmail()
        check(OwnerConstants.isOwnerEmail(email)) { "Owner admin access required" }
        val path = "moderation_alerts"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toModerationAlert() }
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun isUsernameAvailable(rawUsername: String, currentUid: String? = null): Result<Boolean> {
        val normalized = normalizeUsername(rawUsername)
        if (!isValidUsernameFormat(normalized)) return Result.success(false)
        val path = "usernames/$normalized"
        return try {
            requireUserId()
            val doc = db.collection("usernames").document(normalized).get().await()
            val available = !doc.exists() || (currentUid != null && doc.getString("uid") == currentUid)
            Result.success(available)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun generateUniqueUsernameForGoogleAccount(
        uid: String,
        email: String?,
        displayName: String?,
    ): String {
        val rawSource = email?.substringBefore("@")?.takeIf { it.isNotBlank() }
            ?: displayName?.takeIf { it.isNotBlank() }
            ?: "neonuser"
        val sanitizedBase = rawSource
            .lowercase()
            .replace(Regex("[^a-z0-9_]"), "_")
            .replace(Regex("_+"), "_")
            .trim('_')
            .let { if (it.length < 3) "${it}user".take(16) else it.take(16) }

        val uidTag = uid.lowercase()
            .filter { it.isLetterOrDigit() }
            .takeLast(4)
            .ifBlank { "1001" }
            .padStart(4, 'x')

        val candidates = buildList {
            if (OwnerConstants.isOwnerEmail(email)) {
                add(sanitizedBase)
            }
            add("${sanitizedBase.take(18)}_$uidTag")
            add(sanitizedBase)
            for (i in 1..9) {
                add("${sanitizedBase.take(15)}_${uidTag}$i")
            }
        }.map { normalizeUsername(it) }.distinct().filter { isValidUsernameFormat(it) }

        return try {
            for (candidate in candidates) {
                val snap = db.collection("usernames").document(candidate).get().await()
                if (!snap.exists() || snap.getString("uid") == uid) {
                    return candidate
                }
            }
            "${sanitizedBase.take(13)}_${uidTag}${(10..99).random()}"
        } catch (_: Exception) {
            "${sanitizedBase.take(18)}_$uidTag"
        }
    }

    suspend fun createUserProfile(
        name: String,
        rawUsername: String,
        dob: String,
        bio: String,
        photoURL: String,
    ): Result<Unit> {
        val cleanName = name.trim().take(80)
        val username = normalizeUsername(rawUsername)
        val cleanDob = dob.trim()
        val cleanBio = bio.trim().take(240)
        val cleanPhoto = photoURL.trim().take(180_000)

        return try {
            val uid = requireUserId()
            val email = requireUserEmail()
            require(cleanName.isNotEmpty()) { "Full name is required" }
            require(isValidUsernameFormat(username)) {
                "Username must be 3-24 characters using lowercase letters, numbers, or _"
            }
            require(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(cleanDob)) {
                "Date of birth must be in YYYY-MM-DD format"
            }

            val isOwner = OwnerConstants.isOwnerEmail(email)
            val userRef = db.collection("users").document(uid)
            val publicRef = db.collection("public_profiles").document(uid)
            val usernameRef = db.collection("usernames").document(username)

            db.runTransaction { tx ->
                val existingClaim = tx.get(usernameRef)
                if (existingClaim.exists() && existingClaim.getString("uid") != uid) {
                    throw IllegalStateException("Username @$username is already taken")
                }
                tx.set(
                    usernameRef,
                    mapOf(
                        "uid" to uid,
                        "username" to username,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    userRef,
                    mapOf(
                        "uid" to uid,
                        "name" to cleanName,
                        "username" to username,
                        "email" to email,
                        "dob" to cleanDob,
                        "bio" to cleanBio,
                        "photoURL" to cleanPhoto,
                        "bannerURL" to "",
                        "isVerified" to isOwner,
                        "isBanned" to false,
                        "banReason" to "",
                        "profileViews" to 0L,
                        "isOnline" to true,
                        "isBusy" to false,
                        "blockedUids" to emptyList<String>(),
                        "preferredTranslationLang" to "Urdu",
                        "lastSeenPrivacy" to PrivacyAudience.EVERYONE.key,
                        "profilePhotoPrivacy" to PrivacyAudience.EVERYONE.key,
                        "aboutPrivacy" to PrivacyAudience.EVERYONE.key,
                        "readReceiptsEnabled" to true,
                        "lastSeen" to FieldValue.serverTimestamp(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                tx.set(
                    publicRef,
                    mapOf(
                        "uid" to uid,
                        "name" to cleanName,
                        "username" to username,
                        "bio" to cleanBio,
                        "photoURL" to cleanPhoto,
                        "bannerURL" to "",
                        "isVerified" to isOwner,
                        "isBanned" to false,
                        "isOwnerAccount" to isOwner,
                        "profileViews" to 0L,
                        "isOnline" to true,
                        "isBusy" to false,
                        "discoverable" to true,
                        "lastSeenPrivacy" to PrivacyAudience.EVERYONE.key,
                        "profilePhotoPrivacy" to PrivacyAudience.EVERYONE.key,
                        "aboutPrivacy" to PrivacyAudience.EVERYONE.key,
                        "readReceiptsEnabled" to true,
                        "lastSeen" to FieldValue.serverTimestamp(),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }.await()
            runCatching {
                logSecurityNotification(
                    title = "Account activated",
                    detail = "Signed in as @$username ($email).",
                    category = "login"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        currentAccount: UserAccount,
        name: String,
        rawUsername: String,
        dob: String,
        bio: String,
        photoURL: String,
        bannerURL: String,
    ): Result<Unit> {
        val cleanName = name.trim().take(80)
        val newUsername = normalizeUsername(rawUsername)
        val cleanDob = dob.trim()
        val cleanBio = bio.trim().take(240)
        val cleanPhoto = photoURL.trim().take(180_000)
        val cleanBanner = bannerURL.trim().take(180_000)

        return try {
            val uid = requireUserId()
            check(uid == currentAccount.uid) { "Signed-in user changed" }
            require(cleanName.isNotEmpty()) { "Full name is required" }
            require(isValidUsernameFormat(newUsername)) {
                "Username must be 3-24 characters using lowercase letters, numbers, or _"
            }
            require(Regex("^[0-9]{4}-[0-9]{2}-[0-9]{2}$").matches(cleanDob)) {
                "Date of birth must be in YYYY-MM-DD format"
            }

            val userRef = db.collection("users").document(uid)
            val publicRef = db.collection("public_profiles").document(uid)
            val oldUsername = currentAccount.username
            val usernameChanged = oldUsername != newUsername

            if (usernameChanged) {
                val newClaimRef = db.collection("usernames").document(newUsername)
                val oldClaimRef = db.collection("usernames").document(oldUsername)
                db.runTransaction { tx ->
                    val existingClaim = tx.get(newClaimRef)
                    if (existingClaim.exists() && existingClaim.getString("uid") != uid) {
                        throw IllegalStateException("Username @$newUsername is already taken")
                    }
                    if (oldUsername.isNotBlank()) {
                        val oldClaim = tx.get(oldClaimRef)
                        if (oldClaim.exists() && oldClaim.getString("uid") == uid) {
                            tx.delete(oldClaimRef)
                        }
                    }
                    tx.set(
                        newClaimRef,
                        mapOf(
                            "uid" to uid,
                            "username" to newUsername,
                            "createdAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    tx.update(
                        userRef,
                        mapOf(
                            "name" to cleanName,
                            "username" to newUsername,
                            "dob" to cleanDob,
                            "bio" to cleanBio,
                            "photoURL" to cleanPhoto,
                            "bannerURL" to cleanBanner,
                            "isOnline" to true,
                            "lastSeen" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                    tx.update(
                        publicRef,
                        mapOf(
                            "name" to cleanName,
                            "username" to newUsername,
                            "bio" to cleanBio,
                            "photoURL" to cleanPhoto,
                            "bannerURL" to cleanBanner,
                            "isOnline" to true,
                            "lastSeen" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }.await()
            } else {
                val batch = db.batch()
                batch.update(
                    userRef,
                    mapOf(
                        "name" to cleanName,
                        "username" to newUsername,
                        "dob" to cleanDob,
                        "bio" to cleanBio,
                        "photoURL" to cleanPhoto,
                        "bannerURL" to cleanBanner,
                        "isOnline" to true,
                        "lastSeen" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.update(
                    publicRef,
                    mapOf(
                        "name" to cleanName,
                        "username" to newUsername,
                        "bio" to cleanBio,
                        "photoURL" to cleanPhoto,
                        "bannerURL" to cleanBanner,
                        "isOnline" to true,
                        "lastSeen" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                batch.commit().await()
            }
            if (usernameChanged) {
                runCatching {
                    logSecurityNotification(
                        title = "Username updated",
                        detail = "Your Neon Chat handle changed from @$oldUsername to @$newUsername.",
                        category = "username"
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${currentAccount.uid}")
            Result.failure(e)
        }
    }

    suspend fun incrementProfileViews(targetUid: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (uid == targetUid || targetUid.isBlank()) return Result.success(Unit)
            db.collection("public_profiles").document(targetUid)
                .update(
                    mapOf(
                        "profileViews" to FieldValue.increment(1L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "public_profiles/$targetUid")
            Result.failure(e)
        }
    }

    suspend fun setOnlineStatus(online: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
        return try {
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "isOnline" to online,
                    "lastSeen" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "isOnline" to online,
                    "lastSeen" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Non-fatal presence update (e.g. before profile exists or while signing out)
            Result.failure(e)
        }
    }

    fun deterministicChatId(uid1: String, uid2: String): String =
        listOf(uid1, uid2).sorted().joinToString("_")

    suspend fun openOrCreateChat(currentUser: UserAccount, peer: PublicProfile): Result<String> {
        return try {
            val uid = requireUserId()
            check(uid == currentUser.uid) { "User changed" }
            require(peer.uid.isNotBlank() && peer.uid != uid) { "Invalid chat recipient" }
            val chatId = deterministicChatId(uid, peer.uid)
            val chatRef = db.collection("chats").document(chatId)
            val chatSnap = chatRef.get().await()
            if (!chatSnap.exists()) {
                val sortedUids = listOf(uid, peer.uid).sorted()
                val myBlockExists = peer.uid in currentUser.blockedUids ||
                    runCatching { db.collection("user_blocks").document(ChatSecurityHelper.blockDocId(uid, peer.uid)).get().await().exists() }.getOrDefault(false)
                val peerBlockExists = runCatching {
                    db.collection("user_blocks").document(ChatSecurityHelper.blockDocId(peer.uid, uid)).get().await().exists()
                }.getOrDefault(false)
                val initialBlockedBy = buildList {
                    if (myBlockExists) add(uid)
                    if (peerBlockExists) add(peer.uid)
                }
                chatRef.set(
                    mapOf(
                        "participantUids" to sortedUids,
                        "participantNames" to mapOf(uid to currentUser.name, peer.uid to peer.name),
                        "participantUsernames" to mapOf(uid to currentUser.username, peer.uid to peer.username),
                        "participantPhotos" to mapOf(uid to currentUser.photoURL, peer.uid to peer.photoURL),
                        "participantVerified" to mapOf(uid to currentUser.hasVerifiedBadge, peer.uid to peer.hasVerifiedBadge),
                        "lastMessage" to "",
                        "lastMessageSenderId" to "",
                        "lastMessageType" to "",
                        "lastMessageRead" to false,
                        "blockedBy" to initialBlockedBy,
                        "lastDeletedNotice" to "",
                        "lastDeletedNonce" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(chatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "chats")
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        chatId: String,
        currentUser: UserAccount,
        peer: PublicProfile?,
        existingChat: ChatThread?,
        text: String,
        type: String = "text",
        mediaUrl: String? = null,
        oneSeen: Boolean = false,
        replyToMessageId: String = "",
        replyToText: String = "",
        replyToSenderName: String = "",
    ): Result<Unit> {
        val cleanText = text.trim().take(2000)
        return try {
            val uid = requireUserId()
            require(cleanText.isNotEmpty() || !mediaUrl.isNullOrBlank()) { "Message cannot be empty" }
            val chatRef = db.collection("chats").document(chatId)
            val msgRef = chatRef.collection("messages").document()

            val peerUid = existingChat?.peerUid(uid) ?: peer?.uid ?: error("Missing recipient")
            require(peerUid !in currentUser.blockedUids) { "Unblock this account to send messages." }
            val peerName = existingChat?.peerName(uid) ?: peer?.name ?: "User"
            val peerBlockExists = runCatching {
                db.collection("user_blocks").document(ChatSecurityHelper.blockDocId(peerUid, uid)).get().await().exists()
            }.getOrDefault(false)
            if (peerBlockExists || (existingChat != null && peerUid in existingChat.blockedBy)) {
                throw IllegalStateException("BLOCKED_BY_PEER:$peerName")
            }

            val peerUsername = existingChat?.peerUsername(uid) ?: peer?.username ?: ""
            val peerPhoto = existingChat?.peerPhoto(uid) ?: peer?.photoURL ?: ""
            val peerVerified = existingChat?.isPeerVerified(uid) ?: peer?.hasVerifiedBadge ?: false
            val sortedUids = listOf(uid, peerUid).sorted()

            val previewText = when {
                oneSeen && type == "audio" -> "① One Seen Voice Note"
                oneSeen -> "① One Seen Message"
                type == "image" && cleanText.isBlank() -> "Photo"
                type == "call" -> cleanText.ifBlank { "Voice call" }.take(1000)
                else -> cleanText.take(1000)
            }

            val messagePayload = mutableMapOf<String, Any?>(
                "senderId" to uid,
                "participantUids" to sortedUids,
                "text" to cleanText,
                "type" to type,
                "mediaUrl" to mediaUrl?.take(180_000),
                "readBy" to listOf(uid),
                "oneSeen" to oneSeen,
                "oneSeenConsumedBy" to emptyList<String>(),
                "starredBy" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (replyToMessageId.isNotBlank() && replyToText.isNotBlank()) {
                messagePayload["replyToMessageId"] = replyToMessageId.take(128)
                messagePayload["replyToText"] = replyToText.trim().take(300)
                if (replyToSenderName.isNotBlank()) {
                    messagePayload["replyToSenderName"] = replyToSenderName.trim().take(80)
                }
            }
            val cleanPayload = messagePayload.filterValues { it != null }

            val liveChatSnap = chatRef.get().await()
            val batch = db.batch()
            if (!liveChatSnap.exists()) {
                batch.set(
                    chatRef,
                    mapOf(
                        "participantUids" to sortedUids,
                        "participantNames" to mapOf(uid to currentUser.name, peerUid to peerName),
                        "participantUsernames" to mapOf(uid to currentUser.username, peerUid to peerUsername),
                        "participantPhotos" to mapOf(uid to currentUser.photoURL, peerUid to peerPhoto),
                        "participantVerified" to mapOf(uid to currentUser.hasVerifiedBadge, peerUid to peerVerified),
                        "lastMessage" to previewText,
                        "lastMessageSenderId" to uid,
                        "lastMessageType" to type,
                        "lastMessageRead" to false,
                        "lastMessageNonce" to msgRef.id,
                        "archivedBy" to emptyList<String>(),
                        "archivedNonce" to emptyMap<String, String>(),
                        "blockedBy" to emptyList<String>(),
                        "lastDeletedNotice" to "",
                        "lastDeletedNonce" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else {
                batch.update(
                    chatRef,
                    mapOf(
                        "participantNames" to mapOf(uid to currentUser.name, peerUid to peerName),
                        "participantUsernames" to mapOf(uid to currentUser.username, peerUid to peerUsername),
                        "participantPhotos" to mapOf(uid to currentUser.photoURL, peerUid to peerPhoto),
                        "participantVerified" to mapOf(uid to currentUser.hasVerifiedBadge, peerUid to peerVerified),
                        "lastMessage" to previewText,
                        "lastMessageSenderId" to uid,
                        "lastMessageType" to type,
                        "lastMessageRead" to false,
                        "lastMessageNonce" to msgRef.id,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.set(msgRef, cleanPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "chats/$chatId/messages")
            Result.failure(e)
        }
    }

    suspend fun reactToMessage(
        chatId: String,
        message: ChatMessage,
        emoji: String,
    ): Result<Unit> {
        val cleanEmoji = emoji.trim().take(12)
        return try {
            val uid = requireUserId()
            require(cleanEmoji.isNotEmpty()) { "Reaction cannot be empty" }
            val nextReactions = message.reactions.toMutableMap().apply {
                if (this[uid] == cleanEmoji) {
                    remove(uid)
                } else {
                    put(uid, cleanEmoji)
                }
            }
            db.collection("chats").document(chatId)
                .collection("messages").document(message.id)
                .update(mapOf("reactions" to nextReactions))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/${message.id}")
            Result.failure(e)
        }
    }

    suspend fun setChatArchived(
        chatId: String,
        chat: ChatThread,
        archived: Boolean,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val nextArchivedBy = if (archived) {
                (chat.archivedBy + uid).distinct().take(2)
            } else {
                chat.archivedBy.filter { it != uid }
            }
            val nextArchivedNonce = chat.archivedNonce.toMutableMap().apply {
                if (archived) {
                    put(uid, chat.lastMessageNonce.ifBlank { "empty" })
                } else {
                    remove(uid)
                }
            }
            db.collection("chats").document(chatId)
                .update(
                    mapOf(
                        "archivedBy" to nextArchivedBy,
                        "archivedNonce" to nextArchivedNonce,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun markOneSeenConsumed(chatId: String, message: ChatMessage): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (!message.oneSeen || uid in message.oneSeenConsumedBy) return Result.success(Unit)
            val msgRef = db.collection("chats").document(chatId).collection("messages").document(message.id)
            msgRef.update(
                mapOf(
                    "readBy" to (message.readBy + uid).distinct().take(2),
                    "oneSeenConsumedBy" to (message.oneSeenConsumedBy + uid).distinct().take(2),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages/${message.id}")
            Result.failure(e)
        }
    }

    suspend fun deleteMessagePermanently(
        chatId: String,
        messageId: String,
        remainingMessages: List<ChatMessage> = emptyList(),
    ): Result<Unit> {
        return deleteMessagesPermanently(
            chatId = chatId,
            messageIds = listOf(messageId),
            remainingMessages = remainingMessages,
        )
    }

    suspend fun deleteMessagesPermanently(
        chatId: String,
        messageIds: List<String>,
        remainingMessages: List<ChatMessage>,
    ): Result<Unit> {
        val cleanIds = messageIds.distinct().filter { it.isNotBlank() }
        if (cleanIds.isEmpty()) return Result.success(Unit)
        return try {
            requireUserId()
            val chatRef = db.collection("chats").document(chatId)
            val msgsRef = chatRef.collection("messages")

            cleanIds.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { msgId ->
                    batch.delete(msgsRef.document(msgId))
                }
                batch.commit().await()
            }

            val chatSnap = chatRef.get().await()
            if (chatSnap.exists()) {
                val newest = remainingMessages.lastOrNull()
                val preview = when {
                    newest == null -> ""
                    newest.oneSeen && newest.type == "audio" -> "① One Seen Voice Note"
                    newest.oneSeen -> "① One Seen Message"
                    newest.type == "image" && newest.text.isBlank() -> "Photo"
                    newest.type == "call" -> newest.text.ifBlank { "Voice call" }.take(1000)
                    else -> newest.text.take(1000)
                }
                val pinnedId = chatSnap.getString("pinnedMessageId").orEmpty()
                val deleteNonce = "${cleanIds.first()}_${System.currentTimeMillis()}".take(128)
                val updateMap = mutableMapOf<String, Any>(
                    "lastMessage" to preview,
                    "lastMessageSenderId" to (newest?.senderId ?: ""),
                    "lastMessageType" to (newest?.type ?: ""),
                    "lastMessageRead" to false,
                    "lastMessageNonce" to (newest?.id ?: ""),
                    "lastDeletedNotice" to "Message permanently deleted",
                    "lastDeletedNonce" to deleteNonce,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (pinnedId.isNotBlank() && pinnedId in cleanIds) {
                    updateMap["pinnedMessageId"] = ""
                    updateMap["pinnedMessageText"] = ""
                    updateMap["pinnedBy"] = ""
                }
                chatRef.update(updateMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "chats/$chatId/messages")
            Result.failure(e)
        }
    }

    suspend fun toggleMessagesStarred(
        chatId: String,
        messages: List<ChatMessage>,
        starred: Boolean,
    ): Result<Unit> {
        if (messages.isEmpty()) return Result.success(Unit)
        return try {
            val uid = requireUserId()
            val msgsRef = db.collection("chats").document(chatId).collection("messages")
            messages.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { msg ->
                    val nextStarred = if (starred) {
                        (msg.starredBy + uid).distinct().take(2)
                    } else {
                        msg.starredBy.filter { it != uid }
                    }
                    batch.update(msgsRef.document(msg.id), mapOf("starredBy" to nextStarred))
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId/messages")
            Result.failure(e)
        }
    }

    suspend fun pinChatMessage(
        chatId: String,
        message: ChatMessage?,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val chatRef = db.collection("chats").document(chatId)
            val preview = when {
                message == null -> ""
                message.type == "audio" -> "Voice message: ${message.text}".take(300)
                message.type == "image" && message.text.isBlank() -> "Photo"
                else -> message.text.ifBlank { "Message" }.take(300)
            }
            chatRef.update(
                mapOf(
                    "pinnedMessageId" to (message?.id ?: ""),
                    "pinnedMessageText" to preview,
                    "pinnedBy" to if (message != null) uid else "",
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun forwardMessages(
        currentUser: UserAccount,
        targetPeer: PublicProfile,
        existingTargetChat: ChatThread?,
        messages: List<ChatMessage>,
    ): Result<String> {
        return try {
            val uid = requireUserId()
            require(targetPeer.uid.isNotBlank() && targetPeer.uid != uid) { "Invalid forward recipient" }
            require(targetPeer.uid !in currentUser.blockedUids) { "Unblock @${targetPeer.username} before forwarding." }
            val forwardable = messages.filter { !it.oneSeen }
            require(forwardable.isNotEmpty()) { "One Seen messages cannot be forwarded." }

            val targetChatId = existingTargetChat?.id ?: openOrCreateChat(currentUser, targetPeer).getOrThrow()
            var latestExisting = existingTargetChat
            forwardable.forEach { msg ->
                sendMessage(
                    chatId = targetChatId,
                    currentUser = currentUser,
                    peer = targetPeer,
                    existingChat = latestExisting,
                    text = msg.text.ifBlank {
                        when (msg.type) {
                            "audio" -> "Voice message"
                            "image" -> "Photo"
                            else -> "Message"
                        }
                    },
                    type = if (msg.type == "call") "text" else msg.type,
                    mediaUrl = msg.mediaUrl,
                    oneSeen = false,
                ).getOrThrow()
                if (latestExisting == null) {
                    latestExisting = db.collection("chats").document(targetChatId).get().await().toChatThread()
                }
            }
            Result.success(targetChatId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "chats")
            Result.failure(e)
        }
    }

    suspend fun clearAllMessages(chatId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val msgsSnap = db.collection("chats").document(chatId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .get()
                .await()

            val docs = msgsSnap.documents
            docs.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            val chatRef = db.collection("chats").document(chatId)
            if (chatRef.get().await().exists()) {
                chatRef.update(
                    mapOf(
                        "lastMessage" to "",
                        "lastMessageSenderId" to "",
                        "lastMessageType" to "",
                        "lastMessageRead" to false,
                        "lastMessageNonce" to "",
                        "pinnedMessageId" to "",
                        "pinnedMessageText" to "",
                        "pinnedBy" to "",
                        "lastDeletedNotice" to "Message permanently deleted",
                        "lastDeletedNonce" to "clear_${System.currentTimeMillis()}",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "chats/$chatId/messages")
            Result.failure(e)
        }
    }

    suspend fun deleteChatPermanently(chatId: String): Result<Unit> {
        return try {
            val uid = requireUserId()
            val chatRef = db.collection("chats").document(chatId)
            val msgsSnap = chatRef.collection("messages")
                .whereArrayContains("participantUids", uid)
                .get()
                .await()

            msgsSnap.documents.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            if (chatRef.get().await().exists()) {
                chatRef.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun setBusyStatus(busy: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "isBusy" to busy,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "isBusy" to busy,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun updatePrivacySettings(
        lastSeenPrivacy: String,
        profilePhotoPrivacy: String,
        aboutPrivacy: String,
        readReceiptsEnabled: Boolean,
    ): Result<Unit> {
        val cleanLastSeen = PrivacyAudience.fromKey(lastSeenPrivacy).key
        val cleanPhoto = PrivacyAudience.fromKey(profilePhotoPrivacy).key
        val cleanAbout = PrivacyAudience.fromKey(aboutPrivacy).key
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val updateFields = mapOf(
                "lastSeenPrivacy" to cleanLastSeen,
                "profilePhotoPrivacy" to cleanPhoto,
                "aboutPrivacy" to cleanAbout,
                "readReceiptsEnabled" to readReceiptsEnabled,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            batch.update(db.collection("users").document(uid), updateFields)
            batch.update(db.collection("public_profiles").document(uid), updateFields)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun setTranslationLanguage(lang: String): Result<Unit> {
        val cleanLang = if (lang.equals("Urdu", ignoreCase = true)) "Urdu" else "English"
        return try {
            val uid = requireUserId()
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "preferredTranslationLang" to cleanLang,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun setUserBlocked(targetUid: String, blocked: Boolean, currentBlockedUids: List<String>): Result<Unit> {
        return try {
            val uid = requireUserId()
            require(targetUid.isNotBlank() && targetUid != uid) { "Invalid account" }
            val updated = if (blocked) {
                (currentBlockedUids + targetUid).distinct().take(200)
            } else {
                currentBlockedUids.filter { it != targetUid }
            }
            val blockRef = db.collection("user_blocks").document(ChatSecurityHelper.blockDocId(uid, targetUid))
            val chatId = deterministicChatId(uid, targetUid)
            val chatRef = db.collection("chats").document(chatId)
            val chatSnap = runCatching { chatRef.get().await() }.getOrNull()

            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "blockedUids" to updated,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (blocked) {
                batch.set(
                    blockRef,
                    mapOf(
                        "blockerUid" to uid,
                        "blockedUid" to targetUid,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
            } else {
                batch.delete(blockRef)
            }
            if (chatSnap != null && chatSnap.exists()) {
                val existingBlockedBy = (chatSnap.get("blockedBy") as? List<*>)
                    ?.mapNotNull { it as? String }
                    ?: emptyList()
                val nextBlockedBy = if (blocked) {
                    (existingBlockedBy + uid).distinct().take(2)
                } else {
                    existingBlockedBy.filter { it != uid }
                }
                batch.update(
                    chatRef,
                    mapOf(
                        "blockedBy" to nextBlockedBy,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${auth.currentUser?.uid}")
            Result.failure(e)
        }
    }

    suspend fun syncProfileWithGoogleAndFirebase(currentAccount: UserAccount): Result<Unit> {
        return try {
            val uid = requireUserId()
            val firebaseUser = auth.currentUser
            val googleName = firebaseUser?.displayName?.trim()?.take(80).orEmpty()
            val googlePhoto = firebaseUser?.photoUrl?.toString()?.trim()?.take(180_000).orEmpty()
            val mergedName = currentAccount.name.ifBlank { googleName }.ifBlank { "Neon User" }
            val mergedPhoto = currentAccount.photoURL.ifBlank { googlePhoto }

            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "name" to mergedName,
                    "photoURL" to mergedPhoto,
                    "bannerURL" to currentAccount.bannerURL,
                    "isOnline" to true,
                    "lastSeen" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "name" to mergedName,
                    "photoURL" to mergedPhoto,
                    "bannerURL" to currentAccount.bannerURL,
                    "isOnline" to true,
                    "lastSeen" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${currentAccount.uid}")
            Result.failure(e)
        }
    }

    suspend fun markMessagesAsRead(chatId: String, chat: ChatThread?, messages: List<ChatMessage>): Result<Unit> {
        return try {
            val uid = requireUserId()
            val unreadIncoming = messages.filter { it.senderId != uid && uid !in it.readBy }
            val needChatReadUpdate = chat != null && chat.lastMessageSenderId.isNotBlank() &&
                chat.lastMessageSenderId != uid && !chat.lastMessageRead

            if (unreadIncoming.isEmpty() && !needChatReadUpdate) return Result.success(Unit)

            val batch = db.batch()
            unreadIncoming.take(50).forEach { msg ->
                val msgRef = db.collection("chats").document(chatId).collection("messages").document(msg.id)
                batch.update(msgRef, mapOf("readBy" to (msg.readBy + uid).distinct().take(2)))
            }
            if (needChatReadUpdate) {
                batch.update(
                    db.collection("chats").document(chatId),
                    mapOf(
                        "lastMessageRead" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "chats/$chatId")
            Result.failure(e)
        }
    }

    suspend fun postStatusUpdate(
        currentUser: UserAccount,
        caption: String,
        mediaUrl: String? = null,
        mediaType: String = if (!mediaUrl.isNullOrBlank()) "image" else "none",
        thumbnailUrl: String? = null,
        overlayText: String = "",
        overlayFont: String = "modern",
        overlayColor: String = "#FFFFFF",
        overlayBg: Boolean = true,
        trimStartMs: Long = 0L,
        trimEndMs: Long = 0L,
        durationMs: Long = 0L,
        isMuted: Boolean = false,
    ): Result<Unit> {
        val cleanCaption = caption.trim().take(500)
        val cleanOverlay = overlayText.trim().take(280)
        return try {
            val uid = requireUserId()
            require(cleanCaption.isNotEmpty() || !mediaUrl.isNullOrBlank() || cleanOverlay.isNotEmpty()) {
                "Story must have media, text overlay, or a caption"
            }
            val docRef = db.collection("updates").document()
            val cleanMedia = mediaUrl?.take(740_000)
            val cleanThumb = thumbnailUrl?.take(175_000)
            val resolvedType = if (cleanMedia.isNullOrBlank()) "none" else mediaType
            val payload = mutableMapOf<String, Any>(
                "authorId" to uid,
                "authorName" to currentUser.name,
                "authorUsername" to currentUser.username,
                "authorPhoto" to currentUser.photoURL,
                "authorVerified" to currentUser.hasVerifiedBadge,
                "caption" to cleanCaption,
                "mediaType" to resolvedType,
                "overlayText" to cleanOverlay,
                "overlayFont" to overlayFont.take(40),
                "overlayColor" to overlayColor.take(16),
                "overlayBg" to overlayBg,
                "trimStartMs" to trimStartMs.coerceAtLeast(0L),
                "trimEndMs" to trimEndMs.coerceAtLeast(0L),
                "durationMs" to durationMs.coerceAtLeast(0L),
                "isMuted" to isMuted,
                "viewedBy" to emptyList<String>(),
                "viewsCount" to 0L,
                "reactions" to emptyMap<String, String>(),
                "visibility" to "public",
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (cleanMedia != null) payload["mediaUrl"] = cleanMedia
            if (cleanThumb != null) payload["thumbnailUrl"] = cleanThumb
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "updates")
            Result.failure(e)
        }
    }

    suspend fun markStoryViewed(story: StatusUpdate): Result<Unit> {
        return try {
            val uid = requireUserId()
            if (story.authorId == uid || uid in story.viewedBy) {
                return Result.success(Unit)
            }
            val nextViewed = (story.viewedBy + uid).distinct().take(500)
            db.collection("updates").document(story.id)
                .update(
                    mapOf(
                        "viewedBy" to nextViewed,
                        "viewsCount" to maxOf(nextViewed.size.toLong(), story.viewsCount + 1L),
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "updates/${story.id}")
            Result.failure(e)
        }
    }

    suspend fun reactToStory(currentUser: UserAccount, story: StatusUpdate, emoji: String): Result<Unit> {
        val cleanEmoji = emoji.trim().take(12)
        return try {
            val uid = requireUserId()
            require(cleanEmoji.isNotEmpty()) { "Reaction cannot be empty" }
            val nextReactions = story.reactions.toMutableMap().apply {
                put(uid, cleanEmoji)
            }
            val nextViewed = if (story.authorId != uid) {
                (story.viewedBy + uid).distinct().take(500)
            } else {
                story.viewedBy
            }
            db.collection("updates").document(story.id)
                .update(
                    mapOf(
                        "reactions" to nextReactions,
                        "viewedBy" to nextViewed,
                        "viewsCount" to maxOf(nextViewed.size.toLong(), story.viewsCount),
                    )
                )
                .await()

            // Also record reaction in story replies & author's chat if viewing someone else's story
            if (story.authorId != uid) {
                runCatching {
                    db.collection("updates").document(story.id)
                        .collection("replies")
                        .document()
                        .set(
                            mapOf(
                                "senderId" to uid,
                                "senderName" to currentUser.name,
                                "senderUsername" to currentUser.username,
                                "senderPhoto" to currentUser.photoURL,
                                "text" to "Reacted $cleanEmoji to your story",
                                "createdAt" to FieldValue.serverTimestamp(),
                            )
                        ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "updates/${story.id}")
            Result.failure(e)
        }
    }

    fun observeStoryReplies(storyId: String): Flow<List<StoryReply>> = flow {
        val uid = requireUserId()
        if (storyId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "updates/$storyId/replies"
        emitAll(
            db.collection("updates").document(storyId).collection("replies")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toStoryReply() }
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun replyToStory(
        currentUser: UserAccount,
        story: StatusUpdate,
        replyText: String,
    ): Result<Unit> {
        val cleanReply = replyText.trim().take(500)
        return try {
            val uid = requireUserId()
            require(cleanReply.isNotEmpty()) { "Reply cannot be empty" }
            db.collection("updates").document(story.id)
                .collection("replies")
                .document()
                .set(
                    mapOf(
                        "senderId" to uid,
                        "senderName" to currentUser.name,
                        "senderUsername" to currentUser.username,
                        "senderPhoto" to currentUser.photoURL,
                        "text" to cleanReply,
                        "createdAt" to FieldValue.serverTimestamp(),
                    )
                )
                .await()

            // Deliver reply directly into the 1-on-1 chat with the story author
            if (story.authorId.isNotBlank() && story.authorId != uid) {
                runCatching {
                    val peerSnap = db.collection("public_profiles").document(story.authorId).get().await()
                    val peer = peerSnap.toPublicProfile()
                    val chatId = openOrCreateChat(currentUser, peer ?: PublicProfile(
                        uid = story.authorId,
                        name = story.authorName,
                        username = story.authorUsername,
                        photoURL = story.authorPhoto,
                        isVerified = story.authorVerified,
                    )).getOrThrow()
                    sendMessage(
                        chatId = chatId,
                        currentUser = currentUser,
                        peer = peer,
                        existingChat = null,
                        text = "Story reply: $cleanReply",
                        type = "text",
                        mediaUrl = null,
                        oneSeen = false
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "updates/${story.id}/replies")
            Result.failure(e)
        }
    }

    suspend fun deleteStatusUpdate(updateId: String): Result<Unit> {
        return try {
            requireUserId()
            db.collection("updates").document(updateId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "updates/$updateId")
            Result.failure(e)
        }
    }

    suspend fun reportUser(
        reporter: UserAccount,
        targetUid: String,
        targetName: String,
        targetUsername: String,
        reason: String,
        runRepeatBanCheck: Boolean = true,
    ): Result<ReportOutcome> {
        val cleanReason = reason.trim().take(300)
        return try {
            val uid = requireUserId()
            require(cleanReason.isNotEmpty()) { "Please enter a report reason" }
            require(targetUid != uid) { "Cannot report yourself" }

            var priorSameTarget = 0
            var priorTotal = 0
            if (runRepeatBanCheck) {
                val priorSnap = runCatching {
                    db.collection("moderation_alerts")
                        .whereEqualTo("reporterUid", uid)
                        .get()
                        .await()
                }.getOrNull()
                if (priorSnap != null) {
                    priorTotal = priorSnap.size()
                    priorSameTarget = priorSnap.documents.count { it.getString("targetUid") == targetUid }
                }
            }

            val (shouldBanReporter, outcomeMsg) = if (runRepeatBanCheck) {
                ChatSecurityHelper.evaluateRepeatReporter(
                    priorAlertsForSameTarget = priorSameTarget,
                    totalPriorAlertsByReporter = priorTotal,
                    isOwner = reporter.isOwner
                )
            } else {
                false to "Moderation notice sent"
            }

            val effectiveReason = if (shouldBanReporter) {
                "[REPEAT_REPORTER_BAN_CHECK] $cleanReason".take(300)
            } else {
                cleanReason
            }

            val alertRef = db.collection("moderation_alerts").document()
            alertRef.set(
                mapOf(
                    "reporterUid" to uid,
                    "reporterName" to reporter.name,
                    "targetUid" to targetUid,
                    "targetName" to targetName,
                    "targetUsername" to targetUsername,
                    "reason" to effectiveReason,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            if (shouldBanReporter && !reporter.isOwner) {
                val userRef = db.collection("users").document(uid)
                val publicRef = db.collection("public_profiles").document(uid)
                val publicExists = runCatching { publicRef.get().await().exists() }.getOrDefault(false)
                val banBatch = db.batch()
                banBatch.update(
                    userRef,
                    mapOf(
                        "isBanned" to true,
                        "banReason" to "Auto-banned: Repeated abuse of report system",
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
                if (publicExists) {
                    banBatch.update(
                        publicRef,
                        mapOf(
                            "isBanned" to true,
                            "updatedAt" to FieldValue.serverTimestamp(),
                        )
                    )
                }
                banBatch.commit().await()
            }

            Result.success(
                ReportOutcome(
                    submitted = true,
                    repeatReporterBanned = shouldBanReporter,
                    sameTargetCount = priorSameTarget + 1,
                    message = outcomeMsg,
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "moderation_alerts")
            Result.failure(e)
        }
    }

    suspend fun setUserBanned(targetUser: UserAccount, banned: Boolean, reason: String): Result<Unit> {
        return try {
            requireUserId()
            check(OwnerConstants.isOwnerEmail(requireUserEmail())) { "Only ayazbugti100@gmail.com can moderate users" }
            check(!targetUser.isOwner) { "Owner account ayazbugti100@gmail.com is protected and cannot be banned" }
            val cleanReason = if (banned) reason.trim().ifBlank { "Violated community guidelines" }.take(300) else ""
            val userRef = db.collection("users").document(targetUser.uid)
            val publicRef = db.collection("public_profiles").document(targetUser.uid)
            val publicExists = runCatching { publicRef.get().await().exists() }.getOrDefault(false)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "isBanned" to banned,
                    "banReason" to cleanReason,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (publicExists) {
                batch.update(
                    publicRef,
                    mapOf(
                        "isBanned" to banned,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${targetUser.uid}")
            Result.failure(e)
        }
    }

    suspend fun setUserVerified(targetUser: UserAccount, verified: Boolean): Result<Unit> {
        return try {
            requireUserId()
            check(OwnerConstants.isOwnerEmail(requireUserEmail())) { "Only ayazbugti100@gmail.com can manage verification" }
            if (targetUser.isOwner && !verified) {
                throw IllegalStateException("Owner account ayazbugti100@gmail.com must remain verified")
            }
            val userRef = db.collection("users").document(targetUser.uid)
            val publicRef = db.collection("public_profiles").document(targetUser.uid)
            val publicExists = runCatching { publicRef.get().await().exists() }.getOrDefault(false)

            val batch = db.batch()
            batch.update(
                userRef,
                mapOf(
                    "isVerified" to verified,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            )
            if (publicExists) {
                batch.update(
                    publicRef,
                    mapOf(
                        "isVerified" to verified,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "users/${targetUser.uid}")
            Result.failure(e)
        }
    }

    suspend fun updateAlertStatus(alertId: String, status: String): Result<Unit> {
        return try {
            requireUserId()
            check(OwnerConstants.isOwnerEmail(requireUserEmail())) { "Only ayazbugti100@gmail.com can manage alerts" }
            require(status in setOf("pending", "resolved", "dismissed")) { "Invalid alert status" }
            db.collection("moderation_alerts").document(alertId)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "moderation_alerts/$alertId")
            Result.failure(e)
        }
    }

    suspend fun lookupPublicProfileByUsername(rawUsername: String): Result<PublicProfile?> {
        val username = normalizeUsername(rawUsername)
        if (!isValidUsernameFormat(username)) {
            return Result.failure(IllegalArgumentException("Enter a valid @username (3-24 lowercase letters, numbers, or _)"))
        }
        return try {
            requireUserId()
            val claimSnap = db.collection("usernames").document(username).get().await()
            if (!claimSnap.exists()) {
                return Result.success(null)
            }
            val targetUid = claimSnap.getString("uid")?.takeIf { it.isNotBlank() }
                ?: return Result.success(null)
            val profileSnap = db.collection("public_profiles").document(targetUid).get().await()
            Result.success(profileSnap.toPublicProfile())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "usernames/$username")
            Result.failure(e)
        }
    }

    fun observeCalls(uid: String): Flow<List<CallSession>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "calls"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toCallSession() }
                        .sortedByDescending { it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun startVoiceCall(currentUser: UserAccount, peerUid: String, peerName: String): Result<String> {
        return try {
            val uid = requireUserId()
            check(uid == currentUser.uid) { "User changed" }
            require(peerUid.isNotBlank() && peerUid != uid) { "Invalid call recipient" }
            require(peerUid !in currentUser.blockedUids) { "Unblock this account before calling." }
            val peerBlockExists = runCatching {
                db.collection("user_blocks").document(ChatSecurityHelper.blockDocId(peerUid, uid)).get().await().exists()
            }.getOrDefault(false)
            if (peerBlockExists) {
                throw IllegalStateException("BLOCKED_BY_PEER:$peerName")
            }

            val callRef = db.collection("calls").document()
            val sortedUids = listOf(uid, peerUid).sorted()
            callRef.set(
                mapOf(
                    "callerUid" to uid,
                    "calleeUid" to peerUid,
                    "callerName" to currentUser.name,
                    "calleeName" to peerName,
                    "participantUids" to sortedUids,
                    "status" to "ringing",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(callRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "calls")
            Result.failure(e)
        }
    }

    suspend fun updateCallStatus(callId: String, status: String): Result<Unit> {
        return try {
            requireUserId()
            require(status in setOf("ringing", "active", "ended", "declined")) { "Invalid call status" }
            db.collection("calls").document(callId)
                .update(
                    mapOf(
                        "status" to status,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "calls/$callId")
            Result.failure(e)
        }
    }

    fun observeSecurityNotifications(uid: String): Flow<List<SecurityNotification>> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid/security_notifications"
        emitAll(
            db.collection("users").document(uid).collection("security_notifications")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { it.toSecurityNotification() }
                        .sortedByDescending { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.LIST, path)
                    }
                    throw root
                }
        )
    }

    suspend fun logSecurityNotification(
        title: String,
        detail: String,
        category: String = "alert",
        deviceInfo: String = defaultDeviceLabel(),
    ): Result<Unit> {
        val cleanCategory = category.takeIf { it in setOf("login", "password", "passkey", "username", "alert") } ?: "alert"
        return try {
            val uid = requireUserId()
            val ref = db.collection("users").document(uid).collection("security_notifications").document()
            ref.set(
                mapOf(
                    "uid" to uid,
                    "title" to title.trim().take(120).ifBlank { "Security Alert" },
                    "detail" to detail.trim().take(300).ifBlank { "Account security event recorded." },
                    "category" to cleanCategory,
                    "deviceInfo" to deviceInfo.trim().take(120),
                    "createdAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, "users/${auth.currentUser?.uid}/security_notifications")
            Result.failure(e)
        }
    }

    suspend fun clearAllSecurityNotifications(): Result<Unit> {
        return try {
            val uid = requireUserId()
            val snap = db.collection("users").document(uid).collection("security_notifications").get().await()
            snap.documents.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, "users/${auth.currentUser?.uid}/security_notifications")
            Result.failure(e)
        }
    }

    fun observeAccountSecurity(uid: String): Flow<AccountSecurityState?> = flow {
        require(uid.isNotBlank()) { "UID must not be blank" }
        val path = "users/$uid/account_security/credentials"
        emitAll(
            db.collection("users").document(uid).collection("account_security").document("credentials")
                .snapshots()
                .map { snapshot -> snapshot.toAccountSecurityState() }
                .catch { error ->
                    val root = unwrapFirestoreError(error)
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(root, OperationType.GET, path)
                    }
                    throw root
                }
        )
    }

    suspend fun setPasskeysEnabled(enabled: Boolean): Result<Unit> {
        return try {
            val uid = requireUserId()
            val credRef = db.collection("users").document(uid).collection("account_security").document("credentials")
            val existing = credRef.get().await().toAccountSecurityState()
            val payload = mutableMapOf<String, Any>(
                "uid" to uid,
                "hasPassword" to (existing?.hasPassword ?: false),
                "passkeysEnabled" to enabled,
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            if (!existing?.passwordSalt.isNullOrBlank()) payload["passwordSalt"] = existing!!.passwordSalt
            if (!existing?.passwordHash.isNullOrBlank()) payload["passwordHash"] = existing!!.passwordHash
            credRef.set(payload).await()
            runCatching {
                logSecurityNotification(
                    title = if (enabled) "Device passkey enabled" else "Device passkey disabled",
                    detail = if (enabled) {
                        "Passkey sign-in protection is now active on this device."
                    } else {
                        "Passkey sign-in was turned off for this account."
                    },
                    category = "passkey"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/account_security/credentials")
            Result.failure(e)
        }
    }

    suspend fun changeAccountPassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
    ): Result<Unit> {
        return try {
            val uid = requireUserId()
            val currentUser = auth.currentUser ?: throw IllegalStateException("Not signed in")
            require(currentPassword.isNotEmpty()) { "Enter your current password" }
            require(newPassword.length >= 6) { "New password must be at least 6 characters" }
            require(newPassword == confirmPassword) { "New password and confirmation do not match" }
            require(newPassword != currentPassword) { "New password must differ from current password" }

            val credRef = db.collection("users").document(uid).collection("account_security").document("credentials")
            val existing = credRef.get().await().toAccountSecurityState()

            if (existing != null && existing.hasPassword && existing.passwordHash.isNotBlank()) {
                val expected = sha256Hex("${existing.passwordSalt}:$currentPassword")
                require(expected == existing.passwordHash) { "Current password is incorrect" }
            }

            // If Firebase Auth already has an Email/Password provider linked, update it live too
            val hasPasswordProvider = currentUser.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
            val email = currentUser.email
            if (hasPasswordProvider && !email.isNullOrBlank()) {
                val credential = EmailAuthProvider.getCredential(email, currentPassword)
                currentUser.reauthenticate(credential).await()
                currentUser.updatePassword(newPassword).await()
            }

            val newSalt = generateSaltHex()
            val newHash = sha256Hex("$newSalt:$newPassword")
            credRef.set(
                mapOf(
                    "uid" to uid,
                    "passwordSalt" to newSalt,
                    "passwordHash" to newHash,
                    "hasPassword" to true,
                    "passkeysEnabled" to (existing?.passkeysEnabled ?: false),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            runCatching {
                logSecurityNotification(
                    title = "Password updated",
                    detail = "Your Neon Chat login password was changed successfully.",
                    category = "password"
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "users/${auth.currentUser?.uid}/account_security/credentials")
            Result.failure(e)
        }
    }

    private fun defaultDeviceLabel(): String =
        "${Build.MANUFACTURER.orEmpty()} ${Build.MODEL.orEmpty()}".trim().ifBlank { "Android Device" }

    private fun generateSaltHex(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    companion object {
        fun normalizeUsername(input: String): String =
            input.trim().removePrefix("@").lowercase()

        fun isValidUsernameFormat(username: String): Boolean =
            Regex("^[a-z0-9_]{3,24}$").matches(username)
    }
}
