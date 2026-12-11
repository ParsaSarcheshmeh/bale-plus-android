package ir.unofficial.baleplus

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

enum class SettingsSection(val title: String) {
    Home("تنظیمات"),
    Appearance("ظاهر و پوسته گفتگوها"),
    Privacy("حریم خصوصی و امنیت"),
    Behavior("رفتار گفتگوها و میانبرها"),
    Folders("پوشه‌ها و فیلتر پیام‌ها"),
    Snippets("پاسخ‌های آماده (اسنیپت‌ها)"),
    Storage("داده، حافظه و پشتیبان‌گیری"),
    Account("حساب کاربری و اتصال"),
    About("درباره برنامه و عیب‌یابی"),
}

private data class SettingsSearchEntry(
    val title: String,
    val subtitle: String,
    val section: SettingsSection,
)

@Composable
fun SettingsScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    brandLabel: String,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onUpdate: (CoreSnapshot) -> Unit,
    onSyncDialogs: () -> Unit,
    onLockNow: () -> Unit,
    onEnableBossDecoy: () -> Unit,
    onSignOut: () -> Unit,
    onToast: (String) -> Unit,
) {
    var section by remember { mutableStateOf(SettingsSection.Home) }
    var search by remember { mutableStateOf("") }
    val clipboard = LocalClipboardManager.current

    BackHandler(enabled = section != SettingsSection.Home) {
        section = SettingsSection.Home
    }

    val searchIndex = remember {
        listOf(
            SettingsSearchEntry("پوسته و رنگ‌بندی", "تغییر تم تیره، روشن، OLED و رنگ اصلی", SettingsSection.Appearance),
            SettingsSearchEntry("اندازه فونت و گردی حباب", "تنظیم مقیاس متن وزیرمتن و فرم حباب", SettingsSection.Appearance),
            SettingsSearchEntry("تراکم لیست چت و پس‌زمینه", "فشرده، استاندارد، باز و طرح زمینه", SettingsSection.Appearance),
            SettingsSearchEntry("آیکون و ظاهر برند", "انتخاب آیکون اختصاصی برنامه", SettingsSection.Appearance),
            SettingsSearchEntry("حالت روح جزئی (Ghost Mode)", "تیک خواندن، تایپینگ و وضعیت آنلاین", SettingsSection.Privacy),
            SettingsSearchEntry("قفل برنامه (رمز PIN)", "تنظیم رمز ۴ تا ۶ رقمی و قفل خودکار", SettingsSection.Privacy),
            SettingsSearchEntry("گاوصندوق ضدحذف و تاریخچه ویرایش", "ذخیره پیام‌های حذف‌شده و ویرایش‌شده", SettingsSection.Privacy),
            SettingsSearchEntry("سپر اسکرین‌شات و حالت استریمر", "FLAG_SECURE و مخفی‌سازی پیش‌نمایش", SettingsSection.Privacy),
            SettingsSearchEntry("حذف EXIF و لینک‌گارد", "پاکسازی GPS تصاویر و حذف ردیاب لینک‌ها", SettingsSection.Privacy),
            SettingsSearchEntry("واکنش دوضربه (Double-Tap)", "انتخاب ایموجی سریع روی حباب پیام", SettingsSection.Behavior),
            SettingsSearchEntry("ژست کشیدن (Swipe Left / Right)", "بایگانی، سنجاق، بی‌صدا یا خوانده‌نشده", SettingsSection.Behavior),
            SettingsSearchEntry("تایید قبل از تماس و ارسال بی‌صدا", "جلوگیری از تماس تصادفی و ارسال با Enter", SettingsSection.Behavior),
            SettingsSearchEntry("همگام‌سازی خودکار پس‌زمینه", "تنظیم بازه زمانی بروزرسانی گفتگوها", SettingsSection.Behavior),
            SettingsSearchEntry("مدیریت پوشه‌های گفتگو", "ایجاد پوشه سفارشی و نمایش تب‌ها", SettingsSection.Folders),
            SettingsSearchEntry("مسدودسازی کلیدواژه‌های تبلیغاتی", "فیلتر خودکار پست‌های تبلیغاتی در کانال‌ها", SettingsSection.Folders),
            SettingsSearchEntry("پاسخ‌های آماده (/اسنیپت)", "مدیریت قالب‌های سریع با پیشوند اسلش", SettingsSection.Snippets),
            SettingsSearchEntry("آمار حافظه و پشتیبان‌گیری JSON", "خروجی امن تنظیمات و پاکسازی کش", SettingsSection.Storage),
            SettingsSearchEntry("وضعیت حساب و خروج", "همگام‌سازی دستی و خروج از نشست", SettingsSection.Account),
            SettingsSearchEntry("اطلاعات نسخه 1.0.3", "هسته صفر-تله‌متری Rust و عیب‌یابی", SettingsSection.About),
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Clean Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (section != SettingsSection.Home || showBackButton) {
                IconButton(onClick = {
                    if (section != SettingsSection.Home) section = SettingsSection.Home else onBack()
                }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "بازگشت", tint = palette.textPrimary)
                }
            } else {
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = section.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f),
            )
            if (snapshot.prefs.hasPin) {
                IconButton(onClick = onLockNow) {
                    Icon(Icons.Rounded.Lock, contentDescription = "قفل فوری", tint = palette.accent)
                }
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)

        if (section == SettingsSection.Home) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Settings Search Box
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(palette.surface)
                        .border(0.8.dp, palette.border, RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = palette.textMuted, modifier = Modifier.size(18.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (search.isEmpty()) {
                            Text("جستجو در تمام تنظیمات...", fontSize = 13.sp, color = palette.textMuted)
                        }
                        BasicTextField(
                            value = search,
                            onValueChange = { search = it },
                            singleLine = true,
                            textStyle = TextStyle(color = palette.textPrimary, fontSize = 13.sp, fontFamily = VazirmatnFamily),
                            cursorBrush = SolidColor(palette.accent),
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (search.isNotEmpty()) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = "پاک کردن",
                            tint = palette.textMuted,
                            modifier = Modifier.size(18.dp).clickable { search = "" },
                        )
                    }
                }

                if (search.isNotBlank()) {
                    val q = search.trim()
                    val matches = searchIndex.filter {
                        it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
                    }
                    if (matches.isEmpty()) {
                        Text("نتیجه‌ای برای «$q» یافت نشد.", color = palette.textMuted, fontSize = 13.sp, modifier = Modifier.padding(12.dp))
                    } else {
                        SettingsGroupCard(palette) {
                            matches.forEachIndexed { i, item ->
                                SettingsNavRow(
                                    icon = Icons.Rounded.Tune,
                                    iconBg = palette.accentSoft,
                                    iconTint = palette.accent,
                                    title = item.title,
                                    subtitle = "${item.section.title} • ${item.subtitle}",
                                    palette = palette,
                                    showDivider = i < matches.lastIndex,
                                    onClick = { section = item.section },
                                )
                            }
                        }
                    }
                } else {
                    // Profile Summary Card
                    val maskedPhone = if (snapshot.privacy.hidePhone && snapshot.phone.length > 6) {
                        snapshot.phone.take(4) + "••••" + snapshot.phone.takeLast(3)
                    } else {
                        snapshot.phone.ifBlank { "حالت پیش‌نمایش آفلاین" }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.surface)
                            .border(0.6.dp, palette.border, RoundedCornerShape(18.dp))
                            .clickable { section = SettingsSection.Account }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        BrandEmblem(iconStyle = snapshot.prefs.appIcon, palette = palette, size = 50.dp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = snapshot.displayName.ifBlank { brandLabel },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                            )
                            Text(
                                text = "$maskedPhone • ${if (snapshot.auth.mode == "user") "متصل" else "آفلاین"}",
                                fontSize = 12.sp,
                                color = palette.textMuted,
                            )
                        }
                        Surface(
                            color = palette.accentSoft,
                            shape = RoundedCornerShape(10.dp),
                        ) {
                            Text(
                                "v1.0.3",
                                color = palette.accent,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // Group 1: Personalization & Behavior
                    SettingsGroupCard(palette) {
                        SettingsNavRow(
                            icon = Icons.Rounded.Palette,
                            iconBg = Color(0xFF0EA5E9).copy(alpha = 0.16f),
                            iconTint = Color(0xFF0EA5E9),
                            title = SettingsSection.Appearance.title,
                            subtitle = "پوسته ${ThemeEngine.paletteFor(snapshot.prefs.themeSkin).labelFa} • فونت ${(snapshot.prefs.fontScale * 100).roundToInt()}%",
                            palette = palette,
                            showDivider = true,
                            onClick = { section = SettingsSection.Appearance },
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Tune,
                            iconBg = Color(0xFF8B5CF6).copy(alpha = 0.16f),
                            iconTint = Color(0xFF8B5CF6),
                            title = SettingsSection.Behavior.title,
                            subtitle = "واکنش دوضربه ${snapshot.prefs.doubleTapEmoji} • ژست‌ها و همگام‌سازی",
                            palette = palette,
                            showDivider = true,
                            onClick = { section = SettingsSection.Behavior },
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Folder,
                            iconBg = Color(0xFFF59E0B).copy(alpha = 0.16f),
                            iconTint = Color(0xFFF59E0B),
                            title = SettingsSection.Folders.title,
                            subtitle = "${snapshot.folders.count { it.enabled }} پوشه فعال • ${snapshot.privacy.mutedKeywords.size} کلیدواژه مسدود",
                            palette = palette,
                            showDivider = true,
                            onClick = { section = SettingsSection.Folders },
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Bolt,
                            iconBg = Color(0xFF10B981).copy(alpha = 0.16f),
                            iconTint = Color(0xFF10B981),
                            title = SettingsSection.Snippets.title,
                            subtitle = "${snapshot.snippets.size} پاسخ آماده با /",
                            palette = palette,
                            showDivider = false,
                            onClick = { section = SettingsSection.Snippets },
                        )
                    }

                    // Group 2: Security & Storage
                    SettingsGroupCard(palette) {
                        SettingsNavRow(
                            icon = Icons.Rounded.Shield,
                            iconBg = palette.accentSoft,
                            iconTint = palette.accent,
                            title = SettingsSection.Privacy.title,
                            subtitle = "${snapshot.privacy.blockedCount} ردیاب مسدود • ${if (snapshot.prefs.hasPin) "قفل PIN فعال" else "بدون رمز ورود"}",
                            palette = palette,
                            showDivider = true,
                            onClick = { section = SettingsSection.Privacy },
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Storage,
                            iconBg = Color(0xFF6366F1).copy(alpha = 0.16f),
                            iconTint = Color(0xFF6366F1),
                            title = SettingsSection.Storage.title,
                            subtitle = "${snapshot.storageStats.messagesCount} پیام • ${(snapshot.storageStats.stateBytes / 1024.0).let { "%.1f".format(it) }} KB",
                            palette = palette,
                            showDivider = false,
                            onClick = { section = SettingsSection.Storage },
                        )
                    }

                    // Group 3: Account & About
                    SettingsGroupCard(palette) {
                        SettingsNavRow(
                            icon = Icons.Rounded.Person,
                            iconBg = Color(0xFFEC4899).copy(alpha = 0.16f),
                            iconTint = Color(0xFFEC4899),
                            title = SettingsSection.Account.title,
                            subtitle = if (snapshot.auth.mode == "user") "متصل به سرور زنده" else "پیش‌نمایش آفلاین",
                            palette = palette,
                            showDivider = true,
                            onClick = { section = SettingsSection.Account },
                        )
                        SettingsNavRow(
                            icon = Icons.Rounded.Info,
                            iconBg = palette.surfaceElevated,
                            iconTint = palette.textMuted,
                            title = SettingsSection.About.title,
                            subtitle = "$brandLabel نسخه 1.0.3 • هسته بومی Rust",
                            palette = palette,
                            showDivider = false,
                            onClick = { section = SettingsSection.About },
                        )
                    }
                    Spacer(Modifier.height(24.dp))
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (section) {
                    SettingsSection.Appearance -> AppearanceSettingsBody(snapshot, palette, onUpdate)
                    SettingsSection.Privacy -> PrivacySettingsBody(
                        snapshot = snapshot,
                        palette = palette,
                        onUpdate = onUpdate,
                        onLockNow = onLockNow,
                        onEnableBossDecoy = onEnableBossDecoy,
                        onToast = onToast,
                    )
                    SettingsSection.Behavior -> BehaviorSettingsBody(snapshot, palette, onUpdate)
                    SettingsSection.Folders -> FoldersSettingsBody(snapshot, palette, onUpdate, onToast)
                    SettingsSection.Snippets -> SnippetsSettingsBody(snapshot, palette, onUpdate, onToast)
                    SettingsSection.Storage -> StorageSettingsBody(
                        snapshot = snapshot,
                        palette = palette,
                        onUpdate = onUpdate,
                        onCopyBackup = {
                            val json = NativeBridge.exportBackup()
                            clipboard.setText(AnnotatedString(json))
                            onToast("پشتیبان امن JSON در حافظه کلیپ‌بورد کپی شد ✓")
                        },
                        onToast = onToast,
                    )
                    SettingsSection.Account -> AccountSettingsBody(snapshot, palette, onSyncDialogs, onSignOut, onToast)
                    SettingsSection.About -> AboutSettingsBody(snapshot, palette, brandLabel)
                    SettingsSection.Home -> Unit
                }
                Spacer(Modifier.height(28.dp))
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(
    palette: PlusPalette,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surface)
            .border(0.6.dp, palette.border, RoundedCornerShape(16.dp)),
    ) {
        content()
    }
}

@Composable
private fun SettingsNavRow(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    palette: PlusPalette,
    showDivider: Boolean,
    onClick: () -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                Text(subtitle, fontSize = 11.5.sp, color = palette.textMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = null, tint = palette.textMuted)
        }
        if (showDivider) {
            HorizontalDivider(thickness = 0.5.dp, color = palette.border, modifier = Modifier.padding(start = 62.dp))
        }
    }
}

