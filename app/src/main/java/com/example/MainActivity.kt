package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import com.example.ui.theme.ProfileCustomizationStore
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AuthSessionStore
import com.example.data.CallSession
import com.example.data.NeonChatRepository
import com.example.data.OwnerConstants
import com.example.data.PublicProfile
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.attemptAutoSignIn
import com.example.data.authStateFlow
import com.example.data.configureAppCheck
import com.example.data.signOut
import com.example.ui.MainTab
import com.example.ui.NeonChatViewModel
import com.example.ui.screens.AccountBannedScreen
import com.example.ui.screens.AccountSettingsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CallsTabScreen
import com.example.ui.screens.ChatRoomScreen
import com.example.ui.screens.ChatsSettingsScreen
import com.example.ui.screens.ChatsTabScreen
import com.example.ui.screens.FullScreenCallScreen
import com.example.ui.screens.FullScreenStoryEditorDialog
import com.example.ui.screens.FullScreenStoryViewerDialog
import com.example.ui.screens.ModerationTabScreen
import com.example.ui.screens.OnboardingProfileScreen
import com.example.ui.screens.PeerProfileDialog
import com.example.ui.screens.PrivacySettingsScreen
import com.example.ui.screens.ProfileTabScreen
import com.example.ui.screens.UpdatesTabScreen
import com.example.ui.theme.AccountRegistryStore
import com.example.ui.theme.AppThemeStore
import com.example.ui.theme.BanRed
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.ChatSettingsStore
import com.example.ui.theme.DarkMutedText
import com.example.ui.theme.DarkNavBarBorder
import com.example.ui.theme.DarkNavBarSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.NavBarBorder
import com.example.ui.theme.NavBarSurface
import com.example.ui.theme.NeonChatTheme
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.RecentMediaStore
import com.example.ui.theme.SavedAccountSummary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.WHITE,
                android.graphics.Color.WHITE
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.rgb(243, 244, 246),
                android.graphics.Color.rgb(243, 244, 246)
            )
        )
        setContent {
            var isLightTheme by remember { mutableStateOf(AppThemeStore.isLightTheme(this)) }

            LaunchedEffect(isLightTheme) {
                if (isLightTheme) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.light(
                            android.graphics.Color.WHITE,
                            android.graphics.Color.WHITE
                        ),
                        navigationBarStyle = SystemBarStyle.light(
                            android.graphics.Color.rgb(243, 244, 246),
                            android.graphics.Color.rgb(243, 244, 246)
                        )
                    )
                } else {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(android.graphics.Color.rgb(10, 12, 16)),
                        navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.rgb(20, 24, 32))
                    )
                }
            }

            NeonChatTheme(isLightTheme = isLightTheme) {
                NeonChatApp(
                    isLightTheme = isLightTheme,
                    onToggleTheme = { enabled ->
                        isLightTheme = enabled
                        AppThemeStore.setLightTheme(this, enabled)
                    }
                )
            }
        }
    }
}

@Composable
fun NeonChatApp(
    isLightTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    auth: FirebaseAuth = Firebase.auth,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var autoSignInChecked by remember { mutableStateOf(auth.currentUser != null) }

    LaunchedEffect(currentUser?.uid) {
        currentUser?.let { AuthSessionStore.markSignedIn(context, it.uid) }
    }

    LaunchedEffect(Unit) {
        if (auth.currentUser == null && !AuthSessionStore.isExplicitlySignedOut(context)) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { autoSignInChecked = true },
                onUnauthenticated = { autoSignInChecked = true },
                scope = scope
            )
        } else {
            autoSignInChecked = true
        }
    }

    val user = currentUser
    if (!autoSignInChecked && user == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
    } else if (user == null) {
        AuthScreen(onAuthSuccess = { })
    } else {
        val uid = user.uid
        val email = user.email ?: ""
        val displayName = user.displayName ?: ""
        val photoUrl = user.photoUrl?.toString() ?: ""

        key(uid) {
            AuthenticatedSessionHost(
                currentUserId = uid,
                currentUserEmail = email,
                initialDisplayName = displayName,
                initialPhotoUrl = photoUrl,
                isLightTheme = isLightTheme,
                onToggleTheme = onToggleTheme,
                onSignOut = {
                    signOut(context, credentialManager, scope)
                }
            )
        }
    }
}

