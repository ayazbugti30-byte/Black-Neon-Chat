package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ModerationAlert
import com.example.data.OwnerConstants
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.theme.BanRed
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftBlueBg
import com.example.ui.theme.SoftRedBg
import com.example.ui.theme.VerifiedBlue

private enum class ModerationFilter {
    PENDING,
    BANNED,
    USERS,
}

@Composable
fun ModerationTabScreen(
    adminUsersState: UiState<List<UserAccount>>,
    alertsState: UiState<List<ModerationAlert>>,
    onBanUser: (UserAccount, Boolean, String) -> Unit,
    onVerifyUser: (UserAccount, Boolean) -> Unit,
    onResolveAlert: (String, String) -> Unit,
    onCloseToChats: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var selectedFilter by remember { mutableStateOf(ModerationFilter.USERS) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedUserUidForModal by remember { mutableStateOf<String?>(null) }

    val users = (adminUsersState as? UiState.Success)?.data ?: emptyList()
    val alerts = (alertsState as? UiState.Success)?.data ?: emptyList()

    val pendingAlerts = remember(alerts) { alerts.filter { it.status == "pending" } }
    val bannedUsers = remember(users) { users.filter { it.effectiveBanned } }

    val modalUser = remember(users, selectedUserUidForModal) {
        selectedUserUidForModal?.let { uid -> users.firstOrNull { it.uid == uid } }
    }

    if (modalUser != null) {
        UserModerationActionModal(
            user = modalUser,
            onToggleVerify = { onVerifyUser(modalUser, !modalUser.isVerified) },
            onBanImmediately = {
                onBanUser(
                    modalUser,
                    true,
                    "Banned by moderator"
                )
            },
            onUnban = { onBanUser(modalUser, false, "") },
            onDismiss = { selectedUserUidForModal = null }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Admin Moderation Alerts Header
        Surface(
            color = PureBlack,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Admin Shield",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Moderation Alerts",
                            style = MaterialTheme.typography.titleLarge,
                            color = PureWhite,
                            maxLines = 2
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.VerifiedUser,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "Locked to ${OwnerConstants.OWNER_EMAIL}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.15f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(OnlineEmerald)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Live Sync",
                                style = MaterialTheme.typography.labelMedium,
                                color = PureWhite
                            )
                        }
                    }
                    IconButton(onClick = onCloseToChats) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Close moderation",
                            tint = PureWhite
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HeaderStatCard(
                        count = pendingAlerts.size,
                        label = "Pending",
                        countColor = PendingAmber,
                        selected = selectedFilter == ModerationFilter.PENDING,
                        onClick = { selectedFilter = ModerationFilter.PENDING },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mod_stat_pending")
                    )
                    HeaderStatCard(
                        count = bannedUsers.size,
                        label = "Banned",
                        countColor = BanRed,
                        selected = selectedFilter == ModerationFilter.BANNED,
                        onClick = { selectedFilter = ModerationFilter.BANNED },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mod_stat_banned")
                    )
                    HeaderStatCard(
                        count = users.size,
                        label = "Users",
                        countColor = PureWhite,
                        selected = selectedFilter == ModerationFilter.USERS,
                        onClick = { selectedFilter = ModerationFilter.USERS },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mod_stat_users")
                    )
                }
            }
        }

        // Filter Chips Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ModerationFilterChip(
                text = "Pending (${pendingAlerts.size})",
                selected = selectedFilter == ModerationFilter.PENDING,
                onClick = { selectedFilter = ModerationFilter.PENDING },
                testTag = "mod_chip_pending"
            )
            ModerationFilterChip(
                text = "Banned (${bannedUsers.size})",
                selected = selectedFilter == ModerationFilter.BANNED,
                onClick = { selectedFilter = ModerationFilter.BANNED },
                testTag = "mod_chip_banned"
            )
            ModerationFilterChip(
                text = "Users (${users.size})",
                selected = selectedFilter == ModerationFilter.USERS,
                onClick = { selectedFilter = ModerationFilter.USERS },
                testTag = "mod_chip_users"
            )
        }

        // Search Box
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    "Search name, @username, email, or UID...",
                    color = colors.onSurfaceVariant
                )
            },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = colors.onSurface)
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(Icons.Filled.Close, contentDescription = "Clear search", tint = colors.onSurface)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primary,
                unfocusedBorderColor = colors.outlineVariant,
                focusedContainerColor = colors.surface,
                unfocusedContainerColor = colors.surface,
                focusedTextColor = colors.onSurface,
                unfocusedTextColor = colors.onSurface,
                cursorColor = colors.primary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("moderation_search_input")
        )

        Spacer(Modifier.height(12.dp))

        val q = searchQuery.trim().lowercase()

        when {
            adminUsersState is UiState.Loading || alertsState is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary)
                }
            }
            selectedFilter == ModerationFilter.PENDING -> {
                val filteredAlerts = pendingAlerts.filter {
                    q.isEmpty() ||
                        it.targetName.lowercase().contains(q) ||
                        it.targetUsername.lowercase().contains(q) ||
                        it.targetUid.lowercase().contains(q) ||
                        it.reason.lowercase().contains(q)
                }
                if (filteredAlerts.isEmpty()) {
                    ModerationEmptyState("No pending moderation alerts")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredAlerts, key = { it.id }) { alert ->
                            val targetUser = users.firstOrNull { it.uid == alert.targetUid }
                            PendingAlertCard(
                                alert = alert,
                                onBan = {
                                    if (targetUser != null && !targetUser.isOwner) {
                                        onBanUser(targetUser, true, alert.reason)
                                    }
                                    onResolveAlert(alert.id, "resolved")
                                },
                                onDismiss = { onResolveAlert(alert.id, "dismissed") }
                            )
                        }
                    }
                }
            }
            else -> {
                val baseList = if (selectedFilter == ModerationFilter.BANNED) bannedUsers else users
                val filteredUsers = baseList.filter {
                    q.isEmpty() ||
                        it.name.lowercase().contains(q) ||
                        it.username.lowercase().contains(q) ||
                        it.uid.lowercase().contains(q) ||
                        it.email.lowercase().contains(q) ||
                        it.banReason.lowercase().contains(q)
                }
                if (filteredUsers.isEmpty()) {
                    ModerationEmptyState(
                        if (selectedFilter == ModerationFilter.BANNED) "No banned users" else "No matching users"
                    )
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(filteredUsers, key = { it.uid }) { user ->
                            ModerationUserCard(
                                user = user,
                                onSelectUser = { selectedUserUidForModal = user.uid },
                                onBanOrUnbanImmediate = {
                                    if (user.effectiveBanned) {
                                        onBanUser(user, false, "")
                                    } else {
                                        onBanUser(
                                            user,
                                            true,
                                            "Banned by moderator"
                                        )
                                    }
                                },
                                onToggleVerify = {
                                    onVerifyUser(user, !user.isVerified)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserModerationActionModal(
    user: UserAccount,
    onToggleVerify: () -> Unit,
    onBanImmediately: () -> Unit,
    onUnban: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = colors.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                UserAvatar(name = user.name, photoUrl = user.photoURL, size = 48.dp)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.name.ifBlank { "Neon User" },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (user.hasVerifiedBadge) {
                            Spacer(Modifier.width(5.dp))
                            VerifiedBadgeIcon(size = 18.dp)
                        }
                    }
                    Text(
                        text = "@${user.username}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceVariant,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (user.email.isNotBlank()) {
                            Text(
                                text = "Google Account: ${user.email}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "Firebase UID: ${user.uid}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                user.effectiveBanned -> "Status: BANNED (Blocked from Google Sign-In & App)"
                                user.hasVerifiedBadge -> "Status: Active • Verified Blue Tick"
                                else -> "Status: Active"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = when {
                                user.effectiveBanned -> BanRed
                                user.hasVerifiedBadge -> VerifiedBlue
                                else -> OnlineEmerald
                            }
                        )
                    }
                }

                if (!user.isOwner) {
                    HorizontalDivider(color = colors.outlineVariant)

                    OutlinedButton(
                        onClick = onToggleVerify,
                        border = BorderStroke(1.5.dp, colors.primary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.onSurface
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("modal_verify_toggle_${user.uid}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = if (user.isVerified) VerifiedBlue else colors.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (user.isVerified) "Remove Blue Tick" else "Add Blue Tick",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    if (!user.effectiveBanned) {
                        Button(
                            onClick = {
                                onBanImmediately()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BanRed,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("modal_ban_account_${user.uid}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Block,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Ban Account",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                onUnban()
                                onDismiss()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = colors.primary,
                                contentColor = colors.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("modal_unban_account_${user.uid}")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Unban Account",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Protected Owner Account — cannot be banned or restricted.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                border = BorderStroke(1.dp, colors.outlineVariant),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface)
            ) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun HeaderStatCard(
    count: Int,
    label: String,
    countColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = if (selected) 0.16f else 0.08f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) PureWhite else Color.White.copy(alpha = 0.22f)
        ),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = countColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = PureWhite.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun ModerationFilterChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.primary else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) colors.onPrimary else colors.onSurface,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun ModerationUserCard(
    user: UserAccount,
    onSelectUser: () -> Unit,
    onBanOrUnbanImmediate: () -> Unit,
    onToggleVerify: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelectUser)
            .testTag("mod_user_card_${user.uid}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                UserAvatar(
                    name = user.name,
                    photoUrl = user.photoURL,
                    size = 46.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = user.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (user.hasVerifiedBadge) {
                            Spacer(Modifier.width(4.dp))
                            VerifiedBadgeIcon(size = 16.dp)
                        }
                    }
                    Text(
                        text = "@${user.username}" + if (user.email.isNotBlank()) " • ${user.email}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "ID: ${user.uid}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = when {
                        user.effectiveBanned -> SoftRedBg
                        user.hasVerifiedBadge -> SoftBlueBg
                        else -> colors.surfaceVariant
                    }
                ) {
                    Text(
                        text = when {
                            user.effectiveBanned -> "Banned"
                            user.hasVerifiedBadge -> "Verified"
                            else -> "Active"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = when {
                            user.effectiveBanned -> BanRed
                            user.hasVerifiedBadge -> VerifiedBlue
                            else -> colors.onSurface
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (user.effectiveBanned && user.banReason.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Ban reason: ${OwnerConstants.sanitizeBanNotice(user.banReason)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = BanRed
                )
            }

            if (!user.isOwner) {
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleVerify,
                        border = BorderStroke(1.dp, colors.primary),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = colors.onSurface
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mod_verify_${user.uid}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = null,
                            tint = if (user.isVerified) VerifiedBlue else colors.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (user.isVerified) "Remove Blue Tick" else "Add Blue Tick",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onBanOrUnbanImmediate,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (user.effectiveBanned) colors.primary else BanRed,
                            contentColor = if (user.effectiveBanned) colors.onPrimary else PureWhite
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mod_ban_${user.uid}")
                    ) {
                        Icon(
                            imageVector = if (user.effectiveBanned) Icons.Filled.Check else Icons.Filled.Block,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (user.effectiveBanned) "Unban" else "Ban Account",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Protected Owner Account — cannot be banned or restricted",
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PendingAlertCard(
    alert: ModerationAlert,
    onBan: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${alert.targetName} (@${alert.targetUsername})",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )
                    Text(
                        text = "Reported by ${alert.reporterName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFFFFBEB)
                ) {
                    Text(
                        text = "Pending",
                        style = MaterialTheme.typography.labelMedium,
                        color = PendingAmber,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Reason: ${alert.reason}",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurface
            )
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onDismiss,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Dismiss")
                }
                Button(
                    onClick = onBan,
                    colors = ButtonDefaults.buttonColors(containerColor = BanRed, contentColor = PureWhite),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ban Account")
                }
            }
        }
    }
}

@Composable
private fun ModerationEmptyState(message: String) {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Filled.Shield,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurfaceVariant
            )
        }
    }
}
