package com.example.feature.checkout

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.domain.repository.PaymentLauncher
import com.example.core.i18n.LocalStrings
import com.example.core.model.Order
import com.example.ui.theme.LocalAmmanColors

/**
 * Screen 11: Pay-Now UPI Hand-off (FR-19, UJ-2).
 * Opens simulated UPI intent with exact integer-paise amount and returns to
 * "Payment pending shop confirmation". Strictly NO screenshot/proof upload!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpiHandoffScreen(
    order: Order,
    paymentLauncher: PaymentLauncher,
    onCompletedReturn: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onCompletedReturn() }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    val request = remember(order.id, order.total) {
        paymentLauncher.createRequest(order.id, order.total)
    }
    val apps = remember { paymentLauncher.availableUpiApps() }
    var selectedAppId by remember { mutableStateOf(apps.first().id) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = s.upiHandoffTitle, style = MaterialTheme.typography.titleLarge) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .testTag("upi_handoff_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Exact Amount Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ext.brandTint,
                border = BorderStroke(1.dp, ext.brandStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = s.upiExactAmountLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = request.exactAmount.formatRupees(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${s.upiMerchantLabel} (${request.merchantVpa})",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                    Text(
                        text = "${s.orderNumberPrefix}${request.orderId}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.mutedText
                    )
                }
            }

            // Explicit No-Screenshot Policy Banner (FR-17 to FR-20)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.savingsBg,
                modifier = Modifier.fillMaxWidth().testTag("upi_no_screenshot_banner")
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

            Text(text = s.upiChooseAppTitle, style = MaterialTheme.typography.titleMedium)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                apps.forEach { app ->
                    val selected = selectedAppId == app.id
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) ext.brandSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else ext.border
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedAppId = app.id }
                            .testTag("upi_app_${app.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color(app.accentHex)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = app.displayName.take(1),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = app.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f)
                            )
                            RadioButton(selected = selected, onClick = { selectedAppId = app.id })
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = onCompletedReturn,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 54.dp)
                    .testTag("upi_complete_return_btn")
            ) {
                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = s.upiSimulateCompleteBtn, fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = onBack,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
            ) {
                Text(text = s.upiCancelReturnBtn)
            }
        }
    }
}
