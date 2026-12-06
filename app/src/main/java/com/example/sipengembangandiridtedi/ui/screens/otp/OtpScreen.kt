package com.example.sipengembangandiridtedi.ui.screens.otp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sipengembangandiridtedi.data.remote.ApiClient
import com.example.sipengembangandiridtedi.data.remote.ForgotPasswordRequest
import com.example.sipengembangandiridtedi.data.remote.VerifyOtpRequest
import com.example.sipengembangandiridtedi.ui.components.AppTextField
import com.example.sipengembangandiridtedi.ui.components.AuthCard
import com.example.sipengembangandiridtedi.ui.components.AuthScaffold
import com.example.sipengembangandiridtedi.ui.components.OtpInput
import com.example.sipengembangandiridtedi.ui.components.PrimaryButton
import com.example.sipengembangandiridtedi.ui.theme.AppTheme
import com.example.sipengembangandiridtedi.ui.theme.Dt
import com.example.sipengembangandiridtedi.ui.theme.ErrorRed
import com.example.sipengembangandiridtedi.ui.theme.TextSecondary
import com.example.sipengembangandiridtedi.util.isValidEmail
import kotlinx.coroutines.launch

private const val OTP_LENGTH = 6

@Composable
fun OtpScreen(
    onBack: () -> Unit,
    onConfirmed: (email: String, resetToken: String) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var email by rememberSaveable { mutableStateOf("") }
    var otpSent by rememberSaveable { mutableStateOf(false) }
    var code by rememberSaveable { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var info by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    fun sendOtp() {
        if (!isValidEmail(email)) {
            error = "Masukkan email akun yang valid."
            return
        }
        loading = true
        error = null
        info = null
        scope.launch {
            try {
                val res = ApiClient.getService(context).forgotPassword(ForgotPasswordRequest(email.trim()))
                otpSent = true
                info = res.message ?: "Kode OTP telah dikirim ke email Anda."
            } catch (e: Exception) {
                error = ApiClient.parseError(e)
            } finally {
                loading = false
            }
        }
    }

    AuthScaffold(onBack = onBack) {
        AuthCard(rounded = true) {
            Column(Modifier.padding(20.dp)) {
                Text(
                    text = if (otpSent) "Verifikasi Kode" else "Lupa Kata Sandi",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )

                Spacer(Modifier.height(8.dp))

                if (!otpSent) {
                    Text(
                        text = "Masukkan email akun Anda. Kami akan mengirimkan kode OTP untuk mengatur ulang kata sandi.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = TextSecondary,
                    )

                    Spacer(Modifier.height(20.dp))

                    AppTextField(
                        label = "Email",
                        value = email,
                        onValueChange = {
                            email = it
                            error = null
                        },
                        placeholder = "nama@ugm.ac.id",
                        required = true,
                        keyboardType = KeyboardType.Email,
                        error = error,
                    )

                    Spacer(Modifier.height(20.dp))

                    PrimaryButton(
                        text = if (loading) "Mengirim..." else "Kirim Kode OTP",
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { sendOtp() },
                    )
                } else {
                    Text(
                        text = buildAnnotatedString {
                            append("Masukkan kode OTP yang telah dikirimkan melalui email ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(email.trim()) }
                            append(". Jangan sebarluaskan kode kepada siapapun!")
                        },
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        color = TextSecondary,
                    )

                    Spacer(Modifier.height(20.dp))

                    OtpInput(
                        value = code,
                        onValueChange = {
                            code = it
                            error = null
                        },
                        modifier = Modifier.fillMaxWidth(),
                        length = OTP_LENGTH,
                    )

                    error?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(text = it, color = ErrorRed, fontSize = 12.sp)
                    }

                    info?.let {
                        Spacer(Modifier.height(8.dp))
                        Text(text = it, color = Dt.TealDark, fontSize = 12.sp)
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = buildAnnotatedString {
                            append("Kode akan kadaluwarsa dalam ")
                            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append("10 menit") }
                        },
                        fontSize = 13.sp,
                        color = TextSecondary,
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = if (loading) "Mengirim ulang..." else "Kirim Ulang Kode OTP",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !loading) { sendOtp() },
                    )

                    Spacer(Modifier.height(12.dp))

                    PrimaryButton(
                        text = if (loading) "Memverifikasi..." else "Konfirmasi",
                        enabled = !loading,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (code.length != OTP_LENGTH) {
                                error = "Masukkan $OTP_LENGTH digit kode OTP."
                                return@PrimaryButton
                            }
                            loading = true
                            error = null
                            scope.launch {
                                try {
                                    val res = ApiClient.getService(context).verifyOtp(
                                        VerifyOtpRequest(email = email.trim(), otp = code)
                                    )
                                    onConfirmed(email.trim(), res.resetToken)
                                } catch (e: Exception) {
                                    error = ApiClient.parseError(e)
                                } finally {
                                    loading = false
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
private fun OtpScreenPreview() {
    AppTheme { OtpScreen(onBack = {}, onConfirmed = { _, _ -> }) }
}
