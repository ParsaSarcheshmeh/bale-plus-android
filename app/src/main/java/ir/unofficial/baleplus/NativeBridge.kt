package ir.unofficial.baleplus

import org.json.JSONArray
import org.json.JSONObject

data class BlockedEvent(
    val timestamp: String,
    val target: String,
    val reason: String,
)

data class PrivacyState(
    val blockedCount: Long,
    val allowedCount: Long,
    val ghostMode: Boolean,
    val ghostRead: Boolean,
    val ghostTyping: Boolean,
    val ghostOnline: Boolean,
    val hidePhone: Boolean,
    val confirmBeforeCall: Boolean,
    val linkGuard: Boolean,
    val editHistory: Boolean,
    val stripFingerprints: Boolean,
    val stripExif: Boolean,
    val exifStrippedCount: Long,
    val antiDelete: Boolean,
    val streamerMode: Boolean,
    val screenShield: Boolean,
    val autoLockMins: Int,
    val mutedKeywords: List<String>,
    val recentBlocks: List<BlockedEvent>,
)

data class ReactionItem(
    val emoji: String,
    val count: Int,
    val me: Boolean,
)

data class ChatMessage(
    val id: String,
    val sender: String,
    val text: String,
    val time: String,
    val outgoing: Boolean,
    val read: Boolean,
    val replyTo: String?,
    val reactions: List<ReactionItem>,
    val bookmarked: Boolean,
    val editedPrevious: String?,
    val views: String?,
    val silent: Boolean,
    val scheduledAt: String?,
    val forwardedFrom: String?,
    val dateLabel: String,
    val edited: Boolean,
)

data class ChatDialog(
    val id: String,
    val title: String,
    val subtitle: String,
    val category: String,
    val handle: String,
    val avatarInitials: String,
    val avatarHex: String,
    val lastMessage: String,
    val lastTime: String,
    val unread: Int,
    val pinned: Boolean,
    val favorite: Boolean,
    val muted: Boolean,
    val verified: Boolean,
    val online: Boolean,
    val archived: Boolean,
    val draft: String,
    val pinnedMessageId: String?,
    val markedUnread: Boolean,
    val localNote: String,
    val messages: List<ChatMessage>,
    val deletedArchive: List<ChatMessage>,
)

data class MeetSession(
    val callId: String,
    val roomTitle: String,
    val chatId: String,
    val joinUrl: String,
    val video: Boolean,
    val muted: Boolean,
    val participants: Int,
    val startedAt: String,
)

data class QuickSnippet(
    val id: String,
    val trigger: String,
    val body: String,
)

data class ChatFolder(
    val id: String,
    val name: String,
    val categories: List<String>,
    val unreadOnly: Boolean,
    val favoritesOnly: Boolean,
    val enabled: Boolean,
)

data class SavedCard(
    val id: String,
    val label: String,
    val cardNumber: String,
    val bankName: String,
    val sheba: String,
    val ownerName: String,
)

data class VoiceRoomState(
    val roomId: String,
    val title: String,
    val chatId: String,
    val speakers: List<String>,
    val listeners: Int,
    val handRaised: Boolean,
    val muted: Boolean,
    val startedAt: String,
)

data class StorageStats(
    val dialogsCount: Int,
    val messagesCount: Int,
    val bookmarksCount: Int,
    val deletedVaultCount: Int,
    val stateBytes: Long,
)

data class LinkCheckResult(
    val cleanUrl: String,
    val strippedParams: Int,
    val host: String,
    val risk: String,
    val warnings: List<String>,
)

data class UserPrefs(
    val themeSkin: String,
    val appIcon: String,
    val wallpaper: String,
    val fastMotion: Boolean,
    val fontScale: Float,
    val bubbleRadius: Int,
    val hasPin: Boolean,
    val accentHex: String,
    val listDensity: String,
    val doubleTapEmoji: String,
    val swipeLeftAction: String,
    val swipeRightAction: String,
    val enterToSend: Boolean,
    val groupMessages: Boolean,
    val showSeconds: Boolean,
    val forwardNoQuote: Boolean,
    val autoSyncSecs: Int,
    val showStoriesStrip: Boolean,
    val bottomNavEnabled: Boolean,
    val readingSepia: Boolean,
)

