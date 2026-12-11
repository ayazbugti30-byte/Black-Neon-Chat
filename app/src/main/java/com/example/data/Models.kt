package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

object OwnerConstants {
    const val OWNER_EMAIL = "ayazbugti100@gmail.com"

    fun isOwnerEmail(email: String?): Boolean =
        email?.trim()?.equals(OWNER_EMAIL, ignoreCase = true) == true

    fun sanitizeBanNotice(text: String): String {
        if (text.isBlank()) return ""
        return text
            .replace("($OWNER_EMAIL)", "", ignoreCase = true)
            .replace(OWNER_EMAIL, "moderation", ignoreCase = true)
            .replace(Regex("\\s{2,}"), " ")
            .trim()
    }
}

enum class PrivacyAudience(val key: String, val label: String, val subtitle: String) {
    EVERYONE("everyone", "Everyone", "Visible to all users, including @username search"),
    MY_CONTACTS("contacts", "My contacts", "Visible only to people you chat with"),
    NOBODY("nobody", "Nobody", "Hidden from everyone else");

    companion object {
        fun fromKey(raw: String?): PrivacyAudience = when (raw?.trim()?.lowercase()) {
            "contacts", "my_contacts" -> MY_CONTACTS
            "nobody" -> NOBODY
            else -> EVERYONE
        }
    }
}

object PrivacyPolicyHelper {
    fun canViewerSee(
        audienceKey: String,
        targetUid: String,
        viewerUid: String,
        viewerContactUids: Set<String>,
    ): Boolean {
        if (targetUid.isBlank() || targetUid == viewerUid) return true
        return when (PrivacyAudience.fromKey(audienceKey)) {
            PrivacyAudience.EVERYONE -> true
            PrivacyAudience.MY_CONTACTS -> targetUid in viewerContactUids
            PrivacyAudience.NOBODY -> false
        }
    }

    fun visiblePhotoUrl(
        peer: PublicProfile?,
        fallbackPhotoUrl: String,
        viewerUid: String,
        viewerContactUids: Set<String>,
    ): String {
        if (peer == null) return fallbackPhotoUrl
        return if (canViewerSee(peer.profilePhotoPrivacy, peer.uid, viewerUid, viewerContactUids)) {
            peer.photoURL.ifBlank { fallbackPhotoUrl }
        } else {
            ""
        }
    }

    fun visibleBannerUrl(
        peer: PublicProfile?,
        viewerUid: String,
        viewerContactUids: Set<String>,
    ): String {
        if (peer == null) return ""
        return if (canViewerSee(peer.profilePhotoPrivacy, peer.uid, viewerUid, viewerContactUids)) {
            peer.bannerURL
        } else {
            ""
        }
    }

    fun canSeeLastSeenOrOnline(
        peer: PublicProfile?,
        viewerUid: String,
        viewerContactUids: Set<String>,
    ): Boolean {
        if (peer == null) return false
        return canViewerSee(peer.lastSeenPrivacy, peer.uid, viewerUid, viewerContactUids)
    }

    fun canSeeAbout(
        peer: PublicProfile?,
        viewerUid: String,
        viewerContactUids: Set<String>,
    ): Boolean {
        if (peer == null) return true
        return canViewerSee(peer.aboutPrivacy, peer.uid, viewerUid, viewerContactUids)
    }
}

