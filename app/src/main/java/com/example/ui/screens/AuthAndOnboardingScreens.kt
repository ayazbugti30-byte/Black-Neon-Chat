package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.data.NeonChatRepository
import com.example.data.OwnerConstants
import com.example.data.UserAccount
import com.example.data.onGoogleSignInClicked
import com.example.ui.components.DateOfBirthPickerDialog
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.theme.BanRed
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.LightGrayDivider
import com.example.ui.theme.MutedText
import com.example.ui.theme.OnlineEmerald
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGraySurface
import com.example.ui.theme.SoftRedBg
import kotlinx.coroutines.delay

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFF6F8FF), Color(0xFFFFFFFF), Color(0xFFF8F9FD))
                )
            )
    ) {
        // Soft neon corner accents, dot-matrix grids, and spark ticks
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Top-left pink/purple soft glow orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFD946EF).copy(alpha = 0.42f),
                        Color(0xFF7C3AED).copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.10f, size.height * 0.02f),
                    radius = size.width * 0.32f
                ),
                radius = size.width * 0.32f,
                center = Offset(size.width * 0.10f, size.height * 0.02f)
            )
            // Top-right soft blue glow orb
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF38BDF8).copy(alpha = 0.40f),
                        Color(0xFF2563EB).copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.96f, size.height * 0.10f),
                    radius = size.width * 0.28f
                ),
                radius = size.width * 0.28f,
                center = Offset(size.width * 0.96f, size.height * 0.10f)
            )

            // Left 4x4 indigo dot matrix grid
            val dotColor = Color(0xFF5B21B6).copy(alpha = 0.85f)
            val dotRadius = 2.6.dp.toPx()
            val dotSpacing = 12.dp.toPx()
            val leftStartX = 16.dp.toPx()
            val leftStartY = size.height * 0.145f
            for (r in 0..3) {
                for (c in 0..3) {
                    drawCircle(
                        color = dotColor,
                        radius = dotRadius,
                        center = Offset(leftStartX + c * dotSpacing, leftStartY + r * dotSpacing)
                    )
                }
            }

            // Right 4x4 indigo dot matrix grid
            val rightStartX = size.width - 16.dp.toPx() - 3 * dotSpacing
            val rightStartY = size.height * 0.225f
            for (r in 0..3) {
                for (c in 0..3) {
                    drawCircle(
                        color = dotColor,
                        radius = dotRadius,
                        center = Offset(rightStartX + c * dotSpacing, rightStartY + r * dotSpacing)
                    )
                }
            }

            // Top-right celebratory neon spark ticks next to logo
            val sparkBaseX = size.width * 0.72f
            val sparkBaseY = size.height * 0.095f
            val sparkColor = Color(0xFF4F46E5)
            drawLine(
                color = sparkColor,
                start = Offset(sparkBaseX - 8.dp.toPx(), sparkBaseY - 12.dp.toPx()),
                end = Offset(sparkBaseX - 6.dp.toPx(), sparkBaseY - 24.dp.toPx()),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = sparkColor,
                start = Offset(sparkBaseX + 4.dp.toPx(), sparkBaseY - 6.dp.toPx()),
                end = Offset(sparkBaseX + 16.dp.toPx(), sparkBaseY - 14.dp.toPx()),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
            drawLine(
                color = sparkColor,
                start = Offset(sparkBaseX + 8.dp.toPx(), sparkBaseY + 6.dp.toPx()),
                end = Offset(sparkBaseX + 20.dp.toPx(), sparkBaseY + 6.dp.toPx()),
                strokeWidth = 4.dp.toPx(),
                cap = StrokeCap.Round
            )
        }

        // Bottom Neon Wave & Black Crest Layer
        Canvas(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(92.dp)
        ) {
            val w = size.width
            val h = size.height
            val neonWave = Path().apply {
                moveTo(0f, h * 0.28f)
                cubicTo(
                    w * 0.24f, h * 0.04f,
                    w * 0.48f, h * 0.72f,
                    w * 0.78f, h * 0.36f
                )
                cubicTo(
                    w * 0.89f, h * 0.22f,
                    w * 0.96f, h * 0.16f,
                    w, h * 0.14f
                )
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = neonWave,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFD946EF), Color(0xFF7C3AED), Color(0xFF0EA5E9)),
                    start = Offset(0f, 0f),
                    end = Offset(w, 0f)
                )
            )

            val blackWave = Path().apply {
                moveTo(0f, h * 0.62f)
                cubicTo(
                    w * 0.22f, h * 0.26f,
                    w * 0.45f, h * 0.95f,
                    w * 0.76f, h * 0.56f
                )
                cubicTo(
                    w * 0.89f, h * 0.40f,
                    w * 0.96f, h * 0.36f,
                    w, h * 0.34f
                )
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(path = blackWave, color = Color(0xFF05050B))
        }

        // Foreground Sign-In Content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 24.dp, bottom = 84.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 440.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Glowing Blue-and-Pink Ringed Chat Bubble Emblem
                NeonChatBubbleLogo(size = 148.dp)

                Spacer(Modifier.height(10.dp))

                // Bold "Neon Chat" branding with purple-blue gradient on "Chat"
                val brandAnnotated = buildAnnotatedString {
                    withStyle(
                        SpanStyle(
                            color = Color(0xFF05050B),
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append("Neon ")
                    }
                    withStyle(
                        SpanStyle(
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF7C3AED),
                                    Color(0xFF4F46E5),
                                    Color(0xFF0EA5E9)
                                )
                            ),
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append("Chat")
                    }
                }
                Text(
                    text = brandAnnotated,
                    fontSize = 40.sp,
                    letterSpacing = (-1.0).sp,
                    lineHeight = 46.sp,
                    maxLines = 1,
                    modifier = Modifier.testTag("auth_brand_title")
                )

                // Curved Neon Underline Arc
                Canvas(
                    modifier = Modifier
                        .width(210.dp)
                        .height(12.dp)
                ) {
                    val arcPath = Path().apply {
                        moveTo(size.width * 0.04f, size.height * 0.85f)
                        quadraticTo(
                            size.width * 0.50f, -size.height * 0.25f,
                            size.width * 0.96f, size.height * 0.85f
                        )
                    }
                    drawPath(
                        path = arcPath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF7C3AED),
                                Color(0xFF4F46E5),
                                Color(0xFF0EA5E9)
                            )
                        ),
                        style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Spacer(Modifier.height(8.dp))

                // "Connect • Chat • Share" Subtitle
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Connect",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF0F172A)
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF7C3AED))
                    )
                    Text(
                        text = "Chat",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF0F172A)
                    )
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF6366F1))
                    )
                    Text(
                        text = "Share",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = Color(0xFF0F172A)
                    )
                }

                Spacer(Modifier.height(24.dp))

                // Clean Rounded Feature Card with Subtle Neon Gradient Border
                val neonBorderBrush = remember {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF7C3AED),
                            Color(0xFFEC4899),
                            Color(0xFF0EA5E9)
                        )
                    )
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = PureWhite,
                    border = BorderStroke(1.6.dp, neonBorderBrush),
                    shadowElevation = 10.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)) {
                        NeonAuthFeatureRow(
                            icon = Icons.Filled.Bolt,
                            gradientColors = listOf(Color(0xFF7C3AED), Color(0xFF4F46E5)),
                            text = "Instant real-time chats & status updates"
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        NeonAuthFeatureRow(
                            icon = Icons.Filled.VerifiedUser,
                            gradientColors = listOf(Color(0xFF0EA5E9), Color(0xFF2563EB)),
                            text = "Unique @username & verified identity"
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                        NeonAuthFeatureRow(
                            icon = Icons.Filled.Sync,
                            gradientColors = listOf(Color(0xFFFF2A85), Color(0xFFDB2777)),
                            text = "Live multi-device synchronization"
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftRedBg,
                        border = BorderStroke(1.dp, BanRed.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Text(
                            text = errorMessage!!,
                            color = BanRed,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                // Large Black Pill-Shaped "Continue with Google" Button with Multicolor Google "G" Icon
                Button(
                    onClick = {
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF05050B),
                        contentColor = PureWhite,
                        disabledContainerColor = Color(0xFF05050B).copy(alpha = 0.72f),
                        disabledContentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .shadow(
                            elevation = 12.dp,
                            shape = RoundedCornerShape(50),
                            ambientColor = Color(0xFF05050B).copy(alpha = 0.45f),
                            spotColor = Color(0xFF05050B).copy(alpha = 0.45f)
                        )
                        .testTag("google_sign_in_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = PureWhite,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Signing in...",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = PureWhite
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GoogleGLogoCanvas(size = 24.dp)
                            Spacer(Modifier.width(14.dp))
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(22.dp)
                                    .background(PureWhite.copy(alpha = 0.25f))
                            )
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = "Continue with Google",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                color = PureWhite,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NeonChatBubbleLogo(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f
        val outerR = this.size.minDimension * 0.35f

        // Soft glowing blue (left) and pink (right) neon aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF00D2FF).copy(alpha = 0.48f), Color.Transparent),
                center = Offset(cx - outerR * 0.28f, cy),
                radius = outerR * 1.45f
            ),
            radius = outerR * 1.45f,
            center = Offset(cx - outerR * 0.28f, cy)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF2A85).copy(alpha = 0.48f), Color.Transparent),
                center = Offset(cx + outerR * 0.28f, cy),
                radius = outerR * 1.45f
            ),
            radius = outerR * 1.45f,
            center = Offset(cx + outerR * 0.28f, cy)
        )

        // Back half of diagonal neon Saturn ring
        rotate(degrees = -22f, pivot = Offset(cx, cy)) {
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF00D2FF), Color(0xFF7C3AED), Color(0xFFFF2A85))
                ),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - outerR * 1.38f, cy - outerR * 0.38f),
                size = Size(outerR * 2.76f, outerR * 0.76f),
                style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // Deep black circular medallion core
        drawCircle(
            color = Color(0xFF05050B),
            radius = outerR,
            center = Offset(cx, cy)
        )

        // Glowing blue-purple-pink ring border around medallion
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(
                    Color(0xFFFF2A85),
                    Color(0xFF7C3AED),
                    Color(0xFF00D2FF),
                    Color(0xFF38BDF8),
                    Color(0xFFFF2A85)
                ),
                center = Offset(cx, cy)
            ),
            radius = outerR,
            center = Offset(cx, cy),
            style = Stroke(width = 4.2.dp.toPx())
        )

        // Crisp white chat bubble inside medallion
        val bW = outerR * 1.12f
        val bH = outerR * 0.80f
        val bLeft = cx - bW / 2f
        val bTop = cy - bH / 2f - outerR * 0.05f
        drawRoundRect(
            color = PureWhite,
            topLeft = Offset(bLeft, bTop),
            size = Size(bW, bH),
            cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
        )
        // Speech bubble tail on bottom-left
        val tail = Path().apply {
            moveTo(bLeft + bW * 0.16f, bTop + bH - 2f)
            lineTo(bLeft + bW * 0.08f, bTop + bH + outerR * 0.24f)
            lineTo(bLeft + bW * 0.36f, bTop + bH - 2f)
            close()
        }
        drawPath(path = tail, color = PureWhite)

        // 3 dark dots inside the white chat bubble
        val dotY = bTop + bH * 0.50f
        val dotR = 3.5.dp.toPx()
        listOf(-0.24f, 0f, 0.24f).forEach { dx ->
            drawCircle(
                color = Color(0xFF05050B),
                radius = dotR,
                center = Offset(cx + bW * dx, dotY)
            )
        }

        // Front half of diagonal neon Saturn ring crossing over bottom
        rotate(degrees = -22f, pivot = Offset(cx, cy)) {
            drawArc(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFF00D2FF), Color(0xFFA855F7), Color(0xFFFF2A85))
                ),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - outerR * 1.38f, cy - outerR * 0.38f),
                size = Size(outerR * 2.76f, outerR * 0.76f),
                style = Stroke(width = 4.8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun NeonAuthFeatureRow(
    icon: ImageVector,
    gradientColors: List<Color>,
    text: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(gradientColors)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            ),
            color = Color(0xFF0F172A),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun GoogleGLogoCanvas(size: Dp) {
    Canvas(modifier = Modifier.size(size)) {
        val strokeW = this.size.minDimension * 0.22f
        val pad = strokeW / 2f
        val arcSize = Size(this.size.width - strokeW, this.size.height - strokeW)
        val topLeft = Offset(pad, pad)

        // Red top arc
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = -150f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Yellow left arc
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 150f,
            sweepAngle = 60f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Green bottom arc
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 45f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Blue right arc
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 55f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeW, cap = StrokeCap.Butt)
        )
        // Blue horizontal crossbar of "G"
        val cy = this.size.height / 2f
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(this.size.width * 0.50f, cy),
            end = Offset(this.size.width - pad * 0.35f, cy),
            strokeWidth = strokeW,
            cap = StrokeCap.Butt
        )
    }
}