data class AuthState(
    val authenticated: Boolean,
    val mode: String,
    val step: String,
    val phone: String,
    val displayName: String,
    val statusMessage: String,
    val errorMessage: String?,
)

data class CoreSnapshot(
    val brand: String,
    val signedIn: Boolean,
    val auth: AuthState,
    val displayName: String,
    val phone: String,
    val deviceHash: String,
    val privacy: PrivacyState,
    val prefs: UserPrefs,
    val dialogs: List<ChatDialog>,
    val activeMeet: MeetSession?,
    val snippets: List<QuickSnippet>,
    val folders: List<ChatFolder>,
    val savedCards: List<SavedCard>,
    val voiceRoom: VoiceRoomState?,
    val storageStats: StorageStats,
    val lastSyncedAt: String,
)

object NativeBridge {
    @Volatile
    private var nativeLoaded = false

    init {
        nativeLoaded = runCatching {
            System.loadLibrary("bale_plus_core")
            true
        }.getOrDefault(false)
    }

    external fun nativeInit(dataDir: String): String
    external fun nativeGetSnapshot(): String
    external fun nativeCommand(cmd: String, payloadJson: String): String
    external fun nativeSendMessage(chatId: String, text: String, replyTo: String): String
    external fun nativeToggleReaction(chatId: String, msgId: String, emoji: String): String
    external fun nativeToggleBookmark(chatId: String, msgId: String): String
    external fun nativeSetPrivacyFlag(key: String, enabled: Boolean): String
    external fun nativeSetPref(key: String, value: String): String
    external fun nativeStartMeet(chatId: String, video: Boolean): String
    external fun nativeMeetAction(action: String): String
    external fun nativeAuthRequestOtp(phone: String): String
    external fun nativeAuthVerifyOtp(code: String): String
    external fun nativeAuthVerifyPassword(password: String): String
    external fun nativeSaveNote(text: String): String
    external fun nativeLoadHistory(chatId: String): String

    private fun safeCall(block: () -> String): CoreSnapshot {
        if (!nativeLoaded) {
            return fallbackSnapshot("هسته بومی Rust بارگذاری نشد؛ لطفاً نسخه سازگار با پردازنده دستگاه را نصب کنید.")
        }
        return runCatching { parseSnapshot(block()) }
            .getOrElse { fallbackSnapshot("خطای موقت در خواندن وضعیت هسته بومی؛ دوباره تلاش کنید.") }
    }

    private fun execSnapshot(cmd: String, payload: JSONObject = JSONObject()): CoreSnapshot =
        safeCall { nativeCommand(cmd, payload.toString()) }

    fun initCore(dataDir: String): CoreSnapshot = safeCall { nativeInit(dataDir) }
    fun getSnapshot(): CoreSnapshot = safeCall { nativeGetSnapshot() }
    fun sendMessage(chatId: String, text: String, replyTo: String = ""): CoreSnapshot =
        safeCall { nativeSendMessage(chatId, text, replyTo) }

    fun sendMessageExt(
        chatId: String,
        text: String,
        replyTo: String = "",
        silent: Boolean = false,
        scheduledAt: String? = null,
    ): CoreSnapshot = execSnapshot(
        "message_send_ext",
        JSONObject().apply {
            put("chat_id", chatId)
            put("text", text)
            put("reply_to", replyTo)
            put("silent", silent)
            if (!scheduledAt.isNullOrBlank()) put("scheduled_at", scheduledAt)
        },
    )

    fun toggleReaction(chatId: String, msgId: String, emoji: String): CoreSnapshot =
        safeCall { nativeToggleReaction(chatId, msgId, emoji) }

    fun toggleBookmark(chatId: String, msgId: String): CoreSnapshot =
        safeCall { nativeToggleBookmark(chatId, msgId) }

