package ir.unofficial.baleplus

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun isNetworkAvailable(context: Context): Boolean {
    return runCatching {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val net = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(net) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }.getOrDefault(true)
}

private fun sanitizeOtpInput(raw: String): String {
    val sb = StringBuilder()
    for (ch in raw) {
        when (ch) {
            in '۰'..'۹' -> sb.append(('0'.code + (ch.code - '۰'.code)).toChar())
            in '٠'..'٩' -> sb.append(('0'.code + (ch.code - '٠'.code)).toChar())
            in '0'..'9' -> sb.append(ch)
        }
    }
    return sb.toString().take(8)
}

@Composable
fun SignInScreen(
    snapshot: CoreSnapshot,
    palette: PlusPalette,
    onUpdate: (CoreSnapshot) -> Unit,
) {
    val auth = snapshot.auth
    val context = LocalContext.current
    var phoneInput by remember { mutableStateOf(if (auth.phone.isNotBlank()) auth.phone else "") }
    var otpInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }
    var resendCooldown by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    // Reset OTP field and start 45s resend cooldown whenever a new OTP step/message arrives
    LaunchedEffect(auth.step, auth.statusMessage) {
        if (auth.step == "otp") {
            otpInput = ""
            resendCooldown = 45
        }
    }

    LaunchedEffect(resendCooldown) {
        if (resendCooldown > 0) {
            delay(1000L)
            resendCooldown -= 1
        }
    }

    val brandTitle = when (snapshot.brand) {
        "rubika" -> "ورود به روبیکا پلاس"
        "eitaa" -> "ورود به ایتا پلاس"
        else -> "ورود به بله پلاس"
    }

    fun runOnlineAction(action: () -> CoreSnapshot) {
        if (loading) return
        if (!isNetworkAvailable(context)) {
            localError = "اتصال اینترنت برقرار نیست؛ وای‌فای یا داده همراه را بررسی کنید."
            return
        }
        localError = null
        loading = true
        scope.launch {
            val updated = withContext(Dispatchers.IO) { action() }
            loading = false
            onUpdate(updated)
        }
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

                val displayError = localError ?: auth.errorMessage
                if (!displayError.isNullOrBlank()) {
                    Surface(
                        color = palette.danger.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, palette.danger.copy(alpha = 0.45f), RoundedCornerShape(14.dp)),
                    ) {
                        Text(
                            text = displayError,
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
                                    onValueChange = { otpInput = sanitizeOtpInput(it) },
                                    label = { Text("کد تایید پیامکی / بله", color = palette.textMuted) },
                                    placeholder = { Text("مثلاً 12345", color = palette.textMuted) },
                                    leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null, tint = palette.accent) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (otpInput.isNotBlank()) runOnlineAction { NativeBridge.authVerifyOtp(otpInput) }
                                    }),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (otpInput.isNotBlank()) runOnlineAction { NativeBridge.authVerifyOtp(otpInput) }
                                    },
                                    enabled = !loading && otpInput.length >= 4,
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
                                        enabled = !loading && resendCooldown == 0,
                                        onClick = {
                                            otpInput = ""
                                            runOnlineAction { NativeBridge.authResendOtp() }
                                            resendCooldown = 45
                                        },
                                    ) {
                                        Text(
                                            text = if (resendCooldown > 0) "ارسال مجدد ($resendCooldown ثانیه)" else "ارسال مجدد کد جدید",
                                            color = if (resendCooldown > 0) palette.textMuted else palette.accentGlow,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    TextButton(
                                        enabled = !loading,
                                        onClick = {
                                            otpInput = ""
                                            localError = null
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
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = "Toggle password visibility",
                                                tint = palette.textMuted,
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (passwordInput.isNotBlank()) runOnlineAction { NativeBridge.authVerifyPassword(passwordInput) }
                                    }),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (passwordInput.isNotBlank()) runOnlineAction { NativeBridge.authVerifyPassword(passwordInput) }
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
                                TextButton(
                                    enabled = !loading,
                                    onClick = {
                                        passwordInput = ""
                                        localError = null
                                        onUpdate(NativeBridge.authReset())
                                    },
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                ) {
                                    Text("بازگشت به شماره موبایل", color = palette.textMuted, fontSize = 13.sp)
                                }
                            }

                            else -> {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = {
                                        phoneInput = it
                                        localError = null
                                    },
                                    label = { Text("شماره موبایل", color = palette.textMuted) },
                                    placeholder = { Text("09123456789", color = palette.textMuted) },
                                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = palette.accent) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (phoneInput.isNotBlank()) runOnlineAction { NativeBridge.authRequestOtp(phoneInput) }
                                    }),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (phoneInput.isNotBlank()) runOnlineAction { NativeBridge.authRequestOtp(phoneInput) }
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
