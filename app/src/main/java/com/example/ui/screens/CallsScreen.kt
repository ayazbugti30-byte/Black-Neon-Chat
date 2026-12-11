package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.automirrored.filled.CallMade
import androidx.compose.material.icons.automirrored.filled.CallMissed
import androidx.compose.material.icons.automirrored.filled.CallReceived
import androidx.compose.material.icons.filled.Call
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.CallDirection
import com.example.data.CallSession
import com.example.data.PrivacyPolicyHelper
import com.example.data.PublicProfile
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.summarizeCallStats
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.formatTimestampShort
import com.example.ui.theme.BanRed
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.VerifiedBlue

private enum class CallHistoryFilter(val label: String) {
    ALL("All"),
    INCOMING("Incoming"),
    OUTGOING("Outgoing"),
    MISSED("Missed"),
}

@Composable
fun CallsTabScreen(
    currentUser: UserAccount,
    callsState: UiState<List<CallSession>>,
    publicProfiles: List<PublicProfile>,
    viewerContactUids: Set<String> = emptySet(),
    onStartCall: (peerUid: String, peerName: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    var activeFilter by remember { mutableStateOf(CallHistoryFilter.ALL) }
    var showNewCallDialog by remember { mutableStateOf(false) }
    var pendingCallTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val target = pendingCallTarget
        pendingCallTarget = null
        if (granted && target != null) {
            onStartCall(target.first, target.second)
        }
    }

    val initiateCallWithPermission: (String, String) -> Unit = { peerUid, peerName ->
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onStartCall(peerUid, peerName)
        } else {
            pendingCallTarget = peerUid to peerName
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val calls = (callsState as? UiState.Success)?.data ?: emptyList()
    val stats = remember(calls, currentUser.uid) {
        summarizeCallStats(calls, currentUser.uid)
    }
    val profileMap = remember(publicProfiles) {
        publicProfiles.associateBy { it.uid }
    }

    val filteredCalls = remember(calls, activeFilter, currentUser.uid) {
        when (activeFilter) {
            CallHistoryFilter.ALL -> calls
            CallHistoryFilter.INCOMING -> calls.filter { it.calleeUid == currentUser.uid }
            CallHistoryFilter.OUTGOING -> calls.filter { it.callerUid == currentUser.uid }
            CallHistoryFilter.MISSED -> calls.filter { it.isMissedFor(currentUser.uid) }
        }
    }

    if (showNewCallDialog) {
        val callablePeers = remember(publicProfiles, currentUser.uid, currentUser.blockedUids) {
            publicProfiles.filter {
                it.uid != currentUser.uid &&
                    (!it.isBanned || it.isOwnerAccount) &&
                    it.uid !in currentUser.blockedUids
            }
        }
        AlertDialog(
            onDismissRequest = { showNewCallDialog = false },
            containerColor = colors.surface,
            title = {
                Text("Start Voice Call", color = colors.onSurface, fontWeight = FontWeight.Bold)
            },
            text = {
                if (callablePeers.isEmpty()) {
                    Text(
                        text = "No contacts available to call yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(280.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(callablePeers, key = { it.uid }) { peer ->
                            val visiblePhoto = PrivacyPolicyHelper.visiblePhotoUrl(peer, peer.photoURL, currentUser.uid, viewerContactUids)
                            val canSeeOnline = PrivacyPolicyHelper.canSeeLastSeenOrOnline(peer, currentUser.uid, viewerContactUids)
                            val canSeeAbout = PrivacyPolicyHelper.canSeeAbout(peer, currentUser.uid, viewerContactUids)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surfaceVariant,
                                border = BorderStroke(1.dp, colors.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showNewCallDialog = false
                                        initiateCallWithPermission(peer.uid, peer.name)
                                    }
                                    .testTag("new_call_peer_${peer.uid}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    UserAvatar(
                                        name = peer.name,
                                        photoUrl = visiblePhoto,
                                        size = 42.dp,
                                        isOnline = canSeeOnline && peer.isOnline,
                                        showOnlineDot = canSeeOnline
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = peer.name,
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                color = colors.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (peer.hasVerifiedBadge) {
                                                Spacer(Modifier.width(4.dp))
                                                VerifiedBadgeIcon(size = 15.dp)
                                            }
                                        }
                                        if (canSeeAbout && peer.username.isNotBlank()) {
                                            Text(
                                                text = "@${peer.username}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = colors.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Call ${peer.name}",
                                        tint = colors.primary,
                                        modifier = Modifier.size(20.dp)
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
                    onClick = { showNewCallDialog = false },
                    border = BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Text("Close", color = colors.onSurface)
                }
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // Header
        Surface(color = colors.surface, modifier = Modifier.fillMaxWidth()) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Calls",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface
                    )
                    Button(
                        onClick = { showNewCallDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary
                        ),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("calls_new_call_button")
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("New Call", style = MaterialTheme.typography.labelLarge)
                    }
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
        }

        // Call Counters: Incoming, Outgoing, Missed
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CallSummaryCounterCard(
                count = stats.incomingCount,
                label = "Incoming",
                icon = Icons.AutoMirrored.Filled.CallReceived,
                accentColor = OnlineEmerald,
                selected = activeFilter == CallHistoryFilter.INCOMING,
                onClick = {
                    activeFilter = if (activeFilter == CallHistoryFilter.INCOMING) {
                        CallHistoryFilter.ALL
                    } else {
                        CallHistoryFilter.INCOMING
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("calls_counter_incoming")
            )
            CallSummaryCounterCard(
                count = stats.outgoingCount,
                label = "Outgoing",
                icon = Icons.AutoMirrored.Filled.CallMade,
                accentColor = VerifiedBlue,
                selected = activeFilter == CallHistoryFilter.OUTGOING,
                onClick = {
                    activeFilter = if (activeFilter == CallHistoryFilter.OUTGOING) {
                        CallHistoryFilter.ALL
                    } else {
                        CallHistoryFilter.OUTGOING
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("calls_counter_outgoing")
            )
            CallSummaryCounterCard(
                count = stats.missedCount,
                label = "Missed",
                icon = Icons.AutoMirrored.Filled.CallMissed,
                accentColor = BanRed,
                selected = activeFilter == CallHistoryFilter.MISSED,
                onClick = {
                    activeFilter = if (activeFilter == CallHistoryFilter.MISSED) {
                        CallHistoryFilter.ALL
                    } else {
                        CallHistoryFilter.MISSED
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("calls_counter_missed")
            )
        }

        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val counts = mapOf(
                CallHistoryFilter.ALL to calls.size,
                CallHistoryFilter.INCOMING to stats.incomingCount,
                CallHistoryFilter.OUTGOING to stats.outgoingCount,
                CallHistoryFilter.MISSED to stats.missedCount
            )
            CallHistoryFilter.entries.forEach { filter ->
                val selected = activeFilter == filter
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) colors.primary else colors.surface,
                    border = BorderStroke(1.dp, if (selected) colors.primary else colors.outlineVariant),
                    modifier = Modifier
                        .clickable { activeFilter = filter }
                        .testTag("calls_filter_${filter.name.lowercase()}")
                ) {
                    Text(
                        text = "${filter.label} (${counts[filter] ?: 0})",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) colors.onPrimary else colors.onSurface,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        when (callsState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = colors.primary)
                }
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = callsState.message,
                        color = BanRed,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
            is UiState.Success -> {
                if (filteredCalls.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Call,
                                contentDescription = null,
                                tint = colors.onSurfaceVariant,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = if (activeFilter == CallHistoryFilter.ALL) "No call history yet" else "No ${activeFilter.label.lowercase()} calls",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Tap New Call above or call someone from a chat to see your calls synced live.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(filteredCalls, key = { it.id }) { call ->
                            val peerUid = call.peerUidFor(currentUser.uid)
                            val peerProfile = profileMap[peerUid]
                            val peerName = peerProfile?.name?.takeIf { it.isNotBlank() }
                                ?: call.peerNameFor(currentUser.uid)
                            val visiblePhoto = PrivacyPolicyHelper.visiblePhotoUrl(peerProfile, "", currentUser.uid, viewerContactUids)
                            val canSeeOnline = PrivacyPolicyHelper.canSeeLastSeenOrOnline(peerProfile, currentUser.uid, viewerContactUids)
                            val canSeeAbout = PrivacyPolicyHelper.canSeeAbout(peerProfile, currentUser.uid, viewerContactUids)
                            CallHistoryRow(
                                call = call,
                                currentUid = currentUser.uid,
                                peerName = peerName,
                                peerUsername = if (canSeeAbout) peerProfile?.username ?: "" else "",
                                peerPhoto = visiblePhoto,
                                peerVerified = peerProfile?.hasVerifiedBadge == true,
                                peerOnline = canSeeOnline && (peerProfile?.isOnline == true),
                                showOnlineDot = canSeeOnline,
                                canCallBack = peerProfile == null || !peerProfile.isBanned || peerProfile.isOwnerAccount,
                                onCallBack = {
                                    if (peerUid.isNotBlank()) {
                                        initiateCallWithPermission(peerUid, peerName)
                                    }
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
private fun CallSummaryCounterCard(
    count: Int,
    label: String,
    icon: ImageVector,
    accentColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (selected) colors.primaryContainer else colors.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) colors.primary else colors.outlineVariant
        ),
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.onSurface
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CallHistoryRow(
    call: CallSession,
    currentUid: String,
    peerName: String,
    peerUsername: String,
    peerPhoto: String,
    peerVerified: Boolean,
    peerOnline: Boolean,
    showOnlineDot: Boolean,
    canCallBack: Boolean,
    onCallBack: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val direction = call.directionFor(currentUid)
    val isMissed = call.isMissedFor(currentUid)

    val statusIcon = when {
        isMissed -> Icons.AutoMirrored.Filled.CallMissed
        direction == CallDirection.INCOMING -> Icons.AutoMirrored.Filled.CallReceived
        else -> Icons.AutoMirrored.Filled.CallMade
    }
    val statusTint = when {
        isMissed -> BanRed
        call.status == "ringing" -> PendingAmber
        direction == CallDirection.INCOMING -> OnlineEmerald
        else -> VerifiedBlue
    }
    val statusText = when {
        isMissed -> "Missed incoming call"
        direction == CallDirection.INCOMING && call.status == "ringing" -> "Incoming call • Ringing"
        direction == CallDirection.INCOMING -> "Incoming voice call"
        call.status == "declined" -> "Outgoing • No answer"
        call.status == "ringing" -> "Outgoing • Calling"
        else -> "Outgoing voice call"
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("call_history_item_${call.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UserAvatar(
                name = peerName,
                photoUrl = peerPhoto,
                size = 48.dp,
                isOnline = peerOnline,
                showOnlineDot = showOnlineDot
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = peerName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (isMissed) BanRed else colors.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (peerVerified) {
                        Spacer(Modifier.width(4.dp))
                        VerifiedBadgeIcon(size = 16.dp)
                    }
                    if (peerUsername.isNotBlank()) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "@$peerUsername",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = statusIcon,
                        contentDescription = null,
                        tint = statusTint,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isMissed) BanRed else colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                val ts = formatTimestampShort(call.updatedAt ?: call.createdAt)
                if (ts.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = ts,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
            if (canCallBack) {
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = onCallBack,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                        .testTag("call_back_${call.id}")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = "Call $peerName",
                        tint = colors.onPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
