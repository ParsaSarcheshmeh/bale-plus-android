package ir.unofficial.baleplus

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.NotificationsPaused
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Reply
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private val LINK_SCAN_REGEX = Regex("https?://[^\\s]+")
private val TOKEN_REGEX = Regex("(\\*\\*[^*]+\\*\\*|`[^`]+`|\\|\\|[^|]+\\|\\|)")

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CleanDialogRow(
    dialog: ChatDialog,
    palette: PlusPalette,
    prefs: UserPrefs,
    streamerMode: Boolean,
    selected: Boolean,
    showDivider: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onSwipeAction: (String) -> Unit,
) {
    val haptic = LocalHapticFeedback.current
    var dragX by remember(dialog.id) { mutableFloatStateOf(0f) }
    val rowPadV = when (prefs.listDensity) {
        "compact" -> 8.dp
        "spacious" -> 14.dp
        else -> 11.dp
    }
    val avatarSize = when (prefs.listDensity) {
        "compact" -> 44.dp
        "spacious" -> 54.dp
        else -> 48.dp
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        if (abs(dragX) > 16f) {
            val action = if (dragX < 0) prefs.swipeLeftAction else prefs.swipeRightAction
            val bg = when (action) {
                "pin" -> palette.accent
                "mute" -> Color(0xFFF59E0B)
                "unread" -> Color(0xFF0EA5E9)
                "archive" -> Color(0xFF6366F1)
                else -> palette.surfaceElevated
            }
            val icon = when (action) {
                "pin" -> Icons.Rounded.PushPin
                "mute" -> Icons.Rounded.NotificationsOff
                "unread" -> Icons.Rounded.MarkChatUnread
                else -> Icons.Rounded.Archive
            }
            Row(
                modifier = Modifier
                    .matchParentSize()
                    .background(bg.copy(alpha = 0.22f))
                    .padding(horizontal = 22.dp),
                horizontalArrangement = if (dragX > 0) Arrangement.Start else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = bg, modifier = Modifier.size(22.dp))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(dragX.roundToInt(), 0) }
                .background(if (selected) palette.accentSoft else Color.Transparent)
                .pointerInput(dialog.id, prefs.swipeLeftAction, prefs.swipeRightAction) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragX < -110f && prefs.swipeLeftAction != "none") {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwipeAction(prefs.swipeLeftAction)
                            } else if (dragX > 110f && prefs.swipeRightAction != "none") {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSwipeAction(prefs.swipeRightAction)
                            }
                            dragX = 0f
                        },
                        onDragCancel = { dragX = 0f },
                        onHorizontalDrag = { _, delta ->
                            dragX = (dragX + delta * 0.65f).coerceIn(-160f, 160f)
                        },
                    )
                }
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onLongClick()
                    },
                ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = rowPadV),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val avatarColor = ThemeEngine.parseHexColor(dialog.avatarHex, palette.accent)
                Box(modifier = Modifier.size(avatarSize)) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(avatarColor, avatarColor.copy(alpha = 0.78f))
                                )
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = dialog.avatarInitials,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        )
                    }
                    if (dialog.online) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .align(Alignment.BottomEnd)
                                .clip(CircleShape)
                                .background(palette.success)
                                .border(2.dp, palette.bg, CircleShape),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                text = if (streamerMode) "گفتگوی محافظت‌شده" else dialog.title,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (dialog.verified) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.accent, modifier = Modifier.size(14.dp))
                            }
                            if (dialog.muted) {
                                Icon(Icons.Rounded.NotificationsOff, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(13.dp))
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (dialog.pinned) {
                                Icon(Icons.Rounded.PushPin, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(12.dp))
                            }
                            Text(dialog.lastTime, color = palette.textMuted, fontSize = 11.sp)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (dialog.draft.isNotBlank() && !streamerMode) {
                            Text(
                                text = buildAnnotatedString {
                                    pushStyle(SpanStyle(color = palette.danger, fontWeight = FontWeight.SemiBold))
                                    append("پیش‌نویس: ")
                                    pop()
                                    append(dialog.draft)
                                },
                                color = palette.textMuted,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Text(
                                text = if (streamerMode) "••••••••••••" else dialog.lastMessage,
                                color = palette.textMuted,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        if (dialog.unread > 0 || dialog.markedUnread) {
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (dialog.muted) palette.surfaceElevated else palette.accent)
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = if (dialog.unread > 0) "${dialog.unread}" else "•",
                                    color = if (dialog.muted) palette.textMuted else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                }
            }
            if (showDivider) {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.border.copy(alpha = 0.7f),
                    modifier = Modifier.padding(start = 76.dp, end = 16.dp),
                )
            }
        }
    }
}