    fun setPrivacyFlag(key: String, enabled: Boolean): CoreSnapshot =
        safeCall { nativeSetPrivacyFlag(key, enabled) }

    fun setPrivacyValue(key: String, value: Any): CoreSnapshot = execSnapshot(
        "privacy_set",
        JSONObject().apply {
            put("key", key)
            put("value", value)
        },
    )

    fun setPref(key: String, value: String): CoreSnapshot =
        safeCall { nativeSetPref(key, value) }

    fun setPrefExt(key: String, value: String): CoreSnapshot = execSnapshot(
        "pref_set",
        JSONObject().apply {
            put("key", key)
            put("value", value)
        },
    )

    fun chatToggle(chatId: String, field: String): CoreSnapshot = execSnapshot(
        "chat_toggle",
        JSONObject().apply {
            put("chat_id", chatId)
            put("field", field)
        },
    )

    fun setNote(chatId: String, note: String): CoreSnapshot = execSnapshot(
        "chat_set_note",
        JSONObject().apply {
            put("chat_id", chatId)
            put("note", note)
        },
    )

    fun setDraft(chatId: String, draft: String): CoreSnapshot = execSnapshot(
        "chat_set_draft",
        JSONObject().apply {
            put("chat_id", chatId)
            put("draft", draft)
        },
    )

    fun pinMessage(chatId: String, messageId: String): CoreSnapshot = execSnapshot(
        "chat_pin_message",
        JSONObject().apply {
            put("chat_id", chatId)
            put("message_id", messageId)
        },
    )

    fun clearLocalChat(chatId: String): CoreSnapshot = execSnapshot(
        "chat_clear_local",
        JSONObject().apply { put("chat_id", chatId) },
    )

    fun editMessage(chatId: String, messageId: String, newText: String): CoreSnapshot = execSnapshot(
        "message_edit",
        JSONObject().apply {
            put("chat_id", chatId)
            put("message_id", messageId)
            put("new_text", newText)
        },
    )

    fun deleteMessage(chatId: String, messageId: String): CoreSnapshot = execSnapshot(
        "message_delete",
        JSONObject().apply {
            put("chat_id", chatId)
            put("message_id", messageId)
        },
    )

    fun forwardMessage(
        fromChatId: String,
        messageId: String,
        toChatId: String,
        hideSender: Boolean,
    ): CoreSnapshot = execSnapshot(
        "message_forward",
        JSONObject().apply {
            put("from_chat_id", fromChatId)
            put("message_id", messageId)
            put("to_chat_id", toChatId)
            put("hide_sender", hideSender)
        },
    )

    fun setPin(pin: String): CoreSnapshot = execSnapshot(
        "pin_set",
        JSONObject().apply { put("pin", pin) },
    )

    fun verifyPin(pin: String): Boolean {
        if (!nativeLoaded) return true
        return runCatching {
            val raw = nativeCommand("pin_verify", JSONObject().apply { put("pin", pin) }.toString())
            JSONObject(raw).optBoolean("ok", false)
        }.getOrDefault(false)
    }

    fun upsertSnippet(id: String, trigger: String, body: String): CoreSnapshot = execSnapshot(
        "snippet_upsert",
        JSONObject().apply {
            put("id", id)
            put("trigger", trigger)
            put("body", body)
        },
    )

    fun deleteSnippet(id: String): CoreSnapshot = execSnapshot(
        "snippet_delete",
        JSONObject().apply { put("id", id) },
    )

    fun upsertFolder(
        id: String,
        name: String,
        categories: List<String>,
        unreadOnly: Boolean,
        favoritesOnly: Boolean,
        enabled: Boolean,
    ): CoreSnapshot = execSnapshot(
        "folder_upsert",
        JSONObject().apply {
            put("id", id)
            put("name", name)
            put("categories", JSONArray(categories))
            put("unread_only", unreadOnly)
            put("favorites_only", favoritesOnly)
            put("enabled", enabled)
        },
    )

