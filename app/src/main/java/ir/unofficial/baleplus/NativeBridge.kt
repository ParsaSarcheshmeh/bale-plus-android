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
    val stripFingerprints: Boolean,
    val stripExif: Boolean,
    val exifStrippedCount: Long,
    val antiDelete: Boolean,
    val streamerMode: Boolean,
    val screenShield: Boolean,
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

data class UserPrefs(
    val themeSkin: String,
    val appIcon: String,
    val wallpaper: String,
    val fastMotion: Boolean,
    val fontScale: Float,
    val bubbleRadius: Int,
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
        if (!nativeLoaded) return fallbackSnapshot("هسته بومی Rust بارگذاری نشد؛ لطفاً نسخه سازگار با پردازنده دستگاه را نصب کنید.")
        return runCatching { parseSnapshot(block()) }
            .getOrElse { fallbackSnapshot("خطای موقت در خواندن وضعیت هسته بومی؛ دوباره تلاش کنید.") }
    }

    fun initCore(dataDir: String): CoreSnapshot = safeCall { nativeInit(dataDir) }
    fun getSnapshot(): CoreSnapshot = safeCall { nativeGetSnapshot() }
    fun sendMessage(chatId: String, text: String, replyTo: String = ""): CoreSnapshot =
        safeCall { nativeSendMessage(chatId, text, replyTo) }

    fun toggleReaction(chatId: String, msgId: String, emoji: String): CoreSnapshot =
        safeCall { nativeToggleReaction(chatId, msgId, emoji) }

    fun toggleBookmark(chatId: String, msgId: String): CoreSnapshot =
        safeCall { nativeToggleBookmark(chatId, msgId) }

    fun setPrivacyFlag(key: String, enabled: Boolean): CoreSnapshot =
        safeCall { nativeSetPrivacyFlag(key, enabled) }

    fun setPref(key: String, value: String): CoreSnapshot =
        safeCall { nativeSetPref(key, value) }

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
        privacy = PrivacyState(0, 0, true, true, true, 0, true, false, true, emptyList()),
        prefs = UserPrefs("atelier", "jewel", "persian_girih", true, 1.0f, 18),
        dialogs = emptyList(),
        activeMeet = null,
    )

    private fun parseSnapshot(raw: String): CoreSnapshot {
        val root = JSONObject(raw)
        val priv = root.getJSONObject("privacy")
        val recentArr = priv.optJSONArray("recent_blocks") ?: JSONArray()
        val recent = buildList {
            for (i in 0 until recentArr.length()) {
                val o = recentArr.getJSONObject(i)
                add(
                    BlockedEvent(
                        timestamp = o.optString("timestamp"),
                        target = o.optString("target"),
                        reason = o.optString("reason"),
                    )
                )
            }
        }
        val privacy = PrivacyState(
            blockedCount = priv.optLong("blocked_count"),
            allowedCount = priv.optLong("allowed_count"),
            ghostMode = priv.optBoolean("ghost_mode"),
            stripFingerprints = priv.optBoolean("strip_fingerprints"),
            stripExif = priv.optBoolean("strip_exif"),
            exifStrippedCount = priv.optLong("exif_stripped_count"),
            antiDelete = priv.optBoolean("anti_delete"),
            streamerMode = priv.optBoolean("streamer_mode"),
            screenShield = priv.optBoolean("screen_shield"),
            recentBlocks = recent,
        )

        val pr = root.getJSONObject("prefs")
        val prefs = UserPrefs(
            themeSkin = pr.optString("theme_skin", "atelier"),
            appIcon = pr.optString("app_icon", "jewel"),
            wallpaper = pr.optString("wallpaper", "persian_girih"),
            fastMotion = pr.optBoolean("fast_motion", true),
            fontScale = pr.optDouble("font_scale", 1.0).toFloat(),
            bubbleRadius = pr.optInt("bubble_radius", 18),
        )

        val dialogsArr = root.optJSONArray("dialogs") ?: JSONArray()
        val dialogs = buildList {
            for (i in 0 until dialogsArr.length()) {
                val d = dialogsArr.getJSONObject(i)
                add(
                    ChatDialog(
                        id = d.optString("id"),
                        title = d.optString("title"),
                        subtitle = d.optString("subtitle"),
                        category = d.optString("category", "private"),
                        handle = d.optString("handle"),
                        avatarInitials = d.optString("avatar_initials"),
                        avatarHex = d.optString("avatar_hex", "#10B981"),
                        lastMessage = d.optString("last_message"),
                        lastTime = d.optString("last_time"),
                        unread = d.optInt("unread"),
                        pinned = d.optBoolean("pinned"),
                        favorite = d.optBoolean("favorite"),
                        muted = d.optBoolean("muted"),
                        verified = d.optBoolean("verified"),
                        online = d.optBoolean("online"),
                        localNote = d.optString("local_note"),
                        messages = parseMessages(d.optJSONArray("messages")),
                        deletedArchive = parseMessages(d.optJSONArray("deleted_archive")),
                    )
                )
            }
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
        )
    }

    private fun parseMessages(arr: JSONArray?): List<ChatMessage> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val m = arr.getJSONObject(i)
                val rxArr = m.optJSONArray("reactions") ?: JSONArray()
                val reactions = buildList {
                    for (j in 0 until rxArr.length()) {
                        val r = rxArr.getJSONObject(j)
                        add(
                            ReactionItem(
                                emoji = r.optString("emoji"),
                                count = r.optInt("count"),
                                me = r.optBoolean("me"),
                            )
                        )
                    }
                }
                add(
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
                    )
                )
            }
        }
    }
}
