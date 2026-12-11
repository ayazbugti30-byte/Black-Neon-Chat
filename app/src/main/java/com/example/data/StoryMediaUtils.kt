package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.media.MediaMuxer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import android.util.Log
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.nio.ByteBuffer
import java.util.Date
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

enum class StoryCropAspect(val label: String, val ratio: Float?) {
    ORIGINAL("Original", null),
    VERTICAL_9_16("9:16", 9f / 16f),
    SQUARE_1_1("1:1", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
}

data class PickedStoryMedia(
    val uri: Uri,
    val isVideo: Boolean,
    val durationMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val frameThumbnails: List<Bitmap> = emptyList(),
    val previewBitmap: Bitmap? = null,
)

data class TrimmedStoryMediaResult(
    val mediaUrl: String,
    val mediaType: String,
    val thumbnailUrl: String?,
    val durationMs: Long,
)

suspend fun inspectPickedStoryMedia(
    context: Context,
    uri: Uri,
    stripFrameCount: Int = 7,
): PickedStoryMedia = withContext(Dispatchers.IO) {
    val mime = context.contentResolver.getType(uri).orEmpty().lowercase()
    val sizeBytes = queryUriFileSize(context, uri)
    val isVideo = mime.startsWith("video/") || uri.toString().lowercase().contains("video")

    if (isVideo) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val durationMs = (durStr?.toLongOrNull() ?: 5000L).coerceAtLeast(1000L)
            val frames = mutableListOf<Bitmap>()
            val count = stripFrameCount.coerceIn(3, 10)
            for (i in 0 until count) {
                val timeUs = ((durationMs.toDouble() * i / count.coerceAtLeast(1)) * 1000.0).toLong()
                val rawFrame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                if (rawFrame != null) {
                    val thumb = scaleBitmapToMax(rawFrame, 160)
                    if (thumb !== rawFrame) rawFrame.recycle()
                    frames.add(thumb)
                }
            }
            PickedStoryMedia(
                uri = uri,
                isVideo = true,
                durationMs = durationMs,
                fileSizeBytes = sizeBytes,
                frameThumbnails = frames,
                previewBitmap = frames.firstOrNull()
            )
        } catch (e: Exception) {
            Log.w("StoryMediaUtils", "Video inspection fallback", e)
            PickedStoryMedia(uri = uri, isVideo = true, durationMs = 5000L, fileSizeBytes = sizeBytes)
        } finally {
            runCatching { retriever.release() }
        }
    } else {
        val bmp = decodeSampledBitmap(context, uri, maxDim = 960)
        PickedStoryMedia(
            uri = uri,
            isVideo = false,
            durationMs = 0L,
            fileSizeBytes = sizeBytes,
            previewBitmap = bmp
        )
    }
}

suspend fun cropAndEncodeStoryImage(
    context: Context,
    uri: Uri,
    aspect: StoryCropAspect,
    zoom: Float = 1f,
    panX: Float = 0f,
    panY: Float = 0f,
    maxDimension: Int = 820,
): TrimmedStoryMediaResult? = withContext(Dispatchers.IO) {
    val src = decodeSampledBitmap(context, uri, maxDim = 1400) ?: return@withContext null
    try {
        val srcW = src.width.toFloat()
        val srcH = src.height.toFloat()
        val targetRatio = aspect.ratio ?: (srcW / srcH.coerceAtLeast(1f))

        val baseCropW: Float
        val baseCropH: Float
        if (srcW / srcH > targetRatio) {
            baseCropH = srcH
            baseCropW = baseCropH * targetRatio
        } else {
            baseCropW = srcW
            baseCropH = baseCropW / targetRatio
        }

        val safeZoom = zoom.coerceIn(1f, 3f)
        val cropW = (baseCropW / safeZoom).roundToInt().coerceIn(1, src.width)
        val cropH = (baseCropH / safeZoom).roundToInt().coerceIn(1, src.height)

        val maxOffsetX = ((src.width - cropW) / 2f).coerceAtLeast(0f)
        val maxOffsetY = ((src.height - cropH) / 2f).coerceAtLeast(0f)
        val centerX = src.width / 2f - panX.coerceIn(-1f, 1f) * maxOffsetX
        val centerY = src.height / 2f - panY.coerceIn(-1f, 1f) * maxOffsetY

        val left = (centerX - cropW / 2f).roundToInt().coerceIn(0, (src.width - cropW).coerceAtLeast(0))
        val top = (centerY - cropH / 2f).roundToInt().coerceIn(0, (src.height - cropH).coerceAtLeast(0))

        val cropped = Bitmap.createBitmap(src, left, top, cropW, cropH)
        val scaled = scaleBitmapToMax(cropped, maxDimension)
        if (cropped !== src && cropped !== scaled) cropped.recycle()

        val encoded = compressBitmapToJpegDataUri(scaled, targetMaxBytes = 150_000)
        if (scaled !== src) scaled.recycle()
        if (encoded == null) return@withContext null
        TrimmedStoryMediaResult(
            mediaUrl = encoded,
            mediaType = "image",
            thumbnailUrl = encoded,
            durationMs = 0L
        )
    } catch (e: Exception) {
        Log.w("StoryMediaUtils", "Failed to crop story image", e)
        null
    } finally {
        src.recycle()
    }
}

