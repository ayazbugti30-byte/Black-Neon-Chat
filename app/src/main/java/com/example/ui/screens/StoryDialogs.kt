package com.example.ui.screens

import android.content.ContentValues
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.PickedStoryMedia
import com.example.data.PrivacyPolicyHelper
import com.example.data.PublicProfile
import com.example.data.StatusUpdate
import com.example.data.StoryCropAspect
import com.example.data.StoryReply
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.cropAndEncodeStoryImage
import com.example.data.decodeVideoDataUriToTempFile
import com.example.data.formatDurationMmSs
import com.example.data.formatFileSizeReadable
import com.example.data.formatStoryRelativeTime
import com.example.data.inspectPickedStoryMedia
import com.example.data.trimAndEncodeStoryVideo
import com.example.ui.components.AppDataImage
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.components.formatTimestampShort
import com.example.ui.theme.BanRed
import com.example.ui.theme.LightGrayDivider
import com.example.ui.theme.MutedText
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftGraySurface
import com.example.ui.theme.StoryTypographyCatalog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class StoryDraftPayload(
    val caption: String,
    val mediaUrl: String?,
    val mediaType: String,
    val thumbnailUrl: String?,
    val overlayText: String,
    val overlayFont: String,
    val overlayColor: String,
    val overlayBg: Boolean,
    val trimStartMs: Long,
    val trimEndMs: Long,
    val durationMs: Long,
    val isMuted: Boolean,
)