@Composable
private fun SettingsSwitchItem(
    title: String,
    subtitle: String,
    checked: Boolean,
    palette: PlusPalette,
    showDivider: Boolean = true,
    onCheckedChange: (Boolean) -> Unit,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = palette.textPrimary)
                Text(subtitle, fontSize = 11.5.sp, color = palette.textMuted)
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = palette.accent,
                ),
            )
        }
        if (showDivider) {
            HorizontalDivider(thickness = 0.5.dp, color = palette.border, modifier = Modifier.padding(horizontal = 14.dp))
        }
    }
}

@Composable
private fun SectionLabel(text: String, palette: PlusPalette) {
    Text(
        text = text,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
        color = palette.accent,
        modifier = Modifier.padding(horizontal = 4.dp),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AppearanceSettingsBody(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
) {
    val prefs = snapshot.prefs
    val radius = prefs.bubbleRadius.dp

    // Live Interactive Chat Preview Card
    SectionLabel("پیش‌نمایش زنده گفتگو", palette)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .border(0.8.dp, palette.border, RoundedCornerShape(18.dp))
            .background(palette.bg)
            .padding(14.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = radius, topEnd = radius, bottomEnd = radius, bottomStart = 4.dp))
                        .background(palette.bubbleIn)
                        .border(0.6.dp, palette.border, RoundedCornerShape(topStart = radius, topEnd = radius, bottomEnd = radius, bottomStart = 4.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        "سلام! ظاهر جدید چطوره؟",
                        fontSize = (14f * prefs.fontScale).sp,
                        color = palette.textPrimary,
                    )
                    Text("۱۴:۲۰", fontSize = 10.sp, color = palette.textMuted, modifier = Modifier.align(Alignment.End))
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = radius, topEnd = radius, bottomStart = radius, bottomEnd = 4.dp))
                        .background(Brush.linearGradient(listOf(palette.bubbleOutTop, palette.bubbleOutBottom)))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        "فوق‌العاده تمیز و خواناست ✨",
                        fontSize = (14f * prefs.fontScale).sp,
                        color = palette.bubbleOutText,
                    )
                    Text(
                        if (prefs.showSeconds) "۱۴:۲۱:۰۸ ✓✓" else "۱۴:۲۱ ✓✓",
                        fontSize = 10.sp,
                        color = palette.bubbleOutText.copy(alpha = 0.78f),
                        modifier = Modifier.align(Alignment.End),
                    )
                }
            }
        }
    }

    SectionLabel("پوسته اصلی", palette)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        ThemeEngine.skins.forEach { skin ->
            val selected = prefs.themeSkin == skin.id
            Column(
                modifier = Modifier
                    .width(108.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(skin.bg)
                    .border(if (selected) 2.dp else 0.8.dp, if (selected) palette.accent else palette.border, RoundedCornerShape(14.dp))
                    .clickable { onUpdate(NativeBridge.setPrefExt("theme_skin", skin.id)) }
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(skin.bubbleOutTop),
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.75f)
                        .height(16.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(skin.bubbleIn),
                )
                Text(skin.labelFa, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = skin.textPrimary, maxLines = 1)
            }
        }
    }

    SectionLabel("رنگ تاکیدی (Accent)", palette)
    SettingsGroupCard(palette) {
        FlowRow(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            ACCENT_SWATCHES.forEach { (hex, _) ->
                val c = ThemeEngine.parseHexColor(hex, palette.accent)
                val selected = prefs.accentHex.equals(hex, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(c)
                        .border(if (selected) 2.5.dp else 0.dp, Color.White, CircleShape)
                        .clickable { onUpdate(NativeBridge.setPrefExt("accent_hex", hex)) },
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }

    SectionLabel("ابعاد و تایپوگرافی وزیرمتن", palette)
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("اندازه فونت پیام‌ها", fontSize = 13.5.sp, color = palette.textPrimary)
                Text("${(prefs.fontScale * 100).roundToInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.accent)
            }
            Slider(
                value = prefs.fontScale,
                onValueChange = { onUpdate(NativeBridge.setPrefExt("font_scale", "%.2f".format(it))) },
                valueRange = 0.85f..1.35f,
                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
            )
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("گردی گوشه حباب‌ها", fontSize = 13.5.sp, color = palette.textPrimary)
                Text("${prefs.bubbleRadius} dp", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.accent)
            }
            Slider(
                value = prefs.bubbleRadius.toFloat(),
                onValueChange = { onUpdate(NativeBridge.setPrefExt("bubble_radius", it.roundToInt().toString())) },
                valueRange = 4f..24f,
                colors = SliderDefaults.colors(thumbColor = palette.accent, activeTrackColor = palette.accent),
            )
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
            Text("تراکم فهرست گفتگوها", fontSize = 13.5.sp, color = palette.textPrimary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("compact" to "فشرده", "comfortable" to "استاندارد", "spacious" to "باز").forEach { (id, lbl) ->
                    val sel = prefs.listDensity == id
                    Surface(
                        color = if (sel) palette.accent else palette.surfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).clickable { onUpdate(NativeBridge.setPrefExt("list_density", id)) },
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                            Text(lbl, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (sel) Color.White else palette.textPrimary)
                        }
                    }
                }
            }
        }
    }

    SectionLabel("پس‌زمینه گفتگو و آیکون", palette)
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WALLPAPER_OPTIONS.forEach { (id, lbl) ->
                    val sel = prefs.wallpaper == id
                    Surface(
                        color = if (sel) palette.accent else palette.surfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable { onUpdate(NativeBridge.setPrefExt("wallpaper", id)) },
                    ) {
                        Text(lbl, fontSize = 12.sp, color = if (sel) Color.White else palette.textPrimary, modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp))
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                APP_ICON_OPTIONS.forEach { (id, lbl) ->
                    val sel = prefs.appIcon == id
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (sel) palette.accentSoft else palette.surfaceElevated)
                            .border(if (sel) 1.4.dp else 0.5.dp, if (sel) palette.accent else palette.border, RoundedCornerShape(12.dp))
                            .clickable { onUpdate(NativeBridge.setPrefExt("app_icon", id)) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                    ) {
                        BrandEmblem(iconStyle = id, palette = palette, size = 30.dp)
                        Spacer(Modifier.height(4.dp))
                        Text(lbl, fontSize = 10.5.sp, color = palette.textPrimary)
                    }
                }
            }
        }
    }

    SettingsGroupCard(palette) {
        SettingsSwitchItem(
            title = "انیمیشن سریع و نرم (Fast Motion)",
            subtitle = "شتاب فنری بالا هنگام باز و بسته کردن صفحات",
            checked = prefs.fastMotion,
            palette = palette,
            showDivider = false,
            onCheckedChange = { onUpdate(NativeBridge.setPrefExt("fast_motion", it.toString())) },
        )
    }
}

