package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.PrivacyPolicyHelper
import com.example.data.PublicProfile
import com.example.data.StatusUpdate
import com.example.data.UiState
import com.example.data.UserAccount
import com.example.data.formatDurationMmSs
import com.example.data.formatStoryRelativeTime
import com.example.ui.components.AppDataImage
import com.example.ui.components.RotatingStoryAvatar
import com.example.ui.components.UserAvatar
import com.example.ui.components.VerifiedBadgeIcon
import com.example.ui.theme.BanRed
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite

private data class AuthorStoryGroup(
    val authorId: String,
    val authorName: String,
    val authorPhoto: String,
    val authorVerified: Boolean,
    val stories: List<StatusUpdate>,
)

@Composable
fun UpdatesTabScreen(
    currentUser: UserAccount,
    updatesState: UiState<List<StatusUpdate>>,
    publicProfiles: List<PublicProfile> = emptyList(),
    viewerContactUids: Set<String> = emptySet(),
    isSubmitting: Boolean,
    onPublishStory: (StoryDraftPayload, onDone: () -> Unit) -> Unit,
    onOpenStoryViewer: (authorId: String, initialStoryId: String?) -> Unit,
    onDeleteUpdate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    var pendingEditorUri by remember { mutableStateOf<Uri?>(null) }
    var showStoryEditor by remember { mutableStateOf(false) }

    val storyMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingEditorUri = uri
            showStoryEditor = true
        }
    }

    val openStoryFilePicker: () -> Unit = {
        storyMediaPicker.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
        )
    }

    if (showStoryEditor) {
        FullScreenStoryEditorDialog(
            initialMediaUri = pendingEditorUri,
            isSubmitting = isSubmitting,
            onDismiss = {
                showStoryEditor = false
                pendingEditorUri = null
            },
            onPublishStory = { draft ->
                onPublishStory(draft) {
                    showStoryEditor = false
                    pendingEditorUri = null
                }
            }
        )
    }

    val allStories = (updatesState as? UiState.Success)?.data ?: emptyList()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        // High-Contrast Top Bar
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
                        text = "Stories",
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.onSurface
                    )
                    Button(
                        onClick = openStoryFilePicker,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                        shape = RoundedCornerShape(20.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("stories_add_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Story", style = MaterialTheme.typography.labelLarge)
                    }
                }
                HorizontalDivider(color = colors.outlineVariant)
            }
        }

        val profileByUid = remember(publicProfiles) {
            publicProfiles.associateBy { it.uid }
        }
        val myStories = remember(allStories, currentUser.uid) {
            allStories.filter { it.authorId == currentUser.uid }
        }
        val otherGroups = remember(allStories, currentUser.uid, profileByUid, viewerContactUids) {
            allStories.filter { it.authorId != currentUser.uid }
                .groupBy { it.authorId }
                .map { (uid, list) ->
                    val latest = list.first()
                    val visiblePhoto = PrivacyPolicyHelper.visiblePhotoUrl(
                        peer = profileByUid[uid],
                        fallbackPhotoUrl = latest.authorPhoto,
                        viewerUid = currentUser.uid,
                        viewerContactUids = viewerContactUids
                    )
                    AuthorStoryGroup(
                        authorId = uid,
                        authorName = latest.authorName,
                        authorPhoto = visiblePhoto,
                        authorVerified = latest.authorVerified,
                        stories = list
                    )
                }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Story Creation & Story Rings Strip
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = colors.surfaceVariant,
                    border = BorderStroke(1.dp, colors.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(74.dp)
                                        .clickable {
                                            if (myStories.isNotEmpty()) {
                                                onOpenStoryViewer(currentUser.uid, myStories.first().id)
                                            } else {
                                                openStoryFilePicker()
                                            }
                                        }
                                        .testTag("my_story_ring_item")
                                ) {
                                    Box {
                                        if (myStories.isNotEmpty()) {
                                            RotatingStoryAvatar(
                                                name = currentUser.name,
                                                photoUrl = currentUser.photoURL,
                                                size = 58.dp
                                            )
                                        } else {
                                            UserAvatar(
                                                name = currentUser.name,
                                                photoUrl = currentUser.photoURL,
                                                size = 62.dp
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(colors.primary)
                                                .border(2.dp, colors.surface, CircleShape)
                                                .clickable { openStoryFilePicker() }
                                                .testTag("my_story_plus_badge"),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Add,
                                                contentDescription = "Add Story",
                                                tint = colors.onPrimary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "My Story",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            items(otherGroups, key = { it.authorId }) { group ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .width(74.dp)
                                        .clickable {
                                            onOpenStoryViewer(group.authorId, group.stories.firstOrNull()?.id)
                                        }
                                        .testTag("story_ring_${group.authorId}")
                                ) {
                                    RotatingStoryAvatar(
                                        name = group.authorName,
                                        photoUrl = group.authorPhoto,
                                        size = 58.dp
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = group.authorName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = colors.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = openStoryFilePicker,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primary, contentColor = colors.onPrimary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("story_pick_media_button")
                            ) {
                                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Photo / Video Story")
                            }
                            OutlinedButton(
                                onClick = {
                                    pendingEditorUri = null
                                    showStoryEditor = true
                                },
                                border = BorderStroke(1.dp, colors.primary),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.primary),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.testTag("story_text_editor_button")
                            ) {
                                Icon(Icons.Filled.TextFields, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Text")
                            }
                        }
                    }
                }
            }

            when (updatesState) {
                is UiState.Loading -> {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(36.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = colors.primary)
                        }
                    }
                }
                is UiState.Error -> {
                    item {
                        Text(
                            text = updatesState.message,
                            color = BanRed,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is UiState.Success -> {
                    if (allStories.isEmpty()) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.DynamicFeed,
                                    contentDescription = null,
                                    tint = colors.onSurfaceVariant,
                                    modifier = Modifier.size(44.dp)
                                )
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = "No stories yet",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.onSurface
                                )
                                Text(
                                    text = "Tap Story above to pick a photo or video and share.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(allStories, key = { it.id }) { story ->
                            val authorProfile = profileByUid[story.authorId]
                            val visibleAuthorPhoto = PrivacyPolicyHelper.visiblePhotoUrl(
                                peer = authorProfile,
                                fallbackPhotoUrl = story.authorPhoto,
                                viewerUid = currentUser.uid,
                                viewerContactUids = viewerContactUids
                            )
                            val canSeeAuthorAbout = PrivacyPolicyHelper.canSeeAbout(
                                peer = authorProfile,
                                viewerUid = currentUser.uid,
                                viewerContactUids = viewerContactUids
                            )
                            StoryFeedCard(
                                story = story,
                                visibleAuthorPhoto = visibleAuthorPhoto,
                                showAuthorUsername = canSeeAuthorAbout,
                                canDelete = story.authorId == currentUser.uid || currentUser.isOwner,
                                onOpenViewer = {
                                    onOpenStoryViewer(story.authorId, story.id)
                                },
                                onDelete = { onDeleteUpdate(story.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryFeedCard(
    story: StatusUpdate,
    visibleAuthorPhoto: String,
    showAuthorUsername: Boolean,
    canDelete: Boolean,
    onOpenViewer: () -> Unit,
    onDelete: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface,
        border = BorderStroke(1.dp, colors.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenViewer)
            .testTag("story_card_${story.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                RotatingStoryAvatar(
                    name = story.authorName,
                    photoUrl = visibleAuthorPhoto,
                    size = 42.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = story.authorName,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface
                        )
                        if (story.authorVerified) {
                            Spacer(Modifier.width(4.dp))
                            VerifiedBadgeIcon(size = 16.dp)
                        }
                    }
                    val subtitle = if (showAuthorUsername && story.authorUsername.isNotBlank()) {
                        "@${story.authorUsername} • ${formatStoryRelativeTime(story.createdAt)}"
                    } else {
                        formatStoryRelativeTime(story.createdAt)
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )
                }

                // Live Eye Views Badge
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.surfaceVariant
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = "Views",
                            tint = colors.onSurface,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "${story.effectiveViewsCount}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.onSurface
                        )
                    }
                }

                if (canDelete) {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Delete story",
                            tint = colors.onSurface
                        )
                    }
                }
            }

            val previewMedia = story.thumbnailUrl?.takeIf { it.isNotBlank() } ?: story.mediaUrl
            if (!previewMedia.isNullOrBlank() || story.overlayText.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(listOf(PureBlack, Color(0xFF1F2937)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (!previewMedia.isNullOrBlank() && !previewMedia.startsWith("data:video")) {
                        AppDataImage(
                            imageUrl = previewMedia,
                            contentDescription = "Story preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    if (story.overlayText.isNotBlank()) {
                        CenteredStoryTextOverlay(
                            text = story.overlayText,
                            fontId = story.overlayFont,
                            colorHex = story.overlayColor,
                            usePillBg = story.overlayBg,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                    if (story.isVideoStory) {
                        Surface(
                            shape = CircleShape,
                            color = PureBlack.copy(alpha = 0.65f),
                            modifier = Modifier.size(50.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Play video story",
                                    tint = PureWhite,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        if (story.durationMs > 0L) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PureBlack.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = PureWhite, modifier = Modifier.size(14.dp))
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
            }

            if (story.caption.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = story.caption,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurface
                )
            }
        }
    }
}