@Keep
@IgnoreExtraProperties
data class UserAccount(
    @DocumentId val id: String = "",
    val uid: String = "",
    val name: String = "",
    val username: String = "",
    val email: String = "",
    val dob: String = "",
    val bio: String = "",
    val photoURL: String = "",
    val bannerURL: String = "",
    @get:PropertyName("isVerified") @PropertyName("isVerified")
    val isVerified: Boolean = false,
    @get:PropertyName("isBanned") @PropertyName("isBanned")
    val isBanned: Boolean = false,
    val banReason: String = "",
    val profileViews: Long = 0L,
    @get:PropertyName("isOnline") @PropertyName("isOnline")
    val isOnline: Boolean = true,
    @get:PropertyName("isBusy") @PropertyName("isBusy")
    val isBusy: Boolean = false,
    val blockedUids: List<String> = emptyList(),
    val preferredTranslationLang: String = "Urdu",
    val lastSeenPrivacy: String = PrivacyAudience.EVERYONE.key,
    val profilePhotoPrivacy: String = PrivacyAudience.EVERYONE.key,
    val aboutPrivacy: String = PrivacyAudience.EVERYONE.key,
    val readReceiptsEnabled: Boolean = true,
    val lastSeen: Timestamp? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    val hasVerifiedBadge: Boolean
        get() = OwnerConstants.isOwnerEmail(email) || isVerified

    val isOwner: Boolean
        get() = OwnerConstants.isOwnerEmail(email)

    val effectiveBanned: Boolean
        get() = !isOwner && isBanned
}

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val name: String = "",
    val username: String = "",
    val bio: String = "",
    val photoURL: String = "",
    val bannerURL: String = "",
    @get:PropertyName("isVerified") @PropertyName("isVerified")
    val isVerified: Boolean = false,
    @get:PropertyName("isBanned") @PropertyName("isBanned")
    val isBanned: Boolean = false,
    @get:PropertyName("isOwnerAccount") @PropertyName("isOwnerAccount")
    val isOwnerAccount: Boolean = false,
    val profileViews: Long = 0L,
    @get:PropertyName("isOnline") @PropertyName("isOnline")
    val isOnline: Boolean = false,
    @get:PropertyName("isBusy") @PropertyName("isBusy")
    val isBusy: Boolean = false,
    val discoverable: Boolean = true,
    val lastSeenPrivacy: String = PrivacyAudience.EVERYONE.key,
    val profilePhotoPrivacy: String = PrivacyAudience.EVERYONE.key,
    val aboutPrivacy: String = PrivacyAudience.EVERYONE.key,
    val readReceiptsEnabled: Boolean = true,
    val lastSeen: Timestamp? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    val hasVerifiedBadge: Boolean
        get() = isOwnerAccount || isVerified
}

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val participantUids: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantUsernames: Map<String, String> = emptyMap(),
    val participantPhotos: Map<String, String> = emptyMap(),
    val participantVerified: Map<String, Boolean> = emptyMap(),
    val lastMessage: String = "",
    val lastMessageSenderId: String = "",
    val lastMessageType: String = "",
    val lastMessageRead: Boolean = false,
    val lastMessageNonce: String = "",
    val archivedBy: List<String> = emptyList(),
    val archivedNonce: Map<String, String> = emptyMap(),
    val pinnedMessageId: String = "",
    val pinnedMessageText: String = "",
    val pinnedBy: String = "",
    val blockedBy: List<String> = emptyList(),
    val lastDeletedNotice: String = "",
    val lastDeletedNonce: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun peerUid(myUid: String): String =
        participantUids.firstOrNull { it != myUid } ?: myUid

    fun peerName(myUid: String): String =
        participantNames[peerUid(myUid)].orEmpty().ifBlank { "Neon User" }

    fun peerUsername(myUid: String): String =
        participantUsernames[peerUid(myUid)].orEmpty()

    fun peerPhoto(myUid: String): String =
        participantPhotos[peerUid(myUid)].orEmpty()

    fun isPeerVerified(myUid: String): Boolean =
        participantVerified[peerUid(myUid)] == true

    fun isArchivedFor(uid: String): Boolean = uid in archivedBy

    fun isBlockedByPeer(myUid: String): Boolean {
        val peer = peerUid(myUid)
        return peer.isNotBlank() && peer != myUid && peer in blockedBy
    }
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val participantUids: List<String> = emptyList(),
    val text: String = "",
    val type: String = "text",
    val mediaUrl: String? = null,
    val readBy: List<String> = emptyList(),
    val oneSeen: Boolean = false,
    val oneSeenConsumedBy: List<String> = emptyList(),
    val reactions: Map<String, String> = emptyMap(),
    val starredBy: List<String> = emptyList(),
    val replyToMessageId: String = "",
    val replyToText: String = "",
    val replyToSenderName: String = "",
    val createdAt: Timestamp? = null,
) {
    val linkedCallId: String
        get() = if (type == "call") mediaUrl.orEmpty() else ""

    fun voiceDurationSecondsFallback(): Int {
        val match = Regex("\\((\\d+)s\\)").find(text)
        return match?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceAtLeast(1) ?: 0
    }
}

