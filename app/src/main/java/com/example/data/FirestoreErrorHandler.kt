package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestoreException
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import kotlin.coroutines.cancellation.CancellationException

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class OperationType(val value: String) {
    CREATE("create"),
    UPDATE("update"),
    DELETE("delete"),
    LIST("list"),
    GET("get"),
    WRITE("write"),
}

fun handleFirestoreError(
    exception: Throwable,
    operationType: OperationType,
    path: String?
): String {
    val causes = generateSequence(exception) { it.cause }
    val rootError = causes.firstOrNull { it is FirebaseFirestoreException }
        ?: causes.firstOrNull { it !is CancellationException }
        ?: exception

    val auth = FirebaseAuth.getInstance()
    val currentUser = auth.currentUser

    val providerInfoList = currentUser?.providerData?.map { provider ->
        JSONObject().apply {
            put("providerId", provider.providerId)
            put("email", provider.email)
        }
    } ?: emptyList()

    val authInfoJson = JSONObject().apply {
        put("userId", currentUser?.uid)
        put("email", currentUser?.email)
        put("emailVerified", currentUser?.isEmailVerified)
        put("tenantId", currentUser?.tenantId)
        put("providerInfo", JSONArray(providerInfoList))
    }

    val errorInfoJson = JSONObject().apply {
        put("error", rootError.message ?: rootError.toString())
        put("operationType", operationType.value)
        put("path", path)
        put("authInfo", authInfoJson)
    }

    val jsonString = errorInfoJson.toString()
    Log.e("FirestoreError", "Firestore Error: $jsonString")
    return jsonString
}

fun unwrapFirestoreError(error: Throwable): Throwable {
    val firestoreError = generateSequence(error) { it.cause }
        .filterIsInstance<FirebaseFirestoreException>()
        .firstOrNull()
    if (firestoreError == null && error is CancellationException) throw error
    return firestoreError ?: error
}

fun encodeImageUriToDataUri(context: Context, uri: Uri, maxDimension: Int = 512): String? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val original = inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
        val scale = minOf(
            maxDimension.toFloat() / original.width.coerceAtLeast(1),
            maxDimension.toFloat() / original.height.coerceAtLeast(1),
            1f
        )
        val targetWidth = (original.width * scale).toInt().coerceAtLeast(1)
        val targetHeight = (original.height * scale).toInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(original, targetWidth, targetHeight, true)
        } else {
            original
        }
        var quality = 75
        var bytes: ByteArray
        do {
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            bytes = out.toByteArray()
            quality -= 15
        } while (bytes.size > 90_000 && quality >= 20)
        if (scaled !== original) scaled.recycle()
        original.recycle()
        if (bytes.size > 120_000) return null
        "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (e: Exception) {
        Log.w("ImageEncoding", "Failed to encode image uri", e)
        null
    }
}

fun encodeAudioFileToDataUri(file: java.io.File): String? {
    return try {
        if (!file.exists()) return null
        val bytes = file.readBytes()
        if (bytes.isEmpty() || bytes.size > 120_000) return null
        "data:audio/mp4;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
    } catch (e: Exception) {
        Log.w("AudioEncoding", "Failed to encode audio file", e)
        null
    }
}

fun decodeAudioDataUriToTempFile(context: Context, dataUri: String): java.io.File? {
    return try {
        val base64Part = dataUri.substringAfter("base64,", "")
        if (base64Part.isEmpty()) return null
        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
        val tempFile = java.io.File.createTempFile("neon_voice_", ".m4a", context.cacheDir)
        tempFile.writeBytes(bytes)
        tempFile
    } catch (e: Exception) {
        Log.w("AudioDecoding", "Failed to decode audio data URI", e)
        null
    }
}

fun saveImageDataUriToDevice(
    context: Context,
    dataUri: String,
    mediaVisibility: Boolean,
): Result<String> {
    return try {
        val base64Part = dataUri.substringAfter("base64,", "")
        require(base64Part.isNotEmpty()) { "No image data available to save." }
        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
        require(bytes.isNotEmpty()) { "Image data is empty." }

        val filename = "NeonChat_${System.currentTimeMillis()}.jpg"
        if (mediaVisibility && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = android.content.ContentValues().apply {
                put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, filename)
                put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(
                    android.provider.MediaStore.Images.Media.RELATIVE_PATH,
                    android.os.Environment.DIRECTORY_PICTURES + "/Neon Chat"
                )
                put(android.provider.MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("Could not create gallery entry")
            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
            } ?: throw IllegalStateException("Could not write image to gallery")
            values.clear()
            values.put(android.provider.MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            Result.success("Saved to device gallery (Pictures/Neon Chat)")
        } else {
            val privateDir = java.io.File(context.filesDir, "private_chat_media").apply { mkdirs() }
            val outFile = java.io.File(privateDir, filename)
            outFile.writeBytes(bytes)
            val msg = if (mediaVisibility) {
                "Saved inside Neon Chat media folder"
            } else {
                "Saved privately in app (hidden from device gallery)"
            }
            Result.success(msg)
        }
    } catch (e: Exception) {
        Log.e("MediaSave", "Failed saving chat media", e)
        Result.failure(e)
    }
}

