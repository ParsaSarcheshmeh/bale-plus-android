package ir.unofficial.baleplus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val URL_REGEX = Regex("https?://[^\\s]+")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatInfoSheet(
    dialog: ChatDialog,
    palette: PlusPalette,
    onDismiss: () -> Unit,
    onToggleField: (String) -> Unit,
    onSaveLocalNote: (String) -> Unit,
    onInspectLink: (String) -> Unit,
    onToast: (String) -> Unit,
) {
    var noteDraft by remember(dialog.id) { mutableStateOf(dialog.localNote) }
    val sharedLinks = remember(dialog.messages) {
        dialog.messages.flatMap { m -> URL_REGEX.findAll(m.text).map { it.value }.toList() }.distinct()
    }
    val bookmarked = remember(dialog.messages) {
        dialog.messages.filter { it.bookmarked }
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = palette.surface,
        contentColor = palette.textPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header Profile
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                val avColor = ThemeEngine.parseHexColor(dialog.avatarHex, palette.accent)
                Box(
                    modifier = Modifier.size(54.dp).clip(CircleShape).background(avColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(dialog.avatarInitials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(dialog.title, fontSize = 17.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                        if (dialog.verified) {
                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = palette.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text("${dialog.handle.ifBlank { dialog.category }} • ${dialog.subtitle}", fontSize = 12.sp, color = palette.textMuted)
                }
            }

            // Quick Actions Row
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoActionChip(Icons.Rounded.PushPin, if (dialog.pinned) "سنجاق‌شده" else "سنجاق", dialog.pinned, palette, Modifier.weight(1f)) {
                    onToggleField("pinned")
                }
                InfoActionChip(Icons.Rounded.NotificationsOff, if (dialog.muted) "بی‌صدا" else "صدا", dialog.muted, palette, Modifier.weight(1f)) {
                    onToggleField("muted")
                }
                InfoActionChip(Icons.Rounded.Star, if (dialog.favorite) "برگزیده" else "علاقه", dialog.favorite, palette, Modifier.weight(1f)) {
                    onToggleField("favorite")
                }
                InfoActionChip(Icons.Rounded.Archive, if (dialog.archived) "در بایگانی" else "بایگانی", dialog.archived, palette, Modifier.weight(1f)) {
                    onToggleField("archived")
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = palette.border)

            // Private Local Note
            Text("یادداشت خصوصی محلی (فقط در دستگاه شما)", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            OutlinedTextField(
                value = noteDraft,
                onValueChange = { noteDraft = it },
                placeholder = { Text("یادداشت محرمانه درباره این گفتگو...", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
            )
            Button(
                onClick = {
                    onSaveLocalNote(noteDraft)
                    onToast("یادداشت خصوصی ذخیره شد ✓")
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.align(Alignment.End),
            ) {
                Text("ذخیره یادداشت", fontSize = 12.sp)
            }

            // Shared Links (Link Guard)
            if (sharedLinks.isNotEmpty()) {
                HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                Text("پیوندهای اشتراک‌گذاری‌شده (${sharedLinks.size})", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                sharedLinks.forEach { link ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceElevated)
                            .clickable { onInspectLink(link) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Link, contentDescription = null, tint = palette.accent, modifier = Modifier.size(18.dp))
                        Text(link, fontSize = 12.sp, color = palette.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text("بررسی امن", fontSize = 11.sp, color = palette.accent, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Bookmarked in this chat
            if (bookmarked.isNotEmpty()) {
                HorizontalDivider(thickness = 0.5.dp, color = palette.border)
                Text("نشانک‌های این گفتگو (${bookmarked.size})", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
                bookmarked.forEach { m ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceElevated)
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = palette.warning, modifier = Modifier.size(16.dp))
                        Text(m.text, fontSize = 12.sp, color = palette.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // Anti-Delete Vault
            HorizontalDivider(thickness = 0.5.dp, color = palette.border)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = palette.danger, modifier = Modifier.size(18.dp))
                Text("گاوصندوق ضدحذف (${dialog.deletedArchive.size})", fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            }
            if (dialog.deletedArchive.isEmpty()) {
                Text("پیام حذف‌شده‌ای در این گفتگو ثبت نشده است.", fontSize = 12.sp, color = palette.textMuted)
            } else {
                dialog.deletedArchive.forEach { del ->
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.danger.copy(alpha = 0.10f))
                            .border(0.6.dp, palette.danger.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .padding(10.dp),
                    ) {
                        Text("${del.sender} • ${del.time}", fontSize = 11.sp, color = palette.danger, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(2.dp))
                        Text(del.text, fontSize = 12.5.sp, color = palette.textPrimary)
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun InfoActionChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    palette: PlusPalette,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        color = if (active) palette.accentSoft else palette.surfaceElevated,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 9.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(icon, contentDescription = null, tint = if (active) palette.accent else palette.textMuted, modifier = Modifier.size(18.dp))
            Text(label, fontSize = 10.5.sp, color = if (active) palette.accent else palette.textPrimary, maxLines = 1)
        }
    }
}