data class ReportOutcome(
    val submitted: Boolean,
    val repeatReporterBanned: Boolean,
    val sameTargetCount: Int,
    val message: String,
)

object ChatSecurityHelper {
    const val REPEAT_SAME_TARGET_BAN_THRESHOLD = 3
    const val REPEAT_TOTAL_BAN_THRESHOLD = 5

    fun blockDocId(blockerUid: String, blockedUid: String): String =
        "${blockerUid.trim()}__${blockedUid.trim()}"

    fun computeSafetyCode(uidA: String, uidB: String): String {
        val sorted = listOf(uidA.trim(), uidB.trim()).sorted().joinToString(":")
        val digest = java.security.MessageDigest.getInstance("SHA-256")
            .digest("neonchat-e2ee-v1:$sorted".toByteArray(Charsets.UTF_8))
        val digits = StringBuilder(60)
        for (i in 0 until 60) {
            val b = digest[i % digest.size].toInt() and 0xFF
            val mixed = (b + i * 31) % 10
            digits.append(mixed)
        }
        return digits.toString().chunked(5).chunked(4).joinToString("\n") { row ->
            row.joinToString("  ")
        }
    }

    fun evaluateRepeatReporter(
        priorAlertsForSameTarget: Int,
        totalPriorAlertsByReporter: Int,
        isOwner: Boolean,
    ): Pair<Boolean, String> {
        val nextSameTarget = priorAlertsForSameTarget + 1
        val nextTotal = totalPriorAlertsByReporter + 1
        if (!isOwner && (nextSameTarget >= REPEAT_SAME_TARGET_BAN_THRESHOLD || nextTotal >= REPEAT_TOTAL_BAN_THRESHOLD)) {
            return true to "Repeat-reporter ban check: Account flagged and banned after $nextSameTarget repeated reports."
        }
        if (!isOwner && nextSameTarget == REPEAT_SAME_TARGET_BAN_THRESHOLD - 1) {
            return false to "Report sent • Repeat-reporter check warning ($nextSameTarget/$REPEAT_SAME_TARGET_BAN_THRESHOLD)"
        }
        return false to "Report sent to moderation (Repeat-reporter check passed)"
    }
}