@Composable
private fun PrivacySettingsBody(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
    onLockNow: () -> Unit,
    onEnableBossDecoy: () -> Unit,
    onToast: (String) -> Unit,
) {
    val p = snapshot.privacy
    var showPinDialog by remember { mutableStateOf(false) }
    var showWipeConfirm by remember { mutableStateOf(false) }
    var pinInput by remember { mutableStateOf("") }

    SectionLabel("حالت روح جزئی (Ghost Mode)", palette)
    SettingsGroupCard(palette) {
        SettingsSwitchItem(
            title = "عدم ارسال تیک خوانده‌شدن",
            subtitle = "خواندن پیام‌ها بدون اطلاع فرستنده",
            checked = p.ghostRead,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("ghost_read", it)) },
        )
        SettingsSwitchItem(
            title = "مخفی‌سازی وضعیت «در حال نوشتن...»",
            subtitle = "عدم ارسال وضعیت تایپ در گفتگوها",
            checked = p.ghostTyping,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("ghost_typing", it)) },
        )
        SettingsSwitchItem(
            title = "مخفی‌سازی وضعیت آنلاین",
            subtitle = "کاهش افشای زمان حضور در سرور",
            checked = p.ghostOnline,
            palette = palette,
            showDivider = false,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("ghost_online", it)) },
        )
    }

    SectionLabel("قفل امنیتی برنامه (SHA-256 PIN)", palette)
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(if (snapshot.prefs.hasPin) "قفل با رمز PIN فعال است" else "قفل برنامه تنظیم نشده است", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    Text("رمز به‌صورت هش SHA-256 در دستگاه ذخیره می‌شود", fontSize = 11.5.sp, color = palette.textMuted)
                }
                Button(
                    onClick = { showPinDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Text(if (snapshot.prefs.hasPin) "تغییر رمز" else "تنظیم رمز", fontSize = 12.sp)
                }
            }
            if (snapshot.prefs.hasPin) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0 to "فوری", 1 to "۱ دقیقه", 5 to "۵ دقیقه", 15 to "۱۵ دقیقه").forEach { (m, lbl) ->
                        val sel = p.autoLockMins == m
                        Surface(
                            color = if (sel) palette.accentSoft else palette.surfaceElevated,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable { onUpdate(NativeBridge.setPrivacyValue("auto_lock_mins", m)) },
                        ) {
                            Text(lbl, fontSize = 11.sp, color = if (sel) palette.accent else palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onLockNow, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                        Text("قفل کردن همین الان", fontSize = 12.sp, color = palette.textPrimary)
                    }
                    OutlinedButton(
                        onClick = {
                            onUpdate(NativeBridge.setPin(""))
                            onToast("قفل برنامه غیرفعال شد")
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("حذف رمز", fontSize = 12.sp, color = palette.danger)
                    }
                }
            }
        }
    }

    SectionLabel("محافظت محتوا و متادیتا", palette)
    SettingsGroupCard(palette) {
        SettingsSwitchItem(
            title = "گاوصندوق ضدحذف (Anti-Delete Vault)",
            subtitle = "نگهداری محلی پیام‌های حذف‌شده در هر گفتگو",
            checked = p.antiDelete,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("antidelete", it)) },
        )
        SettingsSwitchItem(
            title = "نگهداری تاریخچه ویرایش پیام",
            subtitle = "نمایش نسخه قبلی پیام‌های ویرایش‌شده",
            checked = p.editHistory,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("edit_history", it)) },
        )
        SettingsSwitchItem(
            title = "سپر سخت‌افزاری صفحه (FLAG_SECURE)",
            subtitle = "جلوگیری از اسکرین‌شات و ضبط صفحه",
            checked = p.screenShield,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("screen_shield", it)) },
        )
        SettingsSwitchItem(
            title = "حالت استریمر و مخفی‌سازی شماره",
            subtitle = "محو پیش‌نمایش پیام‌ها هنگام اشتراک صفحه",
            checked = p.streamerMode,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("streamer", it)) },
        )
        SettingsSwitchItem(
            title = "مخفی‌سازی شماره موبایل در منو",
            subtitle = "نمایش شماره به‌صورت ستاره‌دار در تنظیمات",
            checked = p.hidePhone,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("hide_phone", it)) },
        )
        SettingsSwitchItem(
            title = "نگهبان پیوند (Link Guard)",
            subtitle = "حذف پارامترهای ردیابی UTM و هشدار لینک مشکوک",
            checked = p.linkGuard,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("link_guard", it)) },
        )
        SettingsSwitchItem(
            title = "حذف خودکار EXIF و GPS رسانه",
            subtitle = "پاکسازی موقعیت مکانی قبل از ارسال تصویر",
            checked = p.stripExif,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("exif", it)) },
        )
        SettingsSwitchItem(
            title = "فایروال ضدتله‌متری و ناشناس‌سازی",
            subtitle = "مسدودسازی دامنه‌های آمار و خطایاب بومی",
            checked = p.stripFingerprints,
            palette = palette,
            showDivider = false,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("fingerprints", it)) },
        )
    }

    SectionLabel("هویت دستگاه و اقدامات اضطراری", palette)
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("هش ناشناس دستگاه", fontSize = 11.5.sp, color = palette.textMuted)
                    Text(snapshot.deviceHash.take(18), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                }
                OutlinedButton(onClick = {
                    onUpdate(NativeBridge.meetAction("rotate_hash"))
                    onToast("شناسه دستگاه تغییر یافت")
                }, shape = RoundedCornerShape(10.dp)) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("چرخش", fontSize = 12.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onEnableBossDecoy, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                    Text("صفحه مبدل (Decoy)", fontSize = 12.sp, color = palette.textPrimary)
                }
                Button(
                    onClick = { showWipeConfirm = true },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.danger, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text("پاکسازی اضطراری", fontSize = 12.sp)
                }
            }
        }
    }

    if (showPinDialog) {
        AlertDialog(
            onDismissRequest = { showPinDialog = false },
            containerColor = palette.surface,
            title = { Text("تنظیم رمز ۴ تا ۶ رقمی", color = palette.textPrimary) },
            text = {
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it.filter(Char::isDigit).take(6) },
                    label = { Text("رمز عددی جدید") },
                    singleLine = true,
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (pinInput.length >= 4) {
                        onUpdate(NativeBridge.setPin(pinInput))
                        pinInput = ""
                        showPinDialog = false
                        onToast("قفل برنامه با رمز PIN فعال شد ✓")
                    }
                }) { Text("ذخیره") }
            },
            dismissButton = {
                TextButton(onClick = { showPinDialog = false }) { Text("انصراف") }
            },
        )
    }

    if (showWipeConfirm) {
        AlertDialog(
            onDismissRequest = { showWipeConfirm = false },
            containerColor = palette.surface,
            title = { Text("پاکسازی اضطراری کامل؟", color = palette.danger) },
            text = { Text("تمام نشست‌ها، کش پیام‌ها و تنظیمات محلی به‌طور کامل حذف می‌شوند.", color = palette.textPrimary) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = palette.danger, contentColor = Color.White),
                    onClick = {
                        showWipeConfirm = false
                        onUpdate(NativeBridge.meetAction("wipe"))
                        onToast("پاکسازی اضطراری انجام شد")
                    },
                ) { Text("پاکسازی کامل") }
            },
            dismissButton = { TextButton(onClick = { showWipeConfirm = false }) { Text("لغو") } },
        )
    }
}

