package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.data.PrivacyAudience
import com.example.data.PublicProfile
import com.example.data.UserAccount
import com.example.ui.components.UserAvatar
import com.example.ui.theme.LocalIsLightTheme
import com.example.ui.theme.PureWhite

private enum class PrivacySettingType(
    val title: String,
    val description: String,
    val icon: ImageVector,
) {
    LAST_SEEN(
        title = "Last seen and online",
        description = "Choose who can see your online status and last active time.",
        icon = Icons.Filled.Schedule
    ),
    PROFILE_PHOTO(
        title = "Profile picture & Banner",
        description = "When set to My contacts or Nobody, non-contacts see a default placeholder avatar and banner (including in @username search).",
        icon = Icons.Filled.Image
    ),
    ABOUT(
        title = "About",
        description = "Controls whether your Bio/About text and @username details are visible to others.",
        icon = Icons.Filled.Info
    ),
}

@Composable
fun PrivacySettingsScreen(
    currentUser: UserAccount,
    publicProfiles: List<PublicProfile>,
    onBack: () -> Unit,
    onUpdatePrivacy: (
        lastSeenPrivacy: String,
        profilePhotoPrivacy: String,
        aboutPrivacy: String,
        readReceiptsEnabled: Boolean,
        feedbackMessage: String?,
    ) -> Unit,
    onUnblockUser: (targetUid: String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isLight = LocalIsLightTheme.current

    var showCheckupCard by remember { mutableStateOf(true) }
    var showCheckupDialog by remember { mutableStateOf(false) }
    var activePickerSetting by remember { mutableStateOf<PrivacySettingType?>(null) }
    var showBlockedDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    val checkupGreen = if (isLight) Color(0xFF15803D) else Color(0xFF4ADE80)
    val checkupBg = if (isLight) Color(0xFFDDF5E4) else Color(0xFF11291B)
    val checkupBorder = if (isLight) Color(0xFF86EFAC) else Color(0xFF1E4D31)

    val settingBeingPicked = activePickerSetting
    if (settingBeingPicked != null) {
        val currentKey = when (settingBeingPicked) {
            PrivacySettingType.LAST_SEEN -> currentUser.lastSeenPrivacy
            PrivacySettingType.PROFILE_PHOTO -> currentUser.profilePhotoPrivacy
            PrivacySettingType.ABOUT -> currentUser.aboutPrivacy
        }
        PrivacyAudiencePickerDialog(
            title = settingBeingPicked.title,
            description = settingBeingPicked.description,
            selectedKey = currentKey,
            accentColor = checkupGreen,
            onDismiss = { activePickerSetting = null },
            onSelect = { chosen ->
                activePickerSetting = null
                val nextLastSeen = if (settingBeingPicked == PrivacySettingType.LAST_SEEN) chosen.key else currentUser.lastSeenPrivacy
                val nextPhoto = if (settingBeingPicked == PrivacySettingType.PROFILE_PHOTO) chosen.key else currentUser.profilePhotoPrivacy
                val nextAbout = if (settingBeingPicked == PrivacySettingType.ABOUT) chosen.key else currentUser.aboutPrivacy
                onUpdatePrivacy(
                    nextLastSeen,
                    nextPhoto,
                    nextAbout,
                    currentUser.readReceiptsEnabled,
                    "${settingBeingPicked.title}: ${chosen.label}"
                )
            }
        )
    }

    if (showCheckupDialog) {
        PrivacyCheckupDialog(
            currentUser = currentUser,
            accentColor = checkupGreen,
            onDismiss = { showCheckupDialog = false },
            onApply = { lastSeen, photo, about, receipts ->
                showCheckupDialog = false
                onUpdatePrivacy(
                    lastSeen,
                    photo,
                    about,
                    receipts,
                    "Privacy checkup saved"
                )
            }
        )
    }

    if (showBlockedDialog) {
        BlockedAccountsDialog(
            blockedUids = currentUser.blockedUids,
            publicProfiles = publicProfiles,
            onUnblock = onUnblockUser,
            onDismiss = { showBlockedDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top App Bar
        Surface(
            color = colors.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("privacy_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onSurface
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Privacy",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 14.dp)
        ) {
            // Top Highlight Card: Privacy checkup
            AnimatedVisibility(
                visible = showCheckupCard,
                exit = fadeOut() + shrinkVertically()
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = checkupBg,
                    border = BorderStroke(1.dp, checkupBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable { showCheckupDialog = true }
                        .testTag("privacy_checkup_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, top = 14.dp, end = 8.dp, bottom = 14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(checkupGreen.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = "Privacy checkup",
                                tint = checkupGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Privacy checkup",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = colors.onSurface
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = buildAnnotatedString {
                                    append("Control your privacy and choose the right settings for you. ")
                                    withStyle(SpanStyle(color = checkupGreen, fontWeight = FontWeight.Bold)) {
                                        append("Start checkup")
                                    }
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.onSurface.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(
                            onClick = { showCheckupCard = false },
                            modifier = Modifier.testTag("privacy_checkup_dismiss")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss privacy checkup",
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            if (!showCheckupCard) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceVariant,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showCheckupDialog = true }
                        .testTag("privacy_checkup_reopen")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            tint = checkupGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "Start privacy checkup",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = checkupGreen
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Section A: Who can see my personal info
            Text(
                text = "Who can see my personal info",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            PrivacyItemRow(
                icon = PrivacySettingType.LAST_SEEN.icon,
                title = PrivacySettingType.LAST_SEEN.title,
                subtext = PrivacyAudience.fromKey(currentUser.lastSeenPrivacy).label,
                onClick = { activePickerSetting = PrivacySettingType.LAST_SEEN },
                testTag = "privacy_row_last_seen"
            )

            PrivacyItemRow(
                icon = PrivacySettingType.PROFILE_PHOTO.icon,
                title = PrivacySettingType.PROFILE_PHOTO.title,
                subtext = PrivacyAudience.fromKey(currentUser.profilePhotoPrivacy).label,
                onClick = { activePickerSetting = PrivacySettingType.PROFILE_PHOTO },
                testTag = "privacy_row_profile_photo"
            )

            PrivacyItemRow(
                icon = PrivacySettingType.ABOUT.icon,
                title = PrivacySettingType.ABOUT.title,
                subtext = PrivacyAudience.fromKey(currentUser.aboutPrivacy).label,
                onClick = { activePickerSetting = PrivacySettingType.ABOUT },
                testTag = "privacy_row_about"
            )

            // Read receipts toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val next = !currentUser.readReceiptsEnabled
                        onUpdatePrivacy(
                            currentUser.lastSeenPrivacy,
                            currentUser.profilePhotoPrivacy,
                            currentUser.aboutPrivacy,
                            next,
                            if (next) "Read receipts turned ON" else "Read receipts turned OFF"
                        )
                    }
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .testTag("privacy_row_read_receipts"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.DoneAll,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Read receipts",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = "If turned off, you won't send or receive Read receipts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(12.dp))
                Switch(
                    checked = currentUser.readReceiptsEnabled,
                    onCheckedChange = { next ->
                        onUpdatePrivacy(
                            currentUser.lastSeenPrivacy,
                            currentUser.profilePhotoPrivacy,
                            currentUser.aboutPrivacy,
                            next,
                            if (next) "Read receipts turned ON" else "Read receipts turned OFF"
                        )
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = PureWhite,
                        checkedTrackColor = checkupGreen,
                        uncheckedThumbColor = colors.onSurface,
                        uncheckedTrackColor = colors.surfaceVariant,
                        uncheckedBorderColor = colors.outlineVariant
                    ),
                    modifier = Modifier.testTag("privacy_read_receipts_switch")
                )
            }

            Spacer(Modifier.height(6.dp))
            HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(horizontal = 20.dp))
            Spacer(Modifier.height(10.dp))

            // Contacts & Safety
            Text(
                text = "Contacts & safety",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            PrivacyItemRow(
                icon = Icons.Filled.Block,
                title = "Blocked accounts",
                subtext = if (currentUser.blockedUids.isEmpty()) "None" else "${currentUser.blockedUids.size} blocked",
                onClick = { showBlockedDialog = true },
                testTag = "privacy_row_blocked_accounts"
            )

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun PrivacyItemRow(
    icon: ImageVector,
    title: String,
    subtext: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 15.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = colors.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtext,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PrivacyAudiencePickerDialog(
    title: String,
    description: String,
    selectedKey: String,
    accentColor: Color,
    onDismiss: () -> Unit,
    onSelect: (PrivacyAudience) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val current = PrivacyAudience.fromKey(selectedKey)

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                PrivacyAudience.entries.forEach { option ->
                    val isSelected = option == current
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) accentColor.copy(alpha = 0.12f) else colors.surfaceVariant,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) accentColor else colors.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelect(option) }
                            .testTag("privacy_option_${option.key}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { onSelect(option) },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = accentColor,
                                    unselectedColor = colors.onSurfaceVariant
                                )
                            )
                            Spacer(Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (option == PrivacyAudience.EVERYONE) "Everyone (All contacts)" else option.label,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onSurface
                                )
                                Text(
                                    text = option.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.onSurfaceVariant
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
                onClick = onDismiss,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Text("Cancel", color = colors.onSurface)
            }
        }
    )
}

@Composable
private fun PrivacyCheckupDialog(
    currentUser: UserAccount,
    accentColor: Color,
    onDismiss: () -> Unit,
    onApply: (lastSeen: String, photo: String, about: String, receipts: Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var lastSeen by remember(currentUser) { mutableStateOf(currentUser.lastSeenPrivacy) }
    var photo by remember(currentUser) { mutableStateOf(currentUser.profilePhotoPrivacy) }
    var about by remember(currentUser) { mutableStateOf(currentUser.aboutPrivacy) }
    var receipts by remember(currentUser) { mutableStateOf(currentUser.readReceiptsEnabled) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Privacy Checkup",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Quickly choose a privacy preset or customize each visibility rule below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )

                // Quick Presets
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            lastSeen = PrivacyAudience.NOBODY.key
                            photo = PrivacyAudience.NOBODY.key
                            about = PrivacyAudience.NOBODY.key
                            receipts = false
                        },
                        border = BorderStroke(1.dp, accentColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Strict", style = MaterialTheme.typography.labelMedium, color = accentColor)
                    }
                    OutlinedButton(
                        onClick = {
                            lastSeen = PrivacyAudience.MY_CONTACTS.key
                            photo = PrivacyAudience.MY_CONTACTS.key
                            about = PrivacyAudience.MY_CONTACTS.key
                            receipts = true
                        },
                        border = BorderStroke(1.dp, accentColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Contacts", style = MaterialTheme.typography.labelMedium, color = accentColor)
                    }
                    OutlinedButton(
                        onClick = {
                            lastSeen = PrivacyAudience.EVERYONE.key
                            photo = PrivacyAudience.EVERYONE.key
                            about = PrivacyAudience.EVERYONE.key
                            receipts = true
                        },
                        border = BorderStroke(1.dp, accentColor),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Open", style = MaterialTheme.typography.labelMedium, color = accentColor)
                    }
                }

                CheckupAudienceSelector(
                    label = "Last seen and online",
                    selectedKey = lastSeen,
                    accentColor = accentColor,
                    onChange = { lastSeen = it }
                )
                CheckupAudienceSelector(
                    label = "Profile picture & Banner",
                    selectedKey = photo,
                    accentColor = accentColor,
                    onChange = { photo = it }
                )
                CheckupAudienceSelector(
                    label = "About (Bio & @username)",
                    selectedKey = about,
                    accentColor = accentColor,
                    onChange = { about = it }
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { receipts = !receipts }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Read receipts",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.onSurface
                    )
                    Switch(
                        checked = receipts,
                        onCheckedChange = { receipts = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureWhite,
                            checkedTrackColor = accentColor
                        )
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(lastSeen, photo, about, receipts) },
                colors = ButtonDefaults.buttonColors(containerColor = accentColor, contentColor = PureWhite),
                modifier = Modifier.testTag("privacy_checkup_apply_button")
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Privacy")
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
private fun CheckupAudienceSelector(
    label: String,
    selectedKey: String,
    accentColor: Color,
    onChange: (String) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            color = colors.onSurface
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            PrivacyAudience.entries.forEach { option ->
                val selected = option.key == selectedKey
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) accentColor else colors.surfaceVariant,
                    border = BorderStroke(1.dp, if (selected) accentColor else colors.outlineVariant),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onChange(option.key) }
                ) {
                    Box(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = option.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) PureWhite else colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlockedAccountsDialog(
    blockedUids: List<String>,
    publicProfiles: List<PublicProfile>,
    onUnblock: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val profileByUid = remember(publicProfiles) { publicProfiles.associateBy { it.uid } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                text = "Blocked Accounts",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.onSurface
            )
        },
        text = {
            if (blockedUids.isEmpty()) {
                Text(
                    text = "You haven't blocked any accounts.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(blockedUids, key = { it }) { uid ->
                        val peer = profileByUid[uid]
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surfaceVariant,
                            border = BorderStroke(1.dp, colors.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UserAvatar(
                                    name = peer?.name ?: "User",
                                    photoUrl = "",
                                    size = 38.dp
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = peer?.name ?: "Blocked User",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = peer?.username?.let { "@$it" } ?: uid.take(10),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onUnblock(uid) },
                                    border = BorderStroke(1.dp, colors.primary),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Unblock", style = MaterialTheme.typography.labelMedium, color = colors.primary)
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
                onClick = onDismiss,
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                Text("Close", color = colors.onSurface)
            }
        }
    )
}
