package ir.unofficial.baleplus

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SignInScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
) {
    val auth = snapshot.auth
    var phoneInput by remember { mutableStateOf(if (auth.phone.isNotBlank()) auth.phone else "") }
    var otpInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val brandTitle = when (snapshot.brand) {
        "rubika" -> "ورود به روبیکا پلاس"
        "eitaa" -> "ورود به ایتا پلاس"
        else -> "ورود به بله پلاس"
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            // Unified brand icon (exact same icon as Android launcher & Desktop window)
            Image(
                painter = painterResource(id = R.drawable.app_brand_icon),
                contentDescription = brandTitle,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.5.dp, palette.accent.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = brandTitle,
                color = palette.textPrimary,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
            )

            Spacer(Modifier.height(6.dp))

            Surface(
                color = palette.accentSoft,
                shape = RoundedCornerShape(18.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.accentGlow, modifier = Modifier.size(14.dp))
                    Text(
                        text = "نسخه 1.0.1 • هسته بومی Rust • بدون ردیاب",
                        color = palette.accentGlow,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // Main Sign-In Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(26.dp))
                    .background(palette.surfaceGlass)
                    .border(1.dp, palette.border, RoundedCornerShape(26.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = auth.statusMessage.ifBlank { "برای شروع، شماره موبایل خود را وارد کنید." },
                    color = palette.textMuted,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (!auth.errorMessage.isNullOrBlank()) {
                    Surface(
                        color = palette.danger.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.danger.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    ) {
                        Text(
                            text = auth.errorMessage,
                            color = palette.danger,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }

                val textFieldColors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = palette.accent,
                    unfocusedBorderColor = palette.border,
                    focusedTextColor = palette.textPrimary,
                    unfocusedTextColor = palette.textPrimary,
                    cursorColor = palette.accent,
                )

                AnimatedContent(
                    targetState = auth.step,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(120)) },
                    label = "auth-step",
                ) { step ->
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        when (step) {
                            "otp" -> {
                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { otpInput = it },
                                    label = { Text("کد تایید پیامکی / بله", color = palette.textMuted) },
                                    placeholder = { Text("مثلاً 12345", color = palette.textMuted) },
                                    leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null, tint = palette.accent) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (otpInput.isNotBlank() && !loading) {
                                            loading = true
                                            scope.launch {
                                                val updated = withContext(Dispatchers.IO) { NativeBridge.authVerifyOtp(otpInput) }
                                                loading = false
                                                onUpdate(updated)
                                            }
                                        }
                                    }),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (otpInput.isBlank() || loading) return@Button
                                        loading = true
                                        scope.launch {
                                            val updated = withContext(Dispatchers.IO) {
                                                NativeBridge.authVerifyOtp(otpInput)
                                            }
                                            loading = false
                                            onUpdate(updated)
                                        }
                                    },
                                    enabled = !loading && otpInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text("تایید کد و ورود", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    TextButton(
                                        enabled = !loading,
                                        onClick = {
                                            loading = true
                                            otpInput = ""
                                            scope.launch {
                                                val updated = withContext(Dispatchers.IO) {
                                                    NativeBridge.authResendOtp()
                                                }
                                                loading = false
                                                onUpdate(updated)
                                            }
                                        },
                                    ) {
                                        Text("ارسال مجدد کد جدید", color = palette.accentGlow, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                    TextButton(
                                        enabled = !loading,
                                        onClick = {
                                            otpInput = ""
                                            onUpdate(NativeBridge.authReset())
                                        },
                                    ) {
                                        Text("تغییر شماره موبایل", color = palette.textMuted, fontSize = 13.sp)
                                    }
                                }
                            }

                            "password" -> {
                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = { passwordInput = it },
                                    label = { Text("گذرواژه تایید دو مرحله‌ای", color = palette.textMuted) },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accent) },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (passwordInput.isBlank() || loading) return@Button
                                        loading = true
                                        scope.launch {
                                            val updated = withContext(Dispatchers.IO) {
                                                NativeBridge.authVerifyPassword(passwordInput)
                                            }
                                            loading = false
                                            onUpdate(updated)
                                        }
                                    },
                                    enabled = !loading && passwordInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text("ورود با گذرواژه", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }

                            else -> {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it },
                                    label = { Text("شماره موبایل", color = palette.textMuted) },
                                    placeholder = { Text("09123456789", color = palette.textMuted) },
                                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = palette.accent) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (phoneInput.isNotBlank() && !loading) {
                                            loading = true
                                            scope.launch {
                                                val updated = withContext(Dispatchers.IO) { NativeBridge.authRequestOtp(phoneInput) }
                                                loading = false
                                                onUpdate(updated)
                                            }
                                        }
                                    }),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (phoneInput.isBlank() || loading) return@Button
                                        loading = true
                                        scope.launch {
                                            val updated = withContext(Dispatchers.IO) {
                                                NativeBridge.authRequestOtp(phoneInput)
                                            }
                                            loading = false
                                            onUpdate(updated)
                                        }
                                    },
                                    enabled = !loading && phoneInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth().height(52.dp),
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                        Spacer(Modifier.width(8.dp))
                                    }
                                    Text("ارسال کد تایید", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            TextButton(
                onClick = { onUpdate(NativeBridge.authEnterDemo()) },
            ) {
                Text(
                    text = "مشاهده پیش‌نمایش آفلاین بدون ورود",
                    color = palette.textMuted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}
