package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.CallSession
import com.example.data.PrivacyPolicyHelper
import com.example.data.PublicProfile
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.theme.BanRed
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.delay

@Composable
fun FullScreenCallScreen(
    call: CallSession,
    currentUid: String,
    viewerContactUids: Set<String> = emptySet(),
    peerProfile: PublicProfile?,
    isWhiteTheme: Boolean,
    onAnswer: () -> Unit,
    onEndOrDecline: () -> Unit,
) {
    val context = LocalContext.current
    val isIncoming = call.calleeUid == currentUid
    val peerName = if (isIncoming) call.callerName else call.calleeName
    val peerPhoto = PrivacyPolicyHelper.visiblePhotoUrl(peerProfile, "", currentUid, viewerContactUids)
    val canSeeAbout = PrivacyPolicyHelper.canSeeAbout(peerProfile, currentUid, viewerContactUids)
    val peerUsername = if (canSeeAbout) peerProfile?.username ?: "" else ""
    val isPeerVerified = peerProfile?.hasVerifiedBadge ?: false

    var isMuted by remember(call.id) { mutableStateOf(false) }
    var isSpeaker by remember(call.id) { mutableStateOf(false) }
    var isVideoOn by remember(call.id) { mutableStateOf(false) }
    var showMoreMenu by remember { mutableStateOf(false) }
    var activeDurationSec by remember(call.id) { mutableIntStateOf(0) }

    // Active call timer
    LaunchedEffect(call.status) {
        if (call.status == "active") {
            while (true) {
                delay(1000L)
                activeDurationSec++
            }
        }
    }

    val answerPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onAnswer() else Toast.makeText(context, "Microphone permission required", Toast.LENGTH_SHORT).show()
    }

    // Breathing pulse animation around center avatar
    val pulseTransition = rememberInfiniteTransition(label = "call_avatar_pulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    // Palette depending on White (Light) vs Black (Dark) theme toggle
    val bgColor = if (isWhiteTheme) Color(0xFFF8FAFC) else PureBlack
    val textColor = if (isWhiteTheme) PureBlack else PureWhite
    val subTextColor = if (isWhiteTheme) Color(0xFF475569) else PureWhite.copy(alpha = 0.72f)
    val dockBgColor = if (isWhiteTheme) Color(0xFFFFFFFF) else Color(0xFF1E242B)
    val dockBorderColor = if (isWhiteTheme) Color(0xFFE2E8F0) else Color(0xFF334155)
    val controlBtnBg = if (isWhiteTheme) Color(0xFFF1F5F9) else Color(0xFF28333E)
    val controlBtnTint = if (isWhiteTheme) Color(0xFF0F172A) else PureWhite

    Dialog(
        onDismissRequest = onEndOrDecline,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onEndOrDecline)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgColor)
                .statusBarsPadding()
                .navigationBarsPadding()
                .testTag("full_screen_call_screen")
        ) {
            // Top Section: Security indicator, Peer Name, Status / Timer
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = 28.dp, start = 20.dp, end = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (isWhiteTheme) Color(0xFFE2E8F0) else Color(0xFF1E242B),
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (isWhiteTheme) Color(0xFF0F172A) else OnlineEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "End-to-end encrypted",
                            color = subTextColor,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = peerName.ifBlank { "Neon Chat User" },
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 28.sp
                        ),
                        color = textColor,
                        textAlign = TextAlign.Center
                    )
                    if (isPeerVerified) {
                        Spacer(Modifier.width(6.dp))
                        VerifiedBadgeIcon(size = 22.dp)
                    }
                }

                if (peerUsername.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "@$peerUsername",
                        style = MaterialTheme.typography.bodyMedium,
                        color = subTextColor
                    )
                }

                Spacer(Modifier.height(8.dp))

                val statusText = when {
                    call.status == "active" -> {
                        val mins = activeDurationSec / 60
                        val secs = activeDurationSec % 60
                        String.format("%02d:%02d", mins, secs)
                    }
                    isIncoming -> "Incoming Neon Voice Call..."
                    else -> "Calling..."
                }

                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = if (call.status == "active") FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (call.status == "active") OnlineEmerald else subTextColor
                )
            }

            // Center Section: Prominent Circular Profile Photo with glowing/breathing ring
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 60.dp),
                contentAlignment = Alignment.Center
            ) {
                // Subtle pulse ring for ringing/calling state
                if (call.status == "ringing") {
                    Box(
                        modifier = Modifier
                            .size((160 * pulseScale).dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        (if (isWhiteTheme) Color(0xFF38BDF8) else Color(0xFF00F0FF)).copy(alpha = 0.28f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                Box(
                    modifier = Modifier
                        .size(144.dp)
                        .clip(CircleShape)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(
                                listOf(Color(0xFF00F0FF), Color(0xFF8B5CF6), Color(0xFFEC4899))
                            ),
                            shape = CircleShape
                        )
                ) {
                    UserAvatar(
                        name = peerName.ifBlank { "Neon" },
                        photoUrl = peerPhoto,
                        size = 144.dp,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Bottom Section: Rounded Control Dock & End / Answer actions
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (isIncoming && call.status == "ringing") {
                    // Incoming call: Big Accept & Decline buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = BanRed,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .clickable { onEndOrDecline() }
                                    .testTag("call_decline_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.CallEnd,
                                        contentDescription = "Decline Call",
                                        tint = PureWhite,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Decline", color = textColor, style = MaterialTheme.typography.labelMedium)
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Surface(
                                shape = CircleShape,
                                color = OnlineEmerald,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) onAnswer() else answerPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                    .testTag("call_answer_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Call,
                                        contentDescription = "Answer Call",
                                        tint = PureWhite,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Accept", color = textColor, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                } else {
                    // Active or Outgoing Call: Rounded Dock with Speaker, Video, Mute, More, Share
                    Surface(
                        shape = RoundedCornerShape(28.dp),
                        color = dockBgColor,
                        border = BorderStroke(1.dp, dockBorderColor),
                        shadowElevation = if (isWhiteTheme) 8.dp else 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CallDockButton(
                                icon = if (isSpeaker) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                label = "Speaker",
                                isActive = isSpeaker,
                                bgColor = controlBtnBg,
                                tint = controlBtnTint,
                                onClick = {
                                    isSpeaker = !isSpeaker
                                    Toast.makeText(context, if (isSpeaker) "Speaker ON" else "Speaker OFF", Toast.LENGTH_SHORT).show()
                                }
                            )

                            CallDockButton(
                                icon = if (isVideoOn) Icons.Filled.Videocam else Icons.Filled.VideocamOff,
                                label = "Video",
                                isActive = isVideoOn,
                                bgColor = controlBtnBg,
                                tint = controlBtnTint,
                                onClick = {
                                    isVideoOn = !isVideoOn
                                    Toast.makeText(context, if (isVideoOn) "Camera enabled" else "Camera disabled", Toast.LENGTH_SHORT).show()
                                }
                            )

                            CallDockButton(
                                icon = if (isMuted) Icons.Filled.MicOff else Icons.Filled.Mic,
                                label = "Mute",
                                isActive = isMuted,
                                bgColor = controlBtnBg,
                                tint = controlBtnTint,
                                onClick = {
                                    isMuted = !isMuted
                                    Toast.makeText(context, if (isMuted) "Microphone Muted" else "Microphone Unmuted", Toast.LENGTH_SHORT).show()
                                }
                            )

                            Box {
                                CallDockButton(
                                    icon = Icons.Filled.MoreHoriz,
                                    label = "More",
                                    isActive = false,
                                    bgColor = controlBtnBg,
                                    tint = controlBtnTint,
                                    onClick = { showMoreMenu = true }
                                )
                                DropdownMenu(
                                    expanded = showMoreMenu,
                                    onDismissRequest = { showMoreMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Audio Route (Earpiece/Speaker)") },
                                        onClick = {
                                            showMoreMenu = false
                                            isSpeaker = !isSpeaker
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Mute All Audio") },
                                        onClick = {
                                            showMoreMenu = false
                                            isMuted = true
                                        }
                                    )
                                }
                            }

                            CallDockButton(
                                icon = Icons.Filled.Share,
                                label = "Share",
                                isActive = false,
                                bgColor = controlBtnBg,
                                tint = controlBtnTint,
                                onClick = {
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, "Join my voice call with $peerName on Neon Chat!")
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Call Link"))
                                }
                            )
                        }
                    }

                    // Prominent Red End Call Button
                    Surface(
                        shape = CircleShape,
                        color = BanRed,
                        modifier = Modifier
                            .size(68.dp)
                            .clip(CircleShape)
                            .clickable { onEndOrDecline() }
                            .testTag("call_end_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.CallEnd,
                                contentDescription = "End Call",
                                tint = PureWhite,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CallDockButton(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    bgColor: Color,
    tint: Color,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Surface(
            shape = CircleShape,
            color = if (isActive) Color(0xFF00F0FF) else bgColor,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (isActive) PureBlack else tint,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = tint,
            fontWeight = FontWeight.Medium
        )
    }
}
