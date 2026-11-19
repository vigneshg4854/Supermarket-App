package com.example.feature.checkout

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.domain.repository.PaymentLauncher
import com.example.core.i18n.LocalStrings
import com.example.core.model.Order
import com.example.ui.theme.LocalAmmanColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val UPI_QR_DURATION_SECONDS = 300 // 5:00 countdown timer

/**
 * Screen 11: Pay with UPI — Dynamic Scannable QR Code + Live Countdown Timer.
 * Automatically generates an ISO/IEC 18004 QR code encoding the NPCI UPI URI
 * with the exact order total and counts down from 05:00 with 1-tap regeneration,
 * UPI ID copy, direct UPI app launch intent, and zero screenshot upload requirement.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpiHandoffScreen(
    order: Order,
    paymentLauncher: PaymentLauncher,
    onCompletedReturn: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val request = remember(order.id, order.total) {
        paymentLauncher.createRequest(order.id, order.total)
    }
    val apps = remember { paymentLauncher.availableUpiApps() }

    var qrSessionNumber by remember { mutableIntStateOf(1) }
    var remainingSeconds by remember(qrSessionNumber) { mutableIntStateOf(UPI_QR_DURATION_SECONDS) }
    var copiedVpa by remember { mutableStateOf(false) }

    val upiUri = remember(request, qrSessionNumber) {
        UpiQrGenerator.buildUpiPaymentUri(
            merchantVpa = request.merchantVpa,
            merchantName = request.merchantName,
            amount = request.exactAmount,
            orderId = request.orderId,
            sessionNumber = qrSessionNumber
        )
    }

    LaunchedEffect(qrSessionNumber) {
        while (remainingSeconds > 0) {
            delay(1_000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
        }
    }

    LaunchedEffect(copiedVpa) {
        if (copiedVpa) {
            delay(2_200L)
            copiedVpa = false
        }
    }

    val isExpired = remainingSeconds == 0
    val isLowTime = remainingSeconds in 1..60
    val formattedTimer = remember(remainingSeconds) {
        val mins = remainingSeconds / 60
        val secs = remainingSeconds % 60
        "%02d:%02d".format(mins, secs)
    }
    val targetProgress = remainingSeconds.toFloat() / UPI_QR_DURATION_SECONDS.toFloat()
    val animatedProgress by animateFloatAsState(targetValue = targetProgress, label = "upi_qr_timer_progress")

    val timerTint = when {
        isExpired -> ext.errorPanelText
        isLowTime -> ext.warningText
        else -> MaterialTheme.colorScheme.primary
    }
    val timerBg = when {
        isExpired -> ext.errorPanelBg
        isLowTime -> ext.warningBg
        else -> ext.brandSoft
    }

    fun launchUpiApp() {
        if (isExpired) {
            qrSessionNumber++
            return
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri))
        try {
            context.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            coroutineScope.launch {
                snackbarHostState.showSnackbar(s.upiQrAppUnavailableMsg)
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = s.upiHandoffTitle,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("upi_back_btn")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                    }
                },
                actions = {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = timerBg,
                        border = BorderStroke(1.dp, timerTint.copy(alpha = 0.28f)),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .testTag("upi_timer_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (isExpired) Icons.Rounded.TimerOff else Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = timerTint,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = formattedTimer,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = timerTint
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 10.dp) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isExpired) {
                        Button(
                            onClick = { qrSessionNumber++ },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("upi_regenerate_qr_bottom_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(text = s.upiQrRegenerateBtn, fontWeight = FontWeight.Bold)
                        }
                        FilledTonalButton(
                            onClick = onCompletedReturn,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("upi_complete_return_btn")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(text = s.upiSimulateCompleteBtn, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Button(
                            onClick = onCompletedReturn,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 54.dp)
                                .testTag("upi_complete_return_btn")
                        ) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(text = s.upiSimulateCompleteBtn, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onBack,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("upi_cancel_return_btn")
                        ) {
                            Text(text = s.upiCancelReturnBtn)
                        }
                    }
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("upi_handoff_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main Dynamic UPI QR Card with Live Countdown
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Merchant + Order header
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = s.upiMerchantLabel,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${s.orderNumberPrefix}${request.orderId}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ext.mutedText
                        )
                    }

                    // Exact Amount Pill
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = ext.brandTint,
                        border = BorderStroke(1.dp, ext.brandStroke)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = s.upiExactAmountLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = request.exactAmount.formatRupees(),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Dynamic Scannable QR Frame + Expiry Overlay
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White,
                        border = BorderStroke(
                            width = 2.dp,
                            color = if (isExpired) ext.errorPanelText.copy(alpha = 0.45f) else ext.brandStroke
                        ),
                        modifier = Modifier
                            .size(232.dp)
                            .testTag("upi_qr_code")
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            UpiQrCodeCanvas(
                                data = upiUri,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(6.dp)
                                    .alpha(if (isExpired) 0.14f else 1f)
                            )

                            if (isExpired) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.White.copy(alpha = 0.78f))
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = ext.errorPanelBg,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.TimerOff,
                                                contentDescription = null,
                                                tint = ext.errorPanelText,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        text = s.upiQrExpiredTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ext.errorPanelText,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = s.upiQrExpiredBody,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.mutedText,
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    Button(
                                        onClick = { qrSessionNumber++ },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 44.dp)
                                            .testTag("upi_regenerate_qr_btn")
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(text = s.upiQrRegenerateBtn, style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }

                    // Live Countdown Bar + Remaining Time Label
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isExpired) Icons.Rounded.ErrorOutline else Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = timerTint,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = when {
                                        isExpired -> s.upiQrExpiredTitle
                                        isLowTime -> String.format(s.upiQrExpiringSoonFormat, formattedTimer)
                                        else -> String.format(s.upiQrExpiresInFormat, formattedTimer)
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = timerTint,
                                    modifier = Modifier.testTag("upi_timer_text")
                                )
                            }
                            if (!isExpired) {
                                TextButton(
                                    onClick = { qrSessionNumber++ },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 40.dp)
                                        .testTag("upi_refresh_qr_inline_btn")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(text = s.retryAction, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            color = timerTint,
                            trackColor = timerBg,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }

                    Text(
                        text = s.upiQrSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText,
                        textAlign = TextAlign.Center
                    )

                    HorizontalDivider(color = ext.border)

                    // Merchant VPA + 1-Tap Copy
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = request.merchantVpa,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = s.upiQrScanHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.subtleText
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(request.merchantVpa))
                                copiedVpa = true
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("upi_copy_vpa_btn")
                        ) {
                            Icon(
                                imageVector = if (copiedVpa) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (copiedVpa) s.upiQrCopiedMsg else s.upiQrCopyIdBtn,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Direct Launch UPI App on Same Device
            FilledTonalButton(
                onClick = { launchUpiApp() },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("upi_open_app_btn")
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = s.upiQrOpenAppBtn, fontWeight = FontWeight.SemiBold)
            }

            // Supported UPI Apps Strip
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = s.upiQrSupportedAppsLabel,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = ext.mutedText
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        apps.forEach { app ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 56.dp)
                                    .clickable { launchUpiApp() }
                                    .testTag("upi_app_${app.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(app.accentHex)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = app.displayName.take(1),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = app.displayName.substringBefore(" "),
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Explicit No-Screenshot Policy Banner (FR-17 to FR-20)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.savingsBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("upi_no_screenshot_banner")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = ext.savingsText)
                    Text(
                        text = s.upiNoScreenshotBanner,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.savingsText
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
