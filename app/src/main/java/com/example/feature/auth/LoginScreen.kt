package com.example.feature.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.AppLanguage
import com.example.core.model.OtpVerificationResult
import com.example.core.model.ShopSettings
import com.example.ui.components.CallShopCard
import com.example.ui.theme.LocalAmmanColors
import kotlinx.coroutines.launch

/**
 * Screen 2: Phone (+91 only) + OTP Login, resend cooldown, max-attempts lockout,
 * blocked number error, and "Call the Shop" fallback (FR-1, FR-2).
 */
@Composable
fun LoginScreen(
    settings: ShopSettings,
    resendCooldownSeconds: Int,
    isAuthServiceAvailable: Boolean,
    onToggleLanguage: () -> Unit,
    onRequestOtp: suspend (String) -> Result<Unit>,
    onVerifyOtp: suspend (String, String) -> OtpVerificationResult,
    onCallShop: () -> Unit,
    onQuickLakshmiUj1: () -> Unit,
    onOpenDemoControls: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val scope = rememberCoroutineScope()

    var phone by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }
    var otpSent by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLockedOut by remember { mutableStateOf(false) }
    var isPhoneBlocked by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .testTag("login_screen"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top row: Shop brand + Language toggle + Test Lab
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = s.shopName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onToggleLanguage,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("login_lang_toggle")
                ) {
                    Text(if (s.language == AppLanguage.TA) "English" else "தமிழ்")
                }
                IconButton(
                    onClick = onOpenDemoControls,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = s.experimentControlsSetting,
                        tint = ext.mutedText
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = if (otpSent) s.enterOtpTitle else s.loginTitle,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = if (otpSent) "${s.otpSentToPrefix}$phone" else s.loginSubtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = ext.mutedText
        )

        if (!isAuthServiceAvailable) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.errorPanelBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = s.loginUnavailableHint,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ext.errorPanelText,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        if (isPhoneBlocked) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.errorPanelBg,
                modifier = Modifier.fillMaxWidth().testTag("login_blocked_panel")
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(text = s.blockedAccountTitle, style = MaterialTheme.typography.titleSmall, color = ext.errorPanelText)
                    Text(text = s.blockedAccountBody, style = MaterialTheme.typography.bodySmall, color = ext.errorPanelText)
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, ext.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (!otpSent) {
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { input ->
                            phone = input.filter { it.isDigit() }.take(10)
                            errorMessage = null
                            isPhoneBlocked = false
                        },
                        label = { Text(s.phoneNumberLabel) },
                        placeholder = { Text(s.phoneHint) },
                        prefix = {
                            Text(
                                text = "+91 ",
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth().testTag("phone_input")
                    )

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.errorPanelText
                        )
                    }

                    Button(
                        onClick = {
                            if (phone.length != 10) {
                                errorMessage = s.invalidPhoneError
                            } else {
                                scope.launch {
                                    isBusy = true
                                    val res = onRequestOtp(phone)
                                    isBusy = false
                                    if (res.isSuccess) {
                                        otpSent = true
                                        otp = ""
                                        errorMessage = null
                                        isLockedOut = false
                                    } else {
                                        errorMessage = s.loginUnavailableHint
                                    }
                                }
                            }
                        },
                        enabled = !isBusy && isAuthServiceAvailable,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("send_otp_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = s.sendOtp, style = MaterialTheme.typography.titleSmall)
                    }
                } else {
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { input ->
                            otp = input.filter { it.isDigit() }.take(6)
                            errorMessage = null
                        },
                        label = { Text(s.otpHint) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        modifier = Modifier.fillMaxWidth().testTag("otp_input")
                    )

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ext.brandSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = s.mockOtpTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(10.dp)
                        )
                    }

                    if (errorMessage != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ext.errorPanelBg,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.errorPanelText,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            scope.launch {
                                isBusy = true
                                val res = onVerifyOtp(phone, otp)
                                isBusy = false
                                when (res) {
                                    is OtpVerificationResult.Success -> Unit
                                    is OtpVerificationResult.InvalidOtp -> {
                                        errorMessage = String.format(s.invalidOtpError, res.remainingAttempts)
                                    }
                                    OtpVerificationResult.TooManyAttempts -> {
                                        isLockedOut = true
                                        errorMessage = s.tooManyAttemptsError
                                    }
                                    OtpVerificationResult.PhoneBlocked -> {
                                        isPhoneBlocked = true
                                        errorMessage = s.blockedAccountBody
                                    }
                                    OtpVerificationResult.ServiceUnavailable -> {
                                        errorMessage = s.loginUnavailableHint
                                    }
                                }
                            }
                        },
                        enabled = !isBusy && !isLockedOut && otp.length == 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                            .testTag("verify_otp_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(text = s.verifyAndContinue, style = MaterialTheme.typography.titleSmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                otpSent = false
                                errorMessage = null
                                isLockedOut = false
                            },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text(text = s.changeNumber)
                        }
                        TextButton(
                            onClick = {
                                scope.launch {
                                    onRequestOtp(phone)
                                    isLockedOut = false
                                    errorMessage = null
                                }
                            },
                            enabled = resendCooldownSeconds == 0,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("resend_otp_button")
                        ) {
                            Text(
                                text = if (resendCooldownSeconds > 0) {
                                    String.format(s.resendInSeconds, resendCooldownSeconds)
                                } else {
                                    s.resendOtp
                                }
                            )
                        }
                    }
                }
            }
        }

        // FR-2: Always show shop phone fallback if login is unavailable
        CallShopCard(
            phone = settings.phone,
            subtitle = s.loginUnavailableHint,
            onCall = onCallShop
        )

        // Convenience shortcut for reviewer to jump into UJ-1 Lakshmi directly
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = ext.warmPromoBg,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = s.demoLoginPresetsTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = ext.warmPromoText
                )
                OutlinedButton(
                    onClick = onQuickLakshmiUj1,
                    border = BorderStroke(1.dp, ext.warmPromoAccent),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(text = s.presetLakshmiTa, color = ext.warmPromoText)
                }
            }
        }
    }
}
