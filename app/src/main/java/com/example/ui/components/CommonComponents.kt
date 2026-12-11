package com.example.ui.components

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.LocalIsLightTheme
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VerifiedBlue
import com.google.firebase.Timestamp
import kotlin.math.cos
import kotlin.math.sin
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AnimatedNeonBrandTitle(
    text: String = "Neon Chat",
    style: TextStyle = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
    colors: List<Color>? = null,
    modifier: Modifier = Modifier,
) {
    val edgeColor = MaterialTheme.colorScheme.onSurface
    val gradientColors = colors ?: remember(edgeColor) {
        listOf(
            edgeColor,
            Color(0xFF1D9BF0),
            Color(0xFF8B5CF6),
            Color(0xFFEC4899),
            Color(0xFFF59E0B),
            Color(0xFF10B981),
            edgeColor,
        )
    }
    val density = LocalDensity.current
    val spanPx = remember(density) { with(density) { 260.dp.toPx() } }
    val infiniteTransition = rememberInfiniteTransition(label = "neon_brand_slide")
    val shiftPx by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = spanPx,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "neon_brand_shift"
    )
    val animatedBrush = Brush.linearGradient(
        colors = gradientColors,
        start = Offset(shiftPx, 0f),
        end = Offset(shiftPx + spanPx, 0f),
        tileMode = TileMode.Repeated
    )
    Text(
        text = text,
        style = style.copy(brush = animatedBrush),
        maxLines = 1,
        modifier = modifier
    )
}

@Composable
fun VerifiedBadgeIcon(
    modifier: Modifier = Modifier,
    size: Dp = 18.dp,
) {
    Icon(
        imageVector = Icons.Filled.Verified,
        contentDescription = "Verified Account",
        tint = VerifiedBlue,
        modifier = modifier.size(size)
    )
}

@Composable
fun AppDataImage(
    imageUrl: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    if (imageUrl.startsWith("data:image")) {
        val bitmap: ImageBitmap? = remember(imageUrl) {
            try {
                val base64Part = imageUrl.substringAfter("base64,", "")
                if (base64Part.isNotEmpty()) {
                    val decoded = Base64.decode(base64Part, Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(decoded, 0, decoded.size)?.asImageBitmap()
                } else null
            } catch (_: Exception) {
                null
            }
        }
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = contentDescription,
                contentScale = contentScale,
                modifier = modifier
            )
        }
    } else if (imageUrl.isNotBlank()) {
        AsyncImage(
            model = imageUrl,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun UserAvatar(
    name: String,
    photoUrl: String,
    size: Dp = 52.dp,
    isOnline: Boolean = false,
    showOnlineDot: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val initial = name.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "N"
    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(colors.surfaceVariant)
                .border(1.dp, colors.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (photoUrl.isNotBlank()) {
                AppDataImage(
                    imageUrl = photoUrl,
                    contentDescription = "$name avatar",
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initial,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = (size.value * 0.38f).sp
                    ),
                    color = colors.onSurface
                )
            }
        }
        if (showOnlineDot && isOnline) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size((size.value * 0.27f).dp.coerceAtLeast(12.dp))
                    .clip(CircleShape)
                    .background(colors.surface)
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(OnlineEmerald)
                )
            }
        }
    }
}

@Composable
fun RotatingStoryAvatar(
    name: String,
    photoUrl: String,
    size: Dp = 92.dp,
    isOnline: Boolean = false,
    showOnlineDot: Boolean = false,
    hasActiveStories: Boolean = true,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "story_ring")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 3600,
                easing = LinearEasing
            )
        ),
        label = "story_ring_rotation"
    )
    val ringColors = remember {
        listOf(
            Color(0xFFFF3B30),
            Color(0xFFFF9500),
            Color(0xFFFFCC00),
            Color(0xFF34C759),
            Color(0xFF007AFF),
            Color(0xFFAF52DE),
            Color(0xFFFF2D55),
            Color(0xFFFF3B30)
        )
    }

    Box(
        modifier = modifier
            .size(if (hasActiveStories) size + 10.dp else size)
            .clip(CircleShape)
            .let { base ->
                if (onClick != null) {
                    base.clickable(onClick = onClick)
                } else base
            },
        contentAlignment = Alignment.Center
    ) {
        if (hasActiveStories) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokePx = 3.5.dp.toPx()
                rotate(rotation) {
                    drawCircle(
                        brush = Brush.sweepGradient(ringColors),
                        radius = (this.size.minDimension - strokePx) / 2f,
                        style = Stroke(width = strokePx)
                    )
                }
            }
        }
        Box(
            modifier = Modifier
                .size(if (hasActiveStories) size + 3.dp else size)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            UserAvatar(
                name = name,
                photoUrl = photoUrl,
                size = if (hasActiveStories) size - 2.dp else size,
                isOnline = isOnline,
                showOnlineDot = showOnlineDot
            )
        }
    }
}

