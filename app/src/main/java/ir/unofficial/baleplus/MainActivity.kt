package ir.unofficial.baleplus

import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class BaleTab { Chats, Channels, Wallet, Settings }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialSnapshot = NativeBridge.initCore(filesDir.absolutePath)

        setContent {
            var snapshot by remember { mutableStateOf(initialSnapshot) }

            LaunchedEffect(snapshot.privacy.screenShield) {
                if (snapshot.privacy.screenShield) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                } else {
                    window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                }
            }

            val palette = ThemeEngine.paletteFor(snapshot.prefs.themeSkin, snapshot.prefs.accentHex)
            val colorScheme = if (palette.isLight) {
                lightColorScheme(
                    primary = palette.accent,
                    background = palette.bg,
                    surface = palette.surface,
                    onBackground = palette.textPrimary,
                    onSurface = palette.textPrimary,
                )
            } else {
                darkColorScheme(
                    primary = palette.accent,
                    background = palette.bg,
                    surface = palette.surface,
                    onBackground = palette.textPrimary,
                    onSurface = palette.textPrimary,
                )
            }

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                MaterialTheme(
                    colorScheme = colorScheme,
                    typography = scaledTypography(snapshot.prefs.fontScale),
                ) {
                    BalePlusRoot(
                        snapshot = snapshot,
                        palette = palette,
                        onUpdate = { snapshot = it },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BalePlusRoot(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
) {
    var unlocked by remember { mutableStateOf(!snapshot.prefs.hasPin) }
    var activeTab by remember { mutableStateOf(BaleTab.Chats) }
    var activeChatId by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFolder by remember { mutableStateOf("all") }
    var showArchived by remember { mutableStateOf(false) }
    var showSavedSheet by remember { mutableStateOf(false) }
    var bossDecoy by remember { mutableStateOf(false) }
    var syncing by remember { mutableStateOf(false) }
    var chatContextTarget by remember { mutableStateOf<ChatDialog?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val toast: (String) -> Unit = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }

    fun triggerSyncDialogs(quiet: Boolean = false) {
        if (syncing || snapshot.auth.mode != "user") return
        syncing = true
        scope.launch {
            val updated = withContext(Dispatchers.IO) { NativeBridge.syncDialogs() }
            syncing = false
            onUpdate(updated)
            if (!quiet && !updated.auth.errorMessage.isNullOrBlank()) {
                toast(updated.auth.errorMessage)
            }
        }
    }

    LaunchedEffect(snapshot.signedIn, snapshot.auth.mode) {
        if (snapshot.signedIn && snapshot.auth.mode == "user" && snapshot.dialogs.isEmpty()) {
            triggerSyncDialogs()
        }
    }

    // Background live auto-sync
    LaunchedEffect(snapshot.signedIn, snapshot.auth.mode, snapshot.prefs.autoSyncSecs) {
        val interval = snapshot.prefs.autoSyncSecs
        if (snapshot.signedIn && snapshot.auth.mode == "user" && interval > 0) {
            while (true) {
                delay(interval * 1000L)
                triggerSyncDialogs(quiet = true)
            }
        }
    }

    LaunchedEffect(activeChatId, snapshot.auth.mode) {
        val cid = activeChatId
        if (cid != null && snapshot.auth.mode == "user" && cid != "saved") {
            val updated = withContext(Dispatchers.IO) { NativeBridge.loadHistory(cid) }
            onUpdate(updated)
        }
    }

    BackHandler(enabled = activeChatId != null || bossDecoy || activeTab != BaleTab.Chats) {
        when {
            bossDecoy -> bossDecoy = false
            activeChatId != null -> activeChatId = null
            activeTab != BaleTab.Chats -> activeTab = BaleTab.Chats
        }
    }

    if (bossDecoy) {
        BossDecoyOverlay(onUnlock = { bossDecoy = false })
        return
    }

    if (!snapshot.signedIn) {
        SignInScreen(snapshot = snapshot, palette = palette, onUpdate = onUpdate)
        return
    }

    if (snapshot.prefs.hasPin && !unlocked) {
        AppLockScreen(
            palette = palette,
            brandLabel = "بله پلاس",
            onUnlockSuccess = { unlocked = true },
        )
        return
    }

    val fast = snapshot.prefs.fastMotion
    val animDuration = if (fast) 150 else 250

    Box(modifier = Modifier.fillMaxSize().background(palette.bg)) {
        LivingCanvasBackground(wallpaper = snapshot.prefs.wallpaper, palette = palette)

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWide = maxWidth >= 720.dp
            if (isWide) {
                val currentChatId = activeChatId ?: snapshot.dialogs.firstOrNull()?.id
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .width(340.dp)
                            .fillMaxSize()
                            .border(0.5.dp, palette.border),
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            when (activeTab) {
                                BaleTab.Chats -> BaleChatListScreen(
                                    snapshot = snapshot,
                                    palette = palette,
                                    searchQuery = searchQuery,
                                    selectedFolder = selectedFolder,
                                    showArchived = showArchived,
                                    selectedChatId = currentChatId,
                                    syncing = syncing,
                                    onSearchChange = { searchQuery = it },
                                    onFolderChange = { selectedFolder = it },
                                    onToggleArchived = { showArchived = !showArchived },
                                    onOpenChat = { activeChatId = it },
                                    onLongPressChat = { chatContextTarget = it },
                                    onSwipeChat = { dlg, act ->
                                        val field = if (act == "unread") "marked_unread" else act + "d"
                                        val normField = when (act) {
                                            "archive" -> "archived"
                                            "pin" -> "pinned"
                                            "mute" -> "muted"
                                            "unread" -> "marked_unread"
                                            else -> field
                                        }
                                        onUpdate(NativeBridge.chatToggle(dlg.id, normField))
                                    },
                                    onOpenSaved = { showSavedSheet = true },
                                    onSyncDialogs = { triggerSyncDialogs() },
                                    onOpenSettings = { activeTab = BaleTab.Settings },
                                )
                                BaleTab.Channels -> BaleChannelsStoreFeedScreen(
                                    snapshot = snapshot,
                                    palette = palette,
                                    onOpenChat = { activeChatId = it; activeTab = BaleTab.Chats },
                                    onToggleBookmark = { cid, mid -> onUpdate(NativeBridge.toggleBookmark(cid, mid)) },
                                )
                                BaleTab.Wallet -> BaleWalletAndCardsScreen(
                                    snapshot = snapshot,
                                    palette = palette,
                                    onUpdate = onUpdate,
                                    onSendToChat = { cid, txt ->
                                        scope.launch {
                                            val updated = withContext(Dispatchers.IO) { NativeBridge.sendMessageExt(cid, txt) }
                                            onUpdate(updated)
                                        }
                                    },
                                    onToast = toast,
                                )
                                BaleTab.Settings -> SettingsScreen(
                                    snapshot = snapshot,
                                    palette = palette,
                                    brandLabel = "بله پلاس",
                                    showBackButton = false,
                                    onBack = { activeTab = BaleTab.Chats },
                                    onUpdate = onUpdate,
                                    onSyncDialogs = { triggerSyncDialogs() },
                                    onLockNow = { unlocked = false },
                                    onEnableBossDecoy = { bossDecoy = true },
                                    onSignOut = {
                                        onUpdate(NativeBridge.authLogout())
                                        activeChatId = null
                                    },
                                    onToast = toast,
                                )
                            }
                        }
                        BaleBottomNavBar(activeTab = activeTab, palette = palette, unreadTotal = snapshot.dialogs.sumOf { it.unread }) {
                            activeTab = it
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                        val dialog = snapshot.dialogs.find { it.id == currentChatId }
                        if (dialog != null) {
                            CleanConversationScreen(
                                dialog = dialog,
                                snapshot = snapshot,
                                palette = palette,
                                showBackButton = false,
                                onBack = { activeChatId = null },
                                onUpdate = onUpdate,
                                onSendExt = { txt, rep, silent, sched ->
                                    scope.launch {
                                        val updated = withContext(Dispatchers.IO) {
                                            NativeBridge.sendMessageExt(dialog.id, txt, rep.orEmpty(), silent, sched)
                                        }
                                        onUpdate(updated)
                                    }
                                },
                                onStartMeet = { video ->
                                    onUpdate(NativeBridge.startMeet(dialog.id, video))
                                    toast(if (video) "ملاقات تصویری بومی آغاز شد" else "تماس صوتی آغاز شد")
                                },
                                onOpenPrivacy = { activeTab = BaleTab.Settings },
                                onToast = toast,
                            )
                        }
                    }
                }
            } else {
                AnimatedContent(
                    targetState = activeChatId,
                    transitionSpec = {
                        if (targetState != null) {
                            (slideInHorizontally(tween(animDuration)) { -it / 4 } + fadeIn(tween(animDuration))) togetherWith
                                (slideOutHorizontally(tween(animDuration)) { it / 6 } + fadeOut(tween(animDuration)))
                        } else {
                            (slideInHorizontally(tween(animDuration)) { it / 6 } + fadeIn(tween(animDuration))) togetherWith
                                (slideOutHorizontally(tween(animDuration)) { -it / 4 } + fadeOut(tween(animDuration)))
                        }
                    },
                    label = "bale-nav",
                ) { chatId ->
                    if (chatId != null) {
                        val dialog = snapshot.dialogs.find { it.id == chatId }
                        if (dialog != null) {
                            CleanConversationScreen(
                                dialog = dialog,
                                snapshot = snapshot,
                                palette = palette,
                                showBackButton = true,
                                onBack = { activeChatId = null },
                                onUpdate = onUpdate,
                                onSendExt = { txt, rep, silent, sched ->
                                    scope.launch {
                                        val updated = withContext(Dispatchers.IO) {
                                            NativeBridge.sendMessageExt(dialog.id, txt, rep.orEmpty(), silent, sched)
                                        }
                                        onUpdate(updated)
                                    }
                                },
                                onStartMeet = { video ->
                                    onUpdate(NativeBridge.startMeet(dialog.id, video))
                                    toast(if (video) "ملاقات تصویری بومی آغاز شد" else "تماس صوتی آغاز شد")
                                },
                                onOpenPrivacy = { activeChatId = null; activeTab = BaleTab.Settings },
                                onToast = toast,
                            )
                        }
                    } else {
                        Scaffold(
                            containerColor = Color.Transparent,
                            bottomBar = {
                                BaleBottomNavBar(
                                    activeTab = activeTab,
                                    palette = palette,
                                    unreadTotal = snapshot.dialogs.sumOf { it.unread },
                                ) { activeTab = it }
                            },
                        ) { innerPad ->
                            Box(modifier = Modifier.fillMaxSize().padding(bottom = innerPad.calculateBottomPadding())) {
                                when (activeTab) {
                                    BaleTab.Chats -> BaleChatListScreen(
                                        snapshot = snapshot,
                                        palette = palette,
                                        searchQuery = searchQuery,
                                        selectedFolder = selectedFolder,
                                        showArchived = showArchived,
                                        selectedChatId = null,
                                        syncing = syncing,
                                        onSearchChange = { searchQuery = it },
                                        onFolderChange = { selectedFolder = it },
                                        onToggleArchived = { showArchived = !showArchived },
                                        onOpenChat = { activeChatId = it },
                                        onLongPressChat = { chatContextTarget = it },
                                        onSwipeChat = { dlg, act ->
                                            val normField = when (act) {
                                                "archive" -> "archived"
                                                "pin" -> "pinned"
                                                "mute" -> "muted"
                                                "unread" -> "marked_unread"
                                                else -> act
                                            }
                                            onUpdate(NativeBridge.chatToggle(dlg.id, normField))
                                        },
                                        onOpenSaved = { showSavedSheet = true },
                                        onSyncDialogs = { triggerSyncDialogs() },
                                        onOpenSettings = { activeTab = BaleTab.Settings },
                                    )
                                    BaleTab.Channels -> BaleChannelsStoreFeedScreen(
                                        snapshot = snapshot,
                                        palette = palette,
                                        onOpenChat = { activeChatId = it },
                                        onToggleBookmark = { cid, mid -> onUpdate(NativeBridge.toggleBookmark(cid, mid)) },
                                    )
                                    BaleTab.Wallet -> BaleWalletAndCardsScreen(
                                        snapshot = snapshot,
                                        palette = palette,
                                        onUpdate = onUpdate,
                                        onSendToChat = { cid, txt ->
                                            scope.launch {
                                                val updated = withContext(Dispatchers.IO) { NativeBridge.sendMessageExt(cid, txt) }
                                                onUpdate(updated)
                                            }
                                        },
                                        onToast = toast,
                                    )
                                    BaleTab.Settings -> SettingsScreen(
                                        snapshot = snapshot,
                                        palette = palette,
                                        brandLabel = "بله پلاس",
                                        showBackButton = false,
                                        onBack = { activeTab = BaleTab.Chats },
                                        onUpdate = onUpdate,
                                        onSyncDialogs = { triggerSyncDialogs() },
                                        onLockNow = { unlocked = false },
                                        onEnableBossDecoy = { bossDecoy = true },
                                        onSignOut = {
                                            onUpdate(NativeBridge.authLogout())
                                            activeChatId = null
                                        },
                                        onToast = toast,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingMeetBubbleOverlay(
            meet = snapshot.activeMeet,
            palette = palette,
            fastMotion = fast,
            onToggleMute = { onUpdate(NativeBridge.meetAction("mute")) },
            onToggleVideo = { onUpdate(NativeBridge.meetAction("video")) },
            onEndMeet = {
                onUpdate(NativeBridge.meetAction("end"))
                toast("تماس پایان یافت")
            },
            onToast = toast,
        )

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 84.dp),
        )
    }

    if (chatContextTarget != null) {
        val dlg = chatContextTarget!!
        ModalBottomSheet(onDismissRequest = { chatContextTarget = null }, containerColor = palette.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(dlg.title, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                ContextRow(Icons.Rounded.PushPin, if (dlg.pinned) "حذف سنجاق" else "سنجاق به بالا", palette) {
                    onUpdate(NativeBridge.chatToggle(dlg.id, "pinned")); chatContextTarget = null
                }
                ContextRow(Icons.Rounded.NotificationsOff, if (dlg.muted) "فعال‌سازی اعلان" else "بی‌صدا کردن", palette) {
                    onUpdate(NativeBridge.chatToggle(dlg.id, "muted")); chatContextTarget = null
                }
                ContextRow(Icons.Rounded.Star, if (dlg.favorite) "حذف از علاقه‌مندی" else "افزودن به علاقه‌مندی", palette) {
                    onUpdate(NativeBridge.chatToggle(dlg.id, "favorite")); chatContextTarget = null
                }
                ContextRow(Icons.Rounded.MarkChatUnread, "علامت‌گذاری خوانده‌نشده", palette) {
                    onUpdate(NativeBridge.chatToggle(dlg.id, "marked_unread")); chatContextTarget = null
                }
                ContextRow(Icons.Rounded.Archive, if (dlg.archived) "خروج از بایگانی" else "انتقال به بایگانی", palette) {
                    onUpdate(NativeBridge.chatToggle(dlg.id, "archived")); chatContextTarget = null
                }
                ContextRow(Icons.Rounded.DeleteOutline, "پاکسازی تاریخچه محلی", palette, danger = true) {
                    onUpdate(NativeBridge.clearLocalChat(dlg.id)); chatContextTarget = null
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (showSavedSheet) {
        SavedMessagesSheet(
            snapshot = snapshot,
            palette = palette,
            onDismiss = { showSavedSheet = false },
            onSaveNote = { onUpdate(NativeBridge.saveNote(it)); toast("در پیام‌های ذخیره‌شده ثبت شد ★") },
            onOpenChat = { activeChatId = it; showSavedSheet = false },
            onRemoveBookmark = { cid, mid -> onUpdate(NativeBridge.toggleBookmark(cid, mid)) },
        )
    }
}

@Composable
private fun ContextRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    palette: PlusPalette,
    danger: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(palette.surfaceElevated)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Icon(icon, contentDescription = null, tint = if (danger) palette.danger else palette.accent, modifier = Modifier.size(19.dp))
        Text(label, fontSize = 13.5.sp, color = if (danger) palette.danger else palette.textPrimary)
    }
}

@Composable
private fun BaleBottomNavBar(
    activeTab: BaleTab,
    palette: PlusPalette,
    unreadTotal: Int,
    onSelect: (BaleTab) -> Unit,
) {
    Column {
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)
        NavigationBar(containerColor = palette.surface, tonalElevation = 0.dp) {
            val colors = NavigationBarItemDefaults.colors(
                selectedIconColor = palette.accent,
                selectedTextColor = palette.accent,
                indicatorColor = palette.accentSoft,
                unselectedIconColor = palette.textMuted,
                unselectedTextColor = palette.textMuted,
            )
            NavigationBarItem(
                selected = activeTab == BaleTab.Chats,
                onClick = { onSelect(BaleTab.Chats) },
                icon = { Icon(Icons.Rounded.ChatBubbleOutline, contentDescription = null) },
                label = { Text(if (unreadTotal > 0) "گفتگوها ($unreadTotal)" else "گفتگوها", fontSize = 11.sp) },
                colors = colors,
            )
            NavigationBarItem(
                selected = activeTab == BaleTab.Channels,
                onClick = { onSelect(BaleTab.Channels) },
                icon = { Icon(Icons.Rounded.Storefront, contentDescription = null) },
                label = { Text("ویترین", fontSize = 11.sp) },
                colors = colors,
            )
            NavigationBarItem(
                selected = activeTab == BaleTab.Wallet,
                onClick = { onSelect(BaleTab.Wallet) },
                icon = { Icon(Icons.Rounded.CreditCard, contentDescription = null) },
                label = { Text("کیف و کارت", fontSize = 11.sp) },
                colors = colors,
            )
            NavigationBarItem(
                selected = activeTab == BaleTab.Settings,
                onClick = { onSelect(BaleTab.Settings) },
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                label = { Text("تنظیمات", fontSize = 11.sp) },
                colors = colors,
            )
        }
    }
}

@Composable
private fun BaleChatListScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    searchQuery: String,
    selectedFolder: String,
    showArchived: Boolean,
    selectedChatId: String?,
    syncing: Boolean,
    onSearchChange: (String) -> Unit,
    onFolderChange: (String) -> Unit,
    onToggleArchived: () -> Unit,
    onOpenChat: (String) -> Unit,
    onLongPressChat: (ChatDialog) -> Unit,
    onSwipeChat: (ChatDialog, String) -> Unit,
    onOpenSaved: () -> Unit,
    onSyncDialogs: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    val activeFolders = remember(snapshot.folders) { snapshot.folders.filter { it.enabled } }
    val archivedCount = remember(snapshot.dialogs) { snapshot.dialogs.count { it.archived } }
    val activeFolderObj = activeFolders.find { it.id == selectedFolder }

    val filtered = remember(snapshot.dialogs, searchQuery, selectedFolder, showArchived, activeFolderObj) {
        snapshot.dialogs
            .filter { d ->
                val archiveOk = if (showArchived) d.archived else !d.archived
                val folderOk = if (activeFolderObj == null || activeFolderObj.id == "all") {
                    true
                } else {
                    val uOk = !activeFolderObj.unreadOnly || d.unread > 0 || d.markedUnread
                    val fOk = !activeFolderObj.favoritesOnly || d.favorite
                    val cOk = activeFolderObj.categories.isEmpty() || d.category in activeFolderObj.categories
                    uOk && fOk && cOk
                }
                val qOk = searchQuery.isBlank() ||
                    d.title.contains(searchQuery, ignoreCase = true) ||
                    d.lastMessage.contains(searchQuery, ignoreCase = true) ||
                    d.handle.contains(searchQuery, ignoreCase = true)
                archiveOk && folderOk && qOk
            }
            .sortedByDescending { it.pinned }
    }

    val messageHits = remember(snapshot.dialogs, searchQuery) {
        if (searchQuery.trim().length < 2) emptyList()
        else snapshot.dialogs.flatMap { d ->
            d.messages.filter { it.text.contains(searchQuery, ignoreCase = true) }.map { m -> d to m }
        }.take(15)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            // Top Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    BrandEmblem(iconStyle = snapshot.prefs.appIcon, palette = palette, size = 34.dp)
                    Column {
                        Text("بله پلاس", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        Text(
                            text = if (snapshot.auth.mode == "user") {
                                if (syncing) "در حال همگام‌سازی..." else "${snapshot.displayName.ifBlank { "متصل" }} • زنده"
                            } else "پیش‌نمایش آفلاین",
                            fontSize = 11.sp,
                            color = palette.accent,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .background(palette.accentSoft)
                            .clickable(onClick = onOpenSettings)
                            .padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.accent, modifier = Modifier.size(14.dp))
                        Text("${snapshot.privacy.blockedCount}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    }
                    if (snapshot.auth.mode == "user") {
                        IconButton(onClick = onSyncDialogs, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "همگام‌سازی", tint = palette.accent, modifier = Modifier.size(20.dp))
                        }
                    }
                    IconButton(onClick = onOpenSaved, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = "ذخیره‌شده", tint = palette.textPrimary, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Search
            Box(modifier = Modifier.fillMaxWidth().background(palette.surface).padding(horizontal = 14.dp, vertical = 6.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(palette.surfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(17.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) Text("جستجو در گفتگوها و پیام‌ها...", color = palette.textMuted, fontSize = 13.sp)
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = VazirmatnFamily),
                            cursorBrush = SolidColor(palette.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        Icon(Icons.Rounded.Close, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(17.dp).clickable { onSearchChange("") })
                    }
                }
            }

            // Folder Tabs with unread badges
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surface)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                activeFolders.forEach { fld ->
                    val active = selectedFolder == fld.id
                    val count = snapshot.dialogs.count { d ->
                        !d.archived && (d.unread > 0 || d.markedUnread) &&
                            (fld.id == "all" || (fld.categories.isEmpty() || d.category in fld.categories))
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) palette.accent else palette.surfaceElevated)
                            .clickable { onFolderChange(fld.id) }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Text(fld.name, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (active) Color.White else palette.textPrimary)
                        if (count > 0 && fld.id != "all") {
                            Text("$count", fontSize = 10.5.sp, color = if (active) Color.White.copy(alpha = 0.85f) else palette.accent)
                        }
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 84.dp),
            ) {
                if (archivedCount > 0 || showArchived) {
                    item(key = "archive-bar") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onToggleArchived)
                                .padding(horizontal = 16.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(palette.surfaceElevated),
                                contentAlignment = Alignment.Center,
                            ) { Icon(Icons.Rounded.Archive, contentDescription = null, tint = palette.accent, modifier = Modifier.size(20.dp)) }
                            Text(
                                if (showArchived) "بازگشت به گفتگوهای اصلی" else "گفتگوهای بایگانی‌شده ($archivedCount)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary,
                            )
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                    }
                }

                itemsIndexed(filtered, key = { _, d -> d.id }) { idx, dialog ->
                    CleanDialogRow(
                        dialog = dialog,
                        palette = palette,
                        prefs = snapshot.prefs,
                        streamerMode = snapshot.privacy.streamerMode,
                        selected = dialog.id == selectedChatId,
                        showDivider = idx < filtered.lastIndex,
                        onClick = { onOpenChat(dialog.id) },
                        onLongClick = { onLongPressChat(dialog) },
                        onSwipeAction = { act -> onSwipeChat(dialog, act) },
                    )
                }

                if (messageHits.isNotEmpty()) {
                    item(key = "msg-hits-header") {
                        Text(
                            "پیام‌های یافت‌شده (${messageHits.size})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                    itemsIndexed(messageHits, key = { idx, pair -> "hit-$idx-${pair.second.id}" }) { _, (dlg, msg) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenChat(dlg.id) }
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        ) {
                            Text("${dlg.title} • ${msg.time}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                            Text(msg.text, fontSize = 13.sp, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenSaved,
            containerColor = palette.accent,
            contentColor = Color.White,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.align(Alignment.BottomStart).padding(16.dp),
        ) {
            Icon(Icons.Rounded.Edit, contentDescription = "یادداشت سریع")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedMessagesSheet(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onDismiss: () -> Unit,
    onSaveNote: (String) -> Unit,
    onOpenChat: (String) -> Unit,
    onRemoveBookmark: (String, String) -> Unit,
) {
    var noteDraft by remember { mutableStateOf("") }
    val savedItems = remember(snapshot.dialogs) {
        snapshot.dialogs.flatMap { d -> d.messages.filter { it.bookmarked }.map { m -> d to m } }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = palette.surface) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("پیام‌های ذخیره‌شده و نشانک‌ها", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(palette.surfaceElevated).padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    if (noteDraft.isEmpty()) Text("یادداشت یا لینک برای ذخیره...", color = palette.textMuted, fontSize = 13.sp)
                    BasicTextField(
                        value = noteDraft,
                        onValueChange = { noteDraft = it },
                        textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = VazirmatnFamily),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Surface(
                    color = palette.accent,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.clickable {
                        if (noteDraft.isNotBlank()) {
                            onSaveNote(noteDraft)
                            noteDraft = ""
                        }
                    },
                ) {
                    Text("ذخیره ★", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp))
                }
            }
            if (savedItems.isEmpty()) {
                Text("هنوز پیامی نشان نشده است.", color = palette.textMuted, fontSize = 13.sp)
            } else {
                LazyColumn(modifier = Modifier.fillMaxWidth().height(260.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(savedItems, key = { _, p -> "${p.first.id}-${p.second.id}" }) { _, (dlg, msg) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.surfaceElevated)
                                .clickable { onOpenChat(dlg.id) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${dlg.title} • ${msg.time}", fontSize = 11.sp, color = palette.accent, fontWeight = FontWeight.SemiBold)
                                Text(msg.text, fontSize = 13.sp, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            IconButton(onClick = { onRemoveBookmark(dlg.id, msg.id) }) {
                                Icon(Icons.Rounded.Close, contentDescription = "حذف", tint = palette.textMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun BossDecoyOverlay(onUnlock: () -> Unit) {
    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0F172A)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Rounded.Security, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(44.dp))
            Spacer(Modifier.height(12.dp))
            Text("یادداشت‌های روزانه", color = Color(0xFFE2E8F0), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text("خرید روزانه • گزارش جلسه ساعت ۱۶ • پیگیری مرسوله", color = Color(0xFF94A3B8), fontSize = 13.sp)
            Spacer(Modifier.height(24.dp))
            OutlinedButton(onClick = onUnlock, shape = RoundedCornerShape(12.dp)) {
                Text("بازگشت", color = Color(0xFF38BDF8))
            }
        }
    }
}
