package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccountSecurityState
import com.example.data.CallSession
import com.example.data.ChatMessage
import com.example.data.ChatThread
import com.example.data.ModerationAlert
import com.example.data.NeonChatRepository
import com.example.data.OwnerConstants
import com.example.data.PublicProfile
import com.example.data.SecurityNotification
import com.example.data.StatusUpdate
import com.example.data.StoryReply
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.VoiceTranslator
import com.example.data.unwrapFirestoreError
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    CHATS,
    STORIES,
    CALLS,
    MODERATION,
    PROFILE,
}

data class ActiveChatSession(
    val chatId: String,
    val peerProfile: PublicProfile?,
)

data class StoryViewerSession(
    val authorId: String,
    val initialStoryId: String? = null,
    val sessionNonce: Long = System.nanoTime(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class NeonChatViewModel(
    private val repository: NeonChatRepository,
    val currentUserId: String,
    val currentUserEmail: String,
) : ViewModel() {

    val isOwner: Boolean = OwnerConstants.isOwnerEmail(currentUserEmail)

    private val _selectedTab = MutableStateFlow(MainTab.CHATS)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _activeChat = MutableStateFlow<ActiveChatSession?>(null)
    val activeChat: StateFlow<ActiveChatSession?> = _activeChat.asStateFlow()

    private val _viewedPeerProfile = MutableStateFlow<PublicProfile?>(null)
    val viewedPeerProfile: StateFlow<PublicProfile?> = _viewedPeerProfile.asStateFlow()

    private val _activeStoryId = MutableStateFlow<String?>(null)
    val activeStoryId: StateFlow<String?> = _activeStoryId.asStateFlow()

    private val _storyViewerSession = MutableStateFlow<StoryViewerSession?>(null)
    val storyViewerSession: StateFlow<StoryViewerSession?> = _storyViewerSession.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _bannedChatNotice = MutableStateFlow<String?>(null)
    val bannedChatNotice: StateFlow<String?> = _bannedChatNotice.asStateFlow()

    private val _blockedSendAlert = MutableStateFlow<String?>(null)
    val blockedSendAlert: StateFlow<String?> = _blockedSendAlert.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val voiceTranslator by lazy { VoiceTranslator() }

    private val _translations = MutableStateFlow<Map<String, UiState<String>>>(emptyMap())
    val translations: StateFlow<Map<String, UiState<String>>> = _translations.asStateFlow()

    private val _voiceTranscripts = MutableStateFlow<Map<String, UiState<String>>>(emptyMap())
    val voiceTranscripts: StateFlow<Map<String, UiState<String>>> = _voiceTranscripts.asStateFlow()

    val currentUserState: StateFlow<UiState<UserAccount?>> = repository.observeCurrentUser(currentUserId)
        .map<UserAccount?, UiState<UserAccount?>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing current user", root)
            emit(UiState.Error(root.message ?: "Failed to load account"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val publicProfilesState: StateFlow<UiState<List<PublicProfile>>> = repository.observePublicProfiles()
        .map<List<PublicProfile>, UiState<List<PublicProfile>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing public profiles", root)
            emit(UiState.Error(root.message ?: "Failed to load directory"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val chatsState: StateFlow<UiState<List<ChatThread>>> = repository.observeChats(currentUserId)
        .map<List<ChatThread>, UiState<List<ChatThread>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing chats", root)
            emit(UiState.Error(root.message ?: "Failed to load chats"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val blockedByPeerUidsState: StateFlow<Set<String>> = repository.observeBlockedByPeers(currentUserId)
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing peer blocks", root)
            emit(emptySet())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptySet()
        )

    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> = _activeChat
        .flatMapLatest { session ->
            if (session == null) {
                flowOf<UiState<List<ChatMessage>>>(UiState.Success(emptyList()))
            } else {
                repository.observeMessages(session.chatId, currentUserId)
                    .map<List<ChatMessage>, UiState<List<ChatMessage>>> { UiState.Success(it) }
                    .catch { error ->
                        val root = unwrapFirestoreError(error)
                        Log.w(TAG, "Error observing messages", root)
                        emit(UiState.Error(root.message ?: "Failed to load messages"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val updatesState: StateFlow<UiState<List<StatusUpdate>>> = repository.observeUpdates()
        .map<List<StatusUpdate>, UiState<List<StatusUpdate>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing updates", root)
            emit(UiState.Error(root.message ?: "Failed to load updates"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val activeStoryRepliesState: StateFlow<UiState<List<StoryReply>>> = _activeStoryId
        .flatMapLatest { storyId ->
            if (storyId.isNullOrBlank()) {
                flowOf<UiState<List<StoryReply>>>(UiState.Success(emptyList()))
            } else {
                repository.observeStoryReplies(storyId)
                    .map<List<StoryReply>, UiState<List<StoryReply>>> { UiState.Success(it) }
                    .catch { error ->
                        val root = unwrapFirestoreError(error)
                        Log.w(TAG, "Error observing story replies", root)
                        emit(UiState.Error(root.message ?: "Failed to load replies"))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Success(emptyList())
        )

    val adminUsersState: StateFlow<UiState<List<UserAccount>>> = if (isOwner) {
        repository.observeAllUsersForAdmin()
            .map<List<UserAccount>, UiState<List<UserAccount>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing admin users", root)
                emit(UiState.Error(root.message ?: "Failed to load users"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    } else {
        MutableStateFlow(UiState.Success(emptyList()))
    }

    val moderationAlertsState: StateFlow<UiState<List<ModerationAlert>>> = if (isOwner) {
        repository.observeModerationAlerts()
            .map<List<ModerationAlert>, UiState<List<ModerationAlert>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing moderation alerts", root)
                emit(UiState.Error(root.message ?: "Failed to load moderation alerts"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )
    } else {
        MutableStateFlow(UiState.Success(emptyList()))
    }

    val callsState: StateFlow<UiState<List<CallSession>>> = repository.observeCalls(currentUserId)
        .map<List<CallSession>, UiState<List<CallSession>>> { UiState.Success(it) }
        .catch { error ->
            val root = unwrapFirestoreError(error)
            Log.w(TAG, "Error observing calls", root)
            emit(UiState.Error(root.message ?: "Failed to load calls"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val securityNotificationsState: StateFlow<UiState<List<SecurityNotification>>> =
        repository.observeSecurityNotifications(currentUserId)
            .map<List<SecurityNotification>, UiState<List<SecurityNotification>>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing security notifications", root)
                emit(UiState.Error(root.message ?: "Failed to load security notifications"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val accountSecurityState: StateFlow<UiState<AccountSecurityState?>> =
        repository.observeAccountSecurity(currentUserId)
            .map<AccountSecurityState?, UiState<AccountSecurityState?>> { UiState.Success(it) }
            .catch { error ->
                val root = unwrapFirestoreError(error)
                Log.w(TAG, "Error observing account security", root)
                emit(UiState.Error(root.message ?: "Failed to load security state"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    fun selectTab(tab: MainTab) {
        if (tab == MainTab.MODERATION && !isOwner) return
        if (tab == MainTab.CALLS && isOwner) return
        _selectedTab.value = tab
    }

    fun clearActionMessage() {
        _actionMessage.value = null
    }

    fun clearBannedChatNotice() {
        _bannedChatNotice.value = null
    }

    fun clearBlockedSendAlert() {
        _blockedSendAlert.value = null
    }

    fun setOnlineStatus(online: Boolean) {
        viewModelScope.launch {
            repository.setOnlineStatus(online)
        }
    }

    fun checkUsernameAvailable(username: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val res = repository.isUsernameAvailable(username, currentUserId)
            onResult(res.getOrDefault(false))
        }
    }

    fun suggestUniqueUsername(email: String, displayName: String, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val generated = repository.generateUniqueUsernameForGoogleAccount(
                uid = currentUserId,
                email = email,
                displayName = displayName
            )
            onResult(generated)
        }
    }

    fun createProfile(
        name: String,
        username: String,
        dob: String,
        bio: String,
        photoURL: String,
        onComplete: (Result<Unit>) -> Unit,
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.createUserProfile(name, username, dob, bio, photoURL)
            _isSubmitting.value = false
            result.onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to create profile" }
            onComplete(result)
        }
    }

    fun updateProfile(
        currentUser: UserAccount,
        name: String,
        username: String,
        dob: String,
        bio: String,
        photoURL: String,
        bannerURL: String,
        onComplete: (Result<Unit>) -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val result = repository.updateProfile(currentUser, name, username, dob, bio, photoURL, bannerURL)
            _isSubmitting.value = false
            result.onSuccess {
                _actionMessage.value = "Profile updated"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update profile"
            }
            onComplete(result)
        }
    }

    fun findAndOpenChatByUsername(
        currentUser: UserAccount,
        rawUsername: String,
        onError: (String) -> Unit,
        onSuccess: () -> Unit,
    ) {
        if (currentUser.effectiveBanned) {
            triggerBanNotificationFlow(currentUser, null, "Your account is banned from opening chats.")
            onSuccess()
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val lookupResult = repository.lookupPublicProfileByUsername(rawUsername)
            lookupResult.onFailure { err ->
                _isSubmitting.value = false
                onError(err.localizedMessage ?: "Failed to look up username")
            }.onSuccess { peer ->
                if (peer == null) {
                    _isSubmitting.value = false
                    val norm = NeonChatRepository.normalizeUsername(rawUsername)
                    onError("No user found with @$norm")
                } else if (peer.uid == currentUser.uid) {
                    _isSubmitting.value = false
                    onError("You cannot start a chat with yourself")
                } else if (peer.isBanned && !peer.isOwnerAccount) {
                    _isSubmitting.value = false
                    triggerBanNotificationFlow(
                        currentUser = currentUser,
                        bannedPeer = peer,
                        message = "Chat blocked: @${peer.username} is currently banned. A moderation notice has been flagged for review."
                    )
                    onSuccess()
                } else {
                    val chatRes = repository.openOrCreateChat(currentUser, peer)
                    _isSubmitting.value = false
                    chatRes.onSuccess { chatId ->
                        _activeChat.value = ActiveChatSession(chatId = chatId, peerProfile = peer)
                        onSuccess()
                    }.onFailure { err ->
                        onError(err.localizedMessage ?: "Could not open chat")
                    }
                }
            }
        }
    }

    fun openChatWithProfile(currentUser: UserAccount, peer: PublicProfile) {
        if (currentUser.effectiveBanned) {
            triggerBanNotificationFlow(currentUser, null, "Your account is banned from opening chats.")
            return
        }
        if (peer.isBanned && !peer.isOwnerAccount) {
            triggerBanNotificationFlow(
                currentUser = currentUser,
                bannedPeer = peer,
                message = "Chat blocked: @${peer.username} is banned and cannot be messaged until unbanned by moderation."
            )
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.openOrCreateChat(currentUser, peer)
            _isSubmitting.value = false
            res.onSuccess { chatId ->
                _activeChat.value = ActiveChatSession(chatId = chatId, peerProfile = peer)
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Could not start chat"
            }
        }
    }

    fun openExistingChat(currentUser: UserAccount, chat: ChatThread, peerProfile: PublicProfile?) {
        if (currentUser.effectiveBanned) {
            triggerBanNotificationFlow(currentUser, null, "Your account is banned from opening chats.")
            return
        }
        if (peerProfile != null && peerProfile.isBanned && !peerProfile.isOwnerAccount) {
            triggerBanNotificationFlow(
                currentUser = currentUser,
                bannedPeer = peerProfile,
                message = "Chat blocked: @${peerProfile.username} is banned and cannot be messaged until unbanned by moderation."
            )
            return
        }
        _activeChat.value = ActiveChatSession(chatId = chat.id, peerProfile = peerProfile)
    }

    private fun triggerBanNotificationFlow(
        currentUser: UserAccount,
        bannedPeer: PublicProfile?,
        message: String,
    ) {
        _bannedChatNotice.value = message
        if (bannedPeer != null && !bannedPeer.isOwnerAccount && !currentUser.effectiveBanned) {
            viewModelScope.launch {
                repository.reportUser(
                    reporter = currentUser,
                    targetUid = bannedPeer.uid,
                    targetName = bannedPeer.name,
                    targetUsername = bannedPeer.username,
                    reason = "Banned user chat attempt noticed (flagged for moderation review)",
                    runRepeatBanCheck = false
                )
            }
        }
    }

    fun startVoiceCall(
        currentUser: UserAccount,
        peerUid: String,
        peerName: String,
        existingChat: ChatThread? = null,
        peerProfile: PublicProfile? = null,
    ) {
        viewModelScope.launch {
            val res = repository.startVoiceCall(currentUser, peerUid, peerName)
            res.onSuccess { callId ->
                _actionMessage.value = "Calling $peerName..."
                val targetChatId = existingChat?.id ?: repository.deterministicChatId(currentUser.uid, peerUid)
                val targetProfile = peerProfile ?: PublicProfile(
                    uid = peerUid,
                    name = peerName,
                    username = existingChat?.peerUsername(currentUser.uid).orEmpty(),
                    photoURL = existingChat?.peerPhoto(currentUser.uid).orEmpty(),
                    isVerified = existingChat?.isPeerVerified(currentUser.uid) == true
                )
                repository.sendMessage(
                    chatId = targetChatId,
                    currentUser = currentUser,
                    peer = targetProfile,
                    existingChat = existingChat,
                    text = "Voice call",
                    type = "call",
                    mediaUrl = callId,
                    oneSeen = false
                )
            }.onFailure { err ->
                val raw = err.localizedMessage ?: err.message ?: ""
                if (raw.startsWith("BLOCKED_BY_PEER:")) {
                    val blockerName = raw.removePrefix("BLOCKED_BY_PEER:").ifBlank { peerName }
                    _blockedSendAlert.value = "You have been blocked by $blockerName."
                } else {
                    _actionMessage.value = raw.ifBlank { "Could not start call" }
                }
            }
        }
    }

    fun updateCallStatus(callId: String, status: String) {
        viewModelScope.launch {
            repository.updateCallStatus(callId, status)
        }
    }

    fun closeChat() {
        _activeChat.value = null
    }

    fun deleteChatPermanently(chatId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.deleteChatPermanently(chatId)
            _isSubmitting.value = false
            res.onSuccess {
                if (_activeChat.value?.chatId == chatId) {
                    _activeChat.value = null
                }
                _actionMessage.value = "Chat permanently deleted"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to delete chat"
            }
        }
    }

    fun viewPeerProfile(peer: PublicProfile) {
        _viewedPeerProfile.value = peer
        viewModelScope.launch {
            repository.incrementProfileViews(peer.uid)
        }
    }

    fun closeViewedPeerProfile() {
        _viewedPeerProfile.value = null
    }

    fun sendMessage(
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
        onSent: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val res = repository.sendMessage(
                chatId = chatId,
                currentUser = currentUser,
                peer = peer,
                existingChat = existingChat,
                text = text,
                type = type,
                mediaUrl = mediaUrl,
                oneSeen = oneSeen,
                replyToMessageId = replyToMessageId,
                replyToText = replyToText,
                replyToSenderName = replyToSenderName,
            )
            res.onSuccess { onSent() }
                .onFailure { err ->
                    val raw = err.localizedMessage ?: err.message ?: ""
                    if (raw.startsWith("BLOCKED_BY_PEER:")) {
                        val blockerName = raw.removePrefix("BLOCKED_BY_PEER:").ifBlank { peer?.name ?: "User" }
                        _blockedSendAlert.value = "You have been blocked by $blockerName."
                    } else {
                        _actionMessage.value = raw.ifBlank { "Failed to send message" }
                    }
                }
        }
    }

    fun markMessagesAsRead(chatId: String, chat: ChatThread?, messages: List<ChatMessage>) {
        viewModelScope.launch {
            repository.markMessagesAsRead(chatId, chat, messages)
        }
    }

    fun markOneSeenConsumed(chatId: String, message: ChatMessage) {
        viewModelScope.launch {
            repository.markOneSeenConsumed(chatId, message)
        }
    }

    fun deleteMessagePermanently(
        chatId: String,
        messageId: String,
        remainingMessages: List<ChatMessage> = emptyList(),
    ) {
        viewModelScope.launch {
            val res = repository.deleteMessagePermanently(chatId, messageId, remainingMessages)
            res.onSuccess {
                _translations.value = _translations.value - messageId
                _actionMessage.value = "Message permanently deleted"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to delete message"
            }
        }
    }

    fun deleteMessagesPermanently(
        chatId: String,
        messageIds: List<String>,
        remainingMessages: List<ChatMessage>,
    ) {
        viewModelScope.launch {
            val res = repository.deleteMessagesPermanently(chatId, messageIds, remainingMessages)
            res.onSuccess {
                _translations.value = _translations.value - messageIds.toSet()
                val count = messageIds.size
                _actionMessage.value = if (count == 1) "Message permanently deleted" else "$count messages permanently deleted"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to delete messages"
            }
        }
    }

    fun toggleMessagesStarred(
        chatId: String,
        messages: List<ChatMessage>,
        starred: Boolean,
    ) {
        viewModelScope.launch {
            val res = repository.toggleMessagesStarred(chatId, messages, starred)
            res.onSuccess {
                val count = messages.size
                _actionMessage.value = if (starred) {
                    if (count == 1) "Message starred" else "$count messages starred"
                } else {
                    if (count == 1) "Star removed" else "Stars removed"
                }
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update star"
            }
        }
    }

    fun pinChatMessage(chatId: String, message: ChatMessage?) {
        viewModelScope.launch {
            val res = repository.pinChatMessage(chatId, message)
            res.onSuccess {
                _actionMessage.value = if (message != null) "Message pinned" else "Message unpinned"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update pinned message"
            }
        }
    }

    fun forwardMessages(
        currentUser: UserAccount,
        targetPeer: PublicProfile,
        existingTargetChat: ChatThread?,
        messages: List<ChatMessage>,
        onForwarded: (String) -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.forwardMessages(currentUser, targetPeer, existingTargetChat, messages)
            _isSubmitting.value = false
            res.onSuccess { targetChatId ->
                _actionMessage.value = "Forwarded to ${targetPeer.name}"
                onForwarded(targetChatId)
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to forward message"
            }
        }
    }

    fun clearAllMessages(chatId: String) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.clearAllMessages(chatId)
            _isSubmitting.value = false
            res.onSuccess {
                _translations.value = emptyMap()
                _actionMessage.value = "All messages cleared"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to clear messages"
            }
        }
    }

    fun setBusyStatus(busy: Boolean) {
        viewModelScope.launch {
            val res = repository.setBusyStatus(busy)
            res.onSuccess {
                _actionMessage.value = if (busy) {
                    "Busy status ON: voice playback will be skipped"
                } else {
                    "Busy status OFF"
                }
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update busy status"
            }
        }
    }

    fun setTranslationLanguage(language: String) {
        viewModelScope.launch {
            val res = repository.setTranslationLanguage(language)
            res.onSuccess {
                _actionMessage.value = "Voice translation set to $language"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to save translation language"
            }
        }
    }

    fun setPeerBlocked(targetUid: String, blocked: Boolean, currentBlockedUids: List<String>) {
        viewModelScope.launch {
            val res = repository.setUserBlocked(targetUid, blocked, currentBlockedUids)
            res.onSuccess {
                _actionMessage.value = if (blocked) "Account blocked" else "Account unblocked"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update block status"
            }
        }
    }

    fun updatePrivacySettings(
        lastSeenPrivacy: String,
        profilePhotoPrivacy: String,
        aboutPrivacy: String,
        readReceiptsEnabled: Boolean,
        feedbackMessage: String? = null,
    ) {
        viewModelScope.launch {
            val res = repository.updatePrivacySettings(
                lastSeenPrivacy = lastSeenPrivacy,
                profilePhotoPrivacy = profilePhotoPrivacy,
                aboutPrivacy = aboutPrivacy,
                readReceiptsEnabled = readReceiptsEnabled
            )
            res.onSuccess {
                if (!feedbackMessage.isNullOrBlank()) {
                    _actionMessage.value = feedbackMessage
                }
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update privacy settings"
            }
        }
    }

    fun syncProfileWithGoogle(currentAccount: UserAccount) {
        viewModelScope.launch {
            val res = repository.syncProfileWithGoogleAndFirebase(currentAccount)
            res.onSuccess {
                _actionMessage.value = "Profile & banner synced in real time"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Sync failed"
            }
        }
    }

    fun translateVoiceMessage(message: ChatMessage, targetLanguage: String) {
        val url = message.mediaUrl
        if (url.isNullOrBlank()) {
            _translations.value = _translations.value + (message.id to UiState.Error("Voice note audio missing."))
            return
        }
        viewModelScope.launch {
            _translations.value = _translations.value + (message.id to UiState.Loading)
            val res = voiceTranslator.translateVoiceNote(url, targetLanguage)
            res.onSuccess { translated ->
                _translations.value = _translations.value + (message.id to UiState.Success(translated))
            }.onFailure { err ->
                _translations.value = _translations.value + (
                    message.id to UiState.Error(err.localizedMessage ?: "Voice translation failed")
                )
            }
        }
    }

    fun translateVoiceMessagesBilingual(messages: List<ChatMessage>) {
        val voiceMsgs = messages.filter { msg ->
            msg.type == "audio" && !msg.mediaUrl.isNullOrBlank() &&
                !(msg.oneSeen && msg.senderId != currentUserId && currentUserId in msg.oneSeenConsumedBy)
        }
        if (voiceMsgs.isEmpty()) {
            _actionMessage.value = "Select an available voice message to translate"
            return
        }
        voiceMsgs.forEach { msg ->
            val url = msg.mediaUrl ?: return@forEach
            viewModelScope.launch {
                _translations.value = _translations.value + (msg.id to UiState.Loading)
                val res = voiceTranslator.translateVoiceNoteEnglishAndUrdu(url)
                res.onSuccess { translated ->
                    _translations.value = _translations.value + (msg.id to UiState.Success(translated))
                }.onFailure { err ->
                    _translations.value = _translations.value + (
                        msg.id to UiState.Error(err.localizedMessage ?: "Voice translation failed")
                    )
                }
            }
        }
    }

    fun translateTextMessage(message: ChatMessage, targetLanguage: String) {
        if (message.text.isBlank()) return
        viewModelScope.launch {
            _translations.value = _translations.value + (message.id to UiState.Loading)
            val res = voiceTranslator.translateTextMessage(message.text, targetLanguage)
            res.onSuccess { translated ->
                _translations.value = _translations.value + (message.id to UiState.Success(translated))
            }.onFailure { err ->
                _translations.value = _translations.value + (
                    message.id to UiState.Error(err.localizedMessage ?: "Translation failed")
                )
            }
        }
    }

    fun clearTranslation(messageId: String) {
        _translations.value = _translations.value - messageId
    }

    fun reactToMessage(chatId: String, message: ChatMessage, emoji: String) {
        viewModelScope.launch {
            val res = repository.reactToMessage(chatId, message, emoji)
            res.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to add reaction"
            }
        }
    }

    fun setChatArchived(chatId: String, chat: ChatThread, archived: Boolean, silent: Boolean = false) {
        viewModelScope.launch {
            val res = repository.setChatArchived(chatId, chat, archived)
            if (!silent) {
                res.onSuccess {
                    _actionMessage.value = if (archived) "Chat archived" else "Chat unarchived"
                }.onFailure {
                    _actionMessage.value = it.localizedMessage ?: "Failed to update archive status"
                }
            }
        }
    }

    fun syncArchivedChatsForKeepSetting(chats: List<ChatThread>, keepChatsArchived: Boolean) {
        if (keepChatsArchived) return
        val uid = currentUserId
        chats.forEach { chat ->
            val isArchived = chat.isArchivedFor(uid)
            val newIncomingMsgArrived = chat.lastMessageSenderId.isNotBlank() &&
                chat.lastMessageSenderId != uid &&
                chat.lastMessageNonce.isNotBlank() &&
                chat.lastMessageNonce != (chat.archivedNonce[uid] ?: "")
            if (isArchived && newIncomingMsgArrived) {
                setChatArchived(chat.id, chat, archived = false, silent = true)
            }
        }
    }

    fun ensureVoiceTranscript(message: ChatMessage) {
        if (message.type != "audio" || message.oneSeen) return
        val existing = _voiceTranscripts.value[message.id]
        if (existing is UiState.Loading || existing is UiState.Success) return
        val url = message.mediaUrl
        if (url.isNullOrBlank()) return
        viewModelScope.launch {
            _voiceTranscripts.value = _voiceTranscripts.value + (message.id to UiState.Loading)
            val res = voiceTranslator.transcribeVoiceNote(url)
            res.onSuccess { transcript ->
                _voiceTranscripts.value = _voiceTranscripts.value + (message.id to UiState.Success(transcript))
            }.onFailure { err ->
                _voiceTranscripts.value = _voiceTranscripts.value + (
                    message.id to UiState.Error(err.localizedMessage ?: "Transcript unavailable")
                )
            }
        }
    }

    fun setPasskeysEnabled(enabled: Boolean) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.setPasskeysEnabled(enabled)
            _isSubmitting.value = false
            res.onSuccess {
                _actionMessage.value = if (enabled) "Passkey enabled" else "Passkey disabled"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update passkey setting"
            }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onComplete: (Result<Unit>) -> Unit,
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.changeAccountPassword(currentPassword, newPassword, confirmPassword)
            _isSubmitting.value = false
            res.onSuccess {
                _actionMessage.value = "Password updated"
            }
            onComplete(res)
        }
    }

    fun logSecurityNotification(title: String, detail: String, category: String = "alert") {
        viewModelScope.launch {
            repository.logSecurityNotification(title, detail, category)
        }
    }

    fun clearAllSecurityNotifications() {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.clearAllSecurityNotifications()
            _isSubmitting.value = false
            res.onSuccess {
                _actionMessage.value = "Security notifications cleared"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to clear notifications"
            }
        }
    }

    fun setActiveViewingStory(storyId: String?) {
        _activeStoryId.value = storyId
    }

    fun openStoryViewer(authorId: String, initialStoryId: String? = null) {
        if (authorId.isBlank()) return
        _storyViewerSession.value = StoryViewerSession(
            authorId = authorId,
            initialStoryId = initialStoryId,
            sessionNonce = System.nanoTime()
        )
    }

    fun closeStoryViewer() {
        _storyViewerSession.value = null
        _activeStoryId.value = null
    }

    fun postUpdate(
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
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.postStatusUpdate(
                currentUser = currentUser,
                caption = caption,
                mediaUrl = mediaUrl,
                mediaType = mediaType,
                thumbnailUrl = thumbnailUrl,
                overlayText = overlayText,
                overlayFont = overlayFont,
                overlayColor = overlayColor,
                overlayBg = overlayBg,
                trimStartMs = trimStartMs,
                trimEndMs = trimEndMs,
                durationMs = durationMs,
                isMuted = isMuted,
            )
            _isSubmitting.value = false
            res.onSuccess {
                _actionMessage.value = "Story posted live"
                onSuccess()
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to post story"
            }
        }
    }

    fun markStoryViewed(story: StatusUpdate) {
        viewModelScope.launch {
            repository.markStoryViewed(story)
        }
    }

    fun reactToStory(currentUser: UserAccount, story: StatusUpdate, emoji: String) {
        viewModelScope.launch {
            val res = repository.reactToStory(currentUser, story, emoji)
            res.onSuccess {
                _actionMessage.value = "Reacted $emoji"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to react"
            }
        }
    }

    fun replyToStory(
        currentUser: UserAccount,
        story: StatusUpdate,
        replyText: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val res = repository.replyToStory(currentUser, story, replyText)
            res.onSuccess {
                _actionMessage.value = "Reply sent"
                onDone()
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to send reply"
            }
        }
    }

    fun deleteUpdate(updateId: String) {
        viewModelScope.launch {
            val res = repository.deleteStatusUpdate(updateId)
            res.onSuccess {
                _actionMessage.value = "Story deleted"
            }.onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to delete story" }
        }
    }

    fun reportUser(
        reporter: UserAccount,
        targetUid: String,
        targetName: String,
        targetUsername: String,
        reason: String,
        onDone: () -> Unit = {},
    ) {
        viewModelScope.launch {
            val res = repository.reportUser(reporter, targetUid, targetName, targetUsername, reason, runRepeatBanCheck = true)
            res.onSuccess { outcome ->
                _actionMessage.value = outcome.message
                if (outcome.repeatReporterBanned) {
                    _bannedChatNotice.value = outcome.message
                }
                onDone()
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to submit report"
            }
        }
    }

    fun setUserBanned(targetUser: UserAccount, banned: Boolean, reason: String) {
        if (!isOwner) return
        viewModelScope.launch {
            val res = repository.setUserBanned(targetUser, banned, reason)
            res.onSuccess {
                _actionMessage.value = if (banned) "Banned @${targetUser.username}" else "Unbanned @${targetUser.username}"
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update ban status"
            }
        }
    }

    fun setUserVerified(targetUser: UserAccount, verified: Boolean) {
        if (!isOwner) return
        viewModelScope.launch {
            val res = repository.setUserVerified(targetUser, verified)
            res.onSuccess {
                _actionMessage.value = if (verified) {
                    "Added blue tick to @${targetUser.username}"
                } else {
                    "Removed blue tick from @${targetUser.username}"
                }
            }.onFailure {
                _actionMessage.value = it.localizedMessage ?: "Failed to update verification"
            }
        }
    }

    fun resolveAlert(alertId: String, status: String) {
        if (!isOwner) return
        viewModelScope.launch {
            val res = repository.updateAlertStatus(alertId, status)
            res.onFailure { _actionMessage.value = it.localizedMessage ?: "Failed to update alert" }
        }
    }

    private companion object {
        const val TAG = "NeonChatVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