@Composable
fun BannerVisual(
    bannerUrl: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(PureBlack)
    ) {
        if (bannerUrl.isNotBlank()) {
            AppDataImage(
                imageUrl = bannerUrl,
                contentDescription = "Profile Banner",
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0xFF000000), Color(0xFF1A1A1A), Color(0xFF0D0D0D)),
                        start = Offset.Zero,
                        end = Offset(size.width, size.height)
                    )
                )
                val wavePath = Path().apply {
                    moveTo(0f, size.height * 0.65f)
                    cubicTo(
                        size.width * 0.30f, size.height * 0.45f,
                        size.width * 0.65f, size.height * 0.85f,
                        size.width, size.height * 0.55f
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(path = wavePath, color = Color.White.copy(alpha = 0.08f))
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.84f, size.height * 0.25f)
                )
            }
        }
    }
}

@Composable
fun ProfileQrCodeDialog(
    name: String,
    username: String,
    isVerified: Boolean,
    onDismiss: () -> Unit,
) {
    val clipboard = LocalClipboardManager.current
    val shareHandle = "@$username"
    val matrix = remember(username) {
        val grid = Array(15) { BooleanArray(15) }
        val seedBytes = (username.ifBlank { "neonchat" }).toByteArray()
        for (r in 0 until 15) {
            for (c in 0 until 15) {
                val inTopLeft = r < 5 && c < 5
                val inTopRight = r < 5 && c >= 10
                val inBottomLeft = r >= 10 && c < 5
                if (inTopLeft || inTopRight || inBottomLeft) {
                    val localR = if (r >= 10) r - 10 else r
                    val localC = if (c >= 10) c - 10 else c
                    grid[r][c] = localR == 0 || localR == 4 || localC == 0 || localC == 4 || (localR == 2 && localC == 2)
                } else {
                    val idx = (r * 15 + c)
                    val b = seedBytes[idx % seedBytes.size].toInt()
                    grid[r][c] = ((b xor (r * 31 + c * 17)) and 1) == 0
                }
            }
        }
        grid
    }

    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        titleContentColor = colors.onSurface,
        textContentColor = colors.onSurface,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (isVerified) {
                    Spacer(Modifier.width(6.dp))
                    VerifiedBadgeIcon(size = 20.dp)
                }
            }
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = shareHandle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = PureWhite,
                    border = androidx.compose.foundation.BorderStroke(1.dp, colors.outlineVariant)
                ) {
                    Canvas(
                        modifier = Modifier
                            .padding(20.dp)
                            .size(180.dp)
                    ) {
                        val cell = size.width / 15f
                        for (r in 0 until 15) {
                            for (c in 0 until 15) {
                                if (matrix[r][c]) {
                                    drawRect(
                                        color = PureBlack,
                                        topLeft = Offset(c * cell, r * cell),
                                        size = Size(cell * 0.92f, cell * 0.92f)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Share your नियोन चैट handle to connect",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    clipboard.setText(AnnotatedString(shareHandle))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy Handle")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.onSurface)
            ) {
                Text("Close")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateOfBirthPickerDialog(
    initialDob: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val initialMillis = remember(initialDob) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }
            sdf.parse(initialDob)?.time ?: 946684800000L // 2000-01-01
        } catch (_: Exception) {
            946684800000L
        }
    }
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = pickerState.selectedDateMillis ?: initialMillis
                    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }
                    onDateSelected(sdf.format(Date(millis)))
                }
            ) {
                Text("Save", color = colors.primary, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = colors.onSurfaceVariant)
            }
        }
    ) {
        DatePicker(state = pickerState)
    }
}

