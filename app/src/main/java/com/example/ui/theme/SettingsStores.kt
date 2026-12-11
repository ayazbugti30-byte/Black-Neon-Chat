package com.example.ui.theme

import android.content.Context
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import org.json.JSONArray
import org.json.JSONObject

enum class ChatFontSizeOption(
    val id: String,
    val label: String,
    val messageFontSize: TextUnit,
    val messageLineHeight: TextUnit,
) {
    SMALL("small", "Small", 13.sp, 18.sp),
    MEDIUM("medium", "Medium", 15.sp, 21.sp),
    LARGE("large", "Large", 19.sp, 26.sp);

    companion object {
        fun fromId(raw: String?): ChatFontSizeOption =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: MEDIUM
    }
}

enum class ChatFontStyleOption(
    val id: String,
    val label: String,
    val sampleText: String,
    val fontFamily: FontFamily,
) {
    DEFAULT("default", "Default", "Clean & balanced", BodyFontFamily),
    MODERN("modern", "Modern", "Crisp geometric sans", SpaceGroteskFontFamily),
    CLASSIC("classic", "Classic", "Editorial serif style", PlayfairDisplayFontFamily),
    TYPEWRITER("typewriter", "Typewriter", "Monospace precision", JetBrainsMonoFontFamily);

    companion object {
        fun fromId(raw: String?): ChatFontStyleOption =
            entries.firstOrNull { it.id.equals(raw, ignoreCase = true) } ?: DEFAULT
    }
}

data class ChatPreferences(
    val enterIsSend: Boolean = false,
    val mediaVisibility: Boolean = true,
    val fontSize: ChatFontSizeOption = ChatFontSizeOption.MEDIUM,
    val fontStyle: ChatFontStyleOption = ChatFontStyleOption.DEFAULT,
    val defaultReaction: String = "❤️",
    val voiceTranscripts: Boolean = false,
    val recentMediaSuggestions: Boolean = true,
    val keepChatsArchived: Boolean = true,
)

data class SavedAccountSummary(
    val uid: String,
    val name: String,
    val username: String,
    val email: String,
    val photoUrl: String,
)

object ChatReactionCatalog {
    val emojis: List<String> = listOf(
        "❤️", "😂", "👍", "🔥", "😍", "😮", "😢", "🙏", "🎉", "👏"
    )

    fun orderedQuickBar(defaultReaction: String): List<String> {
        val cleanDefault = defaultReaction.trim().ifBlank { "❤️" }
        return listOf(cleanDefault) + emojis.filter { it != cleanDefault }
    }
}

object ChatSettingsStore {
    private const val PREFS_NAME = "neon_chat_chat_settings_prefs"
    private const val KEY_ENTER_IS_SEND = "enter_is_send"
    private const val KEY_MEDIA_VISIBILITY = "media_visibility"
    private const val KEY_FONT_SIZE = "font_size"
    private const val KEY_FONT_STYLE = "font_style"
    private const val KEY_DEFAULT_REACTION = "default_reaction"
    private const val KEY_VOICE_TRANSCRIPTS = "voice_transcripts"
    private const val KEY_RECENT_MEDIA_SUGGESTIONS = "recent_media_suggestions"
    private const val KEY_KEEP_CHATS_ARCHIVED = "keep_chats_archived"

    fun load(context: Context): ChatPreferences {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ChatPreferences(
            enterIsSend = prefs.getBoolean(KEY_ENTER_IS_SEND, false),
            mediaVisibility = prefs.getBoolean(KEY_MEDIA_VISIBILITY, true),
            fontSize = ChatFontSizeOption.fromId(prefs.getString(KEY_FONT_SIZE, "medium")),
            fontStyle = ChatFontStyleOption.fromId(prefs.getString(KEY_FONT_STYLE, "default")),
            defaultReaction = prefs.getString(KEY_DEFAULT_REACTION, "❤️") ?: "❤️",
            voiceTranscripts = prefs.getBoolean(KEY_VOICE_TRANSCRIPTS, false),
            recentMediaSuggestions = prefs.getBoolean(KEY_RECENT_MEDIA_SUGGESTIONS, true),
            keepChatsArchived = prefs.getBoolean(KEY_KEEP_CHATS_ARCHIVED, true),
        )
    }

    fun save(context: Context, prefsData: ChatPreferences) {
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENTER_IS_SEND, prefsData.enterIsSend)
            .putBoolean(KEY_MEDIA_VISIBILITY, prefsData.mediaVisibility)
            .putString(KEY_FONT_SIZE, prefsData.fontSize.id)
            .putString(KEY_FONT_STYLE, prefsData.fontStyle.id)
            .putString(KEY_DEFAULT_REACTION, prefsData.defaultReaction)
            .putBoolean(KEY_VOICE_TRANSCRIPTS, prefsData.voiceTranscripts)
            .putBoolean(KEY_RECENT_MEDIA_SUGGESTIONS, prefsData.recentMediaSuggestions)
            .putBoolean(KEY_KEEP_CHATS_ARCHIVED, prefsData.keepChatsArchived)
            .apply()
    }
}

object AccountRegistryStore {
    private const val PREFS_NAME = "neon_chat_saved_accounts_prefs"
    private const val KEY_ACCOUNTS_JSON = "saved_accounts_json"

    fun getSavedAccounts(context: Context): List<SavedAccountSummary> {
        val raw = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ACCOUNTS_JSON, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val uid = obj.optString("uid")
                if (uid.isBlank()) return@mapNotNull null
                SavedAccountSummary(
                    uid = uid,
                    name = obj.optString("name", "Neon User"),
                    username = obj.optString("username", ""),
                    email = obj.optString("email", ""),
                    photoUrl = obj.optString("photoUrl", ""),
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordAccount(context: Context, summary: SavedAccountSummary) {
        if (summary.uid.isBlank()) return
        val existing = getSavedAccounts(context).filter { it.uid != summary.uid }
        val updated = (listOf(summary) + existing).take(8)
        val arr = JSONArray()
        updated.forEach { acc ->
            arr.put(
                JSONObject().apply {
                    put("uid", acc.uid)
                    put("name", acc.name)
                    put("username", acc.username)
                    put("email", acc.email)
                    put("photoUrl", acc.photoUrl.take(40_000))
                }
            )
        }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_ACCOUNTS_JSON, arr.toString())
            .apply()
    }
}

object RecentMediaStore {
    private const val PREFS_NAME = "neon_chat_recent_media_prefs"
    private const val KEY_RECENT_DATA_URIS = "recent_media_data_uris"
    private const val MAX_ITEMS = 8

    fun getRecentMedia(context: Context): List<String> {
        val raw = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_RECENT_DATA_URIS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                arr.optString(i).takeIf { it.isNotBlank() }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun recordMedia(context: Context, dataUri: String) {
        if (dataUri.isBlank() || dataUri.length > 150_000) return
        val updated = (listOf(dataUri) + getRecentMedia(context).filter { it != dataUri }).take(MAX_ITEMS)
        val arr = JSONArray()
        updated.forEach { arr.put(it) }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_RECENT_DATA_URIS, arr.toString())
            .apply()
    }
}