    fun deleteFolder(id: String): CoreSnapshot = execSnapshot(
        "folder_delete",
        JSONObject().apply { put("id", id) },
    )

    fun addKeyword(word: String): CoreSnapshot = execSnapshot(
        "keyword_add",
        JSONObject().apply { put("word", word) },
    )

    fun removeKeyword(word: String): CoreSnapshot = execSnapshot(
        "keyword_remove",
        JSONObject().apply { put("word", word) },
    )

    fun addCard(label: String, cardNumber: String, sheba: String, ownerName: String): CoreSnapshot =
        execSnapshot(
            "card_add",
            JSONObject().apply {
                put("label", label)
                put("card_number", cardNumber)
                put("sheba", sheba)
                put("owner_name", ownerName)
            },
        )

    fun deleteCard(id: String): CoreSnapshot = execSnapshot(
        "card_delete",
        JSONObject().apply { put("id", id) },
    )

    fun startVoiceRoom(chatId: String, title: String): CoreSnapshot = execSnapshot(
        "voice_room_start",
        JSONObject().apply {
            put("chat_id", chatId)
            put("title", title)
        },
    )

    fun voiceRoomAction(cmd: String): CoreSnapshot = execSnapshot(cmd)

    fun inspectLink(url: String): LinkCheckResult {
        if (!nativeLoaded) {
            return LinkCheckResult(url, 0, url, "caution", emptyList())
        }
        return runCatching {
            val raw = nativeCommand("inspect_link", JSONObject().apply { put("url", url) }.toString())
            val o = JSONObject(raw)
            val wArr = o.optJSONArray("warnings") ?: JSONArray()
            val warnings = List(wArr.length()) { i -> wArr.optString(i) }
            LinkCheckResult(
                cleanUrl = o.optString("clean_url", url),
                strippedParams = o.optInt("stripped_params", 0),
                host = o.optString("host", ""),
                risk = o.optString("risk", "safe"),
                warnings = warnings,
            )
        }.getOrElse { LinkCheckResult(url, 0, url, "caution", emptyList()) }
    }

    fun exportBackup(): String {
        if (!nativeLoaded) return "{}"
        return runCatching { nativeCommand("export_backup", "{}") }.getOrDefault("{}")
    }

    fun clearCache(): CoreSnapshot = execSnapshot("clear_cache")
    fun resetPrefs(): CoreSnapshot = execSnapshot("reset_prefs")

    fun startMeet(chatId: String, video: Boolean): CoreSnapshot =
        safeCall { nativeStartMeet(chatId, video) }

    fun meetAction(action: String): CoreSnapshot =
        safeCall { nativeMeetAction(action) }

    fun authRequestOtp(phone: String): CoreSnapshot = safeCall { nativeAuthRequestOtp(phone) }
    fun authVerifyOtp(code: String): CoreSnapshot = safeCall { nativeAuthVerifyOtp(code) }
    fun authVerifyPassword(password: String): CoreSnapshot = safeCall { nativeAuthVerifyPassword(password) }
    fun authReset(): CoreSnapshot = meetAction("auth_reset")
    fun authResendOtp(): CoreSnapshot = meetAction("auth_resend")
    fun authEnterDemo(): CoreSnapshot = meetAction("auth_demo")
    fun authLogout(): CoreSnapshot = meetAction("auth_logout")
    fun saveNote(text: String): CoreSnapshot = safeCall { nativeSaveNote(text) }
    fun syncDialogs(): CoreSnapshot = meetAction("sync_dialogs")
    fun loadHistory(chatId: String): CoreSnapshot = safeCall { nativeLoadHistory(chatId) }