@Composable
fun WhatsAppDoodleBackground(
    modifier: Modifier = Modifier,
) {
    val isLight = LocalIsLightTheme.current
    val bgColor = if (isLight) Color(0xFFE5DDD5) else Color(0xFF0B141A)
    val doodleInk = if (isLight) Color(0xFF8A7D6B).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.12f)
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        val ink = doodleInk
        val stroke = Stroke(width = 1.6.dp.toPx())
        val step = 88.dp.toPx()
        val cols = (size.width / step).toInt() + 2
        val rows = (size.height / step).toInt() + 2

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val offsetX = c * step + if (r % 2 == 1) step * 0.45f else 0f
                val offsetY = r * step
                val kind = (r * 7 + c * 3) % 6
                val cx = offsetX + step * 0.35f
                val cy = offsetY + step * 0.35f
                val rad = 11.dp.toPx()

                when (kind) {
                    0 -> {
                        // Chat bubble doodle
                        drawRoundRect(
                            color = ink,
                            topLeft = Offset(cx - rad, cy - rad * 0.75f),
                            size = Size(rad * 2f, rad * 1.45f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                            style = stroke
                        )
                        drawLine(
                            color = ink,
                            start = Offset(cx - rad * 0.5f, cy),
                            end = Offset(cx + rad * 0.5f, cy),
                            strokeWidth = 1.4.dp.toPx()
                        )
                    }
                    1 -> {
                        // Star doodle
                        val starPath = Path()
                        for (i in 0 until 10) {
                            val angle = Math.toRadians((i * 36.0) - 90.0)
                            val radius = if (i % 2 == 0) rad else rad * 0.45f
                            val px = cx + (radius * cos(angle)).toFloat()
                            val py = cy + (radius * sin(angle)).toFloat()
                            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                        }
                        starPath.close()
                        drawPath(starPath, color = ink, style = stroke)
                    }
                    2 -> {
                        // Microphone doodle
                        drawRoundRect(
                            color = ink,
                            topLeft = Offset(cx - rad * 0.4f, cy - rad * 0.9f),
                            size = Size(rad * 0.8f, rad * 1.25f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(rad * 0.4f, rad * 0.4f),
                            style = stroke
                        )
                        drawLine(
                            color = ink,
                            start = Offset(cx, cy + rad * 0.4f),
                            end = Offset(cx, cy + rad * 0.95f),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                    3 -> {
                        // Heart doodle
                        val heart = Path().apply {
                            moveTo(cx, cy + rad * 0.8f)
                            cubicTo(cx - rad * 1.3f, cy, cx - rad * 0.9f, cy - rad, cx, cy - rad * 0.35f)
                            cubicTo(cx + rad * 0.9f, cy - rad, cx + rad * 1.3f, cy, cx, cy + rad * 0.8f)
                        }
                        drawPath(heart, color = ink, style = stroke)
                    }
                    4 -> {
                        // Music note doodle
                        drawCircle(
                            color = ink,
                            radius = rad * 0.38f,
                            center = Offset(cx - rad * 0.25f, cy + rad * 0.45f),
                            style = stroke
                        )
                        drawLine(
                            color = ink,
                            start = Offset(cx + rad * 0.1f, cy + rad * 0.45f),
                            end = Offset(cx + rad * 0.1f, cy - rad * 0.75f),
                            strokeWidth = 1.6.dp.toPx()
                        )
                        drawLine(
                            color = ink,
                            start = Offset(cx + rad * 0.1f, cy - rad * 0.75f),
                            end = Offset(cx + rad * 0.75f, cy - rad * 0.45f),
                            strokeWidth = 1.6.dp.toPx()
                        )
                    }
                    else -> {
                        // Smiley sun doodle
                        drawCircle(
                            color = ink,
                            radius = rad * 0.85f,
                            center = Offset(cx, cy),
                            style = stroke
                        )
                        drawArc(
                            color = ink,
                            startAngle = 20f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(cx - rad * 0.42f, cy - rad * 0.3f),
                            size = Size(rad * 0.84f, rad * 0.65f),
                            style = stroke
                        )
                    }
                }
            }
        }
    }
}

fun formatTimestampShort(timestamp: Timestamp?): String {
    if (timestamp == null) return ""
    val date = timestamp.toDate()
    val now = Date()
    val diffDays = ((now.time - date.time) / (1000L * 60 * 60 * 24)).toInt()
    val pattern = if (diffDays == 0) "h:mm a" else "M/d/yy"
    return SimpleDateFormat(pattern, Locale.getDefault()).format(date)
}