@Composable
fun FormattedMessageText(
    text: String,
    baseColor: Color,
    accentColor: Color,
    fontSizeSp: Float,
    revealedSpoilers: MutableMap<Int, Boolean>,
) {
    var cursor = 0
    val matches = TOKEN_REGEX.findAll(text).toList()
    if (matches.isEmpty()) {
        Text(text = text, fontSize = fontSizeSp.sp, color = baseColor, lineHeight = (fontSizeSp * 1.45f).sp)
        return
    }

    val hasSpoiler = matches.any { it.value.startsWith("||") }
    if (!hasSpoiler) {
        val annotated = buildAnnotatedString {
            for (m in matches) {
                if (m.range.first > cursor) append(text.substring(cursor, m.range.first))
                val tok = m.value
                when {
                    tok.startsWith("**") -> {
                        pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                        append(tok.removeSurrounding("**"))
                        pop()
                    }
                    tok.startsWith("`") -> {
                        pushStyle(SpanStyle(fontFamily = FontFamily.Monospace, color = accentColor))
                        append(tok.removeSurrounding("`"))
                        pop()
                    }
                }
                cursor = m.range.last + 1
            }
            if (cursor < text.length) append(text.substring(cursor))
        }
        Text(text = annotated, fontSize = fontSizeSp.sp, color = baseColor, lineHeight = (fontSizeSp * 1.45f).sp)
    } else {
        // Render cleanly with clickable spoiler chip inline
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val annotated = buildAnnotatedString {
                var c = 0
                matches.forEachIndexed { idx, m ->
                    if (m.range.first > c) append(text.substring(c, m.range.first))
                    val tok = m.value
                    when {
                        tok.startsWith("**") -> {
                            pushStyle(SpanStyle(fontWeight = FontWeight.Bold))
                            append(tok.removeSurrounding("**"))
                            pop()
                        }
                        tok.startsWith("`") -> {
                            pushStyle(SpanStyle(fontFamily = FontFamily.Monospace, color = accentColor))
                            append(tok.removeSurrounding("`"))
                            pop()
                        }
                        tok.startsWith("||") -> {
                            val shown = revealedSpoilers[idx] == true
                            val inner = tok.removeSurrounding("||")
                            pushStyle(SpanStyle(background = accentColor.copy(alpha = if (shown) 0.14f else 0.92f), color = if (shown) baseColor else Color.Transparent))
                            append(" $inner ")
                            pop()
                        }
                    }
                    c = m.range.last + 1
                }
                if (c < text.length) append(text.substring(c))
            }
            Text(
                text = annotated,
                fontSize = fontSizeSp.sp,
                color = baseColor,
                lineHeight = (fontSizeSp * 1.45f).sp,
                modifier = Modifier.clickable {
                    matches.forEachIndexed { idx, m ->
                        if (m.value.startsWith("||")) {
                            revealedSpoilers[idx] = !(revealedSpoilers[idx] ?: false)
                        }
                    }
                },
            )
            Text("برای نمایش متن مخفی ضربه بزنید", fontSize = 10.sp, color = baseColor.copy(alpha = 0.65f))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CleanConversationScreen(
    dialog: ChatDialog,
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onUpdate: (CoreSnapshot) -> Unit,
    onSendExt: (text: String, replyTo: String?, silent: Boolean, scheduledAt: String?) -> Unit,
    onStartMeet: (Boolean) -> Unit,
    onOpenPrivacy: () -> Unit,
    onToast: (String) -> Unit,
) {
    var draft by remember(dialog.id) { mutableStateOf(dialog.draft) }
    var replyTarget by remember(dialog.id) { mutableStateOf<ChatMessage?>(null) }
    var editingMessage by remember(dialog.id) { mutableStateOf<ChatMessage?>(null) }
    var showSearch by remember(dialog.id) { mutableStateOf(false) }
    var inChatQuery by remember(dialog.id) { mutableStateOf("") }
    var matchCursor by remember(dialog.id) { mutableIntStateOf(0) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showInfoSheet by remember { mutableStateOf(false) }
    var showEmojiTray by remember { mutableStateOf(false) }
    var showSendOptions by remember { mutableStateOf(false) }
    var actionMessage by remember { mutableStateOf<ChatMessage?>(null) }
    var forwardMessageTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var pendingCallVideo by remember { mutableStateOf<Boolean?>(null) }
    var inspectedLink by remember { mutableStateOf<LinkCheckResult?>(null) }
    var multiSelectMode by remember { mutableStateOf(false) }
    val selectedIds = remember { mutableStateListOf<String>() }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    val showScrollDown by remember {
        derivedStateOf {
            dialog.messages.isNotEmpty() &&
                (listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0) < dialog.messages.lastIndex - 1
        }
    }

    LaunchedEffect(dialog.messages.size) {
        if (dialog.messages.isNotEmpty()) {
            listState.animateScrollToItem(dialog.messages.lastIndex)
        }
    }

    val searchMatches = remember(dialog.messages, inChatQuery) {
        if (inChatQuery.isBlank()) emptyList()
        else dialog.messages.mapIndexedNotNull { idx, m ->
            if (m.text.contains(inChatQuery, ignoreCase = true) || m.sender.contains(inChatQuery, ignoreCase = true)) idx else null
        }
    }

    val slashMatches = remember(draft, snapshot.snippets) {
        if (draft.startsWith("/")) {
            val q = draft.lowercase()
            snapshot.snippets.filter { it.trigger.lowercase().startsWith(q) || it.body.lowercase().contains(q.drop(1)) }
        } else emptyList()
    }

    fun updateDraft(v: String) {
        draft = v
        onUpdate(NativeBridge.setDraft(dialog.id, v))
    }

    fun triggerCall(video: Boolean) {
        if (snapshot.privacy.confirmBeforeCall) {
            pendingCallVideo = video
        } else {
            onStartMeet(video)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        // Header or Multi-Select Bar
        if (multiSelectMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = {
                    multiSelectMode = false
                    selectedIds.clear()
                }) { Icon(Icons.Rounded.Close, contentDescription = "لغو", tint = palette.textPrimary) }
                Text("${selectedIds.size} پیام انتخاب‌شده", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary, modifier = Modifier.weight(1f))
                IconButton(onClick = {
                    val joined = dialog.messages.filter { it.id in selectedIds }.joinToString("\n\n") { "${it.sender}: ${it.text}" }
                    clipboard.setText(AnnotatedString(joined))
                    multiSelectMode = false
                    selectedIds.clear()
                    onToast("پیام‌های انتخاب‌شده کپی شدند")
                }) { Icon(Icons.Rounded.ContentCopy, contentDescription = "کپی", tint = palette.accent) }
                IconButton(onClick = {
                    val first = dialog.messages.firstOrNull { it.id in selectedIds }
                    if (first != null) forwardMessageTarget = first
                    multiSelectMode = false
                    selectedIds.clear()
                }) { Icon(Icons.AutoMirrored.Rounded.Forward, contentDescription = "بازارسال", tint = palette.accent) }
                IconButton(onClick = {
                    var snap = snapshot
                    selectedIds.toList().forEach { id -> snap = NativeBridge.deleteMessage(dialog.id, id) }
                    onUpdate(snap)
                    multiSelectMode = false
                    selectedIds.clear()
                    onToast("پیام‌ها به گاوصندوق ضدحذف منتقل شدند")
                }) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = palette.danger) }
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (showBackButton) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = palette.textPrimary)
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showInfoSheet = true }
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    val avColor = ThemeEngine.parseHexColor(dialog.avatarHex, palette.accent)
                    Box(
                        modifier = Modifier.size(38.dp).clip(CircleShape).background(avColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(dialog.avatarInitials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(dialog.title, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            text = if (snapshot.privacy.ghostRead) "${dialog.subtitle} • حالت روح" else dialog.subtitle,
                            color = palette.textMuted,
                            fontSize = 11.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                IconButton(onClick = { triggerCall(false) }) {
                    Icon(Icons.Rounded.Call, contentDescription = "تماس صوتی", tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { triggerCall(true) }) {
                    Icon(Icons.Rounded.Videocam, contentDescription = "تماس تصویری", tint = palette.accent, modifier = Modifier.size(22.dp))
                }
                Box {
                    IconButton(onClick = { showOverflowMenu = true }) {
                        Icon(Icons.Rounded.MoreVert, contentDescription = "بیشتر", tint = palette.textPrimary)
                    }
                    DropdownMenu(
                        expanded = showOverflowMenu,
                        onDismissRequest = { showOverflowMenu = false },
                        containerColor = palette.surface,
                    ) {
                        DropdownMenuItem(
                            text = { Text("جستجو در گفتگو", color = palette.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.accent) },
                            onClick = { showOverflowMenu = false; showSearch = !showSearch },
                        )
                        DropdownMenuItem(
                            text = { Text("اطلاعات و یادداشت محلی", color = palette.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.History, contentDescription = null, tint = palette.accent) },
                            onClick = { showOverflowMenu = false; showInfoSheet = true },
                        )
                        DropdownMenuItem(
                            text = { Text("مرکز امنیت و سپر", color = palette.textPrimary) },
                            leadingIcon = { Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.accent) },
                            onClick = { showOverflowMenu = false; onOpenPrivacy() },
                        )
                        DropdownMenuItem(
                            text = { Text("پاکسازی تاریخچه محلی", color = palette.danger) },
                            leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = palette.danger) },
                            onClick = {
                                showOverflowMenu = false
                                onUpdate(NativeBridge.clearLocalChat(dialog.id))
                                onToast("تاریخچه محلی گفتگو پاک شد")
                            },
                        )
                    }
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)

        // In-Chat Search Bar
        AnimatedVisibility(visible = showSearch) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surfaceElevated)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(18.dp))
                Box(modifier = Modifier.weight(1f)) {
                    if (inChatQuery.isEmpty()) Text("جستجو در پیام‌های این گفتگو...", fontSize = 12.5.sp, color = palette.textMuted)
                    BasicTextField(
                        value = inChatQuery,
                        onValueChange = { inChatQuery = it; matchCursor = 0 },
                        singleLine = true,
                        textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = VazirmatnFamily),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                if (searchMatches.isNotEmpty()) {
                    Text("${matchCursor + 1}/${searchMatches.size}", fontSize = 11.sp, color = palette.accent)
                    IconButton(onClick = {
                        matchCursor = (matchCursor - 1 + searchMatches.size) % searchMatches.size
                        scope.launch { listState.animateScrollToItem(searchMatches[matchCursor]) }
                    }, modifier = Modifier.size(28.dp)) { Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = null, tint = palette.textPrimary) }
                    IconButton(onClick = {
                        matchCursor = (matchCursor + 1) % searchMatches.size
                        scope.launch { listState.animateScrollToItem(searchMatches[matchCursor]) }
                    }, modifier = Modifier.size(28.dp)) { Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = palette.textPrimary) }
                }
                IconButton(onClick = { showSearch = false; inChatQuery = "" }, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(18.dp))
                }
            }
        }

        // Pinned Message Banner
        val pinnedMsg = dialog.pinnedMessageId?.let { pid -> dialog.messages.find { it.id == pid } }
        if (pinnedMsg != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface.copy(alpha = 0.94f))
                    .clickable {
                        val idx = dialog.messages.indexOfFirst { it.id == pinnedMsg.id }
                        if (idx >= 0) scope.launch { listState.animateScrollToItem(idx) }
                    }
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.width(3.dp).height(26.dp).clip(RoundedCornerShape(2.dp)).background(palette.accent))
                Column(modifier = Modifier.weight(1f)) {
                    Text("پیام سنجاق‌شده", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    Text(pinnedMsg.text, fontSize = 12.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { onUpdate(NativeBridge.pinMessage(dialog.id, "")) }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "حذف سنجاق", tint = palette.textMuted, modifier = Modifier.size(16.dp))
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
        }

        // Messages Stage
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                itemsIndexed(dialog.messages, key = { _, m -> m.id }) { index, msg ->
                    val prev = dialog.messages.getOrNull(index - 1)
                    val next = dialog.messages.getOrNull(index + 1)
                    val showDateHeader = prev == null || prev.dateLabel != msg.dateLabel
                    val groupedWithPrev = snapshot.prefs.groupMessages && prev != null && prev.outgoing == msg.outgoing && prev.sender == msg.sender && prev.dateLabel == msg.dateLabel
                    val groupedWithNext = snapshot.prefs.groupMessages && next != null && next.outgoing == msg.outgoing && next.sender == msg.sender && next.dateLabel == msg.dateLabel

                    if (showDateHeader) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                color = palette.surfaceElevated.copy(alpha = 0.85f),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(msg.dateLabel, fontSize = 11.sp, color = palette.textMuted, modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp))
                            }
                        }
                    }

                    var dragX by remember(msg.id) { mutableFloatStateOf(0f) }
                    val revealedSpoilers = remember(msg.id) { mutableMapOf<Int, Boolean>() }
                    val isMatched = inChatQuery.isNotBlank() && msg.text.contains(inChatQuery, ignoreCase = true)
                    val isSelected = msg.id in selectedIds

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = if (groupedWithPrev) 2.dp else 7.dp)
                            .background(
                                when {
                                    isSelected -> palette.accentSoft
                                    isMatched -> palette.warning.copy(alpha = 0.16f)
                                    else -> Color.Transparent
                                }
                            )
                            .offset { IntOffset(dragX.roundToInt(), 0) }
                            .pointerInput(msg.id) {
                                detectHorizontalDragGestures(
                                    onDragEnd = {
                                        if (abs(dragX) > 64f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            replyTarget = msg
                                            editingMessage = null
                                        }
                                        dragX = 0f
                                    },
                                    onDragCancel = { dragX = 0f },
                                    onHorizontalDrag = { _, delta -> dragX = (dragX + delta * 0.45f).coerceIn(-92f, 92f) },
                                )
                            },
                        horizontalArrangement = if (msg.outgoing) Arrangement.End else Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (multiSelectMode) {
                            Icon(
                                if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.CheckBox,
                                contentDescription = null,
                                tint = if (isSelected) palette.accent else palette.textMuted,
                                modifier = Modifier.padding(end = 6.dp).size(18.dp),
                            )
                        }
                        val radius = snapshot.prefs.bubbleRadius.dp
                        val shape = RoundedCornerShape(
                            topStart = radius,
                            topEnd = radius,
                            bottomStart = if (msg.outgoing || groupedWithNext) radius else 5.dp,
                            bottomEnd = if (!msg.outgoing || groupedWithNext) radius else 5.dp,
                        )
                        Column(
                            modifier = Modifier
                                .widthIn(max = 304.dp)
                                .clip(shape)
                                .then(
                                    if (msg.outgoing) {
                                        Modifier.background(Brush.linearGradient(listOf(palette.bubbleOutTop, palette.bubbleOutBottom)))
                                    } else {
                                        Modifier.background(palette.bubbleIn).border(0.6.dp, palette.border, shape)
                                    }
                                )
                                .combinedClickable(
                                    onClick = {
                                        if (multiSelectMode) {
                                            if (isSelected) selectedIds.remove(msg.id) else selectedIds.add(msg.id)
                                        }
                                    },
                                    onDoubleClick = {
                                        val em = snapshot.prefs.doubleTapEmoji
                                        if (em != "none" && em.isNotBlank()) {
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onUpdate(NativeBridge.toggleReaction(dialog.id, msg.id, em))
                                        }
                                    },
                                    onLongClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        actionMessage = msg
                                    },
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            if (!msg.outgoing && !groupedWithPrev) {
                                Text(msg.sender, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            }
                            if (!msg.forwardedFrom.isNullOrBlank()) {
                                Text(
                                    "بازارسال از ${msg.forwardedFrom}",
                                    fontSize = 10.5.sp,
                                    color = if (msg.outgoing) palette.bubbleOutText.copy(alpha = 0.8f) else palette.accent,
                                )
                            }
                            if (!msg.replyTo.isNullOrBlank()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color.Black.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = "پاسخ: ${msg.replyTo}",
                                        fontSize = 11.sp,
                                        color = if (msg.outgoing) palette.bubbleOutText.copy(alpha = 0.9f) else palette.accent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }

                            FormattedMessageText(
                                text = msg.text,
                                baseColor = if (msg.outgoing) palette.bubbleOutText else palette.textPrimary,
                                accentColor = if (msg.outgoing) palette.bubbleOutText else palette.accent,
                                fontSizeSp = 14.5f * snapshot.prefs.fontScale,
                                revealedSpoilers = revealedSpoilers,
                            )

                            if (!msg.editedPrevious.isNullOrBlank()) {
                                Text(
                                    "نسخه قبلی: ${msg.editedPrevious}",
                                    fontSize = 10.5.sp,
                                    color = if (msg.outgoing) palette.bubbleOutText.copy(alpha = 0.72f) else palette.warning,
                                )
                            }

                            if (msg.reactions.isNotEmpty()) {
                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.padding(top = 2.dp)) {
                                    msg.reactions.forEach { rx ->
                                        Surface(
                                            color = if (rx.me) palette.accent.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.15f),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.clickable {
                                                onUpdate(NativeBridge.toggleReaction(dialog.id, msg.id, rx.emoji))
                                            },
                                        ) {
                                            Text(
                                                "${rx.emoji} ${rx.count}",
                                                fontSize = 11.sp,
                                                color = if (msg.outgoing) Color.White else palette.textPrimary,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.align(Alignment.End),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                if (msg.silent) {
                                    Icon(Icons.Rounded.NotificationsPaused, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(11.dp))
                                }
                                if (!msg.scheduledAt.isNullOrBlank()) {
                                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = palette.warning, modifier = Modifier.size(11.dp))
                                    Text(msg.scheduledAt, fontSize = 9.5.sp, color = palette.warning)
                                }
                                if (msg.bookmarked) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = palette.warning, modifier = Modifier.size(11.dp))
                                }
                                if (msg.edited) {
                                    Text("ویرایش‌شده", fontSize = 9.5.sp, color = if (msg.outgoing) palette.bubbleOutText.copy(alpha = 0.72f) else palette.textMuted)
                                }
                                if (msg.views != null) {
                                    Text("👁 ${msg.views}", fontSize = 9.5.sp, color = palette.textMuted)
                                }
                                Text(
                                    text = msg.time,
                                    fontSize = 10.sp,
                                    color = if (msg.outgoing) palette.bubbleOutText.copy(alpha = 0.75f) else palette.textMuted,
                                )
                                if (msg.outgoing) {
                                    Icon(
                                        Icons.Rounded.DoneAll,
                                        contentDescription = null,
                                        tint = if (msg.read) Color.White else palette.bubbleOutText.copy(alpha = 0.6f),
                                        modifier = Modifier.size(13.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (showScrollDown) {
                SmallFloatingActionButton(
                    onClick = { scope.launch { listState.animateScrollToItem(dialog.messages.lastIndex) } },
                    containerColor = palette.surfaceElevated,
                    contentColor = palette.textPrimary,
                    shape = CircleShape,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(14.dp),
                ) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "پایین")
                }
            }
        }

        // Inline `/` Slash Snippet Autocomplete
        AnimatedVisibility(visible = slashMatches.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .border(0.5.dp, palette.border),
            ) {
                slashMatches.take(4).forEach { sn ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { updateDraft(sn.body) }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(sn.trigger, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                        Text(sn.body, fontSize = 12.5.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Reply or Edit Banner
        AnimatedVisibility(visible = replyTarget != null || editingMessage != null) {
            val title = if (editingMessage != null) "در حال ویرایش پیام" else "پاسخ به ${replyTarget?.sender.orEmpty()}"
            val preview = editingMessage?.text ?: replyTarget?.text.orEmpty()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    Text(preview, fontSize = 12.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = { replyTarget = null; editingMessage = null }, modifier = Modifier.size(26.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(16.dp))
                }
            }
        }

        // Emoji & Formatting Tray
        AnimatedVisibility(visible = showEmojiTray) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .border(0.5.dp, palette.border)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("**ضخیم**" to "**متن**", "`کد`" to "`کد`", "||مخفی||" to "||متن مخفی||").forEach { (lbl, tok) ->
                        Surface(
                            color = palette.surfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable { updateDraft(if (draft.isEmpty()) tok else "$draft $tok") },
                        ) {
                            Text(lbl, fontSize = 11.5.sp, color = palette.accent, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                        }
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("❤️", "😂", "🔥", "👍", "🙏", "✨", "🎉", "👏", "🛡️").forEach { em ->
                        Text(
                            em,
                            fontSize = 20.sp,
                            modifier = Modifier.clickable { updateDraft(draft + em) }.padding(4.dp),
                        )
                    }
                }
            }
        }

        // Composer Bar
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(onClick = { showEmojiTray = !showEmojiTray }, modifier = Modifier.size(36.dp)) {
                Icon(Icons.Rounded.EmojiEmotions, contentDescription = "ایموجی و قالب‌بندی", tint = if (showEmojiTray) palette.accent else palette.textMuted)
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surfaceElevated)
                    .padding(horizontal = 14.dp, vertical = 10.dp),
            ) {
                if (draft.isEmpty()) {
                    Text("پیام بنویسید یا / بزنید...", color = palette.textMuted, fontSize = 13.5.sp)
                }
                BasicTextField(
                    value = draft,
                    onValueChange = { updateDraft(it) },
                    maxLines = 4,
                    textStyle = TextStyle(color = palette.textPrimary, fontSize = 14.sp, fontFamily = VazirmatnFamily),
                    cursorBrush = SolidColor(palette.accent),
                    keyboardOptions = KeyboardOptions(imeAction = if (snapshot.prefs.enterToSend) ImeAction.Send else ImeAction.Default),
                    keyboardActions = KeyboardActions(onSend = {
                        val txt = draft.trim()
                        if (txt.isNotEmpty()) {
                            val ed = editingMessage
                            if (ed != null) {
                                onUpdate(NativeBridge.editMessage(dialog.id, ed.id, txt))
                                editingMessage = null
                                updateDraft("")
                            } else {
                                val rep = replyTarget?.let { "${it.sender}: ${it.text.take(36)}" }
                                onSendExt(txt, rep, false, null)
                                replyTarget = null
                                draft = ""
                            }
                        }
                    }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (draft.isNotBlank()) palette.accent else palette.surfaceElevated)
                    .combinedClickable(
                        onClick = {
                            val txt = draft.trim()
                            if (txt.isNotEmpty()) {
                                val ed = editingMessage
                                if (ed != null) {
                                    onUpdate(NativeBridge.editMessage(dialog.id, ed.id, txt))
                                    editingMessage = null
                                    updateDraft("")
                                    onToast("پیام ویرایش شد ✓")
                                } else {
                                    val rep = replyTarget?.let { "${it.sender}: ${it.text.take(36)}" }
                                    onSendExt(txt, rep, false, null)
                                    replyTarget = null
                                    draft = ""
                                }
                            }
                        },
                        onLongClick = {
                            if (draft.isNotBlank() && editingMessage == null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                showSendOptions = true
                            }
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.Send,
                    contentDescription = "ارسال",
                    tint = if (draft.isNotBlank()) Color.White else palette.textMuted,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }

    // Long-press Send Options (Silent / Scheduled)
    if (showSendOptions) {
        ModalBottomSheet(onDismissRequest = { showSendOptions = false }, containerColor = palette.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("گزینه‌های ارسال هوشمند", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                SheetActionRow(Icons.Rounded.NotificationsPaused, "ارسال بی‌صدا (بدون اعلان برای مخاطب)", palette) {
                    val txt = draft.trim()
                    if (txt.isNotEmpty()) {
                        onSendExt(txt, replyTarget?.let { "${it.sender}: ${it.text.take(36)}" }, true, null)
                        replyTarget = null
                        draft = ""
                        onToast("پیام به‌صورت بی‌صدا ارسال شد")
                    }
                    showSendOptions = false
                }
                listOf("۱۵ دقیقه دیگر", "۱ ساعت دیگر", "فردا ۰۹:۰۰").forEach { sched ->
                    SheetActionRow(Icons.Rounded.Schedule, "زمان‌بندی ارسال: $sched", palette) {
                        val txt = draft.trim()
                        if (txt.isNotEmpty()) {
                            onSendExt(txt, replyTarget?.let { "${it.sender}: ${it.text.take(36)}" }, false, sched)
                            replyTarget = null
                            draft = ""
                            onToast("پیام برای «$sched» زمان‌بندی شد")
                        }
                        showSendOptions = false
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Long-press Message Action Sheet
    if (actionMessage != null) {
        val msg = actionMessage!!
        val foundUrl = remember(msg.id) { LINK_SCAN_REGEX.find(msg.text)?.value }
        ModalBottomSheet(onDismissRequest = { actionMessage = null }, containerColor = palette.surface) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    listOf("❤️", "🔥", "👍", "👏", "😂", "🛡️").forEach { emoji ->
                        Surface(
                            color = palette.surfaceElevated,
                            shape = CircleShape,
                            modifier = Modifier.size(42.dp).clickable {
                                onUpdate(NativeBridge.toggleReaction(dialog.id, msg.id, emoji))
                                actionMessage = null
                            },
                        ) { Box(contentAlignment = Alignment.Center) { Text(emoji, fontSize = 19.sp) } }
                    }
                }
                SheetActionRow(Icons.Rounded.Reply, "پاسخ به پیام", palette) {
                    replyTarget = msg; editingMessage = null; actionMessage = null
                }
                SheetActionRow(Icons.AutoMirrored.Rounded.Forward, "بازارسال به گفتگوی دیگر", palette) {
                    forwardMessageTarget = msg; actionMessage = null
                }
                if (msg.outgoing) {
                    SheetActionRow(Icons.Rounded.Edit, "ویرایش پیام (با حفظ تاریخچه)", palette) {
                        editingMessage = msg; replyTarget = null; draft = msg.text; actionMessage = null
                    }
                }
                SheetActionRow(Icons.Rounded.PushPin, "سنجاق در بالای گفتگو", palette) {
                    onUpdate(NativeBridge.pinMessage(dialog.id, msg.id))
                    actionMessage = null
                    onToast("پیام در بالای گفتگو سنجاق شد")
                }
                SheetActionRow(Icons.Rounded.ContentCopy, "کپی متن پیام", palette) {
                    clipboard.setText(AnnotatedString(msg.text))
                    actionMessage = null
                    onToast("متن کپی شد")
                }
                SheetActionRow(Icons.Rounded.Bookmark, if (msg.bookmarked) "حذف از نشانک‌ها" else "ذخیره در نشانک‌ها", palette) {
                    onUpdate(NativeBridge.toggleBookmark(dialog.id, msg.id))
                    actionMessage = null
                }
                SheetActionRow(Icons.Rounded.CheckBox, "انتخاب چندتایی پیام‌ها", palette) {
                    multiSelectMode = true
                    if (msg.id !in selectedIds) selectedIds.add(msg.id)
                    actionMessage = null
                }
                if (foundUrl != null) {
                    SheetActionRow(Icons.Rounded.Link, "بررسی امنیتی لینک (Link Guard)", palette) {
                        inspectedLink = NativeBridge.inspectLink(foundUrl)
                        actionMessage = null
                    }
                }
                SheetActionRow(Icons.Rounded.DeleteOutline, "حذف (انتقال به گاوصندوق ضدحذف)", palette, tint = palette.danger) {
                    onUpdate(NativeBridge.deleteMessage(dialog.id, msg.id))
                    actionMessage = null
                    onToast("پیام حذف و در گاوصندوق محلی بایگانی شد")
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    // Forward Modal Sheet (with Hide Sender Quote toggle)
    if (forwardMessageTarget != null) {
        val fwdMsg = forwardMessageTarget!!
        var hideSender by remember { mutableStateOf(snapshot.prefs.forwardNoQuote) }
        ModalBottomSheet(onDismissRequest = { forwardMessageTarget = null }, containerColor = palette.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("بازارسال پیام", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("حذف نام فرستنده (بدون نقل‌قول)", fontSize = 13.5.sp, color = palette.textPrimary)
                    Switch(checked = hideSender, onCheckedChange = { hideSender = it })
                }
                HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                snapshot.dialogs.take(8).forEach { target ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onUpdate(NativeBridge.forwardMessage(dialog.id, fwdMsg.id, target.id, hideSender))
                                forwardMessageTarget = null
                                onToast("به «${target.title}» بازارسال شد ✓")
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(ThemeEngine.parseHexColor(target.avatarHex, palette.accent)),
                            contentAlignment = Alignment.Center,
                        ) { Text(target.avatarInitials, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold) }
                        Text(target.title, fontSize = 14.sp, color = palette.textPrimary)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showInfoSheet) {
        ChatInfoSheet(
            dialog = dialog,
            palette = palette,
            onDismiss = { showInfoSheet = false },
            onToggleField = { f -> onUpdate(NativeBridge.chatToggle(dialog.id, f)) },
            onSaveLocalNote = { n -> onUpdate(NativeBridge.setNote(dialog.id, n)) },
            onInspectLink = { url -> inspectedLink = NativeBridge.inspectLink(url) },
            onToast = onToast,
        )
    }

    if (pendingCallVideo != null) {
        val isVid = pendingCallVideo!!
        AlertDialog(
            onDismissRequest = { pendingCallVideo = null },
            containerColor = palette.surface,
            title = { Text(if (isVid) "شروع تماس تصویری؟" else "شروع تماس صوتی؟", color = palette.textPrimary) },
            text = { Text("تماس امن با «${dialog.title}» برقرار شود؟", color = palette.textMuted) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                    onClick = { pendingCallVideo = null; onStartMeet(isVid) },
                ) { Text("برقراری تماس") }
            },
            dismissButton = { TextButton(onClick = { pendingCallVideo = null }) { Text("لغو") } },
        )
    }

    if (inspectedLink != null) {
        val res = inspectedLink!!
        AlertDialog(
            onDismissRequest = { inspectedLink = null },
            containerColor = palette.surface,
            title = { Text("گزارش امنیتی لینک (Link Guard)", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("دامنه: ${res.host}", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    Text("پارامترهای ردیابی حذف‌شده: ${res.strippedParams}", fontSize = 12.sp, color = palette.textMuted)
                    if (res.warnings.isNotEmpty()) {
                        Text(res.warnings.joinToString("\n"), fontSize = 12.sp, color = palette.danger)
                    }
                    Text("پیوند پاک‌سازی‌شده:\n${res.cleanUrl}", fontSize = 11.5.sp, color = palette.textPrimary)
                }
            },
            confirmButton = {
                Button(onClick = {
                    clipboard.setText(AnnotatedString(res.cleanUrl))
                    inspectedLink = null
                    onToast("پیوند پاک‌سازی‌شده کپی شد ✓")
                }) { Text("کپی پیوند پاک") }
            },
            dismissButton = { TextButton(onClick = { inspectedLink = null }) { Text("بستن") } },
        )
    }
}

@Composable
private fun SheetActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    palette: PlusPalette,
    tint: Color = palette.accent,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
        Text(label, fontSize = 13.5.sp, color = if (tint == palette.danger) palette.danger else palette.textPrimary)
    }
}