@Composable
private fun BehaviorSettingsBody(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
) {
    val prefs = snapshot.prefs

    SectionLabel("واکنش سریع با دو ضربه (Double-Tap)", palette)
    SettingsGroupCard(palette) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("❤️", "🔥", "👍", "😂", "👏", "⚡", "none").forEach { em ->
                val sel = prefs.doubleTapEmoji == em
                Surface(
                    color = if (sel) palette.accentSoft else palette.surfaceElevated,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .border(if (sel) 1.5.dp else 0.5.dp, if (sel) palette.accent else palette.border, RoundedCornerShape(12.dp))
                        .clickable { onUpdate(NativeBridge.setPrefExt("double_tap_emoji", em)) },
                ) {
                    Text(
                        text = if (em == "none") "خاموش" else em,
                        fontSize = if (em == "none") 12.sp else 18.sp,
                        color = palette.textPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
            }
        }
    }

    SectionLabel("ژست کشیدن روی ردیف گفتگو", palette)
    val swipeChoices = listOf("archive" to "بایگانی", "pin" to "سنجاق", "mute" to "بی‌صدا", "unread" to "خوانده‌نشده", "none" to "غیرفعال")
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("کشیدن به چپ", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                swipeChoices.forEach { (id, lbl) ->
                    val sel = prefs.swipeLeftAction == id
                    Surface(
                        color = if (sel) palette.accent else palette.surfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable { onUpdate(NativeBridge.setPrefExt("swipe_left_action", id)) },
                    ) {
                        Text(lbl, fontSize = 12.sp, color = if (sel) Color.White else palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
            Text("کشیدن به راست", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                swipeChoices.forEach { (id, lbl) ->
                    val sel = prefs.swipeRightAction == id
                    Surface(
                        color = if (sel) palette.accent else palette.surfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable { onUpdate(NativeBridge.setPrefExt("swipe_right_action", id)) },
                    ) {
                        Text(lbl, fontSize = 12.sp, color = if (sel) Color.White else palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
        }
    }

    SectionLabel("امکانات هوشمند پیام‌رسانی", palette)
    SettingsGroupCard(palette) {
        SettingsSwitchItem(
            title = "تایید قبل از برقراری تماس",
            subtitle = "جلوگیری از تماس صوتی یا تصویری تصادفی",
            checked = snapshot.privacy.confirmBeforeCall,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrivacyValue("confirm_before_call", it)) },
        )
        SettingsSwitchItem(
            title = "گروه‌بندی پیام‌های متوالی",
            subtitle = "ادغام حباب‌های پشت‌سرهم یک فرستنده",
            checked = prefs.groupMessages,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrefExt("group_messages", it.toString())) },
        )
        SettingsSwitchItem(
            title = "نمایش ثانیه در ساعت پیام",
            subtitle = "ثبت دقیق ساعت به‌همراه ثانیه برای پیام‌های ارسالی",
            checked = prefs.showSeconds,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrefExt("show_seconds", it.toString())) },
        )
        SettingsSwitchItem(
            title = "بازارسال پیش‌فرض بدون نام فرستنده",
            subtitle = "حذف نقل‌قول منبع هنگام فوروارد پیام",
            checked = prefs.forwardNoQuote,
            palette = palette,
            onCheckedChange = { onUpdate(NativeBridge.setPrefExt("forward_no_quote", it.toString())) },
        )
        SettingsSwitchItem(
            title = "ارسال پیام با کلید Enter",
            subtitle = "در کیبوردهای سخت‌افزاری و تبلت",
            checked = prefs.enterToSend,
            palette = palette,
            showDivider = false,
            onCheckedChange = { onUpdate(NativeBridge.setPrefExt("enter_to_send", it.toString())) },
        )
    }

    SectionLabel("همگام‌سازی خودکار پس‌زمینه", palette)
    SettingsGroupCard(palette) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(0 to "خاموش", 15 to "۱۵ ثانیه", 30 to "۳۰ ثانیه", 60 to "۶۰ ثانیه").forEach { (sec, lbl) ->
                val sel = prefs.autoSyncSecs == sec
                Surface(
                    color = if (sel) palette.accent else palette.surfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).clickable { onUpdate(NativeBridge.setPrefExt("auto_sync_secs", sec.toString())) },
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(vertical = 8.dp)) {
                        Text(lbl, fontSize = 11.5.sp, color = if (sel) Color.White else palette.textPrimary)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoldersSettingsBody(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
    onToast: (String) -> Unit,
) {
    var showAddFolder by remember { mutableStateOf(false) }
    var newFolderName by remember { mutableStateOf("") }
    var newFolderCat by remember { mutableStateOf("group") }
    var kwInput by remember { mutableStateOf("") }

    SectionLabel("پوشه‌های تب گفتگوها", palette)
    SettingsGroupCard(palette) {
        snapshot.folders.forEachIndexed { idx, fld ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(fld.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                    Text(
                        when {
                            fld.unreadOnly -> "فقط خوانده‌نشده"
                            fld.favoritesOnly -> "فقط علاقه‌مندی‌ها"
                            fld.categories.isNotEmpty() -> fld.categories.joinToString("، ")
                            else -> "تمام گفتگوها"
                        },
                        fontSize = 11.sp,
                        color = palette.textMuted,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (fld.id.startsWith("fld-")) {
                        IconButton(onClick = { onUpdate(NativeBridge.deleteFolder(fld.id)) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = palette.danger, modifier = Modifier.size(19.dp))
                        }
                    }
                    Switch(
                        checked = fld.enabled,
                        onCheckedChange = {
                            onUpdate(NativeBridge.upsertFolder(fld.id, fld.name, fld.categories, fld.unreadOnly, fld.favoritesOnly, it))
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = palette.accent),
                    )
                }
            }
            if (idx < snapshot.folders.lastIndex) {
                HorizontalDivider(thickness = 0.5.dp, color = palette.border, modifier = Modifier.padding(horizontal = 14.dp))
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)
        Row(
            modifier = Modifier.fillMaxWidth().clickable { showAddFolder = true }.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, tint = palette.accent)
            Text("افزودن پوشه سفارشی جدید", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = palette.accent)
        }
    }

    SectionLabel("مسدودسازی کلیدواژه‌های تبلیغاتی کانال‌ها", palette)
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = kwInput,
                    onValueChange = { kwInput = it },
                    placeholder = { Text("مثلاً: تبلیغات، قرعه‌کشی...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        if (kwInput.isNotBlank()) {
                            onUpdate(NativeBridge.addKeyword(kwInput.trim()))
                            kwInput = ""
                            onToast("کلیدواژه فیلتر اضافه شد")
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                ) { Text("افزودن", fontSize = 12.sp) }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                snapshot.privacy.mutedKeywords.forEach { word ->
                    Surface(
                        color = palette.surfaceElevated,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.clickable { onUpdate(NativeBridge.removeKeyword(word)) },
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(word, fontSize = 12.sp, color = palette.textPrimary)
                            Icon(Icons.Rounded.Close, contentDescription = "حذف", tint = palette.textMuted, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }
    }

    if (showAddFolder) {
        AlertDialog(
            onDismissRequest = { showAddFolder = false },
            containerColor = palette.surface,
            title = { Text("پوشه سفارشی جدید", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = newFolderName, onValueChange = { newFolderName = it }, label = { Text("نام پوشه") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("private" to "شخصی", "group" to "گروه", "channel" to "کانال").forEach { (id, lbl) ->
                            val sel = newFolderCat == id
                            Surface(
                                color = if (sel) palette.accent else palette.surfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable { newFolderCat = id },
                            ) {
                                Text(lbl, fontSize = 12.sp, color = if (sel) Color.White else palette.textPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newFolderName.isNotBlank()) {
                        onUpdate(NativeBridge.upsertFolder("", newFolderName.trim(), listOf(newFolderCat), false, false, true))
                        newFolderName = ""
                        showAddFolder = false
                        onToast("پوشه جدید ایجاد شد ✓")
                    }
                }) { Text("ایجاد") }
            },
            dismissButton = { TextButton(onClick = { showAddFolder = false }) { Text("انصراف") } },
        )
    }
}

@Composable
private fun SnippetsSettingsBody(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
    onToast: (String) -> Unit,
) {
    var trigger by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }

    SectionLabel("افزودن پاسخ سریع جدید (با تایپ / در گفتگو)", palette)
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(value = trigger, onValueChange = { trigger = it }, label = { Text("کلید میانبر (مثلاً /آدرس)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("متن کامل پاسخ") }, modifier = Modifier.fillMaxWidth())
            Button(
                onClick = {
                    if (trigger.isNotBlank() && body.isNotBlank()) {
                        onUpdate(NativeBridge.upsertSnippet("", trigger.trim(), body.trim()))
                        trigger = ""
                        body = ""
                        onToast("پاسخ سریع ذخیره شد ✓")
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) { Text("ذخیره اسنیپت") }
        }
    }

    SectionLabel("اسنیپت‌های ثبت‌شده (${snapshot.snippets.size})", palette)
    SettingsGroupCard(palette) {
        snapshot.snippets.forEachIndexed { i, sn ->
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(sn.trigger, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                    Text(sn.body, fontSize = 12.5.sp, color = palette.textPrimary)
                }
                IconButton(onClick = { onUpdate(NativeBridge.deleteSnippet(sn.id)) }) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = palette.danger, modifier = Modifier.size(19.dp))
                }
            }
            if (i < snapshot.snippets.lastIndex) HorizontalDivider(thickness = 0.5.dp, color = palette.border, modifier = Modifier.padding(horizontal = 14.dp))
        }
    }
}

@Composable
private fun StorageSettingsBody(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
    onCopyBackup: () -> Unit,
    onToast: (String) -> Unit,
) {
    val st = snapshot.storageStats
    var showClearConfirm by remember { mutableStateOf(false) }

    SectionLabel("وضعیت پایگاه داده محلی", palette)
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            StatRow("تعداد گفتگوها", "${st.dialogsCount}", palette)
            StatRow("پیام‌های کش‌شده", "${st.messagesCount}", palette)
            StatRow("پیام‌های نشان‌شده", "${st.bookmarksCount}", palette)
            StatRow("آرشیو ضدحذف", "${st.deletedVaultCount}", palette)
            StatRow("حجم فایل وضعیت", "${"%.1f".format(st.stateBytes / 1024.0)} KB", palette)
        }
    }

    SectionLabel("پشتیبان‌گیری و نگهداری", palette)
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onCopyBackup,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("کپی پشتیبان امن تنظیمات و یادداشت‌ها (JSON)")
            }
            OutlinedButton(
                onClick = { showClearConfirm = true },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("پاکسازی کش پیام‌های محلی", color = palette.textPrimary)
            }
            OutlinedButton(
                onClick = {
                    onUpdate(NativeBridge.resetPrefs())
                    onToast("تنظیمات ظاهری به حالت پیش‌فرض بازگشت")
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("بازگردانی تنظیمات ظاهری به پیش‌فرض", color = palette.danger)
            }
        }
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = palette.surface,
            title = { Text("پاکسازی کش پیام‌ها؟", color = palette.textPrimary) },
            text = { Text("پیام‌های ذخیره‌شده شخصی حفظ می‌شوند و کش سایر گفتگوها خالی می‌شود.", color = palette.textMuted) },
            confirmButton = {
                Button(onClick = {
                    showClearConfirm = false
                    onUpdate(NativeBridge.clearCache())
                    onToast("کش پیام‌ها پاکسازی شد")
                }) { Text("تایید") }
            },
            dismissButton = { TextButton(onClick = { showClearConfirm = false }) { Text("انصراف") } },
        )
    }
}