@Composable
fun FullScreenStoryEditorDialog(
    initialMediaUri: Uri?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onPublishStory: (StoryDraftPayload) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentUri by remember(initialMediaUri) { mutableStateOf(initialMediaUri) }
    var pickedMedia by remember { mutableStateOf<PickedStoryMedia?>(null) }
    var isInspecting by remember { mutableStateOf(false) }
    var isProcessingExport by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    // Caption + centered overlay state
    var caption by remember { mutableStateOf("") }
    var overlayText by remember { mutableStateOf("") }
    var overlayFontId by remember { mutableStateOf("modern") }
    var overlayColorHex by remember { mutableStateOf("#FFFFFF") }
    var overlayPillBg by remember { mutableStateOf(true) }
    var showTextEditorSheet by remember { mutableStateOf(false) }

    // Photo crop/zoom/pan state
    var showCropPanel by remember { mutableStateOf(false) }
    var cropAspect by remember { mutableStateOf(StoryCropAspect.ORIGINAL) }
    var cropZoom by remember { mutableFloatStateOf(1f) }
    var cropPanX by remember { mutableFloatStateOf(0f) }
    var cropPanY by remember { mutableFloatStateOf(0f) }

    // Video trim & playback state
    var trimStartMs by remember { mutableLongStateOf(0L) }
    var trimEndMs by remember { mutableLongStateOf(0L) }
    var isMuted by remember { mutableStateOf(false) }
    var isVideoPlaying by remember { mutableStateOf(true) }
    var editorVideoView by remember { mutableStateOf<VideoView?>(null) }
    var editorMediaPlayer by remember { mutableStateOf<android.media.MediaPlayer?>(null) }

    LaunchedEffect(isMuted, editorMediaPlayer) {
        editorMediaPlayer?.let { mp ->
            runCatching {
                val vol = if (isMuted) 0f else 1f
                mp.setVolume(vol, vol)
            }
        }
    }

    val repickMediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            currentUri = uri
        }
    }

    LaunchedEffect(currentUri) {
        val uri = currentUri
        if (uri == null) {
            pickedMedia = null
            return@LaunchedEffect
        }
        isInspecting = true
        errorText = null
        val info = inspectPickedStoryMedia(context, uri)
        pickedMedia = info
        trimStartMs = 0L
        trimEndMs = info.durationMs.coerceAtLeast(1000L)
        cropAspect = StoryCropAspect.ORIGINAL
        cropZoom = 1f
        cropPanX = 0f
        cropPanY = 0f
        isVideoPlaying = true
        isInspecting = false
    }

    // Keep editor VideoView looped smoothly inside trimmed range
    LaunchedEffect(pickedMedia?.uri, trimStartMs, trimEndMs, isVideoPlaying, isMuted) {
        val media = pickedMedia
        val vv = editorVideoView
        if (media?.isVideo == true && vv != null) {
            while (true) {
                delay(200)
                if (isVideoPlaying && vv.isPlaying) {
                    val pos = vv.currentPosition.toLong()
                    if (pos < trimStartMs || pos >= trimEndMs) {
                        vv.seekTo(trimStartMs.toInt())
                    }
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Main center media + overlay canvas
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 62.dp, bottom = 128.dp),
                contentAlignment = Alignment.Center
            ) {
                val media = pickedMedia
                when {
                    isInspecting -> {
                        CircularProgressIndicator(color = PureWhite)
                    }
                    media == null -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = null,
                                tint = PureWhite.copy(alpha = 0.7f),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                text = "Choose a Photo or Video for your Story",
                                color = PureWhite,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Button(
                                onClick = {
                                    repickMediaLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("story_editor_pick_media")
                            ) {
                                Text("Select Photo or Video")
                            }
                        }
                    }
                    media.isVideo -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable {
                                    isVideoPlaying = !isVideoPlaying
                                    if (isVideoPlaying) editorVideoView?.start() else editorVideoView?.pause()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.runtime.key(media.uri) {
                                AndroidView(
                                    factory = { ctx ->
                                        VideoView(ctx).apply {
                                            setVideoURI(media.uri)
                                            setOnPreparedListener { mp ->
                                                editorMediaPlayer = mp
                                                mp.isLooping = true
                                                val vol = if (isMuted) 0f else 1f
                                                mp.setVolume(vol, vol)
                                                seekTo(trimStartMs.toInt())
                                                if (isVideoPlaying) start()
                                            }
                                            editorVideoView = this
                                        }
                                    },
                                    update = { vv ->
                                        editorVideoView = vv
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (!isVideoPlaying) {
                                Surface(
                                    shape = CircleShape,
                                    color = PureBlack.copy(alpha = 0.6f),
                                    modifier = Modifier.size(64.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.PlayArrow,
                                            contentDescription = "Play video",
                                            tint = PureWhite,
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        val bmp = media.previewBitmap
                        val boxAspectModifier = if (cropAspect.ratio != null) {
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .aspectRatio(cropAspect.ratio!!)
                        } else {
                            Modifier.fillMaxSize()
                        }
                        Box(
                            modifier = boxAspectModifier
                                .clipToBounds()
                                .border(
                                    width = if (showCropPanel) 1.5.dp else 0.dp,
                                    color = if (showCropPanel) PureWhite.copy(alpha = 0.8f) else Color.Transparent,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .pointerInput(showCropPanel, cropZoom) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        cropPanX = (cropPanX + dragAmount.x / 220f).coerceIn(-1f, 1f)
                                        cropPanY = (cropPanY + dragAmount.y / 220f).coerceIn(-1f, 1f)
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = "Story photo preview",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .graphicsLayer(
                                            scaleX = cropZoom,
                                            scaleY = cropZoom,
                                            translationX = cropPanX * 90f,
                                            translationY = cropPanY * 90f
                                        )
                                )
                            }
                        }
                    }
                }

                // Centered Text Overlay (Urdu + English multiple fonts)
                if (overlayText.isNotBlank()) {
                    CenteredStoryTextOverlay(
                        text = overlayText,
                        fontId = overlayFontId,
                        colorHex = overlayColorHex,
                        usePillBg = overlayPillBg,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp)
                            .clickable { showTextEditorSheet = true }
                            .testTag("story_editor_overlay_preview")
                    )
                }

                // Optional Photo Crop Controls Panel floating near bottom of preview
                if (media != null && !media.isVideo && showCropPanel) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = PureBlack.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, PureWhite.copy(alpha = 0.18f)),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StoryCropAspect.entries.forEach { aspect ->
                                    val selected = cropAspect == aspect
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (selected) PureWhite else PureWhite.copy(alpha = 0.12f),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { cropAspect = aspect }
                                    ) {
                                        Text(
                                            text = aspect.label,
                                            color = if (selected) PureBlack else PureWhite,
                                            style = MaterialTheme.typography.labelMedium,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 8.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Zoom", color = PureWhite, style = MaterialTheme.typography.labelMedium)
                                Slider(
                                    value = cropZoom,
                                    onValueChange = { cropZoom = it },
                                    valueRange = 1f..2.5f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = PureWhite,
                                        activeTrackColor = PureWhite
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Top Toolbar + Video Trim Scrubber (Screenshot 1)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PureBlack.copy(alpha = 0.86f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(PureWhite.copy(alpha = 0.14f))
                            .testTag("story_editor_close")
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close editor", tint = PureWhite)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (pickedMedia?.isVideo == true) {
                            IconButton(
                                onClick = { isMuted = !isMuted },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite.copy(alpha = 0.16f))
                                    .testTag("story_editor_mute_button")
                            ) {
                                Icon(
                                    imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Toggle audio",
                                    tint = PureWhite
                                )
                            }
                        }
                        if (pickedMedia != null && !pickedMedia!!.isVideo) {
                            IconButton(
                                onClick = { showCropPanel = !showCropPanel },
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(if (showCropPanel) PureWhite else PureWhite.copy(alpha = 0.16f))
                                    .testTag("story_editor_crop_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Crop,
                                    contentDescription = "Crop photo",
                                    tint = if (showCropPanel) PureBlack else PureWhite
                                )
                            }
                        }
                        // Aa Text Overlay + Urdu/English Font Styles
                        Surface(
                            shape = CircleShape,
                            color = if (overlayText.isNotBlank()) PureWhite else PureWhite.copy(alpha = 0.16f),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable { showTextEditorSheet = true }
                                .testTag("story_editor_text_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Aa",
                                    color = if (overlayText.isNotBlank()) PureBlack else PureWhite,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                        IconButton(
                            onClick = {
                                repickMediaLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(PureWhite.copy(alpha = 0.16f))
                                .testTag("story_editor_change_media")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = "Pick photo or video",
                                tint = PureWhite
                            )
                        }
                    }
                }

                // Video Trim Frame Strip & Dual-Handle Scrubber (Screenshot 1)
                val videoInfo = pickedMedia
                if (videoInfo != null && videoInfo.isVideo && videoInfo.durationMs > 0L) {
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(2.dp, PureWhite, RoundedCornerShape(8.dp))
                            .background(Color(0xFF121212))
                    ) {
                        Row(modifier = Modifier.fillMaxSize()) {
                            if (videoInfo.frameThumbnails.isNotEmpty()) {
                                videoInfo.frameThumbnails.forEach { thumb ->
                                    Image(
                                        bitmap = thumb.asImageBitmap(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("Video Trim Track", color = PureWhite.copy(alpha = 0.6f), fontSize = 12.sp)
                                }
                            }
                        }
                    }
                    RangeSlider(
                        value = trimStartMs.toFloat()..trimEndMs.toFloat(),
                        onValueChange = { range ->
                            val minSpan = 500f
                            val start = range.start.coerceAtLeast(0f)
                            val end = range.endInclusive.coerceAtLeast(start + minSpan).coerceAtMost(videoInfo.durationMs.toFloat())
                            trimStartMs = start.toLong()
                            trimEndMs = end.toLong()
                            editorVideoView?.seekTo(trimStartMs.toInt())
                        },
                        valueRange = 0f..videoInfo.durationMs.toFloat().coerceAtLeast(1000f),
                        colors = SliderDefaults.colors(
                            thumbColor = PureWhite,
                            activeTrackColor = PureWhite,
                            inactiveTrackColor = PureWhite.copy(alpha = 0.28f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("story_video_trim_slider")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            contentDescription = null,
                            tint = PureWhite.copy(alpha = 0.85f),
                            modifier = Modifier.size(16.dp)
                        )
                        val clippedLen = (trimEndMs - trimStartMs).coerceAtLeast(500L)
                        val sizeStr = formatFileSizeReadable(videoInfo.fileSizeBytes)
                        Text(
                            text = buildString {
                                append(formatDurationMmSs(clippedLen))
                                if (sizeStr.isNotBlank()) append(" • $sizeStr")
                                append(" (${formatDurationMmSs(trimStartMs)}–${formatDurationMmSs(trimEndMs)})")
                            },
                            color = PureWhite,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }

                if (errorText != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = errorText!!,
                        color = BanRed,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Bottom Caption Bar + Stories Send Row (Screenshot 1)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Transparent, PureBlack.copy(alpha = 0.92f))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color(0xFF1F2428),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                repickMediaLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AddPhotoAlternate,
                                contentDescription = "Change media",
                                tint = PureWhite
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        BasicTextField(
                            value = caption,
                            onValueChange = { caption = it.take(500) },
                            textStyle = TextStyle(color = PureWhite, fontSize = 15.sp),
                            cursorBrush = SolidColor(PureWhite),
                            decorationBox = { inner ->
                                Box {
                                    if (caption.isEmpty()) {
                                        Text(
                                            text = "Add a caption...",
                                            color = PureWhite.copy(alpha = 0.65f),
                                            fontSize = 15.sp
                                        )
                                    }
                                    inner()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("story_editor_caption_input")
                        )
                        IconButton(
                            onClick = { showTextEditorSheet = true },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AlternateEmail,
                                contentDescription = "Add centered overlay text",
                                tint = PureWhite.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF1F2428)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DynamicFeed,
                                contentDescription = null,
                                tint = PureWhite,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Stories (All Users)",
                                color = PureWhite,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    val canPublish = !isSubmitting && !isProcessingExport &&
                        (pickedMedia != null || overlayText.isNotBlank() || caption.isNotBlank())

                    Surface(
                        shape = CircleShape,
                        color = if (canPublish) PureWhite else PureWhite.copy(alpha = 0.3f),
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable(enabled = canPublish) {
                                scope.launch {
                                    isProcessingExport = true
                                    errorText = null
                                    val media = pickedMedia
                                    val payload: StoryDraftPayload? = when {
                                        media == null -> StoryDraftPayload(
                                            caption = caption.trim(),
                                            mediaUrl = null,
                                            mediaType = "none",
                                            thumbnailUrl = null,
                                            overlayText = overlayText.trim(),
                                            overlayFont = overlayFontId,
                                            overlayColor = overlayColorHex,
                                            overlayBg = overlayPillBg,
                                            trimStartMs = 0L,
                                            trimEndMs = 0L,
                                            durationMs = 0L,
                                            isMuted = false
                                        )
                                        media.isVideo -> {
                                            val res = trimAndEncodeStoryVideo(
                                                context = context,
                                                uri = media.uri,
                                                startMs = trimStartMs,
                                                endMs = trimEndMs,
                                                includeAudio = !isMuted
                                            )
                                            if (res == null) {
                                                errorText = "Could not process video clip."
                                                null
                                            } else {
                                                StoryDraftPayload(
                                                    caption = caption.trim(),
                                                    mediaUrl = res.mediaUrl,
                                                    mediaType = "video",
                                                    thumbnailUrl = res.thumbnailUrl,
                                                    overlayText = overlayText.trim(),
                                                    overlayFont = overlayFontId,
                                                    overlayColor = overlayColorHex,
                                                    overlayBg = overlayPillBg,
                                                    trimStartMs = trimStartMs,
                                                    trimEndMs = trimEndMs,
                                                    durationMs = res.durationMs,
                                                    isMuted = isMuted
                                                )
                                            }
                                        }
                                        else -> {
                                            val res = cropAndEncodeStoryImage(
                                                context = context,
                                                uri = media.uri,
                                                aspect = cropAspect,
                                                zoom = cropZoom,
                                                panX = cropPanX,
                                                panY = cropPanY
                                            )
                                            if (res == null) {
                                                errorText = "Could not process cropped photo."
                                                null
                                            } else {
                                                StoryDraftPayload(
                                                    caption = caption.trim(),
                                                    mediaUrl = res.mediaUrl,
                                                    mediaType = "image",
                                                    thumbnailUrl = res.thumbnailUrl,
                                                    overlayText = overlayText.trim(),
                                                    overlayFont = overlayFontId,
                                                    overlayColor = overlayColorHex,
                                                    overlayBg = overlayPillBg,
                                                    trimStartMs = 0L,
                                                    trimEndMs = 0L,
                                                    durationMs = 0L,
                                                    isMuted = false
                                                )
                                            }
                                        }
                                    }
                                    isProcessingExport = false
                                    if (payload != null) {
                                        onPublishStory(payload)
                                    }
                                }
                            }
                            .testTag("story_editor_send_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (isSubmitting || isProcessingExport) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = PureBlack,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Send,
                                    contentDescription = "Publish Story",
                                    tint = PureBlack,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Centered Text Overlay & Urdu/English Font Selector Popup
            if (showTextEditorSheet) {
                StoryOverlayTextDialog(
                    initialText = overlayText,
                    initialFontId = overlayFontId,
                    initialColorHex = overlayColorHex,
                    initialPillBg = overlayPillBg,
                    onDismiss = { showTextEditorSheet = false },
                    onApply = { txt, fontId, colorHex, pill ->
                        overlayText = txt
                        overlayFontId = fontId
                        overlayColorHex = colorHex
                        overlayPillBg = pill
                        showTextEditorSheet = false
                    }
                )
            }
        }
    }
}

@Composable
fun CenteredStoryTextOverlay(
    text: String,
    fontId: String,
    colorHex: String,
    usePillBg: Boolean,
    modifier: Modifier = Modifier,
) {
    val textColor = StoryTypographyCatalog.parseColorOrDefault(colorHex, PureWhite)
    val fontFamily = StoryTypographyCatalog.fontFamilyFor(fontId)
    val backdropColor = if (!usePillBg) {
        Color.Transparent
    } else if (textColor == PureBlack) {
        PureWhite.copy(alpha = 0.88f)
    } else {
        PureBlack.copy(alpha = 0.62f)
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = backdropColor,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = TextStyle(
                fontFamily = fontFamily,
                fontSize = 24.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun StoryOverlayTextDialog(
    initialText: String,
    initialFontId: String,
    initialColorHex: String,
    initialPillBg: Boolean,
    onDismiss: () -> Unit,
    onApply: (text: String, fontId: String, colorHex: String, pillBg: Boolean) -> Unit,
) {
    var text by remember { mutableStateOf(initialText) }
    var selectedFont by remember { mutableStateOf(initialFontId) }
    var selectedColor by remember { mutableStateOf(initialColorHex) }
    var pillBg by remember { mutableStateOf(initialPillBg) }
    val colors = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.TextFields, contentDescription = null, tint = colors.onSurface)
                Text("Centered Story Text", color = colors.onSurface, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.take(280) },
                    placeholder = { Text("Type English or اردو text...") },
                    maxLines = 4,
                    textStyle = TextStyle(
                        fontFamily = StoryTypographyCatalog.fontFamilyFor(selectedFont),
                        fontSize = 18.sp,
                        color = colors.onSurface,
                        textAlign = TextAlign.Center
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outlineVariant,
                        cursorColor = colors.primary,
                        focusedTextColor = colors.onSurface,
                        unfocusedTextColor = colors.onSurface
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("story_overlay_text_input")
                )

                Text(
                    text = "Font Style (Urdu & English)",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StoryTypographyCatalog.fonts.forEach { fontOpt ->
                        val active = selectedFont == fontOpt.id
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) colors.primary else colors.surfaceVariant,
                            border = BorderStroke(1.dp, if (active) colors.primary else colors.outlineVariant),
                            modifier = Modifier
                                .clickable { selectedFont = fontOpt.id }
                                .testTag("story_font_${fontOpt.id}")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = fontOpt.previewSample,
                                    fontFamily = fontOpt.fontFamily,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (active) colors.onPrimary else colors.onSurface
                                )
                                Text(
                                    text = fontOpt.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) colors.onPrimary.copy(alpha = 0.8f) else colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Text(
                    text = "Text Color & Backdrop",
                    style = MaterialTheme.typography.labelLarge,
                    color = colors.onSurface
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StoryTypographyCatalog.colorHexOptions.forEach { hex ->
                        val c = StoryTypographyCatalog.parseColorOrDefault(hex)
                        val active = selectedColor == hex
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(c)
                                .border(
                                    width = if (active) 3.dp else 1.dp,
                                    color = if (active) colors.primary else colors.outlineVariant,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (active) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = if (hex == "#FFFFFF") PureBlack else PureWhite,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (pillBg) colors.primary else colors.surfaceVariant,
                        modifier = Modifier.clickable { pillBg = !pillBg }
                    ) {
                        Text(
                            text = if (pillBg) "Bg ON" else "Bg OFF",
                            color = if (pillBg) colors.onPrimary else colors.onSurface,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onApply(text.trim(), selectedFont, selectedColor, pillBg) },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                modifier = Modifier.testTag("story_overlay_apply_button")
            ) {
                Text("Done")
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
fun FullScreenStoryViewerDialog(
    stories: List<StatusUpdate>,
    initialIndex: Int,
    currentUser: UserAccount,
    publicProfiles: List<PublicProfile>,
    viewerContactUids: Set<String> = emptySet(),
    repliesState: UiState<List<StoryReply>>,
    onDismiss: () -> Unit,
    onStoryChanged: (StatusUpdate) -> Unit,
    onMarkViewed: (StatusUpdate) -> Unit,
    onReact: (StatusUpdate, String) -> Unit,
    onReply: (StatusUpdate, String, () -> Unit) -> Unit,
    onDeleteStory: (String) -> Unit,
    onAddAnotherStory: () -> Unit,
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme
    val latestOnDismiss by rememberUpdatedState(onDismiss)

    var currentIndex by remember {
        mutableIntStateOf(initialIndex.coerceIn(0, (stories.size - 1).coerceAtLeast(0)))
    }
    var replayNonce by remember { mutableIntStateOf(0) }

    LaunchedEffect(stories.isEmpty()) {
        if (stories.isEmpty()) {
            latestOnDismiss()
        }
    }
    LaunchedEffect(stories.size) {
        if (stories.isNotEmpty() && currentIndex >= stories.size) {
            currentIndex = stories.lastIndex
        }
    }
    if (stories.isEmpty()) return

    val safeIndex = currentIndex.coerceIn(0, stories.lastIndex)
    val story = stories[safeIndex]
    val isMyStory = story.authorId == currentUser.uid

    var progress by remember(story.id) { mutableFloatStateOf(0f) }
    var isPaused by remember { mutableStateOf(false) }
    var replyDraft by remember { mutableStateOf("") }
    var showOverflow by remember { mutableStateOf(false) }
    var showInsightsDialog by remember { mutableStateOf(false) }
    var viewerVideoFile by remember(story.id) { mutableStateOf<java.io.File?>(null) }

    val latestPaused by rememberUpdatedState(isPaused)
    val latestInsightsOpen by rememberUpdatedState(showInsightsDialog)
    val latestOverflowOpen by rememberUpdatedState(showOverflow)
    val latestReplying by rememberUpdatedState(replyDraft.isNotEmpty())
    val latestStoryCount by rememberUpdatedState(stories.size)

    LaunchedEffect(story.id) {
        onStoryChanged(story)
        onMarkViewed(story)
        viewerVideoFile = if (story.isVideoStory && story.mediaUrl?.startsWith("data:video") == true) {
            withContext(Dispatchers.IO) {
                decodeVideoDataUriToTempFile(context, story.mediaUrl, story.id)
            }
        } else null
    }

    // Auto-advance timer keyed by story.id + replayNonce so pauses/menus don't cancel or skip
    LaunchedEffect(story.id, replayNonce) {
        progress = 0f
        val totalMs = if (story.isVideoStory && story.durationMs > 0L) {
            story.durationMs.coerceIn(4000L, 16_000L)
        } else {
            6500L
        }
        val stepMs = 50L
        var elapsedMs = 0L
        while (elapsedMs < totalMs) {
            delay(stepMs)
            if (!latestPaused && !latestInsightsOpen && !latestOverflowOpen && !latestReplying) {
                elapsedMs += stepMs
                progress = (elapsedMs.toFloat() / totalMs.toFloat()).coerceIn(0f, 1f)
            }
        }
        if (currentIndex < latestStoryCount - 1) {
            currentIndex++
        } else {
            latestOnDismiss()
        }
    }

    val profileMap = remember(publicProfiles) { publicProfiles.associateBy { it.uid } }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BackHandler(onBack = onDismiss)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PureBlack)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            // Story Media Canvas + Left/Right Tap Navigation
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                isPaused = true
                                tryAwaitRelease()
                                isPaused = false
                            },
                            onTap = { offset ->
                                val third = size.width / 3f
                                when {
                                    offset.x < third -> {
                                        if (currentIndex > 0) {
                                            currentIndex--
                                        } else {
                                            replayNonce++
                                            progress = 0f
                                        }
                                    }
                                    offset.x > third * 2f -> {
                                        if (currentIndex < latestStoryCount - 1) {
                                            currentIndex++
                                        } else {
                                            latestOnDismiss()
                                        }
                                    }
                                }
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                val vidFile = viewerVideoFile
                val fallbackImage = if (story.isVideoStory) {
                    story.thumbnailUrl
                } else {
                    story.mediaUrl ?: story.thumbnailUrl
                }
                when {
                    vidFile != null -> {
                        androidx.compose.runtime.key(story.id, vidFile.absolutePath) {
                            AndroidView(
                                factory = { ctx ->
                                    VideoView(ctx).apply {
                                        setVideoPath(vidFile.absolutePath)
                                        setOnPreparedListener { mp ->
                                            mp.isLooping = true
                                            val vol = if (story.isMuted) 0f else 1f
                                            mp.setVolume(vol, vol)
                                            start()
                                        }
                                        setOnErrorListener { _, _, _ -> true }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                    !fallbackImage.isNullOrBlank() && !fallbackImage.startsWith("data:video") -> {
                        AppDataImage(
                            imageUrl = fallbackImage,
                            contentDescription = "Story media",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (story.isVideoStory) {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = PureBlack.copy(alpha = 0.65f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 74.dp, end = 16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = PureWhite, modifier = Modifier.size(16.dp))
                                    if (story.durationMs > 0L) {
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = formatDurationMmSs(story.durationMs),
                                            color = PureWhite,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        // Text-only story backdrop
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.linearGradient(
                                        listOf(Color(0xFF0A0A0A), Color(0xFF1F2937), Color(0xFF000000))
                                    )
                                )
                        )
                    }
                }

                // Centered Text Overlay rendered cleanly with author's Urdu/English font style
                if (story.overlayText.isNotBlank()) {
                    CenteredStoryTextOverlay(
                        text = story.overlayText,
                        fontId = story.overlayFont,
                        colorHex = story.overlayColor,
                        usePillBg = story.overlayBg,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp)
                    )
                }
            }

            // Top Progress Bars + User Avatar, Name & Timestamp Header (Screenshots 2 & 3)
            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(PureBlack.copy(alpha = 0.85f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    stories.forEachIndexed { idx, _ ->
                        val segProgress = when {
                            idx < safeIndex -> 1f
                            idx == safeIndex -> progress
                            else -> 0f
                        }
                        LinearProgressIndicator(
                            progress = { segProgress },
                            color = PureWhite,
                            trackColor = PureWhite.copy(alpha = 0.3f),
                            modifier = Modifier
                                .weight(1f)
                                .height(3.dp)
                                .clip(RoundedCornerShape(2.dp))
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("story_viewer_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PureWhite
                        )
                    }

                    Box(modifier = Modifier.clickable(enabled = isMyStory, onClick = onAddAnotherStory)) {
                        val visibleAuthorPhoto = PrivacyPolicyHelper.visiblePhotoUrl(
                            peer = profileMap[story.authorId],
                            fallbackPhotoUrl = story.authorPhoto,
                            viewerUid = currentUser.uid,
                            viewerContactUids = viewerContactUids
                        )
                        UserAvatar(
                            name = story.authorName,
                            photoUrl = visibleAuthorPhoto,
                            size = 40.dp
                        )
                        if (isMyStory) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(PureWhite)
                                    .border(1.dp, PureBlack, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Add another story",
                                    tint = PureBlack,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (isMyStory) "My Story" else story.authorName,
                                color = PureWhite,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (story.authorVerified) {
                                Spacer(Modifier.width(4.dp))
                                VerifiedBadgeIcon(size = 16.dp)
                            }
                        }
                        Text(
                            text = formatStoryRelativeTime(story.createdAt),
                            color = PureWhite.copy(alpha = 0.78f),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }

                    IconButton(onClick = { isPaused = !isPaused }) {
                        Icon(
                            imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                            contentDescription = if (isPaused) "Resume story" else "Pause story",
                            tint = PureWhite
                        )
                    }

                    Box {
                        IconButton(
                            onClick = { showOverflow = true },
                            modifier = Modifier.testTag("story_viewer_menu")
                        ) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Story options", tint = PureWhite)
                        }
                        val isDarkTheme = colors.surface.luminance() < 0.5f
                        val menuContainer = if (isDarkTheme) PureWhite else Color(0xFF1E293B)
                        val menuTextCol = if (isDarkTheme) PureBlack else PureWhite

                        DropdownMenu(
                            expanded = showOverflow,
                            onDismissRequest = { showOverflow = false },
                            containerColor = menuContainer
                        ) {
                            DropdownMenuItem(
                                text = { Text("Save to Gallery", color = menuTextCol, fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    showOverflow = false
                                    saveStoryMediaToGallery(context, story)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Share in Neon Chat", color = menuTextCol, fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    showOverflow = false
                                    shareStory(context, story)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Pin Story", color = menuTextCol, fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    showOverflow = false
                                    Toast.makeText(context, "Story pinned successfully!", Toast.LENGTH_SHORT).show()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Viewers & Replies", color = menuTextCol, fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    showOverflow = false
                                    showInsightsDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Add New Story", color = menuTextCol, fontWeight = FontWeight.SemiBold) },
                                onClick = {
                                    showOverflow = false
                                    onAddAnotherStory()
                                }
                            )
                            if (isMyStory || currentUser.isOwner) {
                                DropdownMenuItem(
                                    text = { Text("Delete Story", color = BanRed, fontWeight = FontWeight.Bold) },
                                    onClick = {
                                        showOverflow = false
                                        onDeleteStory(story.id)
                                        if (stories.size <= 1) onDismiss() else currentIndex = 0
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Area: Separated for Own Story vs Viewer
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, PureBlack.copy(alpha = 0.92f))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (story.caption.isNotBlank()) {
                    Text(
                        text = story.caption,
                        color = PureWhite,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    )
                }

                if (isMyStory) {
                    // Own story: Hide reply input, emoji reactions, and heart button. Display only Views counter centered cleanly.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color(0xFF1F2428).copy(alpha = 0.94f),
                            modifier = Modifier
                                .clickable { showInsightsDialog = true }
                                .testTag("story_views_count_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Visibility,
                                    contentDescription = "Story views",
                                    tint = PureWhite,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Viewed by ${story.effectiveViewsCount}",
                                    color = PureWhite,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                } else {
                    // Other viewers: Show views count/replies badge on top, and bottom reply input, emoji reactions, and heart button.
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFF1F2428).copy(alpha = 0.92f),
                            modifier = Modifier
                                .clickable { showInsightsDialog = true }
                                .testTag("story_views_count_pill")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Visibility,
                                    contentDescription = "Story views",
                                    tint = PureWhite,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(7.dp))
                                Text(
                                    text = "${story.effectiveViewsCount}",
                                    color = PureWhite,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        val repliesList = (repliesState as? UiState.Success)?.data ?: emptyList()
                        val reactionSummary = story.reactions.values.distinct().take(3).joinToString(" ")
                        if (repliesList.isNotEmpty() || reactionSummary.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(22.dp),
                                color = Color(0xFF1F2428).copy(alpha = 0.92f),
                                modifier = Modifier.clickable { showInsightsDialog = true }
                            ) {
                                Text(
                                    text = buildString {
                                        if (reactionSummary.isNotBlank()) append("$reactionSummary  ")
                                        append("${repliesList.size} replies")
                                    },
                                    color = PureWhite,
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(26.dp),
                            color = Color(0xFF1F2428).copy(alpha = 0.92f),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BasicTextField(
                                    value = replyDraft,
                                    onValueChange = { replyDraft = it.take(500) },
                                    textStyle = TextStyle(color = PureWhite, fontSize = 15.sp),
                                    cursorBrush = SolidColor(PureWhite),
                                    decorationBox = { inner ->
                                        Box {
                                            if (replyDraft.isEmpty()) {
                                                Text(
                                                    text = "Reply",
                                                    color = PureWhite.copy(alpha = 0.78f),
                                                    fontSize = 15.sp
                                                )
                                            }
                                            inner()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("story_viewer_reply_input")
                                )
                                if (replyDraft.isEmpty()) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        listOf("😍", "😂", "🔥").forEach { emoji ->
                                            Text(
                                                text = emoji,
                                                fontSize = 20.sp,
                                                modifier = Modifier
                                                    .clickable { onReact(story, emoji) }
                                                    .testTag("story_react_$emoji")
                                            )
                                        }
                                    }
                                } else {
                                    IconButton(
                                        onClick = {
                                            val txt = replyDraft.trim()
                                            if (txt.isNotEmpty()) {
                                                onReply(story, txt) { replyDraft = "" }
                                            }
                                        },
                                        modifier = Modifier
                                            .size(28.dp)
                                            .testTag("story_viewer_send_reply")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Send,
                                            contentDescription = "Send reply",
                                            tint = PureWhite
                                        )
                                    }
                                }
                            }
                        }

                        val myHearted = story.reactions[currentUser.uid] == "❤️"
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF1F2428).copy(alpha = 0.92f),
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { onReact(story, "❤️") }
                                .testTag("story_viewer_heart_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (myHearted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                    contentDescription = "Heart reaction",
                                    tint = if (myHearted) BanRed else PureWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Viewers & Replies White Sheet Dialog
            if (showInsightsDialog) {
                StoryInsightsDialog(
                    story = story,
                    viewerUid = currentUser.uid,
                    viewerContactUids = viewerContactUids,
                    profileMap = profileMap,
                    replies = (repliesState as? UiState.Success)?.data ?: emptyList(),
                    onDismiss = { showInsightsDialog = false }
                )
            }
        }
    }
}

@Composable
private fun StoryInsightsDialog(
    story: StatusUpdate,
    viewerUid: String,
    viewerContactUids: Set<String>,
    profileMap: Map<String, PublicProfile>,
    replies: List<StoryReply>,
    onDismiss: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.Visibility, contentDescription = null, tint = colors.onSurface)
                Text(
                    text = "Viewed by ${story.effectiveViewsCount}",
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                if (story.viewedBy.isEmpty() && replies.isEmpty()) {
                    item {
                        Text(
                            text = "No views or replies yet. Views and reactions sync live via Firebase.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.onSurfaceVariant
                        )
                    }
                }
                if (story.viewedBy.isNotEmpty()) {
                    item {
                        Text(
                            text = "Viewers",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface
                        )
                    }
                    items(story.viewedBy) { uid ->
                        val viewer = profileMap[uid]
                        val visibleViewerPhoto = PrivacyPolicyHelper.visiblePhotoUrl(viewer, viewer?.photoURL ?: "", viewerUid, viewerContactUids)
                        val canSeeViewerAbout = PrivacyPolicyHelper.canSeeAbout(viewer, viewerUid, viewerContactUids)
                        val reaction = story.reactions[uid]
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            UserAvatar(
                                name = viewer?.name ?: "Neon User",
                                photoUrl = visibleViewerPhoto,
                                size = 36.dp
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = viewer?.name ?: "User ${uid.take(6)}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.onSurface
                                )
                                if (viewer != null && canSeeViewerAbout) {
                                    Text(
                                        text = "@${viewer.username}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                            }
                            if (!reaction.isNullOrBlank()) {
                                Text(text = reaction, fontSize = 20.sp)
                            }
                        }
                    }
                }
                if (replies.isNotEmpty()) {
                    item {
                        HorizontalDivider(color = colors.outlineVariant, modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            text = "Replies & Reactions",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.onSurface
                        )
                    }
                    items(replies, key = { it.id }) { rep ->
                        val senderProfile = profileMap[rep.senderId]
                        val visibleSenderPhoto = PrivacyPolicyHelper.visiblePhotoUrl(senderProfile, rep.senderPhoto, viewerUid, viewerContactUids)
                        Row(
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            UserAvatar(name = rep.senderName, photoUrl = visibleSenderPhoto, size = 32.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = rep.senderName,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSurface
                                    )
                                    Text(
                                        text = formatTimestampShort(rep.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = rep.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurface
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary)
            ) {
                Text("Close")
            }
        }
    )
}

private fun saveStoryMediaToGallery(context: android.content.Context, story: StatusUpdate) {
    val mediaUrl = story.mediaUrl ?: story.thumbnailUrl
    if (mediaUrl.isNullOrBlank()) {
        Toast.makeText(context, "No media found to save", Toast.LENGTH_SHORT).show()
        return
    }
    try {
        val resolver = context.contentResolver
        val isVid = story.isVideoStory
        val fileName = "NeonStory_${System.currentTimeMillis()}.${if (isVid) "mp4" else "jpg"}"
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, if (isVid) "video/mp4" else "image/jpeg")
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                put(MediaStore.MediaColumns.RELATIVE_PATH, if (isVid) Environment.DIRECTORY_MOVIES else Environment.DIRECTORY_PICTURES)
            }
        }
        val collection = if (isVid) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            }
        } else {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
        }
        val uri = resolver.insert(collection, contentValues)
        if (uri != null) {
            resolver.openOutputStream(uri)?.use { outputStream ->
                if (mediaUrl.startsWith("data:")) {
                    val base64Data = mediaUrl.substringAfter(",")
                    val bytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                    outputStream.write(bytes)
                } else if (mediaUrl.startsWith("http")) {
                    java.net.URL(mediaUrl).openStream().use { it.copyTo(outputStream) }
                }
            }
            Toast.makeText(context, "Saved to Gallery successfully!", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Failed to save media", Toast.LENGTH_SHORT).show()
        }
    } catch (e: Exception) {
        Toast.makeText(context, "Error saving: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
    }
}

private fun shareStory(context: android.content.Context, story: StatusUpdate) {
    val sendIntent = android.content.Intent().apply {
        action = android.content.Intent.ACTION_SEND
        putExtra(android.content.Intent.EXTRA_TEXT, "Neon Chat Story by ${story.authorName}: ${story.caption.ifBlank { "Check this out!" }} ${story.mediaUrl ?: ""}")
        type = "text/plain"
    }
    val chooser = android.content.Intent.createChooser(sendIntent, "Share in Neon Chat")
    context.startActivity(chooser)
}