suspend fun trimAndEncodeStoryVideo(
    context: Context,
    uri: Uri,
    startMs: Long,
    endMs: Long,
    includeAudio: Boolean,
): TrimmedStoryMediaResult? = withContext(Dispatchers.IO) {
    val cleanStartMs = startMs.coerceAtLeast(0L)
    val cleanEndMs = endMs.coerceAtLeast(cleanStartMs + 500L)
    val clippedDurationMs = (cleanEndMs - cleanStartMs).coerceAtLeast(500L)

    val retriever = MediaMetadataRetriever()
    val thumbnailDataUri: String? = try {
        retriever.setDataSource(context, uri)
        val frame = retriever.getFrameAtTime(cleanStartMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: retriever.getFrameAtTime(0L)
        if (frame != null) {
            val scaled = scaleBitmapToMax(frame, 640)
            if (scaled !== frame) frame.recycle()
            val encoded = compressBitmapToJpegDataUri(scaled, targetMaxBytes = 90_000)
            scaled.recycle()
            encoded
        } else null
    } catch (_: Exception) {
        null
    } finally {
        runCatching { retriever.release() }
    }

    val outFile = File.createTempFile("neon_story_trim_", ".mp4", context.cacheDir)
    val muxedOk = trimMp4Segment(context, uri, outFile, cleanStartMs * 1000L, cleanEndMs * 1000L, includeAudio)
    try {
        if (muxedOk && outFile.exists() && outFile.length() in 1L..510_000L) {
            val bytes = outFile.readBytes()
            val dataUri = "data:video/mp4;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (dataUri.length <= 720_000) {
                return@withContext TrimmedStoryMediaResult(
                    mediaUrl = dataUri,
                    mediaType = "video",
                    thumbnailUrl = thumbnailDataUri,
                    durationMs = clippedDurationMs
                )
            }
        }
        // Fallback when raw MP4 bitrate exceeds Firestore document size: use poster image so sync succeeds
        val fallbackImage = thumbnailDataUri ?: return@withContext null
        TrimmedStoryMediaResult(
            mediaUrl = fallbackImage,
            mediaType = "video",
            thumbnailUrl = fallbackImage,
            durationMs = clippedDurationMs
        )
    } finally {
        outFile.delete()
    }
}

private fun trimMp4Segment(
    context: Context,
    uri: Uri,
    outFile: File,
    startUs: Long,
    endUs: Long,
    includeAudio: Boolean,
): Boolean {
    val extractor = MediaExtractor()
    var muxer: MediaMuxer? = null
    return try {
        extractor.setDataSource(context, uri, null)
        val trackCount = extractor.trackCount
        muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        val indexMap = HashMap<Int, Int>(trackCount)
        var maxBufferSize = 256 * 1024

        for (i in 0 until trackCount) {
            val format = extractor.getTrackFormat(i)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
            val select = mime.startsWith("video/") || (includeAudio && mime.startsWith("audio/"))
            if (select) {
                extractor.selectTrack(i)
                val dstIndex = muxer.addTrack(format)
                indexMap[i] = dstIndex
                if (format.containsKey(MediaFormat.KEY_MAX_INPUT_SIZE)) {
                    maxBufferSize = max(maxBufferSize, format.getInteger(MediaFormat.KEY_MAX_INPUT_SIZE))
                }
                if (mime.startsWith("video/") && format.containsKey(MediaFormat.KEY_ROTATION)) {
                    muxer.setOrientationHint(format.getInteger(MediaFormat.KEY_ROTATION))
                }
            }
        }

        if (indexMap.isEmpty()) return false
        muxer.start()
        extractor.seekTo(startUs, MediaExtractor.SEEK_TO_PREVIOUS_SYNC)

        val buffer = ByteBuffer.allocate(maxBufferSize)
        val bufferInfo = MediaCodec.BufferInfo()

        while (true) {
            bufferInfo.offset = 0
            bufferInfo.size = extractor.readSampleData(buffer, 0)
            if (bufferInfo.size < 0) {
                bufferInfo.size = 0
                break
            }
            val sampleTime = extractor.sampleTime
            if (endUs > 0 && sampleTime > endUs) {
                break
            }
            if (sampleTime >= startUs) {
                bufferInfo.presentationTimeUs = sampleTime - startUs
                @Suppress("WrongConstant")
                bufferInfo.flags = extractor.sampleFlags
                val trackIndex = extractor.sampleTrackIndex
                val dstTrack = indexMap[trackIndex]
                if (dstTrack != null) {
                    muxer.writeSampleData(dstTrack, buffer, bufferInfo)
                }
            }
            extractor.advance()
        }
        muxer.stop()
        true
    } catch (e: Exception) {
        Log.w("StoryMediaUtils", "MediaMuxer trim fallback", e)
        false
    } finally {
        runCatching { muxer?.release() }
        runCatching { extractor.release() }
    }
}