@Keep
@IgnoreExtraProperties
data class SecurityNotification(
    @DocumentId val id: String = "",
    val uid: String = "",
    val title: String = "",
    val detail: String = "",
    val category: String = "alert",
    val deviceInfo: String = "",
    val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class AccountSecurityState(
    @DocumentId val id: String = "",
    val uid: String = "",
    val passwordSalt: String = "",
    val passwordHash: String = "",
    val hasPassword: Boolean = false,
    val passkeysEnabled: Boolean = false,
    val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StatusUpdate(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val authorPhoto: String = "",
    val authorVerified: Boolean = false,
    val caption: String = "",
    val mediaUrl: String? = null,
    val mediaType: String = "none",
    val thumbnailUrl: String? = null,
    val overlayText: String = "",
    val overlayFont: String = "modern",
    val overlayColor: String = "#FFFFFF",
    val overlayBg: Boolean = true,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 0L,
    val durationMs: Long = 0L,
    val isMuted: Boolean = false,
    val viewedBy: List<String> = emptyList(),
    val viewsCount: Long = 0L,
    val reactions: Map<String, String> = emptyMap(),
    val visibility: String = "public",
    val createdAt: Timestamp? = null,
) {
    val effectiveViewsCount: Int
        get() = maxOf(viewedBy.size, viewsCount.toInt())

    val isVideoStory: Boolean
        get() = mediaType == "video"
}

@Keep
@IgnoreExtraProperties
data class StoryReply(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderUsername: String = "",
    val senderPhoto: String = "",
    val text: String = "",
    val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class ModerationAlert(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val reporterName: String = "",
    val targetUid: String = "",
    val targetName: String = "",
    val targetUsername: String = "",
    val reason: String = "",
    val status: String = "pending",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
)

fun DocumentSnapshot.toUserAccount(): UserAccount? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val emailVal = getString("email") ?: ""
    val isOwner = OwnerConstants.isOwnerEmail(emailVal)
    return UserAccount(
        id = id,
        uid = getString("uid") ?: id,
        name = getString("name") ?: "",
        username = getString("username") ?: "",
        email = emailVal,
        dob = getString("dob") ?: "",
        bio = getString("bio") ?: "",
        photoURL = getString("photoURL") ?: "",
        bannerURL = getString("bannerURL") ?: "",
        isVerified = isOwner || (getBoolean("isVerified") == true),
        isBanned = !isOwner && (getBoolean("isBanned") == true),
        banReason = getString("banReason") ?: "",
        profileViews = getLong("profileViews") ?: 0L,
        isOnline = getBoolean("isOnline") ?: false,
        isBusy = getBoolean("isBusy") ?: false,
        blockedUids = (get("blockedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
        preferredTranslationLang = getString("preferredTranslationLang")?.takeIf { it == "Urdu" || it == "English" } ?: "Urdu",
        lastSeenPrivacy = PrivacyAudience.fromKey(getString("lastSeenPrivacy")).key,
        profilePhotoPrivacy = PrivacyAudience.fromKey(getString("profilePhotoPrivacy")).key,
        aboutPrivacy = PrivacyAudience.fromKey(getString("aboutPrivacy")).key,
        readReceiptsEnabled = getBoolean("readReceiptsEnabled") ?: true,
        lastSeen = getTimestamp("lastSeen", est),
        createdAt = getTimestamp("createdAt", est),
        updatedAt = getTimestamp("updatedAt", est),
    )
}

fun DocumentSnapshot.toPublicProfile(): PublicProfile? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val isOwnerAcc = getBoolean("isOwnerAccount") == true
    return PublicProfile(
        id = id,
        uid = getString("uid") ?: id,
        name = getString("name") ?: "",
        username = getString("username") ?: "",
        bio = getString("bio") ?: "",
        photoURL = getString("photoURL") ?: "",
        bannerURL = getString("bannerURL") ?: "",
        isVerified = isOwnerAcc || (getBoolean("isVerified") == true),
        isBanned = !isOwnerAcc && (getBoolean("isBanned") == true),
        isOwnerAccount = isOwnerAcc,
        profileViews = getLong("profileViews") ?: 0L,
        isOnline = getBoolean("isOnline") ?: false,
        isBusy = getBoolean("isBusy") ?: false,
        discoverable = getBoolean("discoverable") ?: true,
        lastSeenPrivacy = PrivacyAudience.fromKey(getString("lastSeenPrivacy")).key,
        profilePhotoPrivacy = PrivacyAudience.fromKey(getString("profilePhotoPrivacy")).key,
        aboutPrivacy = PrivacyAudience.fromKey(getString("aboutPrivacy")).key,
        readReceiptsEnabled = getBoolean("readReceiptsEnabled") ?: true,
        lastSeen = getTimestamp("lastSeen", est),
        createdAt = getTimestamp("createdAt", est),
        updatedAt = getTimestamp("updatedAt", est),
    )
}

fun DocumentSnapshot.toChatThread(): ChatThread? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val uids = (get("participantUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    val names = (get("participantNames") as? Map<*, *>)?.entries
        ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> key to ((v as? String) ?: "") } }
        ?.toMap() ?: emptyMap()
    val usernames = (get("participantUsernames") as? Map<*, *>)?.entries
        ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> key to ((v as? String) ?: "") } }
        ?.toMap() ?: emptyMap()
    val photos = (get("participantPhotos") as? Map<*, *>)?.entries
        ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> key to ((v as? String) ?: "") } }
        ?.toMap() ?: emptyMap()
    val verified = (get("participantVerified") as? Map<*, *>)?.entries
        ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> key to (v as? Boolean ?: false) } }
        ?.toMap() ?: emptyMap()

    val archivedByList = (get("archivedBy") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    val archivedNonceMap = (get("archivedNonce") as? Map<*, *>)?.entries
        ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? String)?.let { value -> key to value } } }
        ?.toMap() ?: emptyMap()
    val blockedByList = (get("blockedBy") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

    return ChatThread(
        id = id,
        participantUids = uids,
        participantNames = names,
        participantUsernames = usernames,
        participantPhotos = photos,
        participantVerified = verified,
        lastMessage = getString("lastMessage") ?: "",
        lastMessageSenderId = getString("lastMessageSenderId") ?: "",
        lastMessageType = getString("lastMessageType") ?: "",
        lastMessageRead = getBoolean("lastMessageRead") ?: false,
        lastMessageNonce = getString("lastMessageNonce") ?: "",
        archivedBy = archivedByList,
        archivedNonce = archivedNonceMap,
        pinnedMessageId = getString("pinnedMessageId") ?: "",
        pinnedMessageText = getString("pinnedMessageText") ?: "",
        pinnedBy = getString("pinnedBy") ?: "",
        blockedBy = blockedByList,
        lastDeletedNotice = getString("lastDeletedNotice") ?: "",
        lastDeletedNonce = getString("lastDeletedNonce") ?: "",
        createdAt = getTimestamp("createdAt", est),
        updatedAt = getTimestamp("updatedAt", est),
    )
}

