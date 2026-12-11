package ir.unofficial.baleplus

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun AppLockScreen(
    palette: PlusPalette,
    brandLabel: String,
    onUnlockSuccess: () -> Unit,
) {
    var pin by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val haptic = LocalHapticFeedback.current

    fun pressDigit(d: String) {
        if (pin.length >= 6) return
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val next = pin + d
        pin = next
        errorMsg = null
        if (next.length >= 4 && NativeBridge.verifyPin(next)) {
            onUnlockSuccess()
        } else if (next.length == 6) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            errorMsg = "رمز عبور نادرست است"
            pin = ""
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = palette.bg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(palette.accentSoft),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accent, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.height(16.dp))
            Text("قفل امنیتی $brandLabel", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = palette.textPrimary)
            Spacer(Modifier.height(6.dp))
            Text(
                text = errorMsg ?: "رمز عبور خود را وارد کنید",
                fontSize = 13.sp,
                color = if (errorMsg != null) palette.danger else palette.textMuted,
            )

            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                repeat(4) { idx ->
                    val filled = idx < pin.length
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(if (filled) palette.accent else Color.Transparent)
                            .border(1.5.dp, if (filled) palette.accent else palette.border, CircleShape),
                    )
                }
            }

            Spacer(Modifier.height(30.dp))
            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("ok", "0", "del"),
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                rows.forEach { r ->
                    Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        r.forEach { key ->
                            Box(
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .background(if (key == "ok") palette.accentSoft else palette.surfaceElevated)
                                    .clickable {
                                        when (key) {
                                            "del" -> if (pin.isNotEmpty()) pin = pin.dropLast(1)
                                            "ok" -> {
                                                if (NativeBridge.verifyPin(pin)) {
                                                    onUnlockSuccess()
                                                } else {
                                                    errorMsg = "رمز عبور نادرست است"
                                                    pin = ""
                                                }
                                            }
                                            else -> pressDigit(key)
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                when (key) {
                                    "del" -> Icon(
                                        Icons.AutoMirrored.Rounded.Backspace,
                                        contentDescription = "حذف",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    "ok" -> Text("تایید", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = palette.accent)
                                    else -> Text(key, fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