fun decodeVideoDataUriToTempFile(context: Context, dataUri: String, storyId: String): File? {
    if (!dataUri.startsWith("data:video")) return null
    return try {
        val safeKey = storyId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val cached = File(context.cacheDir, "neon_story_vid_$safeKey.mp4")
        if (cached.exists() && cached.length() > 0L) return cached
        val base64Part = dataUri.substringAfter("base64,", "")
        if (base64Part.isEmpty()) return null
        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
        cached.writeBytes(bytes)
        cached
    } catch (e: Exception) {
        Log.w("StoryMediaUtils", "Failed decoding video story", e)
        null
    }
}

private fun decodeSampledBitmap(context: Context, uri: Uri, maxDim: Int): Bitmap? {
    return try {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, boundsOpts) }
        val maxSide = max(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
        var sampleSize = 1
        while (maxSide / sampleSize > maxDim * 2) {
            sampleSize *= 2
        }
        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, decodeOpts) }
    } catch (_: Exception) {
        null
    }
}

private fun scaleBitmapToMax(bitmap: Bitmap, maxDim: Int): Bitmap {
    val scale = min(
        maxDim.toFloat() / bitmap.width.coerceAtLeast(1),
        maxDim.toFloat() / bitmap.height.coerceAtLeast(1)
    ).coerceAtMost(1f)
    if (scale >= 0.99f) return bitmap
    val w = (bitmap.width * scale).roundToInt().coerceAtLeast(1)
    val h = (bitmap.height * scale).roundToInt().coerceAtLeast(1)
    return Bitmap.createScaledBitmap(bitmap, w, h, true)
}

private fun compressBitmapToJpegDataUri(bitmap: Bitmap, targetMaxBytes: Int): String? {
    var quality = 82
    var bytes: ByteArray
    do {
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
        bytes = out.toByteArray()
        quality -= 12
    } while (bytes.size > targetMaxBytes && quality >= 24)
    if (bytes.size > targetMaxBytes + 40_000) return null
    return "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
}

private fun queryUriFileSize(context: Context, uri: Uri): Long {
    return try {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val idx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (idx >= 0) cursor.getLong(idx) else 0L
            } else 0L
        } ?: 0L
    } catch (_: Exception) {
        0L
    }
}

fun formatDurationMmSs(durationMs: Long): String {
    val totalSec = (durationMs / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return "$mins:${secs.toString().padStart(2, '0')}"
}

fun formatFileSizeReadable(bytes: Long): String {
    if (bytes <= 0L) return ""
    val kb = bytes / 1024.0
    return if (kb >= 1024.0) {
        String.format(java.util.Locale.US, "%.1f MB", kb / 1024.0)
    } else {
        "${kb.roundToInt()} KB"
    }
}

fun formatStoryRelativeTime(timestamp: Timestamp?): String {
    if (timestamp == null) return "Just now"
    val diffMs = abs(Date().time - timestamp.toDate().time)
    val minutes = diffMs / 60_000L
    return when {
        minutes < 1L -> "Just now"
        minutes == 1L -> "1 minute ago"
        minutes < 60L -> "$minutes minutes ago"
        else -> {
            val hours = minutes / 60L
            when {
                hours == 1L -> "1 hour ago"
                hours < 24L -> "$hours hours ago"
                else -> "${hours / 24L}d ago"
            }
        }
    }
}