fun DocumentSnapshot.toChatMessage(): ChatMessage? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val uids = (get("participantUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    val reads = (get("readBy") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    val consumed = (get("oneSeenConsumedBy") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    val starred = (get("starredBy") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    val reactionMap = (get("reactions") as? Map<*, *>)?.entries
        ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? String)?.let { value -> key to value } } }
        ?.toMap() ?: emptyMap()
    return ChatMessage(
        id = id,
        senderId = getString("senderId") ?: "",
        participantUids = uids,
        text = getString("text") ?: "",
        type = getString("type") ?: "text",
        mediaUrl = getString("mediaUrl"),
        readBy = reads,
        oneSeen = getBoolean("oneSeen") ?: false,
        oneSeenConsumedBy = consumed,
        reactions = reactionMap,
        starredBy = starred,
        replyToMessageId = getString("replyToMessageId") ?: "",
        replyToText = getString("replyToText") ?: "",
        replyToSenderName = getString("replyToSenderName") ?: "",
        createdAt = getTimestamp("createdAt", est),
    )
}

fun DocumentSnapshot.toSecurityNotification(): SecurityNotification? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    return SecurityNotification(
        id = id,
        uid = getString("uid") ?: "",
        title = getString("title") ?: "",
        detail = getString("detail") ?: "",
        category = getString("category") ?: "alert",
        deviceInfo = getString("deviceInfo") ?: "",
        createdAt = getTimestamp("createdAt", est),
    )
}

fun DocumentSnapshot.toAccountSecurityState(): AccountSecurityState? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    return AccountSecurityState(
        id = id,
        uid = getString("uid") ?: "",
        passwordSalt = getString("passwordSalt") ?: "",
        passwordHash = getString("passwordHash") ?: "",
        hasPassword = getBoolean("hasPassword") ?: false,
        passkeysEnabled = getBoolean("passkeysEnabled") ?: false,
        updatedAt = getTimestamp("updatedAt", est),
    )
}