    private fun fallbackSnapshot(err: String): CoreSnapshot = CoreSnapshot(
        brand = "bale",
        signedIn = false,
        auth = AuthState(
            authenticated = false,
            mode = "signed_out",
            step = "phone",
            phone = "",
            displayName = "",
            statusMessage = "برای شروع، شماره موبایل خود را وارد کنید.",
            errorMessage = err,
        ),
        displayName = "",
        phone = "",
        deviceHash = "0000000000000000",
        privacy = PrivacyState(
            blockedCount = 0,
            allowedCount = 0,
            ghostMode = true,
            ghostRead = true,
            ghostTyping = true,
            ghostOnline = true,
            hidePhone = false,
            confirmBeforeCall = true,
            linkGuard = true,
            editHistory = true,
            stripFingerprints = true,
            stripExif = true,
            exifStrippedCount = 0,
            antiDelete = true,
            streamerMode = false,
            screenShield = true,
            autoLockMins = 5,
            mutedKeywords = emptyList(),
            recentBlocks = emptyList(),
        ),
        prefs = UserPrefs(
            themeSkin = "bale_pine_dark",
            appIcon = "jewel",
            wallpaper = "clean_solid",
            fastMotion = true,
            fontScale = 1.0f,
            bubbleRadius = 18,
            hasPin = false,
            accentHex = "#00A884",
            listDensity = "comfortable",
            doubleTapEmoji = "❤️",
            swipeLeftAction = "archive",
            swipeRightAction = "pin",
            enterToSend = true,
            groupMessages = true,
            showSeconds = false,
            forwardNoQuote = false,
            autoSyncSecs = 30,
            showStoriesStrip = false,
            bottomNavEnabled = true,
            readingSepia = false,
        ),
        dialogs = emptyList(),
        activeMeet = null,
        snippets = emptyList(),
        folders = emptyList(),
        savedCards = emptyList(),
        voiceRoom = null,
        storageStats = StorageStats(0, 0, 0, 0, 0L),
        lastSyncedAt = "",
    )

