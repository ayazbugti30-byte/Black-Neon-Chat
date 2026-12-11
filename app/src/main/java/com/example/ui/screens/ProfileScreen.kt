package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.NeonChatRepository
import com.example.data.PrivacyAudience
import com.example.data.StatusUpdate
import com.example.data.UserAccount
import com.example.data.encodeImageUriToDataUri
import com.example.ui.components.DateOfBirthPickerDialog
import com.example.ui.components.ProfileQrCodeDialog
import com.example.ui.components.RotatingStoryAvatar
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.theme.BanRed
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.ProfileCustomizationStore
import kotlinx.coroutines.delay

@Composable
fun ProfileTabScreen(
    currentUser: UserAccount,
    myStories: List<StatusUpdate>,
    isLightTheme: Boolean,
    onToggleTheme: (Boolean) -> Unit,
    isSubmitting: Boolean,
    onBackToChats: () -> Unit,
    onSearchChats: () -> Unit,
    onCheckUsername: (String, (Boolean) -> Unit) -> Unit,
    onUpdateProfile: (
        name: String,
        username: String,
        dob: String,
        bio: String,
        photoUrl: String,
        bannerUrl: String,
        onDone: () -> Unit,
    ) -> Unit,
    onPublishStory: (StoryDraftPayload, onDone: () -> Unit) -> Unit,
    onViewMyStory: (StatusUpdate) -> Unit,
    onOpenAccount: () -> Unit,
    onOpenChatsSettings: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var showMenu by remember { mutableStateOf(false) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showAvatarActionDialog by remember { mutableStateOf(false) }
    var pendingStoryUri by remember { mutableStateOf<Uri?>(null) }
    var showAddStoryDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showBioDialog by remember { mutableStateOf(false) }
    var showUsernameDialog by remember { mutableStateOf(false) }
    var showDobDialog by remember { mutableStateOf(false) }

    var isCallScreenWhiteTheme by remember {
        mutableStateOf(ProfileCustomizationStore.isCallScreenWhiteTheme(context))
    }

    // Direct gallery photo picker for updating profile picture directly when avatar is tapped without active story
    val directAvatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodeImageUriToDataUri(context, uri, maxDimension = 400)?.let { encoded ->
                onUpdateProfile(
                    currentUser.name,
                    currentUser.username,
                    currentUser.dob,
                    currentUser.bio,
                    encoded,
                    currentUser.bannerURL
                ) {}
            }
        }
    }

    val storyPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingStoryUri = uri
            showAddStoryDialog = true
        }
    }

    if (showQrDialog) {
        ProfileQrCodeDialog(
            name = currentUser.name,
            username = currentUser.username,
            isVerified = currentUser.hasVerifiedBadge,
            onDismiss = { showQrDialog = false }
        )
    }

    if (showDobDialog) {
        DateOfBirthPickerDialog(
            initialDob = currentUser.dob,
            onDateSelected = { newDob ->
                showDobDialog = false
                onUpdateProfile(
                    currentUser.name,
                    currentUser.username,
                    newDob,
                    currentUser.bio,
                    currentUser.photoURL,
                    currentUser.bannerURL
                ) {}
            },
            onDismiss = { showDobDialog = false }
        )
    }

    if (showAvatarActionDialog) {
        AlertDialog(
            onDismissRequest = { showAvatarActionDialog = false },
            containerColor = colors.surface,
            title = {
                Text("Profile Photo & Story", color = colors.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (myStories.isNotEmpty()) {
                        Button(
                            onClick = {
                                showAvatarActionDialog = false
                                onViewMyStory(myStories.first())
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("avatar_popup_view_story")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("View Active Story (${myStories.size})")
                        }
                    }
                    Button(
                        onClick = {
                            showAvatarActionDialog = false
                            storyPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("avatar_popup_add_story")
                    ) {
                        Icon(Icons.Filled.AddCircleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Add New Story")
                    }
                    OutlinedButton(
                        onClick = {
                            showAvatarActionDialog = false
                            directAvatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.5.dp, colors.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("avatar_popup_change_photo")
                    ) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Change Profile Photo Directly")
                    }
                    OutlinedButton(
                        onClick = {
                            showAvatarActionDialog = false
                            showEditProfileDialog = true
                        },
                        border = BorderStroke(1.dp, colors.outlineVariant),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("avatar_popup_change_profile")
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Edit Name & Bio")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(
                    onClick = { showAvatarActionDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Cancel", color = colors.onSurface)
                }
            }
        )
    }

    if (showAddStoryDialog) {
        FullScreenStoryEditorDialog(
            initialMediaUri = pendingStoryUri,
            isSubmitting = isSubmitting,
            onDismiss = {
                showAddStoryDialog = false
                pendingStoryUri = null
            },
            onPublishStory = { draft ->
                onPublishStory(draft) {
                    showAddStoryDialog = false
                    pendingStoryUri = null
                }
            }
        )
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            currentUser = currentUser,
            isSubmitting = isSubmitting,
            onDismiss = { showEditProfileDialog = false },
            onSave = { newName, newBio, newPhoto ->
                onUpdateProfile(
                    newName,
                    currentUser.username,
                    currentUser.dob,
                    newBio,
                    newPhoto,
                    currentUser.bannerURL
                ) {
                    showEditProfileDialog = false
                }
            }
        )
    }

    if (showBioDialog) {
        EditBioDialog(
            initialBio = currentUser.bio,
            isSubmitting = isSubmitting,
            onDismiss = { showBioDialog = false },
            onSave = { newBio ->
                onUpdateProfile(
                    currentUser.name,
                    currentUser.username,
                    currentUser.dob,
                    newBio,
                    currentUser.photoURL,
                    currentUser.bannerURL
                ) {
                    showBioDialog = false
                }
            }
        )
    }

    if (showUsernameDialog) {
        EditUsernameDialog(
            initialUsername = currentUser.username,
            isSubmitting = isSubmitting,
            onCheckUsername = onCheckUsername,
            onDismiss = { showUsernameDialog = false },
            onSave = { newUsername ->
                onUpdateProfile(
                    currentUser.name,
                    newUsername,
                    currentUser.dob,
                    currentUser.bio,
                    currentUser.photoURL,
                    currentUser.bannerURL
                ) {
                    showUsernameDialog = false
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackToChats,
                modifier = Modifier.testTag("profile_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back to Chats",
                    tint = colors.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }
            Text(
                text = "Profile",
                style = MaterialTheme.typography.titleLarge,
                color = colors.onSurface,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            IconButton(
                onClick = onSearchChats,
                modifier = Modifier.testTag("profile_search_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = "Search",
                    tint = colors.onSurface,
                    modifier = Modifier.size(26.dp)
                )
            }
            Box {
                IconButton(
                    onClick = { showMenu = true },
                    modifier = Modifier.testTag("profile_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "More options",
                        tint = colors.onSurface,
                        modifier = Modifier.size(26.dp)
                    )
                }
                DropdownMenu(
                    expanded = showMenu,
                    onDismissRequest = { showMenu = false },
                    containerColor = colors.surface
                ) {
                    DropdownMenuItem(
                        text = { Text("Account", color = colors.onSurface) },
                        onClick = {
                            showMenu = false
                            onOpenAccount()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Chats Settings", color = colors.onSurface) },
                        onClick = {
                            showMenu = false
                            onOpenChatsSettings()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Privacy Settings", color = colors.onSurface) },
                        onClick = {
                            showMenu = false
                            onOpenPrivacy()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Edit Profile", color = colors.onSurface) },
                        onClick = {
                            showMenu = false
                            showEditProfileDialog = true
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Sign Out", color = BanRed) },
                        onClick = {
                            showMenu = false
                            onSignOut()
                        }
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        val hasActiveStories = myStories.isNotEmpty()

        // Avatar & Profile Header (shifted upward cleanly without banner)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RotatingStoryAvatar(
                name = currentUser.name,
                photoUrl = currentUser.photoURL,
                size = 92.dp,
                hasActiveStories = hasActiveStories,
                onClick = {
                    if (hasActiveStories) {
                        showAvatarActionDialog = true
                    } else {
                        directAvatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                },
                modifier = Modifier.testTag("profile_avatar_button")
            )
            Spacer(Modifier.width(18.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = currentUser.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (currentUser.hasVerifiedBadge) {
                        Spacer(Modifier.width(6.dp))
                        VerifiedBadgeIcon(size = 22.dp)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "@${currentUser.username}",
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(24.dp))
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceVariant)
                            .border(1.dp, colors.outlineVariant, CircleShape)
                            .clickable { showQrDialog = true }
                            .testTag("profile_qr_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCode2,
                            contentDescription = "Show Profile QR Code",
                            tint = colors.onSurface,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))

        // Rounded Settings Card with Profile Rows + Light/White Theme Toggle
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = colors.surface,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column {
                ProfileCustomOptionRow(
                    icon = Icons.Filled.Key,
                    iconTint = colors.onSurface,
                    title = "Account",
                    subtitle = "Security notifications, passkeys, password, add account",
                    onClick = onOpenAccount,
                    testTag = "profile_row_account"
                )
                HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileCustomOptionRow(
                    icon = Icons.Filled.Lock,
                    iconTint = colors.onSurface,
                    title = "Privacy",
                    subtitle = "Last seen: ${PrivacyAudience.fromKey(currentUser.lastSeenPrivacy).label} • Photo: ${PrivacyAudience.fromKey(currentUser.profilePhotoPrivacy).label}",
                    onClick = onOpenPrivacy,
                    testTag = "profile_row_privacy"
                )
                HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileCustomOptionRow(
                    icon = Icons.AutoMirrored.Filled.Chat,
                    iconTint = colors.onSurface,
                    title = "Chats",
                    subtitle = "Font size, font style, reactions, transcripts & archived",
                    onClick = onOpenChatsSettings,
                    testTag = "profile_row_chats"
                )
                HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileCustomOptionRow(
                    icon = Icons.Filled.Person,
                    iconTint = colors.onSurface,
                    title = "Edit Profile",
                    subtitle = "Change your name, photo and bio",
                    onClick = { showEditProfileDialog = true },
                    testTag = "profile_row_edit"
                )
                HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileCustomOptionRow(
                    icon = Icons.Filled.Edit,
                    iconTint = colors.onSurface,
                    title = "Bio",
                    subtitle = currentUser.bio.ifBlank { "Add a bio" },
                    onClick = { showBioDialog = true },
                    testTag = "profile_row_bio"
                )
                HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileCustomOptionRow(
                    icon = Icons.Filled.AlternateEmail,
                    iconTint = colors.onSurface,
                    title = "Username",
                    subtitle = "@${currentUser.username}",
                    onClick = { showUsernameDialog = true },
                    testTag = "profile_row_username"
                )
                HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                ProfileCustomOptionRow(
                    icon = Icons.Filled.Cake,
                    iconTint = colors.onSurface,
                    title = "Date of Birth",
                    subtitle = currentUser.dob,
                    onClick = { showDobDialog = true },
                    testTag = "profile_row_dob"
                )
                HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleTheme(!isLightTheme) }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("profile_row_theme"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isLightTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = null,
                            tint = colors.onSurface,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Light / White Theme",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isLightTheme) "White background with crisp black controls" else "Dark mode active",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = isLightTheme,
                        onCheckedChange = onToggleTheme,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onPrimary,
                            checkedTrackColor = colors.primary,
                            uncheckedThumbColor = colors.onSurface,
                            uncheckedTrackColor = colors.surfaceVariant,
                            uncheckedBorderColor = colors.outlineVariant
                        ),
                        modifier = Modifier.testTag("profile_theme_switch")
                    )
                }
                HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            val nextVal = !isCallScreenWhiteTheme
                            isCallScreenWhiteTheme = nextVal
                            ProfileCustomizationStore.setCallScreenWhiteTheme(context, nextVal)
                        }
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                        .testTag("profile_row_call_theme"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = null,
                            tint = colors.onSurface,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Call Screen Theme",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = if (isCallScreenWhiteTheme) "White (Light) call background" else "Black (Dark) call background",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = isCallScreenWhiteTheme,
                        onCheckedChange = { nextVal ->
                            isCallScreenWhiteTheme = nextVal
                            ProfileCustomizationStore.setCallScreenWhiteTheme(context, nextVal)
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = colors.onPrimary,
                            checkedTrackColor = colors.primary,
                            uncheckedThumbColor = colors.onSurface,
                            uncheckedTrackColor = colors.surfaceVariant,
                            uncheckedBorderColor = colors.outlineVariant
                        ),
                        modifier = Modifier.testTag("profile_call_theme_switch")
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Account Info & Sign Out button
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = colors.surfaceVariant,
            border = BorderStroke(1.dp, colors.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Signed in as",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                    Text(
                        text = currentUser.email,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        color = colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, BanRed.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BanRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("profile_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Sign Out")
                }
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ProfileCustomOptionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = iconTint,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun EditProfileDialog(
    currentUser: UserAccount,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, bio: String, photoUrl: String) -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    var name by remember { mutableStateOf(currentUser.name) }
    var bio by remember { mutableStateOf(currentUser.bio) }
    var photoUrl by remember { mutableStateOf(currentUser.photoURL) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            encodeImageUriToDataUri(context, uri, maxDimension = 320)?.let {
                photoUrl = it
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text("Edit Profile", color = colors.onSurface) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    UserAvatar(name = name, photoUrl = photoUrl, size = 58.dp)
                    OutlinedButton(
                        onClick = {
                            avatarPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        border = BorderStroke(1.dp, colors.primary),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary)
                    ) {
                        Text("Change Photo")
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text("Full Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outlineVariant,
                        focusedLabelColor = colors.primary,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(240) },
                    label = { Text("Bio") },
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outlineVariant,
                        focusedLabelColor = colors.primary,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onSave(name, bio, photoUrl) },
                enabled = !isSubmitting && name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Text("Save")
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

@Composable
private fun EditBioDialog(
    initialBio: String,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var bio by remember { mutableStateOf(initialBio) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text("Edit Bio", color = colors.onSurface) },
        text = {
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(240) },
                label = { Text("Bio") },
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outlineVariant,
                    focusedLabelColor = colors.primary,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(bio) },
                enabled = !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Text("Save")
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

@Composable
fun EditUsernameDialog(
    initialUsername: String,
    isSubmitting: Boolean,
    onCheckUsername: (String, (Boolean) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var username by remember { mutableStateOf(initialUsername) }
    var isChecking by remember { mutableStateOf(false) }
    var isAvailable by remember { mutableStateOf<Boolean?>(true) }

    val normalized = NeonChatRepository.normalizeUsername(username)
    val formatValid = NeonChatRepository.isValidUsernameFormat(normalized)

    LaunchedEffect(normalized) {
        if (normalized == initialUsername) {
            isAvailable = true
            return@LaunchedEffect
        }
        if (!formatValid) {
            isAvailable = false
            return@LaunchedEffect
        }
        isChecking = true
        delay(350)
        onCheckUsername(normalized) { ok ->
            isChecking = false
            isAvailable = ok
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text("Change @username", color = colors.onSurface) },
        text = {
            OutlinedTextField(
                value = username,
                onValueChange = { username = it.lowercase().replace(" ", "") },
                label = { Text("Unique @username") },
                singleLine = true,
                trailingIcon = {
                    when {
                        isChecking -> CircularProgressIndicator(Modifier.size(16.dp), colors.primary, strokeWidth = 2.dp)
                        formatValid && isAvailable == true ->
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Available", tint = OnlineEmerald)
                        else ->
                            Icon(Icons.Filled.ErrorOutline, contentDescription = "Unavailable", tint = BanRed)
                    }
                },
                supportingText = {
                    when {
                        !formatValid -> Text("3-24 chars: lowercase letters, numbers, or _", color = BanRed)
                        isAvailable == false -> Text("@$normalized is already taken", color = BanRed)
                        else -> Text("@$normalized is available", color = OnlineEmerald)
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outlineVariant,
                    focusedLabelColor = colors.primary,
                    focusedTextColor = colors.onSurface,
                    unfocusedTextColor = colors.onSurface
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(normalized) },
                enabled = !isSubmitting && !isChecking && formatValid && isAvailable == true,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Text("Save")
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
