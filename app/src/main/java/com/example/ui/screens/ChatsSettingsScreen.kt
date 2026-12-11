package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEmotions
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ChatFontSizeOption
import com.example.ui.theme.ChatFontStyleOption
import com.example.ui.theme.ChatPreferences
import com.example.ui.theme.ChatReactionCatalog
import com.example.ui.theme.LocalIsLightTheme
import com.example.ui.theme.PureWhite

@Composable
fun ChatsSettingsScreen(
    chatPrefs: ChatPreferences,
    onUpdatePrefs: (ChatPreferences) -> Unit,
    onBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val isLight = LocalIsLightTheme.current
    val toggleAccent = if (isLight) Color(0xFF15803D) else Color(0xFF4ADE80)

    var showFontSizeDialog by remember { mutableStateOf(false) }
    var showFontStyleDialog by remember { mutableStateOf(false) }
    var showDefaultReactionDialog by remember { mutableStateOf(false) }

    BackHandler(onBack = onBack)

    if (showFontSizeDialog) {
        AlertDialog(
            onDismissRequest = { showFontSizeDialog = false },
            containerColor = colors.surface,
            title = { Text("Font size", color = colors.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChatFontSizeOption.entries.forEach { opt ->
                        val selected = chatPrefs.fontSize == opt
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onUpdatePrefs(chatPrefs.copy(fontSize = opt))
                                    showFontSizeDialog = false
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("font_size_option_${opt.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onUpdatePrefs(chatPrefs.copy(fontSize = opt))
                                    showFontSizeDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = toggleAccent)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Sample chat message",
                                    fontSize = opt.messageFontSize,
                                    lineHeight = opt.messageLineHeight,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(
                    onClick = { showFontSizeDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Close", color = colors.onSurface)
                }
            }
        )
    }

    if (showFontStyleDialog) {
        AlertDialog(
            onDismissRequest = { showFontStyleDialog = false },
            containerColor = colors.surface,
            title = { Text("Font style", color = colors.onSurface, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    ChatFontStyleOption.entries.forEach { opt ->
                        val selected = chatPrefs.fontStyle == opt
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onUpdatePrefs(chatPrefs.copy(fontStyle = opt))
                                    showFontStyleDialog = false
                                }
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                                .testTag("font_style_option_${opt.id}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = {
                                    onUpdatePrefs(chatPrefs.copy(fontStyle = opt))
                                    showFontStyleDialog = false
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = toggleAccent)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = opt.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = opt.sampleText,
                                    fontFamily = opt.fontFamily,
                                    fontSize = 14.sp,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                OutlinedButton(
                    onClick = { showFontStyleDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Close", color = colors.onSurface)
                }
            }
        )
    }

    if (showDefaultReactionDialog) {
        AlertDialog(
            onDismissRequest = { showDefaultReactionDialog = false },
            containerColor = colors.surface,
            title = {
                Text("Default reactions", color = colors.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Your default reaction appears first when pressing and holding any chat message.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ChatReactionCatalog.emojis.chunked(5).forEach { rowEmojis ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly
                            ) {
                                rowEmojis.forEach { emoji ->
                                    val selected = chatPrefs.defaultReaction == emoji
                                    Surface(
                                        shape = CircleShape,
                                        color = if (selected) toggleAccent.copy(alpha = 0.2f) else colors.surfaceVariant,
                                        border = BorderStroke(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) toggleAccent else colors.outlineVariant
                                        ),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                onUpdatePrefs(chatPrefs.copy(defaultReaction = emoji))
                                                showDefaultReactionDialog = false
                                            }
                                            .testTag("default_reaction_choice_$emoji")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(text = emoji, fontSize = 22.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showDefaultReactionDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
                ) {
                    Text("Done")
                }
            }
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
                        modifier = Modifier.testTag("chats_settings_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.onSurface
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Chats",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.onSurface
                    )
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Chat settings",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 56.dp, end = 20.dp, top = 16.dp, bottom = 6.dp)
            )

            // Enter is send
            ChatSettingsSwitchRow(
                title = "Enter is send",
                subtitle = "Enter key will send your message",
                checked = chatPrefs.enterIsSend,
                accentColor = toggleAccent,
                onCheckedChange = { onUpdatePrefs(chatPrefs.copy(enterIsSend = it)) },
                testTag = "chats_setting_enter_is_send"
            )

            // Media visibility
            ChatSettingsSwitchRow(
                title = "Media visibility",
                subtitle = "Show newly downloaded media in your device's gallery",
                checked = chatPrefs.mediaVisibility,
                accentColor = toggleAccent,
                onCheckedChange = { onUpdatePrefs(chatPrefs.copy(mediaVisibility = it)) },
                testTag = "chats_setting_media_visibility"
            )

            // Font size
            ChatSettingsClickableRow(
                title = "Font size",
                subtitle = chatPrefs.fontSize.label,
                onClick = { showFontSizeDialog = true },
                testTag = "chats_setting_font_size"
            )

            // Font style
            ChatSettingsClickableRow(
                title = "Font style",
                subtitle = chatPrefs.fontStyle.label,
                onClick = { showFontStyleDialog = true },
                testTag = "chats_setting_font_style"
            )

            // Default reactions
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDefaultReactionDialog = true }
                    .padding(horizontal = 18.dp, vertical = 16.dp)
                    .testTag("chats_setting_default_reaction"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.EmojiEmotions,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Default reactions",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colors.surfaceVariant,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = chatPrefs.defaultReaction, fontSize = 18.sp)
                    }
                }
            }

            // Voice message transcripts
            ChatSettingsSwitchRow(
                title = "Voice message transcripts",
                subtitle = "Read new voice messages",
                checked = chatPrefs.voiceTranscripts,
                accentColor = toggleAccent,
                onCheckedChange = { onUpdatePrefs(chatPrefs.copy(voiceTranscripts = it)) },
                testTag = "chats_setting_voice_transcripts"
            )

            // Recent media suggestions
            ChatSettingsSwitchRow(
                title = "Recent media suggestions",
                subtitle = "Show recently captured photos in chats for quicker sharing",
                checked = chatPrefs.recentMediaSuggestions,
                accentColor = toggleAccent,
                onCheckedChange = { onUpdatePrefs(chatPrefs.copy(recentMediaSuggestions = it)) },
                testTag = "chats_setting_recent_media"
            )

            HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(vertical = 10.dp))

            Text(
                text = "Archived chats",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.onSurfaceVariant,
                modifier = Modifier.padding(start = 56.dp, end = 20.dp, top = 8.dp, bottom = 6.dp)
            )

            // Keep chats archived
            ChatSettingsSwitchRow(
                title = "Keep chats archived",
                subtitle = "Archived chats will remain archived when you receive a new message",
                checked = chatPrefs.keepChatsArchived,
                accentColor = toggleAccent,
                onCheckedChange = { onUpdatePrefs(chatPrefs.copy(keepChatsArchived = it)) },
                testTag = "chats_setting_keep_archived"
            )

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ChatSettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    accentColor: Color,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(start = 56.dp, end = 18.dp, top = 14.dp, bottom = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
                color = colors.onSurfaceVariant
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureWhite,
                checkedTrackColor = accentColor,
                uncheckedThumbColor = colors.onSurfaceVariant,
                uncheckedTrackColor = colors.surfaceVariant,
                uncheckedBorderColor = colors.outlineVariant
            )
        )
    }
}

@Composable
private fun ChatSettingsClickableRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 56.dp, end = 18.dp, top = 14.dp, bottom = 14.dp)
            .testTag(testTag)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.onSurface
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant
        )
    }
}