    private fun parseSnapshot(raw: String): CoreSnapshot {
        val root = JSONObject(raw)
        val priv = root.getJSONObject("privacy")
        val recentArr = priv.optJSONArray("recent_blocks") ?: JSONArray()
        val recent = List(recentArr.length()) { i ->
            val o = recentArr.getJSONObject(i)
            BlockedEvent(
                timestamp = o.optString("timestamp"),
                target = o.optString("target"),
                reason = o.optString("reason"),
            )
        }
        val kwArr = priv.optJSONArray("muted_keywords") ?: JSONArray()
        val keywords = List(kwArr.length()) { i -> kwArr.optString(i) }.filter { it.isNotBlank() }

        val privacy = PrivacyState(
            blockedCount = priv.optLong("blocked_count"),
            allowedCount = priv.optLong("allowed_count"),
            ghostMode = priv.optBoolean("ghost_mode", true),
            ghostRead = priv.optBoolean("ghost_read", true),
            ghostTyping = priv.optBoolean("ghost_typing", true),
            ghostOnline = priv.optBoolean("ghost_online", true),
            hidePhone = priv.optBoolean("hide_phone", false),
            confirmBeforeCall = priv.optBoolean("confirm_before_call", true),
            linkGuard = priv.optBoolean("link_guard", true),
            editHistory = priv.optBoolean("edit_history", true),
            stripFingerprints = priv.optBoolean("strip_fingerprints", true),
            stripExif = priv.optBoolean("strip_exif", true),
            exifStrippedCount = priv.optLong("exif_stripped_count"),
            antiDelete = priv.optBoolean("anti_delete", true),
            streamerMode = priv.optBoolean("streamer_mode", false),
            screenShield = priv.optBoolean("screen_shield", true),
            autoLockMins = priv.optInt("auto_lock_mins", 5),
            mutedKeywords = keywords,
            recentBlocks = recent,
        )

        val pr = root.getJSONObject("prefs")
        val prefs = UserPrefs(
            themeSkin = pr.optString("theme_skin", "bale_pine_dark"),
            appIcon = pr.optString("app_icon", "jewel"),
            wallpaper = pr.optString("wallpaper", "clean_solid"),
            fastMotion = pr.optBoolean("fast_motion", true),
            fontScale = pr.optDouble("font_scale", 1.0).toFloat(),
            bubbleRadius = pr.optInt("bubble_radius", 18),
            hasPin = pr.optBoolean("has_pin", false),
            accentHex = pr.optString("accent_hex", "#00A884"),
            listDensity = pr.optString("list_density", "comfortable"),
            doubleTapEmoji = pr.optString("double_tap_emoji", "❤️"),
            swipeLeftAction = pr.optString("swipe_left_action", "archive"),
            swipeRightAction = pr.optString("swipe_right_action", "pin"),
            enterToSend = pr.optBoolean("enter_to_send", true),
            groupMessages = pr.optBoolean("group_messages", true),
            showSeconds = pr.optBoolean("show_seconds", false),
            forwardNoQuote = pr.optBoolean("forward_no_quote", false),
            autoSyncSecs = pr.optInt("auto_sync_secs", 30),
            showStoriesStrip = pr.optBoolean("show_stories_strip", false),
            bottomNavEnabled = pr.optBoolean("bottom_nav_enabled", true),
            readingSepia = pr.optBoolean("reading_sepia", false),
        )

        val dialogsArr = root.optJSONArray("dialogs") ?: JSONArray()
        val dialogs = List(dialogsArr.length()) { i ->
            val d = dialogsArr.getJSONObject(i)
            ChatDialog(
                id = d.optString("id"),
                title = d.optString("title"),
                subtitle = d.optString("subtitle"),
                category = d.optString("category", "private"),
                handle = d.optString("handle"),
                avatarInitials = d.optString("avatar_initials"),
                avatarHex = d.optString("avatar_hex", "#00A884"),
                lastMessage = d.optString("last_message"),
                lastTime = d.optString("last_time"),
                unread = d.optInt("unread"),
                pinned = d.optBoolean("pinned"),
                favorite = d.optBoolean("favorite"),
                muted = d.optBoolean("muted"),
                verified = d.optBoolean("verified"),
                online = d.optBoolean("online"),
                archived = d.optBoolean("archived"),
                draft = d.optString("draft"),
                pinnedMessageId = if (d.isNull("pinned_message_id")) null else d.optString("pinned_message_id"),
                markedUnread = d.optBoolean("marked_unread"),
                localNote = d.optString("local_note"),
                messages = parseMessages(d.optJSONArray("messages")),
                deletedArchive = parseMessages(d.optJSONArray("deleted_archive")),
            )
        }

        val meetObj = root.optJSONObject("active_meet")
        val meet = if (meetObj != null) {
            MeetSession(
                callId = meetObj.optString("call_id"),
                roomTitle = meetObj.optString("room_title"),
                chatId = meetObj.optString("chat_id"),
                joinUrl = meetObj.optString("join_url"),
                video = meetObj.optBoolean("video"),
                muted = meetObj.optBoolean("muted"),
                participants = meetObj.optInt("participants", 2),
                startedAt = meetObj.optString("started_at"),
            )
        } else null

        val snArr = root.optJSONArray("snippets") ?: JSONArray()
        val snippets = List(snArr.length()) { i ->
            val s = snArr.getJSONObject(i)
            QuickSnippet(s.optString("id"), s.optString("trigger"), s.optString("body"))
        }

        val fldArr = root.optJSONArray("folders") ?: JSONArray()
        val folders = List(fldArr.length()) { i ->
            val f = fldArr.getJSONObject(i)
            val cats = f.optJSONArray("categories") ?: JSONArray()
            ChatFolder(
                id = f.optString("id"),
                name = f.optString("name"),
                categories = List(cats.length()) { j -> cats.optString(j) },
                unreadOnly = f.optBoolean("unread_only"),
                favoritesOnly = f.optBoolean("favorites_only"),
                enabled = f.optBoolean("enabled", true),
            )
        }

        val cardArr = root.optJSONArray("saved_cards") ?: JSONArray()
        val savedCards = List(cardArr.length()) { i ->
            val c = cardArr.getJSONObject(i)
            SavedCard(
                id = c.optString("id"),
                label = c.optString("label"),
                cardNumber = c.optString("card_number"),
                bankName = c.optString("bank_name"),
                sheba = c.optString("sheba"),
                ownerName = c.optString("owner_name"),
            )
        }

        val vrObj = root.optJSONObject("voice_room")
        val voiceRoom = if (vrObj != null) {
            val spArr = vrObj.optJSONArray("speakers") ?: JSONArray()
            VoiceRoomState(
                roomId = vrObj.optString("room_id"),
                title = vrObj.optString("title"),
                chatId = vrObj.optString("chat_id"),
                speakers = List(spArr.length()) { i -> spArr.optString(i) },
                listeners = vrObj.optInt("listeners", 1),
                handRaised = vrObj.optBoolean("hand_raised"),
                muted = vrObj.optBoolean("muted"),
                startedAt = vrObj.optString("started_at"),
            )
        } else null

        val stObj = root.optJSONObject("storage_stats")
        val storageStats = if (stObj != null) {
            StorageStats(
                dialogsCount = stObj.optInt("dialogs_count"),
                messagesCount = stObj.optInt("messages_count"),
                bookmarksCount = stObj.optInt("bookmarks_count"),
                deletedVaultCount = stObj.optInt("deleted_vault_count"),
                stateBytes = stObj.optLong("state_bytes"),
            )
        } else StorageStats(dialogs.size, 0, 0, 0, 0L)

        val authObj = root.optJSONObject("auth")
        val auth = AuthState(
            authenticated = authObj?.optBoolean("authenticated", false) ?: root.optBoolean("signed_in", false),
            mode = authObj?.optString("mode", "signed_out") ?: "signed_out",
            step = authObj?.optString("step", "phone") ?: "phone",
            phone = authObj?.optString("phone", "") ?: "",
            displayName = authObj?.optString("display_name", "") ?: "",
            statusMessage = authObj?.optString("status_message", "برای شروع، شماره موبایل خود را وارد کنید.") ?: "",
            errorMessage = if (authObj == null || authObj.isNull("error_message")) null else authObj.optString("error_message"),
        )

        return CoreSnapshot(
            brand = root.optString("brand", "bale"),
            signedIn = root.optBoolean("signed_in", false),
            auth = auth,
            displayName = root.optString("display_name", ""),
            phone = root.optString("phone", ""),
            deviceHash = root.optString("device_hash"),
            privacy = privacy,
            prefs = prefs,
            dialogs = dialogs,
            activeMeet = meet,
            snippets = snippets,
            folders = folders,
            savedCards = savedCards,
            voiceRoom = voiceRoom,
            storageStats = storageStats,
            lastSyncedAt = root.optString("last_synced_at", ""),
        )
    }