@Composable
private fun StatRow(label: String, value: String, palette: PlusPalette) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, fontSize = 13.sp, color = palette.textMuted)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
    }
}

@Composable
private fun AccountSettingsBody(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onSyncDialogs: () -> Unit,
    onSignOut: () -> Unit,
    onToast: (String) -> Unit,
) {
    var showLogoutConfirm by remember { mutableStateOf(false) }
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            StatRow("نام حساب", snapshot.displayName.ifBlank { "کاربر" }, palette)
            StatRow("شماره موبایل", if (snapshot.privacy.hidePhone) "مخفی" else snapshot.phone.ifBlank { "—" }, palette)
            StatRow("وضعیت نشست", if (snapshot.auth.mode == "user") "متصل به سرور رسمی" else "پیش‌نمایش آفلاین", palette)
            StatRow("آخرین همگام‌سازی", snapshot.lastSyncedAt.ifBlank { "—" }, palette)
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
            if (snapshot.auth.mode == "user") {
                Button(
                    onClick = {
                        onSyncDialogs()
                        onToast("همگام‌سازی گفتگوها آغاز شد")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("همگام‌سازی فوری گفتگوها") }
            }
            OutlinedButton(
                onClick = { showLogoutConfirm = true },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("خروج از حساب کاربری", color = palette.danger)
            }
        }
    }

    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            containerColor = palette.surface,
            title = { Text("خروج از حساب کاربری؟", color = palette.textPrimary) },
            text = { Text("با خروج، به صفحه ورود شماره موبایل برمی‌گردید.", color = palette.textMuted) },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = palette.danger, contentColor = Color.White),
                    onClick = {
                        showLogoutConfirm = false
                        onSignOut()
                    },
                ) { Text("خروج") }
            },
            dismissButton = { TextButton(onClick = { showLogoutConfirm = false }) { Text("انصراف") } },
        )
    }
}