fun DocumentSnapshot.toStatusUpdate(): StatusUpdate? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val mediaUrlVal = getString("mediaUrl")
    val mediaTypeVal = getString("mediaType")?.takeIf { it in setOf("none", "image", "video") }
        ?: if (!mediaUrlVal.isNullOrBlank()) "image" else "none"
    val viewedList = (get("viewedBy") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    val reactionMap = (get("reactions") as? Map<*, *>)?.entries
        ?.mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? String)?.let { value -> key to value } } }
        ?.toMap() ?: emptyMap()
    return StatusUpdate(
        id = id,
        authorId = getString("authorId") ?: "",
        authorName = getString("authorName") ?: "",
        authorUsername = getString("authorUsername") ?: "",
        authorPhoto = getString("authorPhoto") ?: "",
        authorVerified = getBoolean("authorVerified") ?: false,
        caption = getString("caption") ?: "",
        mediaUrl = mediaUrlVal,
        mediaType = mediaTypeVal,
        thumbnailUrl = getString("thumbnailUrl"),
        overlayText = getString("overlayText") ?: "",
        overlayFont = getString("overlayFont") ?: "modern",
        overlayColor = getString("overlayColor") ?: "#FFFFFF",
        overlayBg = getBoolean("overlayBg") ?: true,
        trimStartMs = getLong("trimStartMs") ?: 0L,
        trimEndMs = getLong("trimEndMs") ?: 0L,
        durationMs = getLong("durationMs") ?: 0L,
        isMuted = getBoolean("isMuted") ?: false,
        viewedBy = viewedList,
        viewsCount = getLong("viewsCount") ?: viewedList.size.toLong(),
        reactions = reactionMap,
        visibility = getString("visibility") ?: "public",
        createdAt = getTimestamp("createdAt", est),
    )
}

fun DocumentSnapshot.toStoryReply(): StoryReply? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    return StoryReply(
        id = id,
        senderId = getString("senderId") ?: "",
        senderName = getString("senderName") ?: "",
        senderUsername = getString("senderUsername") ?: "",
        senderPhoto = getString("senderPhoto") ?: "",
        text = getString("text") ?: "",
        createdAt = getTimestamp("createdAt", est),
    )
}

fun DocumentSnapshot.toModerationAlert(): ModerationAlert? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    return ModerationAlert(
        id = id,
        reporterUid = getString("reporterUid") ?: "",
        reporterName = getString("reporterName") ?: "",
        targetUid = getString("targetUid") ?: "",
        targetName = getString("targetName") ?: "",
        targetUsername = getString("targetUsername") ?: "",
        reason = getString("reason") ?: "",
        status = getString("status") ?: "pending",
        createdAt = getTimestamp("createdAt", est),
        updatedAt = getTimestamp("updatedAt", est),
    )
}

enum class CallDirection {
    INCOMING,
    OUTGOING,
}

data class CallStats(
    val incomingCount: Int = 0,
    val outgoingCount: Int = 0,
    val missedCount: Int = 0,
) {
    val totalCount: Int
        get() = incomingCount + outgoingCount
}

@Keep
@IgnoreExtraProperties
data class CallSession(
    @DocumentId val id: String = "",
    val callerUid: String = "",
    val calleeUid: String = "",
    val callerName: String = "",
    val calleeName: String = "",
    val participantUids: List<String> = emptyList(),
    val status: String = "ringing",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun directionFor(currentUid: String): CallDirection =
        if (callerUid == currentUid) CallDirection.OUTGOING else CallDirection.INCOMING

    fun peerUidFor(currentUid: String): String =
        if (callerUid == currentUid) calleeUid else callerUid

    fun peerNameFor(currentUid: String): String =
        (if (callerUid == currentUid) calleeName else callerName).ifBlank { "Neon User" }

    fun isMissedFor(currentUid: String): Boolean =
        calleeUid == currentUid && status == "declined"
}

fun summarizeCallStats(calls: List<CallSession>, currentUid: String): CallStats {
    if (currentUid.isBlank()) return CallStats()
    return CallStats(
        incomingCount = calls.count { it.calleeUid == currentUid },
        outgoingCount = calls.count { it.callerUid == currentUid },
        missedCount = calls.count { it.isMissedFor(currentUid) }
    )
}

fun DocumentSnapshot.toCallSession(): CallSession? {
    if (!exists()) return null
    val est = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
    val uids = (get("participantUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    return CallSession(
        id = id,
        callerUid = getString("callerUid") ?: "",
        calleeUid = getString("calleeUid") ?: "",
        callerName = getString("callerName") ?: "",
        calleeName = getString("calleeName") ?: "",
        participantUids = uids,
        status = getString("status") ?: "ended",
        createdAt = getTimestamp("createdAt", est),
        updatedAt = getTimestamp("updatedAt", est),
    )
}
