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

    Box(modifier = Modifier.fillMaxSize().background(palette.bg)) {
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
                    .size(80.dp)
                    .clip(RoundedCornerShape(22.dp)),
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = brandTitle,
                color = palette.textPrimary,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
            )

            Spacer(Modifier.height(6.dp))

            Surface(
                color = palette.accentSoft,
                shape = RoundedCornerShape(14.dp),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = null, tint = palette.accent, modifier = Modifier.size(14.dp))
                    Text(
                        text = "نسخه 1.0.3 • اتصال مستقیم بدون ردیاب",
                        color = palette.accent,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(palette.surface)
                    .border(0.8.dp, palette.border, RoundedCornerShape(20.dp))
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
                        color = palette.danger.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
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
                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(110)) },
                    label = "auth-step",
                ) { step ->
                    when (step) {
                        "otp" -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = { otpInput = sanitizeOtpInput(it) },
                                    label = { Text("کد تایید پیامکی / پیام‌رسان") },
                                    placeholder = { Text("مثلاً ۱۲۳۴۵۶") },
                                    leadingIcon = { Icon(Icons.Rounded.Pin, contentDescription = null, tint = palette.accent) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (otpInput.isNotBlank() && !loading) {
                                            runOnlineAction { NativeBridge.authVerifyOtp(otpInput) }
                                        }
                                    }),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (otpInput.isNotBlank()) {
                                            runOnlineAction { NativeBridge.authVerifyOtp(otpInput) }
                                        }
                                    },
                                    enabled = !loading && otpInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text("تایید کد و ورود", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    TextButton(
                                        onClick = { runOnlineAction { NativeBridge.authResendOtp() } },
                                        enabled = !loading && resendCooldown == 0,
                                    ) {
                                        Text(
                                            text = if (resendCooldown > 0) "ارسال مجدد (${resendCooldown}ث)" else "ارسال مجدد کد",
                                            color = if (resendCooldown == 0) palette.accent else palette.textMuted,
                                            fontSize = 12.sp,
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            localError = null
                                            onUpdate(NativeBridge.authReset())
                                        },
                                        enabled = !loading,
                                    ) {
                                        Text("تغییر شماره موبایل", color = palette.textMuted, fontSize = 12.sp)
                                    }
                                }
                            }
                        }

                        "password" -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = passwordInput,
                                    onValueChange = { passwordInput = it },
                                    label = { Text("گذرواژه تایید دو مرحله‌ای") },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = palette.accent) },
                                    trailingIcon = {
                                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                            Icon(
                                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = null,
                                                tint = palette.textMuted,
                                            )
                                        }
                                    },
                                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (passwordInput.isNotBlank() && !loading) {
                                            runOnlineAction { NativeBridge.authVerifyPassword(passwordInput) }
                                        }
                                    }),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (passwordInput.isNotBlank()) {
                                            runOnlineAction { NativeBridge.authVerifyPassword(passwordInput) }
                                        }
                                    },
                                    enabled = !loading && passwordInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text("ورود با گذرواژه", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                                TextButton(
                                    onClick = {
                                        localError = null
                                        passwordInput = ""
                                        onUpdate(NativeBridge.authReset())
                                    },
                                    enabled = !loading,
                                    modifier = Modifier.align(Alignment.CenterHorizontally),
                                ) {
                                    Text("بازگشت به ورود شماره", color = palette.textMuted, fontSize = 12.sp)
                                }
                            }
                        }

                        else -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { phoneInput = it },
                                    label = { Text("شماره موبایل") },
                                    placeholder = { Text("09123456789") },
                                    leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, tint = palette.accent) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = {
                                        if (phoneInput.isNotBlank() && !loading) {
                                            runOnlineAction { NativeBridge.authRequestOtp(phoneInput) }
                                        }
                                    }),
                                    colors = textFieldColors,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                                Button(
                                    onClick = {
                                        if (phoneInput.isNotBlank()) {
                                            runOnlineAction { NativeBridge.authRequestOtp(phoneInput) }
                                        }
                                    },
                                    enabled = !loading && phoneInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent, contentColor = Color.White),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    if (loading) {
                                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                                        Spacer(Modifier.width(8.dp))
                                        Text("در حال ارسال کد...", fontSize = 13.sp)
                                    } else {
                                        Text("ارسال کد تایید", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            TextButton(
                onClick = {
                    localError = null
                    onUpdate(NativeBridge.authEnterDemo())
                },
                enabled = !loading,
            ) {
                Text("پیش‌نمایش آفلاین (بدون حساب کاربری)", color = palette.textMuted, fontSize = 12.5.sp)
            }
        }
    }
}