@Composable
private fun AboutSettingsBody(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    brandLabel: String,
) {
    SettingsGroupCard(palette) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("$brandLabel — نسخه 1.0.3", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Text("کلاینت بومی غیررسمی با تمرکز بر حریم خصوصی، سرعت بالا و ابزارهای حرفه‌ای مدیریت گفتگوها.", fontSize = 12.5.sp, color = palette.textMuted)
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
            StatRow("موتور رابط کاربری", "Jetpack Compose Material 3", palette)
            StatRow("هسته پردازش و رمزنگاری", "Rust JNI (صفر-تله‌متری)", palette)
            StatRow("فونت بومی آفلاین", "Vazirmatn v33", palette)
            StatRow("ردیاب‌های مسدودشده", "${snapshot.privacy.blockedCount}", palette)
        }
    }
    if (snapshot.privacy.recentBlocks.isNotEmpty()) {
        SectionLabel("آخرین موارد مسدودشده در هسته", palette)
        SettingsGroupCard(palette) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                snapshot.privacy.recentBlocks.take(5).forEach { ev ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ev.target, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = palette.danger)
                            Text(ev.reason, fontSize = 11.sp, color = palette.textMuted)
                        }
                        Text(ev.timestamp, fontSize = 11.sp, color = palette.textMuted)
                    }
                }
            }
        }
    }
}