@Composable
fun OnboardingProfileScreen(
    initialName: String,
    email: String,
    photoUrl: String,
    isSubmitting: Boolean,
    errorMessage: String?,
    onSuggestUniqueUsername: (email: String, displayName: String, (String) -> Unit) -> Unit,
    onCheckUsername: (String, (Boolean) -> Unit) -> Unit,
    onCreateProfile: (name: String, username: String, dob: String, bio: String, photoUrl: String) -> Unit,
    onSignOut: () -> Unit,
) {
    val isOwner = OwnerConstants.isOwnerEmail(email)
    val fallbackUsername = remember(email) {
        email.substringBefore("@").lowercase().replace(Regex("[^a-z0-9_]"), "_").take(20)
    }

    var fullName by remember { mutableStateOf(initialName.ifBlank { if (isOwner) "Ayaz Bugti" else "" }) }
    var username by remember { mutableStateOf(fallbackUsername) }
    var userEditedUsername by remember { mutableStateOf(false) }
    var dob by remember { mutableStateOf("2000-01-01") }
    var bio by remember {
        mutableStateOf(if (isOwner) "Admin & Founder" else "Hey there! I am using Neon Chat")
    }
    var showDatePicker by remember { mutableStateOf(false) }

    var isCheckingUsername by remember { mutableStateOf(false) }
    var isUsernameAvailable by remember { mutableStateOf<Boolean?>(null) }
    var localError by remember { mutableStateOf<String?>(null) }

    // Generate and assign a verified-unique @username per Google account
    LaunchedEffect(email, initialName) {
        onSuggestUniqueUsername(email, initialName) { generated ->
            if (!userEditedUsername && generated.isNotBlank()) {
                username = generated
                isUsernameAvailable = true
            }
        }
    }

    val normalizedUsername = NeonChatRepository.normalizeUsername(username)
    val formatValid = NeonChatRepository.isValidUsernameFormat(normalizedUsername)

    LaunchedEffect(normalizedUsername) {
        if (!formatValid) {
            isUsernameAvailable = false
            return@LaunchedEffect
        }
        isCheckingUsername = true
        delay(350)
        onCheckUsername(normalizedUsername) { available ->
            isCheckingUsername = false
            isUsernameAvailable = available
        }
    }

    if (showDatePicker) {
        DateOfBirthPickerDialog(
            initialDob = dob,
            onDateSelected = {
                dob = it
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureWhite)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Complete Profile",
                            style = MaterialTheme.typography.headlineMedium,
                            color = PureBlack
                        )
                        if (isOwner) {
                            Spacer(Modifier.width(8.dp))
                            VerifiedBadgeIcon(size = 22.dp)
                        }
                    }
                    Text(
                        text = email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedText
                    )
                }
                OutlinedButton(
                    onClick = onSignOut,
                    border = BorderStroke(1.dp, LightGrayDivider),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureBlack),
                    modifier = Modifier.testTag("onboarding_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign out", modifier = Modifier.size(16.dp))
                }
            }

            Spacer(Modifier.height(24.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; localError = null },
                label = { Text("Full Name *") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PureBlack,
                    unfocusedBorderColor = LightGrayDivider,
                    focusedLabelColor = PureBlack,
                    cursorColor = PureBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input")
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = username,
                onValueChange = {
                    userEditedUsername = true
                    username = it.lowercase().replace(" ", "")
                    localError = null
                },
                label = { Text("Unique @username *") },
                leadingIcon = { Icon(Icons.Filled.AlternateEmail, contentDescription = null) },
                trailingIcon = {
                    when {
                        isCheckingUsername -> CircularProgressIndicator(Modifier.size(18.dp), PureBlack, strokeWidth = 2.dp)
                        formatValid && isUsernameAvailable == true ->
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Available", tint = OnlineEmerald)
                        username.isNotBlank() && (!formatValid || isUsernameAvailable == false) ->
                            Icon(Icons.Filled.ErrorOutline, contentDescription = "Unavailable", tint = BanRed)
                    }
                },
                supportingText = {
                    when {
                        !formatValid -> Text("3-24 chars: lowercase letters, numbers, or _", color = BanRed)
                        isUsernameAvailable == false -> Text("@$normalizedUsername is already taken", color = BanRed)
                        isUsernameAvailable == true -> Text("@$normalizedUsername is unique and available", color = OnlineEmerald)
                        else -> Text("Generating unique @username...", color = MutedText)
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PureBlack,
                    unfocusedBorderColor = LightGrayDivider,
                    focusedLabelColor = PureBlack,
                    cursorColor = PureBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_username_input")
            )

            Spacer(Modifier.height(14.dp))

            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, LightGrayDivider),
                color = PureWhite,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDatePicker = true }
                    .testTag("onboarding_dob_picker")
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Cake, contentDescription = null, tint = PureBlack)
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Date of Birth *",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedText
                        )
                        Text(
                            text = dob,
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = PureBlack
                        )
                    }
                    Text(
                        text = "Select",
                        style = MaterialTheme.typography.labelLarge,
                        color = PureBlack
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(240) },
                label = { Text("Bio") },
                maxLines = 3,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = PureBlack,
                    unfocusedBorderColor = LightGrayDivider,
                    focusedLabelColor = PureBlack,
                    cursorColor = PureBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_bio_input")
            )

            val displayError = localError ?: errorMessage
            if (displayError != null) {
                Spacer(Modifier.height(12.dp))
                Text(
                    text = displayError,
                    color = BanRed,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (fullName.isBlank()) {
                        localError = "Please enter your full name"
                    } else if (!formatValid || isUsernameAvailable == false) {
                        localError = "Please choose a valid, available @username"
                    } else {
                        onCreateProfile(fullName, normalizedUsername, dob, bio, photoUrl)
                    }
                },
                enabled = !isSubmitting && !isCheckingUsername,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PureBlack, contentColor = PureWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("onboarding_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(Modifier.size(20.dp), PureWhite, strokeWidth = 2.dp)
                } else {
                    Text("Enter Neon Chat", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun AccountBannedScreen(
    user: UserAccount,
    onSignOut: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF991B1B), Color(0xFF450A0A))
                )
            )
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = PureWhite,
            border = BorderStroke(2.dp, BanRed),
            shadowElevation = 14.dp,
            modifier = Modifier
                .widthIn(max = 440.dp)
                .fillMaxWidth()
                .testTag("banned_error_screen")
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SoftRedBg)
                        .border(2.dp, BanRed.copy(alpha = 0.45f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Block,
                        contentDescription = "YOUR ID IS BANNED",
                        tint = BanRed,
                        modifier = Modifier.size(38.dp)
                    )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    text = "YOUR ID IS BANNED",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    color = BanRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("banned_title_text")
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Access to Neon Chat is blocked for this Google account and Firebase ID.",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = CharcoalDark,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SoftGraySurface,
                    border = BorderStroke(1.dp, LightGrayDivider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (user.email.isNotBlank()) {
                            Text(
                                text = "Google Account: ${user.email}",
                                style = MaterialTheme.typography.labelLarge,
                                color = PureBlack
                            )
                        }
                        if (user.username.isNotBlank()) {
                            Text(
                                text = "Handle: @${user.username}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MutedText
                            )
                        }
                        Text(
                            text = "Firebase ID: ${user.uid}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedText
                        )
                    }
                }
                if (user.banReason.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SoftRedBg,
                        border = BorderStroke(1.dp, BanRed.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Ban Reason",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = BanRed
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = OwnerConstants.sanitizeBanNotice(user.banReason),
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureBlack
                            )
                        }
                    }
                }
                Spacer(Modifier.height(22.dp))
                Button(
                    onClick = onSignOut,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PureBlack, contentColor = PureWhite),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("banned_sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign Out & Switch Account")
                }
            }
        }
    }
}