@Composable
private fun AuthenticatedSessionHost(
    currentUserId: String,
    currentUserEmail: String,
    initialDisplayName: String,
    initialPhotoUrl: String,
    isLightTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    val viewModel: NeonChatViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                NeonChatViewModel(
                    repository = NeonChatRepository(db),
                    currentUserId = currentUserId,
                    currentUserEmail = currentUserEmail
                )
            }
        }
    )

    val userState by viewModel.currentUserState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    when (val state = userState) {
        is UiState.Loading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        }
        is UiState.Error -> {
            OnboardingProfileScreen(
                initialName = initialDisplayName,
                email = currentUserEmail,
                photoUrl = initialPhotoUrl,
                isSubmitting = isSubmitting,
                errorMessage = state.message,
                onSuggestUniqueUsername = viewModel::suggestUniqueUsername,
                onCheckUsername = viewModel::checkUsernameAvailable,
                onCreateProfile = { name, username, dob, bio, photo ->
                    viewModel.createProfile(name, username, dob, bio, photo) {}
                },
                onSignOut = onSignOut
            )
        }
        is UiState.Success -> {
            val account = state.data
            if (account != null && account.effectiveBanned) {
                AccountBannedScreen(
                    user = account,
                    onSignOut = onSignOut
                )
            } else if (account == null || account.username.isBlank() || account.dob.isBlank()) {
                OnboardingProfileScreen(
                    initialName = initialDisplayName,
                    email = currentUserEmail,
                    photoUrl = initialPhotoUrl,
                    isSubmitting = isSubmitting,
                    errorMessage = actionMessage,
                    onSuggestUniqueUsername = viewModel::suggestUniqueUsername,
                    onCheckUsername = viewModel::checkUsernameAvailable,
                    onCreateProfile = { name, username, dob, bio, photo ->
                        viewModel.createProfile(name, username, dob, bio, photo) {}
                    },
                    onSignOut = onSignOut
                )
            } else {
                MainNeonChatShell(
                    account = account,
                    viewModel = viewModel,
                    isLightTheme = isLightTheme,
                    onToggleTheme = onToggleTheme,
                    onSignOut = onSignOut
                )
            }
        }
    }
}

