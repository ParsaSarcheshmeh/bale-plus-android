package ir.unofficial.baleplus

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BaleWalletAndCardsScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
    onSendToChat: (chatId: String, text: String) -> Unit,
    onToast: (String) -> Unit,
) {
    var showAddCard by remember { mutableStateOf(false) }
    var cardLabel by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var cardSheba by remember { mutableStateOf("") }
    var cardOwner by remember { mutableStateOf("") }

    var billTotal by remember { mutableStateOf("") }
    var billPeople by remember { mutableStateOf("2") }
    var shareTargetText by remember { mutableStateOf<String?>(null) }

    val clipboard = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("کیف، کارت‌های شتاب و دنگ‌حساب", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Text("ذخیره امن محلی و ارسال سریع در گفتگوهای بله", fontSize = 11.5.sp, color = palette.textMuted)
            }
            Button(
                onClick = { showAddCard = true },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                shape = RoundedCornerShape(12.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Text("کارت جدید", fontSize = 12.sp)
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            if (snapshot.savedCards.isEmpty()) {
                Surface(color = palette.surface, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("هنوز کارتی ثبت نکرده‌اید.", color = palette.textMuted, fontSize = 13.sp, modifier = Modifier.padding(18.dp))
                }
            } else {
                snapshot.savedCards.forEach { card ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(Brush.linearGradient(listOf(palette.bubbleOutTop, palette.bubbleOutBottom)))
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.CreditCard, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Text(card.bankName, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                            Text(card.label, fontSize = 11.5.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                        Text(card.cardNumber, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White, letterSpacing = 1.sp)
                        if (card.sheba.isNotBlank()) {
                            Text("شبا: ${card.sheba}", fontSize = 11.sp, color = Color.White.copy(alpha = 0.85f))
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clickable {
                                    clipboard.setText(AnnotatedString(card.cardNumber.replace("-", "")))
                                    onToast("شماره کارت کپی شد ✓")
                                },
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("کپی کارت", fontSize = 11.5.sp, color = Color.White)
                                }
                            }
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.clickable {
                                    shareTargetText = "💳 ${card.bankName}\nشماره کارت: ${card.cardNumber}" +
                                        (if (card.ownerName.isNotBlank()) "\nبه نام: ${card.ownerName}" else "") +
                                        (if (card.sheba.isNotBlank()) "\nشبا: ${card.sheba}" else "")
                                },
                            ) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("ارسال در گفتگو", fontSize = 11.5.sp, color = Color.White)
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { onUpdate(NativeBridge.deleteCard(card.id)) }, modifier = Modifier.size(30.dp)) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "حذف", tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Split Bill Calculator (دنگ حساب)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(palette.surface)
                    .border(0.6.dp, palette.border, RoundedCornerShape(18.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.Calculate, contentDescription = null, tint = palette.accent)
                    Text("محاسبه و ارسال سریع دنگ (Split Bill)", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = billTotal,
                        onValueChange = { billTotal = it.filter(Char::isDigit) },
                        label = { Text("مبلغ کل (تومان)") },
                        singleLine = true,
                        modifier = Modifier.weight(2f),
                    )
                    OutlinedTextField(
                        value = billPeople,
                        onValueChange = { billPeople = it.filter(Char::isDigit) },
                        label = { Text("تعداد نفر") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                val totalNum = billTotal.toLongOrNull() ?: 0L
                val peopleNum = (billPeople.toIntOrNull() ?: 1).coerceAtLeast(1)
                val perPerson = totalNum / peopleNum
                if (totalNum > 0) {
                    Text(
                        "سهم هر نفر: %,d تومان".format(perPerson),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = palette.accent,
                    )
                    Button(
                        onClick = {
                            val cardLine = snapshot.savedCards.firstOrNull()?.let { "\n💳 ${it.cardNumber} (${it.bankName})" }.orEmpty()
                            shareTargetText = "🧾 تسویه دنگ جمعی\nمبلغ کل: %,d تومان\nتعداد: %d نفر\nسهم هر نفر: %,d تومان%s"
                                .format(totalNum, peopleNum, perPerson, cardLine)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("ارسال صورت‌حساب در گروه") }
                }
            }
            Spacer(Modifier.height(80.dp))
        }
    }

    if (showAddCard) {
        AlertDialog(
            onDismissRequest = { showAddCard = false },
            containerColor = palette.surface,
            title = { Text("افزودن کارت بانکی شتاب", color = palette.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = cardLabel, onValueChange = { cardLabel = it }, label = { Text("عنوان (مثلاً کارت اصلی)") }, singleLine = true)
                    OutlinedTextField(value = cardNumber, onValueChange = { cardNumber = it.filter(Char::isDigit).take(16) }, label = { Text("شماره کارت ۱۶ رقمی") }, singleLine = true)
                    OutlinedTextField(value = cardOwner, onValueChange = { cardOwner = it }, label = { Text("نام صاحب کارت") }, singleLine = true)
                    OutlinedTextField(value = cardSheba, onValueChange = { cardSheba = it }, label = { Text("شماره شبا (اختیاری)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (cardNumber.length >= 12) {
                        onUpdate(NativeBridge.addCard(cardLabel, cardNumber, cardSheba, cardOwner))
                        cardLabel = ""; cardNumber = ""; cardOwner = ""; cardSheba = ""
                        showAddCard = false
                        onToast("کارت با تشخیص خودکار بانک ذخیره شد ✓")
                    }
                }) { Text("ذخیره کارت") }
            },
            dismissButton = { TextButton(onClick = { showAddCard = false }) { Text("انصراف") } },
        )
    }

    if (shareTargetText != null) {
        val textToSend = shareTargetText!!
        ModalBottomSheet(onDismissRequest = { shareTargetText = null }, containerColor = palette.surface) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("انتخاب گفتگو برای ارسال", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                snapshot.dialogs.take(8).forEach { dlg ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                onSendToChat(dlg.id, textToSend)
                                shareTargetText = null
                                onToast("در «${dlg.title}» ارسال شد ✓")
                            }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier.size(34.dp).clip(CircleShape).background(ThemeEngine.parseHexColor(dlg.avatarHex, palette.accent)),
                            contentAlignment = Alignment.Center,
                        ) { Text(dlg.avatarInitials, color = Color.White, fontWeight = FontWeight.Bold) }
                        Text(dlg.title, fontSize = 14.sp, color = palette.textPrimary)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun BaleChannelsStoreFeedScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onOpenChat: (String) -> Unit,
    onToggleBookmark: (String, String) -> Unit,
) {
    val keywords = snapshot.privacy.mutedKeywords
    val channelPosts = remember(snapshot.dialogs, keywords) {
        snapshot.dialogs
            .filter { it.category == "channel" }
            .flatMap { d ->
                d.messages
                    .filter { m -> keywords.none { kw -> m.text.contains(kw, ignoreCase = true) } }
                    .map { m -> d to m }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.bg)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(palette.surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = palette.accent)
            Column {
                Text("کانال‌ها و ویترین فروشگاه‌ها", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                Text("پست‌های بدون تبلیغات مزاحم از کانال‌های بله", fontSize = 11.5.sp, color = palette.textMuted)
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = palette.border)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 88.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (channelPosts.isEmpty()) {
                item {
                    Text("مطلبی در کانال‌ها یافت نشد؛ یا یک کانال را باز کنید تا همگام‌سازی شود.", color = palette.textMuted, fontSize = 13.sp)
                }
            }
            items(channelPosts, key = { "${it.first.id}-${it.second.id}" }) { (dlg, msg) ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surface)
                        .border(0.6.dp, palette.border, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(dlg.title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = palette.accent, modifier = Modifier.weight(1f))
                        if (dlg.verified) Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.accent, modifier = Modifier.size(15.dp))
                        Text(msg.time, fontSize = 11.sp, color = palette.textMuted)
                    }
                    Text(msg.text, fontSize = 13.5.sp, color = palette.textPrimary, lineHeight = 20.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onOpenChat(dlg.id) }, shape = RoundedCornerShape(10.dp)) {
                            Text("مشاهده در کانال", fontSize = 11.5.sp, color = palette.textPrimary)
                        }
                        OutlinedButton(onClick = { onToggleBookmark(dlg.id, msg.id) }, shape = RoundedCornerShape(10.dp)) {
                            Text(if (msg.bookmarked) "نشان‌شده ★" else "ذخیره ☆", fontSize = 11.5.sp, color = palette.accent)
                        }
                    }
                }
            }
        }
    }
}
