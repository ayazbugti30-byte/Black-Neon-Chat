package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import android.content.Context
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Forward
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LooksOne
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Unarchive
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.unit.sp
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import android.widget.Toast
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.CallSession
import com.example.data.ChatMessage
import com.example.data.ChatSecurityHelper
import com.example.data.ChatThread
import com.example.data.PrivacyPolicyHelper
import com.example.data.PublicProfile
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.decodeAudioDataUriToTempFile
import com.example.data.encodeAudioFileToDataUri
import com.example.data.encodeImageUriToDataUri
import com.example.data.saveImageDataUriToDevice
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.abs
import kotlin.math.roundToInt
import com.example.ui.components.AnimatedNeonBrandTitle
import com.example.ui.components.AppDataImage
import com.example.ui.components.BannerVisual
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.WhatsAppDoodleBackground
import com.example.ui.components.formatTimestampShort
import com.example.ui.theme.BanRed
import com.example.ui.theme.ChatPreferences
import com.example.ui.theme.ChatReactionCatalog
import com.example.ui.theme.LocalIsLightTheme
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedBlue

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ChatsTabScreen(
    currentUser: UserAccount,
    chatsState: UiState<List<ChatThread>>,
    profilesState: UiState<List<PublicProfile>>,
    viewerContactUids: Set<String> = emptySet(),
    bannedChatNotice: String?,
    onDismissBanNotice: () -> Unit,
    onOpenChat: (ChatThread, PublicProfile?) -> Unit,
    onStartNewChat: (PublicProfile) -> Unit,
    onAddChatByUsername: (username: String, onError: (String) -> Unit, onSuccess: () -> Unit) -> Unit,
    onQuickPhotoPost: (String) -> Unit,
    onRecordRecentMedia: (String) -> Unit = {},
    onToggleArchiveChat: (ChatThread, Boolean) -> Unit = { _, _ -> },
    onDeleteChatPermanently: (ChatThread) -> Unit = {},
    onNavigateToProfile: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var searchQuery by remember { mutableStateOf("") }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showNewChatSheet by remember { mutableStateOf(false) }
    var showAddUsernameDialog by remember { mutableStateOf(false) }
    var showArchivedFolder by remember { mutableStateOf(false) }
    var archiveActionChat by remember { mutableStateOf<ChatThread?>(null) }
    var deleteChatConfirmTarget by remember { mutableStateOf<ChatThread?>(null) }

    BackHandler(enabled = showArchivedFolder) {
        showArchivedFolder = false
    }

    val quickCameraPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodeImageUriToDataUri(context, uri, maxDimension = 600)?.let { encoded ->
                onRecordRecentMedia(encoded)
                onQuickPhotoPost(encoded)
            }
        }
    }

    val profiles = (profilesState as? UiState.Success)?.data ?: emptyList()
    val profileByUid = remember(profiles) { profiles.associateBy { it.uid } }

    if (!bannedChatNotice.isNullOrBlank()) {
        AlertDialog(
            onDismissRequest = onDismissBanNotice,
            containerColor = colors.surface,
            icon = {
                Icon(
                    imageVector = Icons.Filled.ReportProblem,
                    contentDescription = "Blocked",
                    tint = BanRed
                )
            },
            title = {
                Text(
                    text = "Chat Blocked • Banned Check",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = com.example.data.OwnerConstants.sanitizeBanNotice(bannedChatNotice),
                    color = colors.onSurface,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = onDismissBanNotice,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                    modifier = Modifier.testTag("ban_notice_ok_button")
                ) {
                    Text("OK")
                }
            }
        )
    }

    if (showAddUsernameDialog) {
        AddUserByUsernameDialog(
            onDismiss = { showAddUsernameDialog = false },
            onOpenDirectory = {
                showAddUsernameDialog = false
                showNewChatSheet = true
            },
            onSubmitUsername = { rawUsername, onErr, onDone ->
                onAddChatByUsername(rawUsername, onErr) {
                    showAddUsernameDialog = false
                    onDone()
                }
            }
        )
    }

    if (showNewChatSheet) {
        ModalBottomSheet(
            onDismissRequest = { showNewChatSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surface
        ) {
            NewChatUserDirectory(
                currentUid = currentUser.uid,
                viewerContactUids = viewerContactUids,
                profiles = profiles.filter { it.uid != currentUser.uid },
                onSelectUser = { peer ->
                    showNewChatSheet = false
                    onStartNewChat(peer)
                }
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val targetChatForArchive = archiveActionChat
            if (targetChatForArchive != null) {
                val isCurrentlyArchived = targetChatForArchive.isArchivedFor(currentUser.uid)
                val targetName = profileByUid[targetChatForArchive.peerUid(currentUser.uid)]?.name
                    ?: targetChatForArchive.peerName(currentUser.uid)
                AlertDialog(
                    onDismissRequest = { archiveActionChat = null },
                    containerColor = colors.surface,
                    title = { Text(targetName, color = colors.onSurface, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    archiveActionChat = null
                                    onOpenChat(targetChatForArchive, profileByUid[targetChatForArchive.peerUid(currentUser.uid)])
                                },
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Open Chat")
                            }
                            Button(
                                onClick = {
                                    archiveActionChat = null
                                    onToggleArchiveChat(targetChatForArchive, !isCurrentlyArchived)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("confirm_toggle_archive_button")
                            ) {
                                Icon(
                                    imageVector = if (isCurrentlyArchived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(if (isCurrentlyArchived) "Unarchive Chat" else "Archive Chat")
                            }
                            Button(
                                onClick = {
                                    archiveActionChat = null
                                    deleteChatConfirmTarget = targetChatForArchive
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("longpress_delete_chat_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteForever,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Delete Chat Permanently")
                            }
                        }
                    },
                    confirmButton = {},
                    dismissButton = {
                        OutlinedButton(
                            onClick = { archiveActionChat = null },
                            border = BorderStroke(1.dp, colors.outlineVariant)
                        ) {
                            Text("Cancel", color = colors.onSurface)
                        }
                    }
                )
            }

            val pendingDeleteChat = deleteChatConfirmTarget
            if (pendingDeleteChat != null) {
                val targetName = profileByUid[pendingDeleteChat.peerUid(currentUser.uid)]?.name
                    ?: pendingDeleteChat.peerName(currentUser.uid)
                AlertDialog(
                    onDismissRequest = { deleteChatConfirmTarget = null },
                    containerColor = colors.surface,
                    icon = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = BanRed) },
                    title = { Text("Delete Chat with $targetName?", color = colors.onSurface, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            text = "This will permanently delete the chat and all synced messages across devices. Any active block state will remain intact.",
                            color = colors.onSurface
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                deleteChatConfirmTarget = null
                                onDeleteChatPermanently(pendingDeleteChat)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                            modifier = Modifier.testTag("confirm_delete_chat_list_button")
                        ) {
                            Text("Delete Chat")
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { deleteChatConfirmTarget = null },
                            border = BorderStroke(1.dp, colors.outlineVariant)
                        ) {
                            Text("Cancel", color = colors.onSurface)
                        }
                    }
                )
            }

            // Top Title Header with crisp high-contrast icons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = if (showArchivedFolder) 8.dp else 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (showArchivedFolder) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showArchivedFolder = false },
                            modifier = Modifier.testTag("archived_folder_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to Chats",
                                tint = colors.onSurface
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Archived",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface
                        )
                    }
                } else {
                    AnimatedNeonBrandTitle(
                        text = "Neon Chat",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.testTag("chats_brand_title")
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = {
                            quickCameraPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("chats_camera_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CameraAlt,
                            contentDescription = "Share photo update",
                            tint = colors.onSurface
                        )
                    }
                    Box {
                        IconButton(
                            onClick = { showOverflowMenu = true },
                            modifier = Modifier.testTag("chats_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "More options",
                                tint = colors.onSurface
                            )
                        }
                        DropdownMenu(
                            expanded = showOverflowMenu,
                            onDismissRequest = { showOverflowMenu = false },
                            containerColor = colors.surface
                        ) {
                            DropdownMenuItem(
                                text = { Text("Add User by @username", color = colors.onSurface) },
                                onClick = {
                                    showOverflowMenu = false
                                    showAddUsernameDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Browse Users", color = colors.onSurface) },
                                onClick = {
                                    showOverflowMenu = false
                                    showNewChatSheet = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Profile & Settings", color = colors.onSurface) },
                                onClick = {
                                    showOverflowMenu = false
                                    onNavigateToProfile()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Sign Out", color = BanRed) },
                                onClick = {
                                    showOverflowMenu = false
                                    onSignOut()
                                }
                            )
                        }
                    }
                }
            }

            // Rounded Pill Search Bar
            TextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Search chats or @username...",
                        color = colors.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = colors.onSurfaceVariant
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = colors.onSurface)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(28.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = colors.surfaceVariant,
                    unfocusedContainerColor = colors.surfaceVariant,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = colors.primary,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .testTag("chats_search_input")
            )

            Spacer(Modifier.height(6.dp))

            when (chatsState) {
                is UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = colors.primary)
                    }
                }
                is UiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(chatsState.message, color = BanRed, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                is UiState.Success -> {
                    val q = searchQuery.trim().lowercase()
                    val filteredChats = chatsState.data.filter { chat ->
                        val peerUid = chat.peerUid(currentUser.uid)
                        val livePeer = profileByUid[peerUid]
                        val name = (livePeer?.name ?: chat.peerName(currentUser.uid)).lowercase()
                        val uname = (livePeer?.username ?: chat.peerUsername(currentUser.uid)).lowercase()
                        q.isEmpty() || name.contains(q) || uname.contains(q) || chat.lastMessage.lowercase().contains(q)
                    }
                    val archivedChats = filteredChats.filter { it.isArchivedFor(currentUser.uid) }
                    val activeChats = filteredChats.filter { !it.isArchivedFor(currentUser.uid) }
                    val visibleChats = if (showArchivedFolder) archivedChats else activeChats

                    if (visibleChats.isEmpty() && (showArchivedFolder || archivedChats.isEmpty())) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = if (showArchivedFolder) Icons.Filled.Archive else Icons.Filled.ChatBubbleOutline,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = when {
                                    showArchivedFolder -> "No archived chats"
                                    q.isEmpty() -> "No conversations yet"
                                    else -> "No matching chats"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.onSurface
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (showArchivedFolder) {
                                    "Long-press any chat to archive or unarchive it."
                                } else {
                                    "Tap + to message anyone on नियोन चैट."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                            if (!showArchivedFolder) {
                                Spacer(Modifier.height(18.dp))
                                Button(
                                    onClick = { showAddUsernameDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.testTag("empty_start_chat_button")
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Start a Chat")
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            if (!showArchivedFolder && archivedChats.isNotEmpty()) {
                                item(key = "archived_folder_header") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showArchivedFolder = true }
                                            .padding(horizontal = 20.dp, vertical = 14.dp)
                                            .testTag("chats_archived_folder_row"),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(colors.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Archive,
                                                contentDescription = "Archived chats",
                                                tint = colors.primary,
                                                modifier = Modifier.size(21.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(16.dp))
                                        Text(
                                            text = "Archived",
                                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = colors.primary.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = archivedChats.size.toString(),
                                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                color = colors.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    HorizontalDivider(
                                        color = colors.outlineVariant,
                                        modifier = Modifier.padding(start = 80.dp, end = 16.dp)
                                    )
                                }
                            }
                            items(visibleChats, key = { it.id }) { chat ->
                                val peerUid = chat.peerUid(currentUser.uid)
                                val livePeer = profileByUid[peerUid]
                                ChatListRow(
                                    myUid = currentUser.uid,
                                    viewerContactUids = viewerContactUids,
                                    myReadReceiptsEnabled = currentUser.readReceiptsEnabled,
                                    chat = chat,
                                    livePeer = livePeer,
                                    onClick = { onOpenChat(chat, livePeer) },
                                    onLongClick = { archiveActionChat = chat }
                                )
                                HorizontalDivider(
                                    color = colors.outlineVariant,
                                    modifier = Modifier.padding(start = 84.dp, end = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // High-contrast '+' Floating Action Button -> opens @username popup
        FloatingActionButton(
            onClick = { showAddUsernameDialog = true },
            containerColor = colors.primary,
            contentColor = colors.onPrimary,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("new_chat_fab")
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = "New Chat"
            )
        }
    }
}

@Composable
private fun AddUserByUsernameDialog(
    onDismiss: () -> Unit,
    onOpenDirectory: () -> Unit,
    onSubmitUsername: (username: String, onError: (String) -> Unit, onSuccess: () -> Unit) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var usernameInput by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isLookingUp by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Start a Chat",
                color = colors.onSurface,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Enter a @username to check status and open a chat.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                OutlinedTextField(
                    value = usernameInput,
                    onValueChange = {
                        usernameInput = it.lowercase().replace(" ", "")
                        errorMsg = null
                    },
                    label = { Text("Username") },
                    placeholder = { Text("@username") },
                    singleLine = true,
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { msg ->
                        { Text(msg, color = BanRed) }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outlineVariant,
                        focusedLabelColor = colors.primary,
                        cursorColor = colors.primary,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_user_username_input")
                )
                OutlinedButton(
                    onClick = onOpenDirectory,
                    border = BorderStroke(1.dp, colors.primary),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Browse User Directory")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleaned = usernameInput.trim()
                    if (cleaned.isBlank()) {
                        errorMsg = "Please enter a username"
                        return@Button
                    }
                    isLookingUp = true
                    onSubmitUsername(
                        cleaned,
                        { err ->
                            isLookingUp = false
                            errorMsg = err
                        },
                        {
                            isLookingUp = false
                        }
                    )
                },
                enabled = !isLookingUp && usernameInput.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                modifier = Modifier.testTag("add_user_submit_button")
            ) {
                if (isLookingUp) {
                    CircularProgressIndicator(Modifier.size(16.dp), colors.onPrimary, strokeWidth = 2.dp)
                } else {
                    Text("Start Chat")
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Text("Cancel", color = colors.onSurface)
            }
        }
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatListRow(
    myUid: String,
    viewerContactUids: Set<String>,
    myReadReceiptsEnabled: Boolean,
    chat: ChatThread,
    livePeer: PublicProfile?,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    val name = livePeer?.name ?: chat.peerName(myUid)
    val photo = PrivacyPolicyHelper.visiblePhotoUrl(
        peer = livePeer,
        fallbackPhotoUrl = chat.peerPhoto(myUid),
        viewerUid = myUid,
        viewerContactUids = viewerContactUids
    )
    val isVerified = livePeer?.hasVerifiedBadge ?: chat.isPeerVerified(myUid)
    val canSeeOnline = PrivacyPolicyHelper.canSeeLastSeenOrOnline(livePeer, myUid, viewerContactUids)
    val isOnline = canSeeOnline && (livePeer?.isOnline == true)
    val showReadReceipts = myReadReceiptsEnabled && (livePeer?.readReceiptsEnabled != false)
    val sentByMe = chat.lastMessageSenderId == myUid

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("chat_row_${chat.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserAvatar(
            name = name,
            photoUrl = photo,
            size = 54.dp,
            isOnline = isOnline,
            showOnlineDot = canSeeOnline
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isVerified) {
                        Spacer(Modifier.width(4.dp))
                        VerifiedBadgeIcon(size = 16.dp)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatTimestampShort(chat.updatedAt),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (sentByMe && chat.lastMessage.isNotBlank()) {
                    val isReadTick = showReadReceipts && chat.lastMessageRead
                    Icon(
                        imageVector = if (isReadTick) Icons.Filled.DoneAll else Icons.Filled.Done,
                        contentDescription = if (isReadTick) "Read" else "Sent",
                        tint = if (isReadTick) VerifiedBlue else colors.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                }
                Text(
                    text = when {
                        chat.lastMessage.isNotBlank() -> chat.lastMessage
                        chat.lastMessageType == "image" -> "Photo"
                        chat.lastMessageType == "audio" -> "Voice message"
                        chat.lastMessageType == "call" -> "Voice call"
                        else -> "Tap to say hello"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun NewChatUserDirectory(
    currentUid: String,
    viewerContactUids: Set<String>,
    profiles: List<PublicProfile>,
    onSelectUser: (PublicProfile) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var query by remember { mutableStateOf("") }
    val q = query.trim().lowercase()
    val filtered = remember(profiles, q) {
        profiles.filter {
            it.uid != currentUid && (q.isEmpty() || it.name.lowercase().contains(q) || it.username.lowercase().contains(q))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
    ) {
        Text(
            text = "Start New Chat",
            style = MaterialTheme.typography.titleLarge,
            color = colors.onSurface
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search name or @username...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = colors.onSurfaceVariant) },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outlineVariant,
                cursorColor = colors.primary,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("new_chat_search_input")
        )
        Spacer(Modifier.height(12.dp))

        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No users found",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filtered, key = { it.uid }) { user ->
                    val visiblePhoto = PrivacyPolicyHelper.visiblePhotoUrl(user, user.photoURL, currentUid, viewerContactUids)
                    val canSeeOnline = PrivacyPolicyHelper.canSeeLastSeenOrOnline(user, currentUid, viewerContactUids)
                    val canSeeAbout = PrivacyPolicyHelper.canSeeAbout(user, currentUid, viewerContactUids)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectUser(user) }
                            .padding(10.dp)
                            .testTag("directory_user_${user.uid}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatar(
                            name = user.name,
                            photoUrl = visiblePhoto,
                            size = 46.dp,
                            isOnline = canSeeOnline && user.isOnline,
                            showOnlineDot = canSeeOnline
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = user.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                if (user.hasVerifiedBadge) {
                                    Spacer(Modifier.width(4.dp))
                                    VerifiedBadgeIcon(size = 16.dp)
                                }
                            }
                            Text(
                                text = if (canSeeAbout) "@${user.username}" else "Private profile",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatRoomScreen(
    chatId: String,
    currentUser: UserAccount,
    existingChat: ChatThread?,
    peerProfile: PublicProfile?,
    viewerContactUids: Set<String> = emptySet(),
    allProfiles: List<PublicProfile> = emptyList(),
    messagesState: UiState<List<ChatMessage>>,
    translationsState: Map<String, UiState<String>>,
    chatPrefs: ChatPreferences = ChatPreferences(),
    voiceTranscriptsState: Map<String, UiState<String>> = emptyMap(),
    recentMediaUris: List<String> = emptyList(),
    callSessions: List<CallSession> = emptyList(),
    blockedByPeerUids: Set<String> = emptySet(),
    blockedSendAlert: String? = null,
    onDismissBlockedSendAlert: () -> Unit = {},
    onBack: () -> Unit,
    onSendMessage: (text: String, type: String, mediaUrl: String?, oneSeen: Boolean) -> Unit,
    onSendReplyMessage: (
        text: String,
        type: String,
        mediaUrl: String?,
        oneSeen: Boolean,
        replyToMessageId: String,
        replyToText: String,
        replyToSenderName: String,
    ) -> Unit = { t, ty, m, o, _, _, _ -> onSendMessage(t, ty, m, o) },
    onRecordRecentMedia: (String) -> Unit = {},
    onReactToMessage: (ChatMessage, String) -> Unit = { _, _ -> },
    onRequestVoiceTranscript: (ChatMessage) -> Unit = {},
    onToggleArchiveChat: (ChatThread, Boolean) -> Unit = { _, _ -> },
    onDeleteChatPermanently: () -> Unit = {},
    onMarkRead: (List<ChatMessage>) -> Unit,
    onMarkOneSeenConsumed: (ChatMessage) -> Unit,
    onDeleteMessagePermanently: (messageId: String, remainingMessages: List<ChatMessage>) -> Unit,
    onDeleteMessagesPermanently: (messageIds: List<String>, remainingMessages: List<ChatMessage>) -> Unit = { ids, remaining ->
        ids.forEach { onDeleteMessagePermanently(it, remaining) }
    },
    onToggleStarMessages: (messages: List<ChatMessage>, starred: Boolean) -> Unit = { _, _ -> },
    onPinMessage: (ChatMessage?) -> Unit = {},
    onForwardMessages: (targetPeer: PublicProfile, messages: List<ChatMessage>) -> Unit = { _, _ -> },
    onClearAllMessages: () -> Unit,
    onToggleBusyStatus: (Boolean) -> Unit,
    onSetTranslationLang: (String) -> Unit,
    onToggleBlockPeer: (targetUid: String, block: Boolean) -> Unit,
    onUpdateMyBanner: (bannerUrl: String) -> Unit,
    onSyncGoogleProfile: () -> Unit,
    onTranslateVoice: (ChatMessage, targetLanguage: String) -> Unit,
    onTranslateVoiceBilingual: (List<ChatMessage>) -> Unit = { list ->
        list.firstOrNull()?.let { onTranslateVoice(it, "Urdu") }
    },
    onTranslateText: (ChatMessage, targetLanguage: String) -> Unit,
    onClearTranslation: (messageId: String) -> Unit,
    onViewPeerProfile: (PublicProfile) -> Unit,
    onReportUser: (targetUid: String, targetName: String, targetUsername: String, reason: String) -> Unit,
    onStartCall: (peerUid: String, peerName: String) -> Unit,
    onJoinExistingCall: (callId: String) -> Unit = {},
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val clipboard = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    var draft by remember { mutableStateOf("") }
    var isOneSeenMode by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showClipMenu by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var showBannerDialog by remember { mutableStateOf(false) }
    var showTranslationDialog by remember { mutableStateOf(false) }
    var showClearConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteChatConfirmDialog by remember { mutableStateOf(false) }
    var showBlockDialog by remember { mutableStateOf(false) }
    var selectedMessageForPopup by remember { mutableStateOf<ChatMessage?>(null) }
    var activeOneSeenPopup by remember { mutableStateOf<ChatMessage?>(null) }
    var showOneSeenPopupNotice by remember { mutableStateOf(false) }
    var reportReason by remember { mutableStateOf("Spam or abusive behavior") }
    var voiceNotice by remember { mutableStateOf<String?>(null) }
    var localBlockedPopupNotice by remember(chatId) { mutableStateOf<String?>(null) }

    // Multi-message selection, toolbar, and action dialog states
    var selectedMessageIds by remember(chatId) { mutableStateOf<Set<String>>(emptySet()) }
    var showSelectionOverflowMenu by remember { mutableStateOf(false) }
    var showDeleteSelectedDialog by remember { mutableStateOf(false) }
    var showSecurityCodeDialog by remember { mutableStateOf(false) }
    var showForwardDialog by remember { mutableStateOf(false) }
    var voiceTranslatePopupMsgId by remember { mutableStateOf<String?>(null) }
    var replyingToMessage by remember(chatId) { mutableStateOf<ChatMessage?>(null) }

    LaunchedEffect(showOneSeenPopupNotice) {
        if (showOneSeenPopupNotice) {
            delay(2200L)
            showOneSeenPopupNotice = false
        }
    }

    var isRecording by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableIntStateOf(0) }
    var mediaRecorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var recordingFile by remember { mutableStateOf<File?>(null) }

    val peerUid = existingChat?.peerUid(currentUser.uid) ?: peerProfile?.uid ?: ""
    val peerName = peerProfile?.name ?: existingChat?.peerName(currentUser.uid) ?: "Chat"
    val rawPeerUsername = peerProfile?.username ?: existingChat?.peerUsername(currentUser.uid) ?: ""
    val canSeePeerAbout = PrivacyPolicyHelper.canSeeAbout(peerProfile, currentUser.uid, viewerContactUids)
    val canSeePeerOnline = PrivacyPolicyHelper.canSeeLastSeenOrOnline(peerProfile, currentUser.uid, viewerContactUids)
    val peerUsername = if (canSeePeerAbout) rawPeerUsername else ""
    val peerPhoto = PrivacyPolicyHelper.visiblePhotoUrl(
        peer = peerProfile,
        fallbackPhotoUrl = existingChat?.peerPhoto(currentUser.uid) ?: "",
        viewerUid = currentUser.uid,
        viewerContactUids = viewerContactUids
    )
    val peerBanner = PrivacyPolicyHelper.visibleBannerUrl(
        peer = peerProfile,
        viewerUid = currentUser.uid,
        viewerContactUids = viewerContactUids
    )
    val isPeerVerified = peerProfile?.hasVerifiedBadge ?: existingChat?.isPeerVerified(currentUser.uid) ?: false
    val isPeerOnline = canSeePeerOnline && (peerProfile?.isOnline == true)
    val isPeerBusy = canSeePeerOnline && (peerProfile?.isBusy == true)
    val isPeerOwner = peerProfile?.isOwnerAccount ?: false
    val isPeerBlocked = peerUid.isNotBlank() && peerUid in currentUser.blockedUids
    val isBlockedByPeer = peerUid.isNotBlank() && (
        peerUid in blockedByPeerUids || (existingChat != null && existingChat.isBlockedByPeer(currentUser.uid))
    )

    // Auto-clear blocked send popup immediately upon unblock and close if chat was permanently deleted
    LaunchedEffect(isBlockedByPeer) {
        if (!isBlockedByPeer) {
            localBlockedPopupNotice = null
            onDismissBlockedSendAlert()
        }
    }
    var hadExistingChat by remember(chatId) { mutableStateOf(existingChat != null) }
    LaunchedEffect(existingChat) {
        if (existingChat != null) {
            hadExistingChat = true
        } else if (hadExistingChat) {
            onBack()
        }
    }

    fun triggerBlockedByPeerPopup() {
        localBlockedPopupNotice = "You have been blocked by $peerName. Messages and calls cannot be delivered."
    }

    fun stopAndCleanupRecorder(sendAudio: Boolean) {
        val rec = mediaRecorder
        val file = recordingFile
        val elapsed = recordingSeconds.coerceAtLeast(1)
        mediaRecorder = null
        isRecording = false
        recordingSeconds = 0
        if (rec != null) {
            try {
                rec.stop()
            } catch (_: Exception) {
                if (sendAudio) {
                    voiceNotice = "Recording too short or unavailable on this device."
                }
            } finally {
                try {
                    rec.release()
                } catch (_: Exception) {
                }
            }
        }
        if (sendAudio && file != null && file.exists()) {
            if (isBlockedByPeer) {
                triggerBlockedByPeerPopup()
            } else {
                val encoded = encodeAudioFileToDataUri(file)
                if (encoded != null) {
                    val replyTarget = replyingToMessage
                    onSendReplyMessage(
                        "Voice message (${elapsed}s)",
                        "audio",
                        encoded,
                        isOneSeenMode,
                        replyTarget?.id ?: "",
                        replyTarget?.let { m -> if (m.type == "audio") "Voice message" else m.text.ifBlank { "Message" } } ?: "",
                        replyTarget?.let { m -> if (m.senderId == currentUser.uid) currentUser.name else peerName } ?: "",
                    )
                    replyingToMessage = null
                    if (isOneSeenMode) isOneSeenMode = false
                } else {
                    voiceNotice = "Voice clip could not be encoded."
                }
            }
        }
        try {
            file?.delete()
        } catch (_: Exception) {
        }
        recordingFile = null
    }

    fun startVoiceRecording() {
        if (isPeerBlocked) {
            voiceNotice = "Unblock @$peerUsername from the ⋮ menu to send voice messages."
            return
        }
        if (isBlockedByPeer) {
            triggerBlockedByPeerPopup()
            return
        }
        voiceNotice = null
        try {
            val outFile = File.createTempFile("neon_rec_", ".m4a", context.cacheDir)
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.setAudioSource(MediaRecorder.AudioSource.MIC)
            rec.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            rec.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            rec.setAudioSamplingRate(16000)
            rec.setAudioEncodingBitRate(24000)
            rec.setMaxDuration(25_000)
            rec.setOutputFile(outFile.absolutePath)
            rec.prepare()
            rec.start()
            recordingFile = outFile
            mediaRecorder = rec
            recordingSeconds = 0
            isRecording = true
        } catch (e: Exception) {
            voiceNotice = "Microphone unavailable: ${e.localizedMessage ?: "error"}"
            stopAndCleanupRecorder(sendAudio = false)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaRecorder?.release()
            } catch (_: Exception) {
            }
            mediaRecorder = null
        }
    }

    LaunchedEffect(isRecording) {
        while (isRecording) {
            delay(1000L)
            recordingSeconds += 1
            if (recordingSeconds >= 25) {
                stopAndCleanupRecorder(sendAudio = true)
            }
        }
    }

    val audioPermissionForRecord = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            startVoiceRecording()
        } else {
            voiceNotice = "Microphone permission is required for voice messages."
        }
    }

    var pendingJoinCallId by remember { mutableStateOf<String?>(null) }

    val audioPermissionForCall = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val joinTarget = pendingJoinCallId
        pendingJoinCallId = null
        if (granted) {
            if (isBlockedByPeer) {
                triggerBlockedByPeerPopup()
            } else if (!joinTarget.isNullOrBlank()) {
                onJoinExistingCall(joinTarget)
            } else if (peerUid.isNotBlank() && !isPeerBlocked) {
                onStartCall(peerUid, peerName)
            }
        } else {
            voiceNotice = "Microphone permission is required for voice calls."
        }
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && !isPeerBlocked) {
            if (isBlockedByPeer) {
                triggerBlockedByPeerPopup()
            } else {
                encodeImageUriToDataUri(context, uri, maxDimension = 600)?.let { encoded ->
                    onRecordRecentMedia(encoded)
                    onSendMessage(draft.ifBlank { "Photo" }, "image", encoded, isOneSeenMode)
                    draft = ""
                    if (isOneSeenMode) isOneSeenMode = false
                }
            }
        }
    }

    val myBannerPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodeImageUriToDataUri(context, uri, maxDimension = 720)?.let { encoded ->
                onUpdateMyBanner(encoded)
            }
        }
    }

    val messages = (messagesState as? UiState.Success)?.data ?: emptyList()
    val selectedMessages = remember(messages, selectedMessageIds) {
        messages.filter { it.id in selectedMessageIds }
    }
    val isSelectionMode = selectedMessages.isNotEmpty()

    BackHandler(enabled = isSelectionMode) {
        selectedMessageIds = emptySet()
        showSelectionOverflowMenu = false
    }

    LaunchedEffect(messages) {
        if (selectedMessageIds.isNotEmpty()) {
            val existingIds = messages.map { it.id }.toSet()
            val valid = selectedMessageIds.intersect(existingIds)
            if (valid != selectedMessageIds) {
                selectedMessageIds = valid
            }
        }
    }

    val securityPrefs = remember(context) {
        context.getSharedPreferences("neon_security_codes", Context.MODE_PRIVATE)
    }
    val securityPairKey = remember(currentUser.uid, peerUid) {
        if (peerUid.isNotBlank()) listOf(currentUser.uid, peerUid).sorted().joinToString("_") else ""
    }
    var isSecurityCodeVerified by remember(securityPairKey) {
        mutableStateOf(
            if (securityPairKey.isNotBlank()) securityPrefs.getBoolean("verified_$securityPairKey", false) else false
        )
    }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size, currentUser.readReceiptsEnabled) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
            if (currentUser.readReceiptsEnabled) {
                onMarkRead(messages)
            }
        }
    }

    // 1. Profile Banner Preview & Real-Time Sync Dialog
    if (showBannerDialog) {
        AlertDialog(
            onDismissRequest = { showBannerDialog = false },
            containerColor = colors.surface,
            title = {
                Text("Profile Banner", color = colors.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = if (peerUsername.isNotBlank()) "$peerName (@$peerUsername)" else peerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                    BannerVisual(
                        bannerUrl = peerBanner,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                    )
                    Text(
                        text = "Your banner & profile sync live with Google and Firebase.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    OutlinedButton(
                        onClick = {
                            myBannerPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, colors.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Change My Profile Banner")
                    }
                    OutlinedButton(
                        onClick = {
                            onSyncGoogleProfile()
                        },
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sync Google & Firebase Now")
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showBannerDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Text("Done")
                }
            }
        )
    }

    // 2. Voice Translation (Urdu / English) Dialog
    if (showTranslationDialog) {
        AlertDialog(
            onDismissRequest = { showTranslationDialog = false },
            containerColor = colors.surface,
            title = {
                Text("Voice Translation (Urdu / English)", color = colors.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Choose default language for Translate Voice & message translations:",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    listOf("Urdu" to "Urdu (اردو)", "English" to "English").forEach { (code, label) ->
                        val selected = currentUser.preferredTranslationLang.equals(code, ignoreCase = true)
                        OutlinedButton(
                            onClick = {
                                onSetTranslationLang(code)
                                showTranslationDialog = false
                            },
                            border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) colors.primary else colors.surface,
                                contentColor = if (selected) colors.onPrimary else colors.onSurface
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("translation_lang_$code")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(label, fontWeight = FontWeight.Medium)
                                if (selected) {
                                    Icon(Icons.Filled.Check, contentDescription = "Selected", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(
                    onClick = { showTranslationDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Close", color = colors.onSurface)
                }
            }
        )
    }

    // 3. Clear All Messages Confirmation
    if (showClearConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearConfirmDialog = false },
            containerColor = colors.surface,
            title = { Text("Clear All Messages?", color = colors.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "This will permanently delete all messages and voice notes in this conversation.",
                    color = colors.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearConfirmDialog = false
                        onClearAllMessages()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                    modifier = Modifier.testTag("confirm_clear_messages_button")
                ) {
                    Text("Clear All")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showClearConfirmDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Cancel", color = colors.onSurface)
                }
            }
        )
    }

    // 3b. Delete Chat Confirmation
    if (showDeleteChatConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteChatConfirmDialog = false },
            containerColor = colors.surface,
            icon = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = BanRed) },
            title = { Text("Delete Chat Permanently?", color = colors.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "This permanently deletes this chat and its messages across both devices. Any block settings remain synced.",
                    color = colors.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteChatConfirmDialog = false
                        onDeleteChatPermanently()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                    modifier = Modifier.testTag("confirm_delete_chat_room_button")
                ) {
                    Text("Delete Chat")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteChatConfirmDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Cancel", color = colors.onSurface)
                }
            }
        )
    }

    // 4. Blocked Account & Blocked List Dialog
    if (showBlockDialog) {
        val profileMap = remember(allProfiles, peerProfile) {
            buildMap {
                allProfiles.forEach { put(it.uid, it) }
                if (peerProfile != null) put(peerProfile.uid, peerProfile)
            }
        }
        AlertDialog(
            onDismissRequest = { showBlockDialog = false },
            containerColor = colors.surface,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Block,
                    contentDescription = null,
                    tint = BanRed
                )
            },
            title = {
                Text(
                    text = "Blocked account",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (peerUid.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.surfaceVariant.copy(alpha = 0.6f),
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = if (isPeerBlocked) "$peerName is blocked" else "Block $peerName?",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = colors.onSurface
                                )
                                Text(
                                    text = if (isPeerBlocked) {
                                        "Messages, voice notes, and calls with this account are disabled until unblocked."
                                    } else {
                                        "Prevent unwanted messages, voice notes, and calls from ${if (peerUsername.isNotBlank()) "@$peerUsername" else peerName}."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant
                                )
                                Button(
                                    onClick = {
                                        showBlockDialog = false
                                        onToggleBlockPeer(peerUid, !isPeerBlocked)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isPeerBlocked) colors.primary else BanRed,
                                        contentColor = if (isPeerBlocked) colors.onPrimary else PureWhite
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("confirm_block_account_button")
                                ) {
                                    Text(if (isPeerBlocked) "Unblock Account" else "Block Account")
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = colors.outlineVariant)
                    Text(
                        text = "Blocked accounts (${currentUser.blockedUids.size})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface
                    )
                    if (currentUser.blockedUids.isEmpty()) {
                        Text(
                            text = "No blocked accounts yet.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            currentUser.blockedUids.take(8).forEach { blockedUid ->
                                val blockedProfile = profileMap[blockedUid]
                                val label = blockedProfile?.name?.ifBlank { null }
                                    ?: if (blockedUid == peerUid) peerName else "User (${blockedUid.take(6)})"
                                val handle = blockedProfile?.username?.takeIf { it.isNotBlank() }?.let { "@$it" }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                            color = colors.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (handle != null) {
                                            Text(
                                                text = handle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = { onToggleBlockPeer(blockedUid, false) },
                                        border = BorderStroke(1.dp, colors.primary),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("unblock_list_button_$blockedUid")
                                    ) {
                                        Text("Unblock", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(
                    onClick = { showBlockDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Close", color = colors.onSurface)
                }
            }
        )
    }

    if (showReportDialog) {
        val quickReasons = listOf(
            "Spam or unwanted messages",
            "Harassment or abusive behavior",
            "Impersonation or scam"
        )
        AlertDialog(
            onDismissRequest = { showReportDialog = false },
            containerColor = colors.surface,
            icon = {
                Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = BanRed)
            },
            title = {
                Text(
                    text = if (peerUsername.isNotBlank()) "Report @$peerUsername" else "Report $peerName",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Reports are reviewed by moderation and checked against repeat-reporter abuse rules.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    quickReasons.forEach { preset ->
                        val isPicked = reportReason == preset
                        OutlinedButton(
                            onClick = { reportReason = preset },
                            border = BorderStroke(if (isPicked) 1.5.dp else 1.dp, if (isPicked) colors.primary else colors.outlineVariant),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isPicked) colors.primary.copy(alpha = 0.12f) else colors.surface,
                                contentColor = colors.onSurface
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(preset, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    OutlinedTextField(
                        value = reportReason,
                        onValueChange = { reportReason = it.take(300) },
                        label = { Text("Reason") },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = colors.primary,
                            unfocusedBorderColor = colors.outlineVariant,
                            focusedTextColor = colors.onSurface,
                            unfocusedTextColor = colors.onSurface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("report_reason_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportUser(peerUid, peerName, peerUsername, reportReason)
                        showReportDialog = false
                    },
                    enabled = reportReason.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                    modifier = Modifier.testTag("submit_report_button")
                ) {
                    Text("Submit Report")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showReportDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Cancel", color = colors.onSurface)
                }
            }
        )
    }

    // 4b. Delete Selected Messages Permanent Sync Confirmation
    if (showDeleteSelectedDialog) {
        val count = selectedMessages.size
        AlertDialog(
            onDismissRequest = { showDeleteSelectedDialog = false },
            containerColor = colors.surface,
            icon = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = BanRed) },
            title = {
                Text(
                    text = if (count == 1) "Delete 1 message?" else "Delete $count messages?",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Selected message(s) will be permanently deleted for this chat and synced in real time.",
                    color = colors.onSurface
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val idsToDelete = selectedMessages.map { it.id }
                        val remaining = messages.filter { it.id !in idsToDelete }
                        showDeleteSelectedDialog = false
                        selectedMessageIds = emptySet()
                        onDeleteMessagesPermanently(idsToDelete, remaining)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                    modifier = Modifier.testTag("confirm_delete_selected_button")
                ) {
                    Text("Delete Permanently")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteSelectedDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Cancel", color = colors.onSurface)
                }
            }
        )
    }

    // 4c. Verify Security Code Dialog
    if (showSecurityCodeDialog) {
        val safetyCode = remember(currentUser.uid, peerUid) {
            ChatSecurityHelper.computeSafetyCode(currentUser.uid, peerUid)
        }
        AlertDialog(
            onDismissRequest = { showSecurityCodeDialog = false },
            containerColor = colors.surface,
            icon = {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = if (isSecurityCodeVerified) OnlineEmerald else colors.primary
                )
            },
            title = {
                Text(
                    text = "Verify security code",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Compare this 60-digit safety number with $peerName to verify end-to-end security for this conversation.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surfaceVariant,
                        border = BorderStroke(1.dp, if (isSecurityCodeVerified) OnlineEmerald else colors.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = safetyCode,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 26.sp,
                                letterSpacing = 0.8.sp
                            ),
                            color = colors.onSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 14.dp)
                                .testTag("security_code_digits")
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(safetyCode.replace("\n", " ")))
                                voiceNotice = "Security code copied"
                            },
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Copy")
                        }
                        Button(
                            onClick = {
                                val next = !isSecurityCodeVerified
                                isSecurityCodeVerified = next
                                if (securityPairKey.isNotBlank()) {
                                    securityPrefs.edit().putBoolean("verified_$securityPairKey", next).apply()
                                }
                                voiceNotice = if (next) "Security code marked as verified" else "Verification cleared"
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSecurityCodeVerified) OnlineEmerald else colors.primary,
                                contentColor = PureWhite
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("toggle_security_verified_button")
                        ) {
                            Text(if (isSecurityCodeVerified) "Verified ✓" else "Mark Verified")
                        }
                    }
                }
            },
            confirmButton = {
                OutlinedButton(
                    onClick = { showSecurityCodeDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Done", color = colors.onSurface)
                }
            }
        )
    }

    // 4d. Forward Selected Messages Dialog
    if (showForwardDialog) {
        var forwardSearch by remember { mutableStateOf("") }
        val forwardableRecipients = remember(allProfiles, currentUser.uid, currentUser.blockedUids, forwardSearch) {
            val q = forwardSearch.trim().lowercase()
            allProfiles.filter {
                it.uid != currentUser.uid &&
                    it.uid !in currentUser.blockedUids &&
                    !it.isBanned &&
                    (q.isEmpty() || it.name.lowercase().contains(q) || it.username.lowercase().contains(q))
            }
        }
        AlertDialog(
            onDismissRequest = { showForwardDialog = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Forward ${selectedMessages.size} message(s)",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = forwardSearch,
                        onValueChange = { forwardSearch = it },
                        placeholder = { Text("Search recipient...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (forwardableRecipients.isEmpty()) {
                        Text(
                            text = "No available recipients found.",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.onSurfaceVariant
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            forwardableRecipients.take(6).forEach { recipient ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            val toForward = selectedMessages.toList()
                                            showForwardDialog = false
                                            selectedMessageIds = emptySet()
                                            onForwardMessages(recipient, toForward)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 8.dp)
                                        .testTag("forward_recipient_${recipient.uid}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(
                                        name = recipient.name,
                                        photoUrl = recipient.photoURL,
                                        size = 38.dp,
                                        isOnline = recipient.isOnline,
                                        showOnlineDot = false
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = recipient.name,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = colors.onSurface
                                        )
                                        if (recipient.username.isNotBlank()) {
                                            Text(
                                                text = "@${recipient.username}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Forward,
                                        contentDescription = "Forward",
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(
                    onClick = { showForwardDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Cancel", color = colors.onSurface)
                }
            }
        )
    }

    // 4e. Bilingual Voice Translate Popup Card (English & Urdu ONLY — No Hindi)
    val activeVoicePopupId = voiceTranslatePopupMsgId
    if (activeVoicePopupId != null) {
        val voiceState = translationsState[activeVoicePopupId]
        AlertDialog(
            onDismissRequest = { voiceTranslatePopupMsgId = null },
            containerColor = colors.surface,
            icon = {
                Icon(Icons.Filled.Translate, contentDescription = null, tint = OnlineEmerald)
            },
            title = {
                Text(
                    text = "Translate Voice (English & Urdu)",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceVariant,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("voice_translate_popup_card")
                ) {
                    Box(modifier = Modifier.padding(14.dp)) {
                        when (voiceState) {
                            is UiState.Loading, null -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(Modifier.size(18.dp), colors.primary, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = "Translating voice into English & Urdu...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface
                                    )
                                }
                            }
                            is UiState.Success -> {
                                Text(
                                    text = voiceState.data,
                                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                    color = colors.onSurface
                                )
                            }
                            is UiState.Error -> {
                                Text(
                                    text = voiceState.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = BanRed
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (voiceState is UiState.Success) {
                    Button(
                        onClick = {
                            clipboard.setText(AnnotatedString(voiceState.data))
                            voiceTranslatePopupMsgId = null
                            voiceNotice = "Voice translation copied"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                    ) {
                        Text("Copy")
                    }
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { voiceTranslatePopupMsgId = null },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Close", color = colors.onSurface)
                }
            }
        )
    }

    // 5. Popup Menu when tapping a message or voice note
    val tappedMessage = selectedMessageForPopup
    if (tappedMessage != null) {
        val isConsumedOneSeen = tappedMessage.oneSeen &&
            tappedMessage.senderId != currentUser.uid &&
            currentUser.uid in tappedMessage.oneSeenConsumedBy
        AlertDialog(
            onDismissRequest = { selectedMessageForPopup = null },
            containerColor = colors.surface,
            title = {
                Text(
                    text = if (tappedMessage.type == "audio") "Voice Note Options" else "Message Options",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    // Quick-Reaction Bar (default reaction first)
                    val orderedReactions = remember(chatPrefs.defaultReaction) {
                        ChatReactionCatalog.orderedQuickBar(chatPrefs.defaultReaction)
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("message_quick_reaction_bar")
                    ) {
                        items(orderedReactions) { emoji ->
                            val isSelected = tappedMessage.reactions[currentUser.uid] == emoji
                            val isDefault = emoji == chatPrefs.defaultReaction
                            Surface(
                                shape = CircleShape,
                                color = when {
                                    isSelected -> colors.primary.copy(alpha = 0.22f)
                                    isDefault -> colors.surfaceVariant
                                    else -> colors.surfaceVariant.copy(alpha = 0.65f)
                                },
                                border = BorderStroke(
                                    width = if (isSelected || isDefault) 1.5.dp else 1.dp,
                                    color = if (isSelected) colors.primary else colors.outlineVariant
                                ),
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        onReactToMessage(tappedMessage, emoji)
                                        selectedMessageForPopup = null
                                    }
                                    .testTag("quick_react_emoji_$emoji")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(text = emoji, fontSize = 19.sp)
                                }
                            }
                        }
                    }

                    if (tappedMessage.type == "audio") {
                        if (tappedMessage.oneSeen && tappedMessage.senderId != currentUser.uid && !isConsumedOneSeen) {
                            OutlinedButton(
                                onClick = {
                                    selectedMessageForPopup = null
                                    activeOneSeenPopup = tappedMessage
                                },
                                border = BorderStroke(1.dp, colors.primary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.LooksOne, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Listen Once (One Seen)")
                            }
                        }
                        if (!isConsumedOneSeen) {
                            OutlinedButton(
                                onClick = {
                                    selectedMessageForPopup = null
                                    onTranslateVoiceBilingual(listOf(tappedMessage))
                                    voiceTranslatePopupMsgId = tappedMessage.id
                                },
                                border = BorderStroke(1.dp, colors.primary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("popup_translate_voice")
                            ) {
                                Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Translate Voice (English & Urdu)")
                            }
                            OutlinedButton(
                                onClick = {
                                    selectedMessageForPopup = null
                                    onTranslateVoice(tappedMessage, currentUser.preferredTranslationLang)
                                },
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Translate to ${currentUser.preferredTranslationLang}")
                            }
                        }
                    } else {
                        if (tappedMessage.oneSeen && tappedMessage.senderId != currentUser.uid && !isConsumedOneSeen) {
                            OutlinedButton(
                                onClick = {
                                    selectedMessageForPopup = null
                                    activeOneSeenPopup = tappedMessage
                                },
                                border = BorderStroke(1.dp, colors.primary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.LooksOne, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("View Once (One Seen)")
                            }
                        }
                        if (!tappedMessage.mediaUrl.isNullOrBlank() && tappedMessage.type == "image" && !isConsumedOneSeen && !tappedMessage.oneSeen) {
                            OutlinedButton(
                                onClick = {
                                    val saveRes = saveImageDataUriToDevice(
                                        context = context,
                                        dataUri = tappedMessage.mediaUrl,
                                        mediaVisibility = chatPrefs.mediaVisibility
                                    )
                                    selectedMessageForPopup = null
                                    voiceNotice = saveRes.getOrElse { it.localizedMessage ?: "Could not save photo" }
                                },
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("popup_save_photo")
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    if (chatPrefs.mediaVisibility) {
                                        "Save Photo to Gallery"
                                    } else {
                                        "Save Photo (Private App Folder)"
                                    }
                                )
                            }
                        }
                        if (tappedMessage.text.isNotBlank() && !isConsumedOneSeen && tappedMessage.type == "text") {
                            OutlinedButton(
                                onClick = {
                                    selectedMessageForPopup = null
                                    onTranslateText(tappedMessage, currentUser.preferredTranslationLang)
                                },
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("popup_translate_text")
                            ) {
                                Icon(Icons.Filled.Translate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Translate (${currentUser.preferredTranslationLang})")
                            }
                            OutlinedButton(
                                onClick = {
                                    clipboard.setText(AnnotatedString(tappedMessage.text))
                                    selectedMessageForPopup = null
                                },
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Copy Message")
                            }
                        }
                    }

                    Button(
                        onClick = {
                            val id = tappedMessage.id
                            val remaining = messages.filter { it.id != id }
                            selectedMessageForPopup = null
                            onDeleteMessagePermanently(id, remaining)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("popup_delete_permanently")
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Delete Permanently")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(
                    onClick = { selectedMessageForPopup = null },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Close", color = colors.onSurface)
                }
            }
        )
    }

    // 6. One Seen Playback / View-Once Popup
    val oneSeenMsg = activeOneSeenPopup
    if (oneSeenMsg != null) {
        OneSeenViewerDialog(
            message = oneSeenMsg,
            isUserBusy = currentUser.isBusy,
            onConsumed = {
                onMarkOneSeenConsumed(oneSeenMsg)
            },
            onBusyBlocked = {
                voiceNotice = "Busy status is ON — One Seen voice playback was skipped."
            },
            onDismiss = {
                activeOneSeenPopup = null
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // Contextual Selection Toolbar OR Pure Black Chat Header
        if (isSelectionMode) {
            Surface(
                color = colors.surface,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("multi_select_toolbar")
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                selectedMessageIds = emptySet()
                                showSelectionOverflowMenu = false
                            },
                            modifier = Modifier.testTag("selection_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Exit selection",
                                tint = colors.onSurface
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = selectedMessages.size.toString(),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.onSurface,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("selection_count_text")
                        )
                        if (selectedMessages.size == 1) {
                            IconButton(
                                onClick = {
                                    replyingToMessage = selectedMessages.first()
                                    selectedMessageIds = emptySet()
                                },
                                modifier = Modifier.testTag("selection_reply_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Reply,
                                    contentDescription = "Reply",
                                    tint = colors.onSurface
                                )
                            }
                        }
                        val allStarred = selectedMessages.all { currentUser.uid in it.starredBy }
                        IconButton(
                            onClick = {
                                onToggleStarMessages(selectedMessages, !allStarred)
                                selectedMessageIds = emptySet()
                            },
                            modifier = Modifier.testTag("selection_star_button")
                        ) {
                            Icon(
                                imageVector = if (allStarred) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                contentDescription = if (allStarred) "Unstar selected" else "Star selected",
                                tint = if (allStarred) Color(0xFFF59E0B) else colors.onSurface
                            )
                        }
                        IconButton(
                            onClick = { showDeleteSelectedDialog = true },
                            modifier = Modifier.testTag("selection_delete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = "Delete selected",
                                tint = colors.onSurface
                            )
                        }
                        IconButton(
                            onClick = { showForwardDialog = true },
                            modifier = Modifier.testTag("selection_forward_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Forward,
                                contentDescription = "Forward selected",
                                tint = colors.onSurface
                            )
                        }
                        Box {
                            IconButton(
                                onClick = { showSelectionOverflowMenu = true },
                                modifier = Modifier.testTag("selection_more_menu_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MoreVert,
                                    contentDescription = "Selection options",
                                    tint = colors.onSurface
                                )
                            }
                            DropdownMenu(
                                expanded = showSelectionOverflowMenu,
                                onDismissRequest = { showSelectionOverflowMenu = false },
                                containerColor = colors.surface,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.testTag("selection_popup_menu")
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Verify security code", color = colors.onSurface, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        showSelectionOverflowMenu = false
                                        showSecurityCodeDialog = true
                                    },
                                    modifier = Modifier.testTag("selection_menu_verify_security_code")
                                )
                                DropdownMenuItem(
                                    text = { Text("Copy", color = colors.onSurface, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        showSelectionOverflowMenu = false
                                        val copyable = selectedMessages
                                            .filter { !it.oneSeen || it.senderId == currentUser.uid }
                                            .mapNotNull { it.text.takeIf { txt -> txt.isNotBlank() } }
                                            .joinToString("\n")
                                        if (copyable.isNotBlank()) {
                                            clipboard.setText(AnnotatedString(copyable))
                                            voiceNotice = if (selectedMessages.size == 1) {
                                                "Message copied"
                                            } else {
                                                "Copied ${selectedMessages.size} messages"
                                            }
                                        } else {
                                            voiceNotice = "No text available to copy"
                                        }
                                        selectedMessageIds = emptySet()
                                    },
                                    modifier = Modifier.testTag("selection_menu_copy")
                                )
                                val pinCandidate = selectedMessages.firstOrNull()
                                val isCandidatePinned = pinCandidate != null && existingChat?.pinnedMessageId == pinCandidate.id
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (isCandidatePinned) "Unpin" else "Pin",
                                            color = colors.onSurface,
                                            fontWeight = FontWeight.Medium
                                        )
                                    },
                                    onClick = {
                                        showSelectionOverflowMenu = false
                                        if (pinCandidate != null) {
                                            onPinMessage(if (isCandidatePinned) null else pinCandidate)
                                        }
                                        selectedMessageIds = emptySet()
                                    },
                                    modifier = Modifier.testTag("selection_menu_pin")
                                )
                                DropdownMenuItem(
                                    text = { Text("Translate Voice", color = colors.onSurface, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        showSelectionOverflowMenu = false
                                        val selectedVoices = selectedMessages.filter { msg ->
                                            msg.type == "audio" && !msg.mediaUrl.isNullOrBlank() &&
                                                !(msg.oneSeen && msg.senderId != currentUser.uid && currentUser.uid in msg.oneSeenConsumedBy)
                                        }
                                        if (selectedVoices.isNotEmpty()) {
                                            onTranslateVoiceBilingual(selectedVoices)
                                            voiceTranslatePopupMsgId = selectedVoices.first().id
                                            selectedMessageIds = emptySet()
                                        } else {
                                            voiceNotice = "Select a voice message to use Translate Voice."
                                        }
                                    },
                                    modifier = Modifier.testTag("selection_menu_translate_voice")
                                )
                                DropdownMenuItem(
                                    text = { Text("Report", color = BanRed, fontWeight = FontWeight.Medium) },
                                    onClick = {
                                        showSelectionOverflowMenu = false
                                        selectedMessageIds = emptySet()
                                        if (isPeerOwner) {
                                            voiceNotice = "Owner moderation account cannot be reported."
                                        } else if (peerUid.isNotBlank()) {
                                            showReportDialog = true
                                        }
                                    },
                                    modifier = Modifier.testTag("selection_menu_report")
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (isPeerBlocked) "Unblock account" else "Blocked account",
                                            color = if (isPeerBlocked) colors.primary else BanRed,
                                            fontWeight = FontWeight.Medium
                                        )
                                    },
                                    onClick = {
                                        showSelectionOverflowMenu = false
                                        selectedMessageIds = emptySet()
                                        showBlockDialog = true
                                    },
                                    modifier = Modifier.testTag("selection_menu_blocked_account")
                                )
                            }
                        }
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                }
            }
        } else {
            // Pure Black Header with Peer Profile Banner Backdrop + Avatar + Call & ⋮ Menu
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureBlack)
            ) {
                if (peerBanner.isNotBlank()) {
                    AppDataImage(
                        imageUrl = peerBanner,
                        contentDescription = "Peer profile banner",
                        modifier = Modifier.matchParentSize()
                    )
                }
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    PureBlack.copy(alpha = if (peerBanner.isNotBlank()) 0.62f else 0.96f),
                                    PureBlack.copy(alpha = if (peerBanner.isNotBlank()) 0.80f else 1f)
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("chat_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if (peerProfile != null) onViewPeerProfile(peerProfile)
                            }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                    UserAvatar(
                        name = peerName,
                        photoUrl = peerPhoto,
                        size = 42.dp,
                        isOnline = isPeerOnline && !isPeerBusy,
                        showOnlineDot = canSeePeerOnline
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = peerName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = PureWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isPeerVerified) {
                                Spacer(Modifier.width(4.dp))
                                VerifiedBadgeIcon(size = 16.dp)
                            }
                        }
                        val statusParts = buildList {
                            when {
                                isPeerBlocked -> add("Blocked")
                                isPeerBusy -> add("Busy")
                                isPeerOnline -> add("Online")
                                canSeePeerOnline && peerProfile?.lastSeen != null ->
                                    add("Last seen ${formatTimestampShort(peerProfile.lastSeen)}")
                            }
                            if (peerUsername.isNotBlank()) add("@$peerUsername")
                        }
                        val headerSubtitle = statusParts.joinToString(" • ").ifBlank { "Neon Chat" }
                        Text(
                            text = headerSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        if (isPeerBlocked) {
                            voiceNotice = "Unblock @$peerUsername from the ⋮ menu before calling."
                            return@IconButton
                        }
                        if (isBlockedByPeer) {
                            triggerBlockedByPeerPopup()
                            return@IconButton
                        }
                        if (peerUid.isNotBlank()) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.RECORD_AUDIO
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                onStartCall(peerUid, peerName)
                            } else {
                                pendingJoinCallId = null
                                audioPermissionForCall.launch(Manifest.permission.RECORD_AUDIO)
                            }
                        }
                    },
                    modifier = Modifier.testTag("chat_call_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Start voice call",
                        tint = PureWhite
                    )
                }
                Box {
                    IconButton(
                        onClick = { showMenu = true },
                        modifier = Modifier.testTag("chat_menu_button")
                    ) {
                        Icon(Icons.Filled.MoreVert, contentDescription = "Chat Menu", tint = PureWhite)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        containerColor = colors.surface
                    ) {
                        DropdownMenuItem(
                            text = { Text("Profile Banner", color = colors.onSurface) },
                            leadingIcon = { Icon(Icons.Filled.Image, contentDescription = null, tint = colors.onSurface) },
                            onClick = {
                                showMenu = false
                                showBannerDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Voice Translation (${currentUser.preferredTranslationLang})", color = colors.onSurface) },
                            leadingIcon = { Icon(Icons.Filled.Translate, contentDescription = null, tint = colors.onSurface) },
                            onClick = {
                                showMenu = false
                                showTranslationDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (currentUser.isBusy) "Busy Status: ON" else "Busy Status: OFF",
                                    color = colors.onSurface
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.DoNotDisturbOn,
                                    contentDescription = null,
                                    tint = if (currentUser.isBusy) BanRed else colors.onSurface
                                )
                            },
                            onClick = {
                                showMenu = false
                                onToggleBusyStatus(!currentUser.isBusy)
                            }
                        )
                        if (existingChat != null) {
                            val isArchived = existingChat.isArchivedFor(currentUser.uid)
                            DropdownMenuItem(
                                text = { Text(if (isArchived) "Unarchive Chat" else "Archive Chat", color = colors.onSurface) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (isArchived) Icons.Filled.Unarchive else Icons.Filled.Archive,
                                        contentDescription = null,
                                        tint = colors.onSurface
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    onToggleArchiveChat(existingChat, !isArchived)
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Clear All Messages", color = colors.onSurface) },
                            leadingIcon = { Icon(Icons.Filled.DeleteSweep, contentDescription = null, tint = colors.onSurface) },
                            onClick = {
                                showMenu = false
                                showClearConfirmDialog = true
                            }
                        )
                        if (existingChat != null) {
                            DropdownMenuItem(
                                text = { Text("Delete Chat", color = BanRed) },
                                leadingIcon = { Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = BanRed) },
                                onClick = {
                                    showMenu = false
                                    showDeleteChatConfirmDialog = true
                                },
                                modifier = Modifier.testTag("chat_menu_delete_chat")
                            )
                        }
                        if (peerUid.isNotBlank()) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (isPeerBlocked) "Unblock Account" else "Blocked Account",
                                        color = if (isPeerBlocked) colors.onSurface else BanRed
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Block,
                                        contentDescription = null,
                                        tint = if (isPeerBlocked) colors.onSurface else BanRed
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    showBlockDialog = true
                                }
                            )
                        }
                        if (peerProfile != null) {
                            DropdownMenuItem(
                                text = { Text("View Profile", color = colors.onSurface) },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = colors.onSurface) },
                                onClick = {
                                    showMenu = false
                                    onViewPeerProfile(peerProfile)
                                }
                            )
                        }
                        if (!isPeerOwner && peerUid.isNotBlank()) {
                            DropdownMenuItem(
                                text = { Text("Report User", color = BanRed) },
                                leadingIcon = { Icon(Icons.Filled.ReportProblem, contentDescription = null, tint = BanRed) },
                                onClick = {
                                    showMenu = false
                                    showReportDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
        }

        // Pinned Message Banner (when a message is pinned in this chat)
        val pinnedId = existingChat?.pinnedMessageId.orEmpty()
        val pinnedText = existingChat?.pinnedMessageText.orEmpty()
        if (pinnedId.isNotBlank() && pinnedText.isNotBlank()) {
            Surface(
                color = colors.surface,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val idx = messages.indexOfFirst { it.id == pinnedId }
                        if (idx >= 0) {
                            coroutineScope.launch { listState.animateScrollToItem(idx + 1) }
                        }
                    }
                    .testTag("pinned_message_banner")
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PushPin,
                            contentDescription = "Pinned",
                            tint = OnlineEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pinned message",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = OnlineEmerald
                            )
                            Text(
                                text = pinnedText,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = { onPinMessage(null) },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("unpin_message_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Unpin message",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    HorizontalDivider(color = colors.outlineVariant)
                }
            }
        }

        // Real-Time Deletion Sync Notice + Blocked-User Popup Strip + Busy/Error Strip
        var deleteSyncBannerText by remember(chatId) { mutableStateOf<String?>(null) }
        var initialDeleteNonceCaptured by remember(chatId) { mutableStateOf(false) }
        var lastSeenDeleteNonce by remember(chatId) { mutableStateOf("") }
        var previousMessageCount by remember(chatId) { mutableIntStateOf(-1) }

        val liveDeleteNonce = existingChat?.lastDeletedNonce.orEmpty()
        val liveDeleteNotice = existingChat?.lastDeletedNotice.orEmpty()
        LaunchedEffect(liveDeleteNonce, liveDeleteNotice) {
            if (!initialDeleteNonceCaptured) {
                initialDeleteNonceCaptured = true
                lastSeenDeleteNonce = liveDeleteNonce
            } else if (liveDeleteNonce.isNotBlank() && liveDeleteNonce != lastSeenDeleteNonce) {
                lastSeenDeleteNonce = liveDeleteNonce
                deleteSyncBannerText = liveDeleteNotice.ifBlank { "Message permanently deleted" }
            }
        }
        LaunchedEffect(messages.size) {
            if (previousMessageCount in 1..Int.MAX_VALUE && messages.size < previousMessageCount) {
                if (deleteSyncBannerText.isNullOrBlank()) {
                    deleteSyncBannerText = "Message permanently deleted"
                }
            }
            previousMessageCount = messages.size
        }
        LaunchedEffect(deleteSyncBannerText) {
            if (!deleteSyncBannerText.isNullOrBlank()) {
                delay(3800L)
                deleteSyncBannerText = null
            }
        }

        val activeBlockedPopup = if (isBlockedByPeer) (blockedSendAlert ?: localBlockedPopupNotice) else null
        val isWhiteThemeMode = colors.background.luminance() > 0.5f

        AnimatedVisibility(
            visible = !deleteSyncBannerText.isNullOrBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Surface(
                color = colors.surfaceVariant,
                border = BorderStroke(0.8.dp, colors.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("message_permanently_deleted_banner")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = null,
                        tint = BanRed,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = deleteSyncBannerText ?: "Message permanently deleted",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { deleteSyncBannerText = null },
                        modifier = Modifier.size(22.dp)
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = colors.onSurfaceVariant, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = !activeBlockedPopup.isNullOrBlank(),
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isWhiteThemeMode) PureWhite else Color(0xFF14181F),
                    border = BorderStroke(
                        1.dp,
                        if (isWhiteThemeMode) BanRed.copy(alpha = 0.45f) else BanRed.copy(alpha = 0.6f)
                    ),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("blocked_by_peer_popup_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = BanRed.copy(alpha = 0.14f),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Block,
                                    contentDescription = "Blocked",
                                    tint = BanRed,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = activeBlockedPopup.orEmpty(),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = if (isWhiteThemeMode) PureBlack else PureWhite,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                localBlockedPopupNotice = null
                                onDismissBlockedSendAlert()
                            },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss alert",
                                tint = if (isWhiteThemeMode) PureBlack.copy(alpha = 0.65f) else PureWhite.copy(alpha = 0.7f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
            }
        }

        // Busy status / Blocker notice / Error strip
        if (currentUser.isBusy || isPeerBlocked || !voiceNotice.isNullOrBlank()) {
            Surface(
                color = if (isPeerBlocked) colors.primary else colors.surfaceVariant,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = when {
                            !voiceNotice.isNullOrBlank() -> voiceNotice!!
                            isPeerBlocked -> "You blocked @$peerUsername. Open ⋮ -> Blocked Account to unblock."
                            else -> "Busy status is ON • Voice note playback skipped"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPeerBlocked) colors.onPrimary else BanRed,
                        modifier = Modifier.weight(1f)
                    )
                    if (!voiceNotice.isNullOrBlank()) {
                        IconButton(onClick = { voiceNotice = null }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.Close, contentDescription = "Dismiss", tint = colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Conversation area with Soft WhatsApp-style Doodle Background + Floating Composer
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            WhatsAppDoodleBackground(modifier = Modifier.matchParentSize())

            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFFFF4D6),
                                border = BorderStroke(0.5.dp, Color(0xFFE7D8B0))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = null,
                                        tint = Color(0xFF5D5238),
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Messages sync live on नियोन चैट. Long-press to select or tap for quick options.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF5D5238)
                                    )
                                }
                            }
                        }
                    }
                    if (messages.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = colors.surface.copy(alpha = 0.92f)
                                ) {
                                    Text(
                                        text = "Say hello to $peerName",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = colors.onSurface,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        val showReadReceiptsGlobal = currentUser.readReceiptsEnabled && (peerProfile?.readReceiptsEnabled != false)
                        itemsIndexed(messages, key = { _, m -> m.id }) { idx, msg ->
                            val isMine = msg.senderId == currentUser.uid
                            val isRead = showReadReceiptsGlobal && msg.readBy.any { it != currentUser.uid }
                            val nextMsg = messages.getOrNull(idx + 1)
                            val nextIsSameReadMine = nextMsg != null &&
                                nextMsg.senderId == currentUser.uid &&
                                showReadReceiptsGlobal &&
                                nextMsg.readBy.any { it != currentUser.uid }
                            val showSeenLabel = isMine && isRead && !nextIsSameReadMine
                            val linkedCall = if (msg.type == "call") {
                                callSessions.firstOrNull { it.id == msg.linkedCallId }
                                    ?: callSessions.firstOrNull { peerUid.isNotBlank() && it.peerUidFor(currentUser.uid) == peerUid }
                            } else null

                            val isConsumedByPeer = peerUid.isNotBlank() && peerUid in msg.oneSeenConsumedBy
                            val isConsumedByMe = currentUser.uid in msg.oneSeenConsumedBy
                            val isSelected = msg.id in selectedMessageIds
                            val toggleSelect = {
                                selectedMessageIds = if (isSelected) {
                                    selectedMessageIds - msg.id
                                } else {
                                    selectedMessageIds + msg.id
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        if (isSelected) Color(0xFF16A34A).copy(alpha = 0.28f) else Color.Transparent
                                    )
                                    .combinedClickable(
                                        onClick = {
                                            if (isSelectionMode) toggleSelect()
                                        },
                                        onLongClick = { toggleSelect() }
                                    )
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                                    .testTag("message_row_${msg.id}")
                            ) {
                                MessageBubble(
                                    message = msg,
                                    currentUid = currentUser.uid,
                                    myName = currentUser.name,
                                    myPhotoUrl = currentUser.photoURL,
                                    peerName = peerName,
                                    peerPhotoUrl = peerPhoto,
                                    isMine = isMine,
                                    isRead = isRead,
                                    showSeenLabel = showSeenLabel,
                                    linkedCall = linkedCall,
                                    isOneSeenConsumedByMe = isConsumedByMe,
                                    isOneSeenConsumedByPeer = isConsumedByPeer,
                                    isUserBusy = currentUser.isBusy,
                                    isSelectionMode = isSelectionMode,
                                    chatPrefs = chatPrefs,
                                    translationState = translationsState[msg.id],
                                    voiceTranscriptState = voiceTranscriptsState[msg.id],
                                    onRequestVoiceTranscript = { onRequestVoiceTranscript(msg) },
                                    onReactToMessage = { emoji -> onReactToMessage(msg, emoji) },
                                    onToggleSelect = { toggleSelect() },
                                    onBubbleTap = { selectedMessageForPopup = msg },
                                    onOpenOneSeen = { activeOneSeenPopup = msg },
                                    onJoinCall = { callToJoin ->
                                        if (isPeerBlocked) {
                                            voiceNotice = "Unblock @$peerUsername before calling."
                                        } else if (isBlockedByPeer) {
                                            triggerBlockedByPeerPopup()
                                        } else {
                                            val activeOrRinging = callToJoin != null && (callToJoin.status == "ringing" || callToJoin.status == "active")
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                if (activeOrRinging && callToJoin != null) {
                                                    onJoinExistingCall(callToJoin.id)
                                                } else if (peerUid.isNotBlank()) {
                                                    onStartCall(peerUid, peerName)
                                                }
                                            } else {
                                                pendingJoinCallId = if (activeOrRinging) callToJoin?.id else null
                                                audioPermissionForCall.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    },
                                    onBusySkipped = {
                                        voiceNotice = "Busy mode is active — voice playback skipped."
                                    },
                                    onDismissTranslation = { onClearTranslation(msg.id) }
                                )
                            }
                        }
                    }
                }

                // Recent Media Suggestions Strip (when enabled in Chat Settings)
                AnimatedVisibility(
                    visible = chatPrefs.recentMediaSuggestions && recentMediaUris.isNotEmpty() && !isRecording && !isPeerBlocked,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .testTag("recent_media_suggestions_strip")
                    ) {
                        Text(
                            text = "Recent media • Tap to send",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(horizontal = 2.dp)
                        ) {
                            items(recentMediaUris) { mediaUri ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, colors.outlineVariant),
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (isBlockedByPeer) {
                                                triggerBlockedByPeerPopup()
                                            } else {
                                                onSendMessage(draft.ifBlank { "Photo" }, "image", mediaUri, isOneSeenMode)
                                                draft = ""
                                                if (isOneSeenMode) isOneSeenMode = false
                                            }
                                        }
                                        .testTag("recent_media_suggestion_item")
                                ) {
                                    AppDataImage(
                                        imageUrl = mediaUri,
                                        contentDescription = "Send recent photo",
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        }
                    }
                }

                // Compact Confirmation Popup / Active One Seen Indicator above Input & Recording Bar
                AnimatedVisibility(
                    visible = isOneSeenMode,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF131920),
                            border = BorderStroke(1.dp, Color(0xFF00F0FF)),
                            shadowElevation = 4.dp,
                            modifier = Modifier.testTag("one_seen_compact_popup")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LooksOne,
                                    contentDescription = null,
                                    tint = Color(0xFF00F0FF),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = when {
                                        showOneSeenPopupNotice -> "Set to One Seen • Plays or views once"
                                        isRecording -> "One Seen voice armed • Plays once"
                                        else -> "One Seen active • Locks as Opened after view"
                                    },
                                    color = PureWhite,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium)
                                )
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Turn off One Seen",
                                    tint = PureWhite.copy(alpha = 0.78f),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable {
                                            isOneSeenMode = false
                                            showOneSeenPopupNotice = false
                                        }
                                )
                            }
                        }
                    }
                }

                // Replying-To Quote Preview Strip above Composer
                val replyTarget = replyingToMessage
                if (replyTarget != null && !isRecording && !isPeerBlocked) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .testTag("reply_preview_bar")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(32.dp)
                                    .background(OnlineEmerald, RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (replyTarget.senderId == currentUser.uid) "Replying to yourself" else "Replying to $peerName",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = OnlineEmerald
                                )
                                Text(
                                    text = if (replyTarget.type == "audio") "Voice message" else replyTarget.text.ifBlank { "Photo" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            IconButton(
                                onClick = { replyingToMessage = null },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Cancel reply", tint = colors.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                if (isRecording) {
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = colors.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = { stopAndCleanupRecorder(sendAudio = false) },
                                modifier = Modifier.testTag("voice_cancel_button")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = "Cancel recording", tint = BanRed)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(BanRed)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isOneSeenMode) "① One Seen • ${recordingSeconds}s" else "Recording ${recordingSeconds}s",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                            }
                            IconButton(
                                onClick = {
                                    isOneSeenMode = !isOneSeenMode
                                    showOneSeenPopupNotice = isOneSeenMode
                                },
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isOneSeenMode) Color(0xFF00F0FF).copy(alpha = 0.22f) else Color.Transparent)
                                    .testTag("voice_one_seen_toggle")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LooksOne,
                                    contentDescription = "One Seen Voice",
                                    tint = if (isOneSeenMode) Color(0xFF00F0FF) else colors.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(colors.primary)
                                    .clickable { stopAndCleanupRecorder(sendAudio = true) }
                                    .testTag("voice_send_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Stop,
                                    contentDescription = "Stop and send voice message",
                                    tint = colors.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val submitDraft = {
                            val toSend = draft.trim()
                            if (toSend.isNotEmpty() && !isPeerBlocked) {
                                if (isBlockedByPeer) {
                                    triggerBlockedByPeerPopup()
                                } else {
                                    val rTarget = replyingToMessage
                                    onSendReplyMessage(
                                        toSend,
                                        "text",
                                        null,
                                        isOneSeenMode,
                                        rTarget?.id ?: "",
                                        rTarget?.let { m -> if (m.type == "audio") "Voice message" else m.text.ifBlank { "Photo" } } ?: "",
                                        rTarget?.let { m -> if (m.senderId == currentUser.uid) currentUser.name else peerName } ?: "",
                                    )
                                    replyingToMessage = null
                                    draft = ""
                                    if (isOneSeenMode) isOneSeenMode = false
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = colors.surface,
                            shadowElevation = 1.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(start = 6.dp, end = 4.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        isOneSeenMode = !isOneSeenMode
                                        showOneSeenPopupNotice = isOneSeenMode
                                    },
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("one_seen_toggle_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LooksOne,
                                        contentDescription = "Toggle One Seen",
                                        tint = if (isOneSeenMode) colors.primary else colors.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                TextField(
                                    value = draft,
                                    onValueChange = { draft = it.take(2000) },
                                    enabled = !isPeerBlocked,
                                    placeholder = {
                                        Text(
                                            text = if (isPeerBlocked) "Account blocked" else "Message",
                                            color = colors.onSurfaceVariant
                                        )
                                    },
                                    maxLines = 4,
                                    keyboardOptions = if (chatPrefs.enterIsSend) {
                                        KeyboardOptions(imeAction = ImeAction.Send)
                                    } else {
                                        KeyboardOptions.Default
                                    },
                                    keyboardActions = if (chatPrefs.enterIsSend) {
                                        KeyboardActions(onSend = { submitDraft() })
                                    } else {
                                        KeyboardActions.Default
                                    },
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        disabledContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                        disabledIndicatorColor = Color.Transparent,
                                        cursorColor = colors.primary,
                                        focusedTextColor = colors.onSurface,
                                        unfocusedTextColor = colors.onSurface
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .onPreviewKeyEvent { keyEvent ->
                                            if (chatPrefs.enterIsSend &&
                                                keyEvent.type == KeyEventType.KeyDown &&
                                                keyEvent.key == Key.Enter &&
                                                !keyEvent.isShiftPressed &&
                                                !isPeerBlocked
                                            ) {
                                                submitDraft()
                                                true
                                            } else {
                                                false
                                            }
                                        }
                                        .testTag("chat_message_input")
                                )
                                Box {
                                    IconButton(
                                        onClick = {
                                            if (isBlockedByPeer) {
                                                triggerBlockedByPeerPopup()
                                            } else {
                                                showClipMenu = true
                                            }
                                        },
                                        enabled = !isPeerBlocked,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .testTag("chat_clip_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.AttachFile,
                                            contentDescription = "Attachments",
                                            tint = if (isPeerBlocked) colors.onSurfaceVariant else colors.onSurface,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = showClipMenu,
                                        onDismissRequest = { showClipMenu = false },
                                        containerColor = colors.surface
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("Photo / Gallery", color = colors.onSurface) },
                                            leadingIcon = { Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = colors.onSurface) },
                                            onClick = {
                                                showClipMenu = false
                                                imagePicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    if (isOneSeenMode) "One Seen Mode: ON" else "One Seen Mode: OFF",
                                                    color = colors.onSurface
                                                )
                                            },
                                            leadingIcon = { Icon(Icons.Filled.LooksOne, contentDescription = null, tint = colors.onSurface) },
                                            onClick = {
                                                showClipMenu = false
                                                isOneSeenMode = !isOneSeenMode
                                                showOneSeenPopupNotice = isOneSeenMode
                                            }
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        if (isBlockedByPeer) {
                                            triggerBlockedByPeerPopup()
                                        } else {
                                            imagePicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        }
                                    },
                                    enabled = !isPeerBlocked,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .testTag("chat_attach_photo_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CameraAlt,
                                        contentDescription = "Attach photo",
                                        tint = if (isPeerBlocked) colors.onSurfaceVariant else colors.onSurface,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        if (draft.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(colors.primary)
                                    .clickable(enabled = !isPeerBlocked) {
                                        submitDraft()
                                    }
                                    .testTag("chat_send_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Send message",
                                    tint = colors.onPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (isPeerBlocked) colors.onSurfaceVariant else colors.primary)
                                    .clickable(enabled = !isPeerBlocked) {
                                        if (isBlockedByPeer) {
                                            triggerBlockedByPeerPopup()
                                        } else {
                                            val granted = ContextCompat.checkSelfPermission(
                                                context,
                                                Manifest.permission.RECORD_AUDIO
                                            ) == PackageManager.PERMISSION_GRANTED
                                            if (granted) {
                                                startVoiceRecording()
                                            } else {
                                                audioPermissionForRecord.launch(Manifest.permission.RECORD_AUDIO)
                                            }
                                        }
                                    }
                                    .testTag("chat_voice_record_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Mic,
                                    contentDescription = "Record voice message",
                                    tint = colors.onPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OneSeenViewerDialog(
    message: ChatMessage,
    isUserBusy: Boolean,
    onConsumed: () -> Unit,
    onBusyBlocked: () -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    var isPlaying by remember(message.id) { mutableStateOf(false) }
    var playbackProgress by remember(message.id) { mutableFloatStateOf(0f) }
    var currentPosMs by remember(message.id) { mutableIntStateOf(0) }
    var totalDurationMs by remember(message.id) { mutableIntStateOf(1) }
    var mediaPlayer by remember(message.id) { mutableStateOf<MediaPlayer?>(null) }
    var isFinished by remember(message.id) { mutableStateOf(false) }
    var audioError by remember(message.id) { mutableStateOf<String?>(null) }

    fun finishAndConsume() {
        if (!isFinished) {
            isFinished = true
        }
        onConsumed()
    }

    fun stopAndReleaseAndClose() {
        try {
            mediaPlayer?.let { p ->
                if (p.isPlaying) p.stop()
                p.release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null
        isPlaying = false
        if (!(message.type == "audio" && isUserBusy && !isFinished)) {
            finishAndConsume()
        }
        onDismiss()
    }

    LaunchedEffect(message.id) {
        if (message.type == "audio") {
            if (isUserBusy) {
                onBusyBlocked()
                return@LaunchedEffect
            }
            if (!message.mediaUrl.isNullOrBlank()) {
                val file = decodeAudioDataUriToTempFile(context, message.mediaUrl)
                if (file != null) {
                    try {
                        val player = MediaPlayer().apply {
                            setDataSource(file.absolutePath)
                            prepare()
                            totalDurationMs = duration.coerceAtLeast(1000)
                            setOnCompletionListener {
                                currentPosMs = totalDurationMs
                                playbackProgress = 1f
                                isPlaying = false
                                finishAndConsume()
                                runCatching { it.release() }
                                mediaPlayer = null
                            }
                            start()
                        }
                        mediaPlayer = player
                        isPlaying = true
                    } catch (e: Exception) {
                        isPlaying = false
                        audioError = "Unable to play voice message."
                    }
                } else {
                    audioError = "Voice clip is unavailable."
                }
            } else {
                audioError = "Voice clip is empty."
            }
        } else {
            finishAndConsume()
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        while (isPlaying) {
            delay(100L)
            mediaPlayer?.let { p ->
                runCatching {
                    if (p.isPlaying) {
                        currentPosMs = p.currentPosition
                        playbackProgress = (p.currentPosition.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
                    }
                }
            }
        }
    }

    DisposableEffect(message.id) {
        onDispose {
            try {
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
        }
    }

    val pulseTransition = rememberInfiniteTransition(label = "one_seen_voice_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "one_seen_pulse_scale"
    )

    Dialog(
        onDismissRequest = { stopAndReleaseAndClose() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler {
            stopAndReleaseAndClose()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(20.dp)
                .testTag("one_seen_fullscreen_dialog")
        ) {
            // Top Bar: One Seen Pill and Close Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFF131920),
                    border = BorderStroke(1.dp, Color(0xFF00F0FF).copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LooksOne,
                            contentDescription = null,
                            tint = Color(0xFF00F0FF),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (message.type == "audio") "One Seen Voice" else "One Seen Message",
                            color = PureWhite,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    }
                }

                IconButton(
                    onClick = { stopAndReleaseAndClose() },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF1E242B))
                        .testTag("one_seen_close_icon")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = PureWhite)
                }
            }

            // Center Content: Centered One-Time Voice Player or Matching Centered Text/Photo Card
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .align(Alignment.Center)
                    .padding(vertical = 84.dp),
                contentAlignment = Alignment.Center
            ) {
                if (message.type == "audio") {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isPlaying) {
                                Box(
                                    modifier = Modifier
                                        .size((134 * pulseScale).dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF00F0FF).copy(alpha = 0.16f))
                                )
                            }
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF131920),
                                border = BorderStroke(2.dp, if (isFinished) Color(0xFF475569) else Color(0xFF00F0FF)),
                                modifier = Modifier.size(120.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when {
                                            isFinished -> Icons.Filled.Lock
                                            isPlaying -> Icons.Filled.GraphicEq
                                            else -> Icons.Filled.Mic
                                        },
                                        contentDescription = null,
                                        tint = if (isFinished) PureWhite.copy(alpha = 0.65f) else Color(0xFF00F0FF),
                                        modifier = Modifier.size(54.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = when {
                                audioError != null -> audioError!!
                                isFinished -> "Opened • Voice locked"
                                isPlaying -> "Playing voice once..."
                                else -> "One Seen Voice Message"
                            },
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (audioError != null) BanRed else PureWhite,
                            textAlign = TextAlign.Center
                        )

                        if (isUserBusy) {
                            Text(
                                text = "Busy status is ON — voice playback was skipped. Turn off Busy in chat ⋮ menu.",
                                color = BanRed,
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        } else if (audioError == null) {
                            Column(
                                modifier = Modifier.fillMaxWidth(0.85f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                LinearProgressIndicator(
                                    progress = { playbackProgress },
                                    color = if (isFinished) PureWhite.copy(alpha = 0.45f) else Color(0xFF00F0FF),
                                    trackColor = Color(0xFF28333E),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                Spacer(Modifier.height(8.dp))
                                val curSec = currentPosMs / 1000
                                val totSec = totalDurationMs / 1000
                                Text(
                                    text = String.format("%02d:%02d / %02d:%02d", curSec / 60, curSec % 60, totSec / 60, totSec % 60),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite.copy(alpha = 0.72f)
                                )
                            }

                            Surface(
                                shape = CircleShape,
                                color = if (isFinished) Color(0xFF28333E) else Color(0xFF00F0FF),
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = !isFinished) {
                                        mediaPlayer?.let { p ->
                                            if (p.isPlaying) {
                                                p.pause()
                                                isPlaying = false
                                            } else {
                                                p.start()
                                                isPlaying = true
                                            }
                                        }
                                    }
                                    .testTag("one_seen_voice_play_pause")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = when {
                                            isFinished -> Icons.Filled.Lock
                                            isPlaying -> Icons.Filled.Pause
                                            else -> Icons.Filled.PlayArrow
                                        },
                                        contentDescription = if (isFinished) "Locked" else if (isPlaying) "Pause" else "Play",
                                        tint = if (isFinished) PureWhite.copy(alpha = 0.7f) else PureBlack,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Matching Full-Screen Black Centered View for One-Seen Text & Photo Messages
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(20.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF131920),
                            border = BorderStroke(2.dp, Color(0xFF00F0FF)),
                            modifier = Modifier.size(88.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.LooksOne,
                                    contentDescription = null,
                                    tint = Color(0xFF00F0FF),
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                        }

                        if (!message.mediaUrl.isNullOrBlank()) {
                            AppDataImage(
                                imageUrl = message.mediaUrl,
                                contentDescription = "One Seen photo",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(280.dp)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                        }

                        if (message.text.isNotBlank() && message.text != "Photo") {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color(0xFF131920),
                                border = BorderStroke(1.dp, Color(0xFF00F0FF).copy(alpha = 0.55f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = message.text,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 22.sp,
                                        lineHeight = 30.sp
                                    ),
                                    color = PureWhite,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Info & Close Button
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isFinished && message.type == "audio") {
                        "① Opened • Voice playback locked"
                    } else {
                        "① View-once • Marks as Opened and locks after closing"
                    },
                    color = PureWhite.copy(alpha = 0.68f),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = { stopAndReleaseAndClose() },
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.72f)
                        .height(48.dp)
                        .testTag("one_seen_close_button")
                ) {
                    Text(
                        text = if (isFinished && message.type == "audio") "Done (Opened)" else "Close & Lock",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MessageBubble(
    message: ChatMessage,
    currentUid: String,
    myName: String,
    myPhotoUrl: String,
    peerName: String,
    peerPhotoUrl: String,
    isMine: Boolean,
    isRead: Boolean,
    showSeenLabel: Boolean,
    linkedCall: CallSession?,
    isOneSeenConsumedByMe: Boolean,
    isOneSeenConsumedByPeer: Boolean,
    isUserBusy: Boolean,
    isSelectionMode: Boolean = false,
    chatPrefs: ChatPreferences,
    translationState: UiState<String>?,
    voiceTranscriptState: UiState<String>?,
    onRequestVoiceTranscript: () -> Unit,
    onReactToMessage: (String) -> Unit,
    onToggleSelect: () -> Unit = {},
    onBubbleTap: () -> Unit,
    onOpenOneSeen: () -> Unit,
    onJoinCall: (CallSession?) -> Unit,
    onBusySkipped: () -> Unit,
    onDismissTranslation: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var isPlaying by remember(message.id) { mutableStateOf(false) }
    var mediaPlayer by remember(message.id) { mutableStateOf<MediaPlayer?>(null) }
    val fallbackDurationMs = remember(message.id, message.text) {
        (message.voiceDurationSecondsFallback().takeIf { it > 0 } ?: 1) * 1000
    }
    var totalDurationMs by remember(message.id) { mutableIntStateOf(fallbackDurationMs) }
    var currentPosMs by remember(message.id) { mutableIntStateOf(0) }

    LaunchedEffect(message.id, chatPrefs.voiceTranscripts) {
        if (chatPrefs.voiceTranscripts && message.type == "audio" && !message.oneSeen) {
            onRequestVoiceTranscript()
        }
    }

    LaunchedEffect(isPlaying, mediaPlayer) {
        while (isPlaying) {
            delay(80L)
            mediaPlayer?.let { p ->
                runCatching {
                    if (p.isPlaying) {
                        currentPosMs = p.currentPosition
                        if (p.duration > 0) totalDurationMs = p.duration
                    }
                }
            }
        }
    }

    DisposableEffect(message.id) {
        onDispose {
            try {
                mediaPlayer?.release()
            } catch (_: Exception) {
            }
            mediaPlayer = null
        }
    }

    val isLight = LocalIsLightTheme.current
    val bubbleBg = if (isMine) {
        if (isLight) Color(0xFFDCF8C6) else Color(0xFF005C4B)
    } else {
        if (isLight) PureWhite else Color(0xFF202C33)
    }
    val bubbleText = if (isLight) PureBlack else PureWhite

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 18.dp,
                topEnd = 18.dp,
                bottomStart = if (isMine) 18.dp else 4.dp,
                bottomEnd = if (isMine) 4.dp else 18.dp
            ),
            color = bubbleBg,
            shadowElevation = if (isMine) 0.dp else 1.dp,
            border = if (isMine) null else BorderStroke(0.5.dp, colors.outlineVariant),
            modifier = Modifier
                .widthIn(max = if (message.type == "audio") 310.dp else 295.dp)
                .combinedClickable(
                    onClick = {
                        when {
                            isSelectionMode -> onToggleSelect()
                            message.oneSeen && !isMine && !isOneSeenConsumedByMe -> onOpenOneSeen()
                            message.oneSeen && !isMine && isOneSeenConsumedByMe -> {
                                Toast.makeText(
                                    context,
                                    "Opened — This One Seen message is locked.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            else -> onBubbleTap()
                        }
                    },
                    onLongClick = { onToggleSelect() }
                )
                .testTag("message_bubble_${message.id}")
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                if (message.replyToText.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isMine) bubbleText.copy(alpha = 0.14f) else colors.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(24.dp)
                                    .background(if (isMine) bubbleText else OnlineEmerald, RoundedCornerShape(2.dp))
                            )
                            Spacer(Modifier.width(7.dp))
                            Column {
                                if (message.replyToSenderName.isNotBlank()) {
                                    Text(
                                        text = message.replyToSenderName,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = if (isMine) bubbleText else OnlineEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Text(
                                    text = message.replyToText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bubbleText.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                if (message.oneSeen && !isMine) {
                    if (isOneSeenConsumedByMe) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Opened and locked",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Opened",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onSurfaceVariant
                                )
                                Text(
                                    text = if (message.type == "audio") "One Seen voice • Locked" else "One Seen message • Locked",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant.copy(alpha = 0.78f)
                                )
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = colors.primary.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.primary),
                                modifier = Modifier.size(34.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.LooksOne,
                                        contentDescription = "One Seen",
                                        tint = colors.primary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Column {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    if (message.type == "audio") {
                                        Icon(
                                            imageVector = Icons.Filled.GraphicEq,
                                            contentDescription = null,
                                            tint = bubbleText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Text(
                                        text = if (message.type == "audio") "One Seen Voice" else "One Seen Message",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = bubbleText
                                    )
                                }
                                Text(
                                    text = if (message.type == "audio") "Tap to listen once" else "Tap to view once",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bubbleText.copy(alpha = 0.74f)
                                )
                            }
                        }
                    }
                } else {
                    when (message.type) {
                        "audio" -> {
                            val speakerName = if (isMine) myName else peerName
                            val speakerPhoto = if (isMine) myPhotoUrl else peerPhotoUrl
                            val progress = if (totalDurationMs > 0) {
                                (currentPosMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
                            } else 0f
                            val displayMs = if (isPlaying || currentPosMs > 0) currentPosMs else totalDurationMs
                            val displaySec = (displayMs / 1000).coerceAtLeast(1)
                            val durationText = String.format("%d:%02d", displaySec / 60, displaySec % 60)

                            fun togglePlayPause() {
                                if (isUserBusy) {
                                    onBusySkipped()
                                    return
                                }
                                if (isPlaying) {
                                    try {
                                        mediaPlayer?.pause()
                                    } catch (_: Exception) {
                                    }
                                    isPlaying = false
                                } else {
                                    val existingPlayer = mediaPlayer
                                    if (existingPlayer != null) {
                                        runCatching {
                                            existingPlayer.start()
                                            isPlaying = true
                                        }.onFailure {
                                            isPlaying = false
                                        }
                                    } else if (!message.mediaUrl.isNullOrBlank()) {
                                        val file = decodeAudioDataUriToTempFile(context, message.mediaUrl)
                                        if (file != null) {
                                            try {
                                                val player = MediaPlayer().apply {
                                                    setDataSource(file.absolutePath)
                                                    prepare()
                                                    val realDuration = duration.coerceAtLeast(1000)
                                                    totalDurationMs = realDuration
                                                    if (currentPosMs in 1 until realDuration) {
                                                        seekTo(currentPosMs)
                                                    }
                                                    setOnCompletionListener {
                                                        isPlaying = false
                                                        currentPosMs = 0
                                                        runCatching { it.release() }
                                                        mediaPlayer = null
                                                    }
                                                    start()
                                                }
                                                mediaPlayer = player
                                                isPlaying = true
                                            } catch (_: Exception) {
                                                isPlaying = false
                                            }
                                        }
                                    }
                                }
                            }

                            val avatarWithMic: @Composable () -> Unit = {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .testTag("voice_avatar_${message.id}")
                                ) {
                                    UserAvatar(
                                        name = speakerName,
                                        photoUrl = speakerPhoto,
                                        size = 42.dp,
                                        showOnlineDot = false
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .align(if (isMine) Alignment.BottomStart else Alignment.BottomEnd)
                                            .clip(CircleShape)
                                            .background(VerifiedBlue)
                                            .border(1.5.dp, bubbleBg, CircleShape)
                                            .testTag("voice_mic_badge_${message.id}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Mic,
                                            contentDescription = "Voice",
                                            tint = PureWhite,
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }

                            val playButton: @Composable () -> Unit = {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(if (isMine) bubbleText.copy(alpha = 0.16f) else colors.surfaceVariant)
                                        .clickable { togglePlayPause() }
                                        .testTag("play_voice_${message.id}"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = if (isPlaying) "Pause voice message" else "Play voice message",
                                        tint = if (isPlaying) VerifiedBlue else bubbleText,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }

                            val waveformArea: @Composable (Modifier) -> Unit = { mod ->
                                val barSeed = remember(message.id) { abs(message.id.hashCode()) }
                                val barHeights = remember(barSeed) {
                                    List(28) { i ->
                                        val wave = ((barSeed / (i + 1) + i * 37) % 100) / 100f
                                        0.28f + 0.72f * wave
                                    }
                                }
                                Column(modifier = mod) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(28.dp)
                                            .pointerInput(message.id, totalDurationMs, mediaPlayer) {
                                                detectTapGestures { offset ->
                                                    val ratio = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    val targetMs = (ratio * totalDurationMs).roundToInt()
                                                    currentPosMs = targetMs
                                                    runCatching { mediaPlayer?.seekTo(targetMs) }
                                                }
                                            }
                                            .pointerInput(message.id, totalDurationMs, mediaPlayer) {
                                                detectHorizontalDragGestures { change, _ ->
                                                    change.consume()
                                                    val ratio = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                                    val targetMs = (ratio * totalDurationMs).roundToInt()
                                                    currentPosMs = targetMs
                                                    runCatching { mediaPlayer?.seekTo(targetMs) }
                                                }
                                            }
                                            .testTag("voice_waveform_${message.id}")
                                    ) {
                                        val barCount = barHeights.size
                                        val spacing = size.width / barCount.toFloat()
                                        val barWidth = (spacing * 0.52f).coerceAtLeast(2.dp.toPx())
                                        val centerY = size.height / 2f
                                        val activeIdx = (progress * barCount).toInt()
                                        val inactiveColor = bubbleText.copy(alpha = 0.32f)

                                        barHeights.forEachIndexed { idx, amp ->
                                            val h = size.height * 0.84f * amp
                                            val left = idx * spacing + (spacing - barWidth) / 2f
                                            drawRoundRect(
                                                color = if (idx <= activeIdx && (isPlaying || currentPosMs > 0)) VerifiedBlue else inactiveColor,
                                                topLeft = Offset(left, centerY - h / 2f),
                                                size = Size(barWidth, h),
                                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
                                            )
                                        }

                                        val dotX = (progress * size.width).coerceIn(5.dp.toPx(), size.width - 5.dp.toPx())
                                        drawCircle(
                                            color = bubbleBg,
                                            radius = 7.dp.toPx(),
                                            center = Offset(dotX, centerY)
                                        )
                                        drawCircle(
                                            color = VerifiedBlue,
                                            radius = 5.2.dp.toPx(),
                                            center = Offset(dotX, centerY)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = durationText,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                            color = bubbleText.copy(alpha = 0.8f),
                                            modifier = Modifier.testTag("voice_duration_${message.id}")
                                        )
                                        if (message.oneSeen && isMine) {
                                            Text(
                                                text = if (isOneSeenConsumedByPeer) "① Opened" else "① One Seen",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = bubbleText.copy(alpha = 0.78f)
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (isMine) {
                                    playButton()
                                    waveformArea(Modifier.weight(1f))
                                    avatarWithMic()
                                } else {
                                    avatarWithMic()
                                    playButton()
                                    waveformArea(Modifier.weight(1f))
                                }
                            }

                            if (chatPrefs.voiceTranscripts && !message.oneSeen && voiceTranscriptState != null) {
                                Spacer(Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isMine) bubbleText.copy(alpha = 0.14f) else colors.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("voice_transcript_${message.id}")
                                ) {
                                    when (voiceTranscriptState) {
                                        is UiState.Loading -> {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                CircularProgressIndicator(
                                                    color = bubbleText,
                                                    strokeWidth = 1.8.dp,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = "Transcribing voice note...",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = bubbleText.copy(alpha = 0.8f)
                                                )
                                            }
                                        }
                                        is UiState.Success -> {
                                            Text(
                                                text = voiceTranscriptState.data,
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontSize = (chatPrefs.fontSize.messageFontSize.value - 1f).sp,
                                                    lineHeight = (chatPrefs.fontSize.messageLineHeight.value - 2f).sp,
                                                    fontFamily = chatPrefs.fontStyle.fontFamily
                                                ),
                                                color = bubbleText,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                        is UiState.Error -> {
                                            Text(
                                                text = voiceTranscriptState.message,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = bubbleText.copy(alpha = 0.75f),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        "call" -> {
                            val callStatusLabel = when (linkedCall?.status) {
                                "ringing" -> if (linkedCall.calleeUid == currentUid) "Incoming" else "Calling..."
                                "active" -> "Incoming • Active"
                                "declined" -> if (linkedCall.calleeUid == currentUid) "Missed" else "No answer"
                                "ended" -> {
                                    val cSec = linkedCall.createdAt?.seconds ?: 0L
                                    val uSec = linkedCall.updatedAt?.seconds ?: 0L
                                    if (uSec - cSec >= 3L) "Ended" else "No answer"
                                }
                                else -> "No answer"
                            }
                            val callTimeText = formatTimestampShort(linkedCall?.createdAt ?: message.createdAt).ifBlank { "Now" }
                            val isActiveOrRingingCall = linkedCall?.status == "ringing" || linkedCall?.status == "active"

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isMine) bubbleText.copy(alpha = 0.12f) else colors.surfaceVariant.copy(alpha = 0.65f),
                                border = BorderStroke(
                                    width = 0.8.dp,
                                    color = if (isActiveOrRingingCall) OnlineEmerald.copy(alpha = 0.65f) else bubbleText.copy(alpha = 0.16f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("call_announcement_banner_${message.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (callStatusLabel == "Missed" || callStatusLabel == "No answer") {
                                                BanRed.copy(alpha = 0.18f)
                                            } else {
                                                OnlineEmerald.copy(alpha = 0.2f)
                                            },
                                            modifier = Modifier.size(38.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Filled.Call,
                                                    contentDescription = "Voice call",
                                                    tint = if (callStatusLabel == "Missed" || callStatusLabel == "No answer") {
                                                        BanRed
                                                    } else {
                                                        OnlineEmerald
                                                    },
                                                    modifier = Modifier.size(19.dp)
                                                )
                                            }
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Voice call",
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                                color = bubbleText
                                            )
                                            Text(
                                                text = "$callStatusLabel • $callTimeText",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = bubbleText.copy(alpha = 0.78f)
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { onJoinCall(linkedCall) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isActiveOrRingingCall) OnlineEmerald else VerifiedBlue,
                                            contentColor = PureWhite
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(36.dp)
                                            .testTag("join_call_button_${message.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Call,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Join Call",
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            if (!message.mediaUrl.isNullOrBlank()) {
                                AppDataImage(
                                    imageUrl = message.mediaUrl,
                                    contentDescription = "Shared photo",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                                if (message.text.isNotBlank() && message.text != "Photo") {
                                    Spacer(Modifier.height(6.dp))
                                }
                            }
                            if (message.text.isNotBlank() && (message.mediaUrl.isNullOrBlank() || message.text != "Photo")) {
                                Text(
                                    text = message.text,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontSize = chatPrefs.fontSize.messageFontSize,
                                        lineHeight = chatPrefs.fontSize.messageLineHeight,
                                        fontFamily = chatPrefs.fontStyle.fontFamily
                                    ),
                                    color = bubbleText
                                )
                            }
                            if (message.oneSeen && isMine) {
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = if (isOneSeenConsumedByPeer) "① Opened" else "① One Seen • Unopened",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bubbleText.copy(alpha = 0.78f)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentUid in message.starredBy) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Starred",
                            tint = if (isMine) bubbleText.copy(alpha = 0.85f) else Color(0xFFF59E0B),
                            modifier = Modifier
                                .size(13.dp)
                                .testTag("message_star_badge_${message.id}")
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    if (message.oneSeen) {
                        Icon(
                            imageVector = Icons.Filled.LooksOne,
                            contentDescription = "One Seen",
                            tint = bubbleText.copy(alpha = 0.72f),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = formatTimestampShort(message.createdAt).ifBlank { "Sending" },
                        style = MaterialTheme.typography.labelSmall,
                        color = bubbleText.copy(alpha = 0.68f)
                    )
                    if (isMine && !isRead) {
                        val isDelivered = message.createdAt != null
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = if (isDelivered) Icons.Filled.DoneAll else Icons.Filled.Done,
                            contentDescription = if (isDelivered) "Delivered" else "Sending",
                            tint = bubbleText.copy(alpha = 0.68f),
                            modifier = Modifier
                                .size(14.dp)
                                .testTag("message_delivery_tick_${message.id}")
                        )
                    } else if (isMine && isRead) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.DoneAll,
                            contentDescription = "Read",
                            tint = VerifiedBlue,
                            modifier = Modifier
                                .size(14.dp)
                                .testTag("message_read_tick_${message.id}")
                        )
                    }
                }
            }
        }

        if (showSeenLabel) {
            Spacer(Modifier.height(2.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .padding(end = 4.dp)
                    .testTag("message_seen_indicator_${message.id}")
            ) {
                Text(
                    text = "Seen",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = VerifiedBlue
                )
            }
        }

        // Message Reactions Pills
        if (message.reactions.isNotEmpty()) {
            val grouped = message.reactions.values.groupingBy { it }.eachCount()
            val myReaction = message.reactions[currentUid]
            Spacer(Modifier.height(3.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.testTag("message_reactions_${message.id}")
            ) {
                grouped.forEach { (emoji, count) ->
                    val isMineReaction = emoji == myReaction
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isMineReaction) colors.primary.copy(alpha = 0.16f) else colors.surface,
                        border = BorderStroke(1.dp, if (isMineReaction) colors.primary else colors.outlineVariant),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onReactToMessage(emoji) }
                    ) {
                        Text(
                            text = if (count > 1) "$emoji $count" else emoji,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurface,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Inline Translation Card (Voice or Message translation result)
        if (translationState != null) {
            Spacer(Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = colors.surface,
                border = BorderStroke(1.dp, colors.outlineVariant),
                modifier = Modifier.widthIn(max = 290.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Translate,
                        contentDescription = null,
                        tint = colors.onSurface,
                        modifier = Modifier.size(16.dp)
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        when (translationState) {
                            is UiState.Loading -> {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(Modifier.size(14.dp), colors.primary, strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                    Text("Translating...", style = MaterialTheme.typography.labelMedium, color = colors.onSurfaceVariant)
                                }
                            }
                            is UiState.Success -> {
                                Text(
                                    text = translationState.data,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.onSurface
                                )
                            }
                            is UiState.Error -> {
                                Text(
                                    text = translationState.message,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = BanRed
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Close translation",
                        tint = colors.onSurfaceVariant,
                        modifier = Modifier
                            .size(16.dp)
                            .clickable(onClick = onDismissTranslation)
                    )
                }
            }
        }
    }
}

@Composable
fun PeerProfileDialog(
    peer: PublicProfile,
    viewerUid: String = "",
    viewerContactUids: Set<String> = emptySet(),
    onDismiss: () -> Unit,
    onMessage: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    BackHandler(onBack = onDismiss)
    val visibleBanner = PrivacyPolicyHelper.visibleBannerUrl(peer, viewerUid, viewerContactUids)
    val visiblePhoto = PrivacyPolicyHelper.visiblePhotoUrl(peer, peer.photoURL, viewerUid, viewerContactUids)
    val canSeeOnline = PrivacyPolicyHelper.canSeeLastSeenOrOnline(peer, viewerUid, viewerContactUids)
    val canSeeAbout = PrivacyPolicyHelper.canSeeAbout(peer, viewerUid, viewerContactUids)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Column {
                BannerVisual(
                    bannerUrl = visibleBanner,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    UserAvatar(
                        name = peer.name,
                        photoUrl = visiblePhoto,
                        size = 56.dp,
                        isOnline = canSeeOnline && peer.isOnline,
                        showOnlineDot = canSeeOnline
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = peer.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onSurface
                            )
                            if (peer.hasVerifiedBadge) {
                                Spacer(Modifier.width(4.dp))
                                VerifiedBadgeIcon(size = 18.dp)
                            }
                        }
                        val subtext = buildList {
                            if (canSeeAbout && peer.username.isNotBlank()) add("@${peer.username}")
                            if (canSeeOnline) {
                                when {
                                    peer.isOnline -> add("Online")
                                    peer.lastSeen != null -> add("Last seen ${formatTimestampShort(peer.lastSeen)}")
                                }
                            }
                            add("${peer.profileViews} views")
                        }.joinToString(" • ")
                        Text(
                            text = subtext,
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        },
        text = {
            Column {
                Text(
                    text = if (canSeeAbout) {
                        peer.bio.ifBlank { "Using नियोन चैट" }
                    } else {
                        "About hidden by privacy settings"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (canSeeAbout) colors.onSurface else colors.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onMessage,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Text("Message")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Text("Close", color = colors.onSurface)
            }
        }
    )
}