@Composable
private fun MainNeonChatShell(
    account: UserAccount,
    viewModel: NeonChatViewModel,
    isLightTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeChat by viewModel.activeChat.collectAsStateWithLifecycle()
    val viewedPeer by viewModel.viewedPeerProfile.collectAsStateWithLifecycle()
    val chatsState by viewModel.chatsState.collectAsStateWithLifecycle()
    val profilesState by viewModel.publicProfilesState.collectAsStateWithLifecycle()
    val messagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val updatesState by viewModel.updatesState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val moderationAlertsState by viewModel.moderationAlertsState.collectAsStateWithLifecycle()
    val callsState by viewModel.callsState.collectAsStateWithLifecycle()
    val bannedChatNotice by viewModel.bannedChatNotice.collectAsStateWithLifecycle()
    val blockedByPeerUids by viewModel.blockedByPeerUidsState.collectAsStateWithLifecycle()
    val blockedSendAlert by viewModel.blockedSendAlert.collectAsStateWithLifecycle()
    val translationsState by viewModel.translations.collectAsStateWithLifecycle()
    val voiceTranscriptsState by viewModel.voiceTranscripts.collectAsStateWithLifecycle()
    val securityNotificationsState by viewModel.securityNotificationsState.collectAsStateWithLifecycle()
    val accountSecurityState by viewModel.accountSecurityState.collectAsStateWithLifecycle()
    val activeStoryRepliesState by viewModel.activeStoryRepliesState.collectAsStateWithLifecycle()
    val storyViewerSession by viewModel.storyViewerSession.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    var chatPrefs by remember { mutableStateOf(ChatSettingsStore.load(context)) }
    var recentMediaUris by remember { mutableStateOf(RecentMediaStore.getRecentMedia(context)) }

    LaunchedEffect(account.uid, account.name, account.username, account.email, account.photoURL) {
        AccountRegistryStore.recordAccount(
            context = context,
            summary = SavedAccountSummary(
                uid = account.uid,
                name = account.name,
                username = account.username,
                email = account.email,
                photoUrl = account.photoURL
            )
        )
    }

    val snackbarHostState = remember { SnackbarHostState() }
    var pendingMainStoryUri by remember { mutableStateOf<Uri?>(null) }
    var showMainStoryEditor by remember { mutableStateOf(false) }

    val mainStoryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingMainStoryUri = uri
            showMainStoryEditor = true
        }
    }

    LaunchedEffect(actionMessage) {
        val msg = actionMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearActionMessage()
        }
    }

    // Track online presence via Android lifecycle
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> viewModel.setOnlineStatus(true)
                Lifecycle.Event.ON_STOP -> viewModel.setOnlineStatus(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val isOwner = OwnerConstants.isOwnerEmail(account.email)
    val profiles = (profilesState as? UiState.Success)?.data ?: emptyList()
    val chats = (chatsState as? UiState.Success)?.data ?: emptyList()

    LaunchedEffect(chats, chatPrefs.keepChatsArchived) {
        viewModel.syncArchivedChatsForKeepSetting(chats, chatPrefs.keepChatsArchived)
    }

    val myContactUids = remember(chats, account.uid) {
        chats.flatMap { it.participantUids }
            .filter { it != account.uid }
            .toSet()
    }
    var showPrivacyScreen by remember { mutableStateOf(false) }
    var showAccountScreen by remember { mutableStateOf(false) }
    var showChatsSettingsScreen by remember { mutableStateOf(false) }
    val allStories = (updatesState as? UiState.Success)?.data ?: emptyList()
    val myStories = remember(allStories, account.uid) {
        allStories.filter { it.authorId == account.uid }
    }

    androidx.activity.compose.BackHandler(
        enabled = !showPrivacyScreen && !showAccountScreen && !showChatsSettingsScreen &&
            activeChat == null && viewedPeer == null && storyViewerSession == null && selectedTab != MainTab.CHATS
    ) {
        viewModel.selectTab(MainTab.CHATS)
    }

    if (viewedPeer != null) {
        PeerProfileDialog(
            peer = viewedPeer!!,
            viewerUid = account.uid,
            viewerContactUids = myContactUids,
            onDismiss = { viewModel.closeViewedPeerProfile() },
            onMessage = {
                val p = viewedPeer!!
                viewModel.closeViewedPeerProfile()
                viewModel.openChatWithProfile(account, p)
            }
        )
    }

    if (showMainStoryEditor) {
        FullScreenStoryEditorDialog(
            initialMediaUri = pendingMainStoryUri,
            isSubmitting = isSubmitting,
            onDismiss = {
                showMainStoryEditor = false
                pendingMainStoryUri = null
            },
            onPublishStory = { draft ->
                viewModel.postUpdate(
                    currentUser = account,
                    caption = draft.caption,
                    mediaUrl = draft.mediaUrl,
                    mediaType = draft.mediaType,
                    thumbnailUrl = draft.thumbnailUrl,
                    overlayText = draft.overlayText,
                    overlayFont = draft.overlayFont,
                    overlayColor = draft.overlayColor,
                    overlayBg = draft.overlayBg,
                    trimStartMs = draft.trimStartMs,
                    trimEndMs = draft.trimEndMs,
                    durationMs = draft.durationMs,
                    isMuted = draft.isMuted
                ) {
                    showMainStoryEditor = false
                    pendingMainStoryUri = null
                }
            }
        )
    }

    val currentViewerSession = storyViewerSession
    if (currentViewerSession != null) {
        val viewerStories = remember(allStories, currentViewerSession.authorId) {
            allStories
                .filter { it.authorId == currentViewerSession.authorId }
                .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
        }
        LaunchedEffect(currentViewerSession.sessionNonce, updatesState, viewerStories.isEmpty()) {
            if (updatesState is UiState.Success && viewerStories.isEmpty()) {
                viewModel.closeStoryViewer()
            }
        }
        if (viewerStories.isNotEmpty()) {
            val initialIdx = remember(currentViewerSession.sessionNonce) {
                val targetId = currentViewerSession.initialStoryId
                if (targetId != null) {
                    viewerStories.indexOfFirst { it.id == targetId }.takeIf { it >= 0 } ?: 0
                } else {
                    0
                }
            }
            key(currentViewerSession.sessionNonce) {
                FullScreenStoryViewerDialog(
                    stories = viewerStories,
                    initialIndex = initialIdx,
                    currentUser = account,
                    publicProfiles = profiles,
                    viewerContactUids = myContactUids,
                    repliesState = activeStoryRepliesState,
                    onDismiss = viewModel::closeStoryViewer,
                    onStoryChanged = { story -> viewModel.setActiveViewingStory(story.id) },
                    onMarkViewed = viewModel::markStoryViewed,
                    onReact = { story, emoji -> viewModel.reactToStory(account, story, emoji) },
                    onReply = { story, text, onDone -> viewModel.replyToStory(account, story, text, onDone) },
                    onDeleteStory = viewModel::deleteUpdate,
                    onAddAnotherStory = {
                        viewModel.closeStoryViewer()
                        mainStoryPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                        )
                    }
                )
            }
        }
    }

    val activeCalls = (callsState as? UiState.Success)?.data ?: emptyList()
    val liveCall: CallSession? = activeCalls.firstOrNull {
        (it.status == "ringing" || it.status == "active") &&
            it.peerUidFor(account.uid) !in account.blockedUids &&
            it.peerUidFor(account.uid) !in blockedByPeerUids
    }

    if (liveCall != null) {
        val peerUid = liveCall.peerUidFor(account.uid)
        val peerProfile = profiles.firstOrNull { it.uid == peerUid }
        val isWhiteCallTheme = ProfileCustomizationStore.isCallScreenWhiteTheme(context)
        FullScreenCallScreen(
            call = liveCall,
            currentUid = account.uid,
            viewerContactUids = myContactUids,
            peerProfile = peerProfile,
            isWhiteTheme = isWhiteCallTheme,
            onAnswer = { viewModel.updateCallStatus(liveCall.id, "active") },
            onEndOrDecline = {
                val endStatus = if (liveCall.status == "ringing" && liveCall.calleeUid == account.uid) "declined" else "ended"
                viewModel.updateCallStatus(liveCall.id, endStatus)
            }
        )
    }

    val currentChatSession = activeChat
    if (currentChatSession != null) {
        val liveChatThread = chats.firstOrNull { it.id == currentChatSession.chatId }
        val peerUid = liveChatThread?.peerUid(account.uid) ?: currentChatSession.peerProfile?.uid
        val livePeerProfile: PublicProfile? = profiles.firstOrNull { it.uid == peerUid } ?: currentChatSession.peerProfile

        ChatRoomScreen(
            chatId = currentChatSession.chatId,
            currentUser = account,
            existingChat = liveChatThread,
            peerProfile = livePeerProfile,
            viewerContactUids = myContactUids,
            allProfiles = profiles,
            messagesState = messagesState,
            translationsState = translationsState,
            chatPrefs = chatPrefs,
            voiceTranscriptsState = voiceTranscriptsState,
            recentMediaUris = recentMediaUris,
            callSessions = activeCalls,
            blockedByPeerUids = blockedByPeerUids,
            blockedSendAlert = blockedSendAlert,
            onDismissBlockedSendAlert = viewModel::clearBlockedSendAlert,
            onBack = { viewModel.closeChat() },
            onSendMessage = { text, type, mediaUrl, oneSeen ->
                viewModel.sendMessage(
                    chatId = currentChatSession.chatId,
                    currentUser = account,
                    peer = livePeerProfile,
                    existingChat = liveChatThread,
                    text = text,
                    type = type,
                    mediaUrl = mediaUrl,
                    oneSeen = oneSeen
                )
            },
            onSendReplyMessage = { text, type, mediaUrl, oneSeen, replyToId, replyToText, replyToSenderName ->
                viewModel.sendMessage(
                    chatId = currentChatSession.chatId,
                    currentUser = account,
                    peer = livePeerProfile,
                    existingChat = liveChatThread,
                    text = text,
                    type = type,
                    mediaUrl = mediaUrl,
                    oneSeen = oneSeen,
                    replyToMessageId = replyToId,
                    replyToText = replyToText,
                    replyToSenderName = replyToSenderName,
                )
            },
            onRecordRecentMedia = { dataUri ->
                RecentMediaStore.recordMedia(context, dataUri)
                recentMediaUris = RecentMediaStore.getRecentMedia(context)
            },
            onReactToMessage = { msg, emoji ->
                viewModel.reactToMessage(currentChatSession.chatId, msg, emoji)
            },
            onRequestVoiceTranscript = { msg ->
                viewModel.ensureVoiceTranscript(msg)
            },
            onToggleArchiveChat = { chat, archived ->
                viewModel.setChatArchived(chat.id, chat, archived)
            },
            onDeleteChatPermanently = {
                viewModel.deleteChatPermanently(currentChatSession.chatId)
            },
            onMarkRead = { msgs ->
                viewModel.markMessagesAsRead(currentChatSession.chatId, liveChatThread, msgs)
            },
            onMarkOneSeenConsumed = { msg ->
                viewModel.markOneSeenConsumed(currentChatSession.chatId, msg)
            },
            onDeleteMessagePermanently = { messageId, remaining ->
                viewModel.deleteMessagePermanently(currentChatSession.chatId, messageId, remaining)
            },
            onDeleteMessagesPermanently = { ids, remaining ->
                viewModel.deleteMessagesPermanently(currentChatSession.chatId, ids, remaining)
            },
            onToggleStarMessages = { msgs, starred ->
                viewModel.toggleMessagesStarred(currentChatSession.chatId, msgs, starred)
            },
            onPinMessage = { msg ->
                viewModel.pinChatMessage(currentChatSession.chatId, msg)
            },
            onForwardMessages = { recipient, msgs ->
                val targetChat = chats.firstOrNull { recipient.uid in it.participantUids }
                viewModel.forwardMessages(account, recipient, targetChat, msgs)
            },
            onClearAllMessages = {
                viewModel.clearAllMessages(currentChatSession.chatId)
            },
            onToggleBusyStatus = viewModel::setBusyStatus,
            onSetTranslationLang = viewModel::setTranslationLanguage,
            onToggleBlockPeer = { targetUid, block ->
                viewModel.setPeerBlocked(targetUid, block, account.blockedUids)
            },
            onUpdateMyBanner = { bannerUrl ->
                viewModel.updateProfile(
                    currentUser = account,
                    name = account.name,
                    username = account.username,
                    dob = account.dob,
                    bio = account.bio,
                    photoURL = account.photoURL,
                    bannerURL = bannerUrl
                )
            },
            onSyncGoogleProfile = { viewModel.syncProfileWithGoogle(account) },
            onTranslateVoice = viewModel::translateVoiceMessage,
            onTranslateVoiceBilingual = viewModel::translateVoiceMessagesBilingual,
            onTranslateText = viewModel::translateTextMessage,
            onClearTranslation = viewModel::clearTranslation,
            onViewPeerProfile = { peer -> viewModel.viewPeerProfile(peer) },
            onReportUser = { targetUid, targetName, targetUsername, reason ->
                viewModel.reportUser(account, targetUid, targetName, targetUsername, reason)
            },
            onStartCall = { targetPeerUid, targetPeerName ->
                viewModel.startVoiceCall(account, targetPeerUid, targetPeerName, liveChatThread, livePeerProfile)
            },
            onJoinExistingCall = { callId ->
                viewModel.updateCallStatus(callId, "active")
            }
        )
        return
    }

    if (showAccountScreen) {
        AccountSettingsScreen(
            currentUser = account,
            accountSecurityState = accountSecurityState,
            securityNotificationsState = securityNotificationsState,
            isSubmitting = isSubmitting,
            onBack = { showAccountScreen = false },
            onCheckUsername = viewModel::checkUsernameAvailable,
            onUpdateUsername = { newUsername, onDone ->
                viewModel.updateProfile(
                    currentUser = account,
                    name = account.name,
                    username = newUsername,
                    dob = account.dob,
                    bio = account.bio,
                    photoURL = account.photoURL,
                    bannerURL = account.bannerURL
                ) { res ->
                    if (res.isSuccess) onDone()
                }
            },
            onSetPasskeysEnabled = viewModel::setPasskeysEnabled,
            onChangePassword = viewModel::changePassword,
            onLogSecurityNotification = viewModel::logSecurityNotification,
            onClearAllSecurityNotifications = viewModel::clearAllSecurityNotifications,
            onSignOut = {
                showAccountScreen = false
                viewModel.setOnlineStatus(false)
                onSignOut()
            }
        )
        return
    }

    if (showChatsSettingsScreen) {
        ChatsSettingsScreen(
            chatPrefs = chatPrefs,
            onUpdatePrefs = { updatedPrefs ->
                chatPrefs = updatedPrefs
                ChatSettingsStore.save(context, updatedPrefs)
            },
            onBack = { showChatsSettingsScreen = false }
        )
        return
    }

    if (showPrivacyScreen) {
        PrivacySettingsScreen(
            currentUser = account,
            publicProfiles = profiles,
            onBack = { showPrivacyScreen = false },
            onUpdatePrivacy = { lastSeen, photo, about, receipts, feedback ->
                viewModel.updatePrivacySettings(
                    lastSeenPrivacy = lastSeen,
                    profilePhotoPrivacy = photo,
                    aboutPrivacy = about,
                    readReceiptsEnabled = receipts,
                    feedbackMessage = feedback
                )
            },
            onUnblockUser = { targetUid ->
                viewModel.setPeerBlocked(targetUid, false, account.blockedUids)
            }
        )
        return
    }

    val navContainerColor = if (isLightTheme) NavBarSurface else DarkNavBarSurface
    val navBorderColor = if (isLightTheme) NavBarBorder else DarkNavBarBorder
    val selectedNavColor = MaterialTheme.colorScheme.primary
    val navColors = if (isLightTheme) {
        NavigationBarItemDefaults.colors(
            selectedIconColor = selectedNavColor,
            selectedTextColor = selectedNavColor,
            indicatorColor = selectedNavColor.copy(alpha = 0.12f),
            unselectedIconColor = CharcoalDark.copy(alpha = 0.72f),
            unselectedTextColor = CharcoalDark.copy(alpha = 0.72f)
        )
    } else {
        NavigationBarItemDefaults.colors(
            selectedIconColor = selectedNavColor,
            selectedTextColor = selectedNavColor,
            indicatorColor = selectedNavColor.copy(alpha = 0.16f),
            unselectedIconColor = DarkMutedText,
            unselectedTextColor = DarkMutedText
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            Surface(
                color = navContainerColor,
                shadowElevation = 10.dp
            ) {
                Column {
                    HorizontalDivider(thickness = 1.dp, color = navBorderColor)
                    NavigationBar(
                        containerColor = navContainerColor,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {

                    NavigationBarItem(
                        selected = selectedTab == MainTab.CHATS,
                        onClick = { viewModel.selectTab(MainTab.CHATS) },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == MainTab.CHATS) Icons.AutoMirrored.Filled.Chat else Icons.AutoMirrored.Outlined.Chat,
                                contentDescription = "Chats"
                            )
                        },
                        label = {
                            Text(
                                "Chats",
                                fontWeight = if (selectedTab == MainTab.CHATS) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_tab_chats")
                    )

                    NavigationBarItem(
                        selected = selectedTab == MainTab.STORIES,
                        onClick = { viewModel.selectTab(MainTab.STORIES) },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == MainTab.STORIES) Icons.Filled.DynamicFeed else Icons.Outlined.DynamicFeed,
                                contentDescription = "Stories"
                            )
                        },
                        label = {
                            Text(
                                "Stories",
                                fontWeight = if (selectedTab == MainTab.STORIES) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_tab_stories")
                    )

                    // Admin-only Moderation tab (ayazbugti100@gmail.com) vs Calls tab for regular users
                    if (isOwner) {
                        NavigationBarItem(
                            selected = selectedTab == MainTab.MODERATION,
                            onClick = { viewModel.selectTab(MainTab.MODERATION) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == MainTab.MODERATION) Icons.Filled.Shield else Icons.Outlined.Shield,
                                    contentDescription = "Moderation"
                                )
                            },
                            label = {
                                Text(
                                    "Moderation",
                                    fontWeight = if (selectedTab == MainTab.MODERATION) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = navColors,
                            modifier = Modifier.testTag("nav_tab_moderation")
                        )
                    } else {
                        NavigationBarItem(
                            selected = selectedTab == MainTab.CALLS,
                            onClick = { viewModel.selectTab(MainTab.CALLS) },
                            icon = {
                                Icon(
                                    imageVector = if (selectedTab == MainTab.CALLS) Icons.Filled.Call else Icons.Outlined.Call,
                                    contentDescription = "Calls"
                                )
                            },
                            label = {
                                Text(
                                    "Calls",
                                    fontWeight = if (selectedTab == MainTab.CALLS) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = navColors,
                            modifier = Modifier.testTag("nav_tab_calls")
                        )
                    }

                    NavigationBarItem(
                        selected = selectedTab == MainTab.PROFILE,
                        onClick = { viewModel.selectTab(MainTab.PROFILE) },
                        icon = {
                            Icon(
                                imageVector = if (selectedTab == MainTab.PROFILE) Icons.Filled.Person else Icons.Outlined.Person,
                                contentDescription = "Profile"
                            )
                        },
                        label = {
                            Text(
                                "Profile",
                                fontWeight = if (selectedTab == MainTab.PROFILE) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = navColors,
                        modifier = Modifier.testTag("nav_tab_profile")
                    )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding()
        ) {
            when (selectedTab) {
                MainTab.CHATS -> ChatsTabScreen(
                    currentUser = account,
                    chatsState = chatsState,
                    profilesState = profilesState,
                    viewerContactUids = myContactUids,
                    bannedChatNotice = bannedChatNotice,
                    onDismissBanNotice = viewModel::clearBannedChatNotice,
                    onOpenChat = { chat, peer -> viewModel.openExistingChat(account, chat, peer) },
                    onStartNewChat = { peer -> viewModel.openChatWithProfile(account, peer) },
                    onAddChatByUsername = { username, onErr, onSuccess ->
                        viewModel.findAndOpenChatByUsername(account, username, onErr, onSuccess)
                    },
                    onQuickPhotoPost = { imageUrl ->
                        viewModel.postUpdate(account, "Shared a photo", imageUrl) {
                            viewModel.selectTab(MainTab.STORIES)
                        }
                    },
                    onRecordRecentMedia = { dataUri ->
                        RecentMediaStore.recordMedia(context, dataUri)
                        recentMediaUris = RecentMediaStore.getRecentMedia(context)
                    },
                    onToggleArchiveChat = { chat, archived ->
                        viewModel.setChatArchived(chat.id, chat, archived)
                    },
                    onDeleteChatPermanently = { chat ->
                        viewModel.deleteChatPermanently(chat.id)
                    },
                    onNavigateToProfile = { viewModel.selectTab(MainTab.PROFILE) },
                    onSignOut = {
                        viewModel.setOnlineStatus(false)
                        onSignOut()
                    }
                )
                MainTab.STORIES -> UpdatesTabScreen(
                    currentUser = account,
                    updatesState = updatesState,
                    publicProfiles = profiles,
                    viewerContactUids = myContactUids,
                    isSubmitting = isSubmitting,
                    onPublishStory = { draft, onDone ->
                        viewModel.postUpdate(
                            currentUser = account,
                            caption = draft.caption,
                            mediaUrl = draft.mediaUrl,
                            mediaType = draft.mediaType,
                            thumbnailUrl = draft.thumbnailUrl,
                            overlayText = draft.overlayText,
                            overlayFont = draft.overlayFont,
                            overlayColor = draft.overlayColor,
                            overlayBg = draft.overlayBg,
                            trimStartMs = draft.trimStartMs,
                            trimEndMs = draft.trimEndMs,
                            durationMs = draft.durationMs,
                            isMuted = draft.isMuted,
                            onSuccess = onDone
                        )
                    },
                    onOpenStoryViewer = viewModel::openStoryViewer,
                    onDeleteUpdate = { updateId -> viewModel.deleteUpdate(updateId) }
                )
                MainTab.CALLS -> {
                    if (!isOwner) {
                        CallsTabScreen(
                            currentUser = account,
                            callsState = callsState,
                            publicProfiles = profiles,
                            viewerContactUids = myContactUids,
                            onStartCall = { targetPeerUid, targetPeerName ->
                                val peerThread = chats.firstOrNull { targetPeerUid in it.participantUids }
                                val peerProf = profiles.firstOrNull { it.uid == targetPeerUid }
                                viewModel.startVoiceCall(account, targetPeerUid, targetPeerName, peerThread, peerProf)
                            }
                        )
                    } else {
                        viewModel.selectTab(MainTab.MODERATION)
                    }
                }
                MainTab.MODERATION -> {
                    if (isOwner) {
                        ModerationTabScreen(
                            adminUsersState = adminUsersState,
                            alertsState = moderationAlertsState,
                            onBanUser = { target, banned, reason ->
                                viewModel.setUserBanned(target, banned, reason)
                            },
                            onVerifyUser = { target, verified ->
                                viewModel.setUserVerified(target, verified)
                            },
                            onResolveAlert = { alertId, status ->
                                viewModel.resolveAlert(alertId, status)
                            },
                            onCloseToChats = { viewModel.selectTab(MainTab.CHATS) }
                        )
                    } else {
                        viewModel.selectTab(MainTab.CALLS)
                    }
                }
                MainTab.PROFILE -> ProfileTabScreen(
                    currentUser = account,
                    myStories = myStories,
                    isLightTheme = isLightTheme,
                    onToggleTheme = onToggleTheme,
                    isSubmitting = isSubmitting,
                    onOpenAccount = { showAccountScreen = true },
                    onOpenChatsSettings = { showChatsSettingsScreen = true },
                    onOpenPrivacy = { showPrivacyScreen = true },
                    onBackToChats = { viewModel.selectTab(MainTab.CHATS) },
                    onSearchChats = { viewModel.selectTab(MainTab.CHATS) },
                    onCheckUsername = viewModel::checkUsernameAvailable,
                    onUpdateProfile = { name, username, dob, bio, photoUrl, bannerUrl, onDone ->
                        viewModel.updateProfile(
                            currentUser = account,
                            name = name,
                            username = username,
                            dob = dob,
                            bio = bio,
                            photoURL = photoUrl,
                            bannerURL = bannerUrl
                        ) { res ->
                            if (res.isSuccess) onDone()
                        }
                    },
                    onPublishStory = { draft, onDone ->
                        viewModel.postUpdate(
                            currentUser = account,
                            caption = draft.caption,
                            mediaUrl = draft.mediaUrl,
                            mediaType = draft.mediaType,
                            thumbnailUrl = draft.thumbnailUrl,
                            overlayText = draft.overlayText,
                            overlayFont = draft.overlayFont,
                            overlayColor = draft.overlayColor,
                            overlayBg = draft.overlayBg,
                            trimStartMs = draft.trimStartMs,
                            trimEndMs = draft.trimEndMs,
                            durationMs = draft.durationMs,
                            isMuted = draft.isMuted,
                            onSuccess = onDone
                        )
                    },
                    onViewMyStory = { story ->
                        viewModel.openStoryViewer(account.uid, story.id)
                    },
                    onSignOut = {
                        viewModel.setOnlineStatus(false)
                        onSignOut()
                    }
                )
            }
        }
    }
}