    private fun parseMessages(arr: JSONArray?): List<ChatMessage> {
        if (arr == null) return emptyList()
        return List(arr.length()) { i ->
            val m = arr.getJSONObject(i)
            val rxArr = m.optJSONArray("reactions") ?: JSONArray()
            val reactions = List(rxArr.length()) { j ->
                val r = rxArr.getJSONObject(j)
                ReactionItem(
                    emoji = r.optString("emoji"),
                    count = r.optInt("count"),
                    me = r.optBoolean("me"),
                )
            }
            ChatMessage(
                id = m.optString("id"),
                sender = m.optString("sender"),
                text = m.optString("text"),
                time = m.optString("time"),
                outgoing = m.optBoolean("outgoing"),
                read = m.optBoolean("read"),
                replyTo = if (m.isNull("reply_to")) null else m.optString("reply_to"),
                reactions = reactions,
                bookmarked = m.optBoolean("bookmarked"),
                editedPrevious = if (m.isNull("edited_previous")) null else m.optString("edited_previous"),
                views = if (m.isNull("views")) null else m.optString("views"),
                silent = m.optBoolean("silent", false),
                scheduledAt = if (m.isNull("scheduled_at")) null else m.optString("scheduled_at"),
                forwardedFrom = if (m.isNull("forwarded_from")) null else m.optString("forwarded_from"),
                dateLabel = m.optString("date_label", "امروز"),
                edited = m.optBoolean("edited", false),
            )
        }
    }
}
