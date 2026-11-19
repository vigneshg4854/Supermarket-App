package com.example.feature.agent

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.*
import com.example.ui.AmmanUiState
import com.example.ui.theme.LocalAmmanColors

/**
 * Elder-friendly bilingual screen for managing AI Assistant & Agent Access
 * (Android AppFunctions, Deep Links, Intent Bridge) and testing live agent tool calls.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgentConnectScreen(
    state: AmmanUiState,
    onUpdateSettings: ((AgentAccessSettings) -> AgentAccessSettings) -> Unit,
    onRunSimulation: (String) -> Unit,
    onOpenOrderDetail: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    val settings = state.agentSettings
    val isVerified = state.session.isSignedIn && !state.session.isBlocked
    val isAgentReady = isVerified && settings.agentOrderingEnabled

    var customPrompt by remember { mutableStateOf("") }
    var showRawJson by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = s.agentAccessTitle,
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("agent_connect_back_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = s.backAction
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("agent_connect_screen"),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Verified Customer & Master Toggle Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isAgentReady) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else ext.border
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(if (isAgentReady) ext.brandTint else ext.disabledBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isVerified) Icons.Rounded.VerifiedUser else Icons.Rounded.PersonOff,
                                    contentDescription = null,
                                    tint = if (isAgentReady) MaterialTheme.colorScheme.primary else ext.subtleText,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (isVerified) s.agentVerifiedAccountTitle else s.agentNotVerifiedTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (state.session.isSignedIn) {
                                    Text(
                                        text = "${state.session.customerName} • +91 ${state.session.phoneNumber}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ext.mutedText
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isAgentReady) ext.savingsBg else ext.warningBg
                        ) {
                            Text(
                                text = if (isAgentReady) s.agentReadyBadge else s.agentPausedBadge,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isAgentReady) ext.savingsText else ext.warningText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = ext.border)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                text = s.agentAllowOrdersLabel,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = s.agentAllowOrdersSub,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.mutedText
                            )
                        }
                        Switch(
                            checked = settings.agentOrderingEnabled,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(agentOrderingEnabled = enabled) }
                            },
                            enabled = isVerified,
                            modifier = Modifier.testTag("agent_ordering_toggle")
                        )
                    }
                }
            }

            // 2. Default Preferences & Safety Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = s.agentDefaultsSection,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Default Fulfillment
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.orderFulfillmentLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.mutedText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilterChip(
                                selected = settings.defaultFulfillmentType == FulfillmentType.DELIVERY,
                                onClick = {
                                    onUpdateSettings { it.copy(defaultFulfillmentType = FulfillmentType.DELIVERY) }
                                },
                                label = { Text(s.fulfillmentDeliveryTitle) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalShipping,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("agent_default_delivery_chip")
                            )
                            FilterChip(
                                selected = settings.defaultFulfillmentType == FulfillmentType.PICKUP,
                                onClick = {
                                    onUpdateSettings { it.copy(defaultFulfillmentType = FulfillmentType.PICKUP) }
                                },
                                label = { Text(s.fulfillmentPickupTitle) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Storefront,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("agent_default_pickup_chip")
                            )
                        }
                    }

                    // Default Payment
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.paymentMethodSection,
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.mutedText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilterChip(
                                selected = settings.defaultPaymentMethod == PaymentMethod.COD,
                                onClick = {
                                    onUpdateSettings { it.copy(defaultPaymentMethod = PaymentMethod.COD) }
                                },
                                label = { Text(s.paymentCodTitle, maxLines = 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("agent_default_cod_chip")
                            )
                            FilterChip(
                                selected = settings.defaultPaymentMethod == PaymentMethod.UPI_AT_DOOR,
                                onClick = {
                                    onUpdateSettings { it.copy(defaultPaymentMethod = PaymentMethod.UPI_AT_DOOR) }
                                },
                                label = { Text(s.paymentUpiDoorTitle, maxLines = 1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("agent_default_upi_chip")
                            )
                        }
                    }

                    // Per-Order Spend Cap
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.agentSpendCapLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.mutedText
                        )
                        val capOptions: List<Pair<Int?, String>> = listOf(
                            100_000 to Money(100_000).formatRupees(),
                            250_000 to Money(250_000).formatRupees(),
                            500_000 to Money(500_000).formatRupees(),
                            null to s.agentNoLimitLabel
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            capOptions.forEach { (paise, label) ->
                                FilterChip(
                                    selected = settings.maxAutoOrderPaise == paise,
                                    onClick = {
                                        onUpdateSettings { it.copy(maxAutoOrderPaise = paise) }
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("agent_cap_${paise ?: "unlimited"}")
                                )
                            }
                        }
                    }

                    // Extensible Confirmation Policy Hook Status
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ext.brandTint,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "${s.agentConfirmationHookLabel}: ${s.agentConfirmationAutoActive}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = s.agentConfirmationHookNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.mutedText
                                )
                            }
                        }
                    }
                }
            }

            // 3. Interactive "Try Mobile AI Assistant Live" Simulator Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = s.agentSimulatorSection,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = s.agentSimulatorSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )

                    // 4 One-Tap Elder-Friendly Bilingual Test Prompts
                    val quickPrompts = listOf(
                        "price" to s.agentPromptPriceCheck,
                        "quote" to s.agentPromptQuoteTotal,
                        "order" to s.agentPromptPlaceOrder,
                        "track" to s.agentPromptTrackOrder
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        quickPrompts.chunked(2).forEach { rowPrompts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowPrompts.forEach { (key, promptText) ->
                                    OutlinedButton(
                                        onClick = {
                                            customPrompt = promptText
                                            onRunSimulation(promptText)
                                        },
                                        enabled = !state.isRunningAgentSim,
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 52.dp)
                                            .testTag("agent_quick_prompt_$key")
                                    ) {
                                        Text(
                                            text = promptText,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 2
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Custom Prompt Input + Send Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = customPrompt,
                            onValueChange = { customPrompt = it },
                            placeholder = {
                                Text(
                                    text = s.agentSimulatorInputHint,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (customPrompt.isNotBlank() && !state.isRunningAgentSim) {
                                        onRunSimulation(customPrompt)
                                    }
                                }
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("agent_sim_input")
                        )
                        Button(
                            onClick = {
                                if (customPrompt.isNotBlank()) onRunSimulation(customPrompt)
                            },
                            enabled = customPrompt.isNotBlank() && !state.isRunningAgentSim,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                            modifier = Modifier
                                .defaultMinSize(minWidth = 64.dp, minHeight = 56.dp)
                                .testTag("agent_sim_send_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = s.agentSimulatorSendBtn,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(text = s.agentSimulatorSendBtn, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (state.isRunningAgentSim) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }

                    // Assistant Reply & Structured JSON Preview
                    state.lastAgentSimResult?.let { result ->
                        val replyText = if (s.language == AppLanguage.TA) result.replyTa else result.replyEn
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (result.success) ext.savingsBg.copy(alpha = 0.65f) else ext.errorPanelBg,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (result.success) ext.savingsText.copy(alpha = 0.35f) else ext.errorPanelText.copy(alpha = 0.4f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("agent_sim_result_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (result.success) Icons.Rounded.AutoAwesome else Icons.Rounded.ErrorOutline,
                                        contentDescription = null,
                                        tint = if (result.success) ext.savingsText else ext.errorPanelText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = result.toolName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (result.success) ext.savingsText else ext.errorPanelText
                                    )
                                }

                                Text(
                                    text = replyText,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                result.placedOrderId?.let { orderId ->
                                    Button(
                                        onClick = { onOpenOrderDetail(orderId) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("agent_view_placed_order_btn")
                                    ) {
                                        Icon(Icons.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = "${s.agentViewPlacedOrderBtn} (#$orderId)",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                TextButton(
                                    onClick = { showRawJson = !showRawJson },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("agent_toggle_json_btn")
                                ) {
                                    Icon(
                                        imageVector = if (showRawJson) Icons.Rounded.ExpandLess else Icons.Rounded.Code,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(text = if (showRawJson) s.agentHideJsonLabel else s.agentShowJsonLabel)
                                }

                                AnimatedVisibility(visible = showRawJson) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF161C24),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = result.jsonPayload,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = FontFamily.Monospace
                                            ),
                                            color = Color(0xFFE5F2FF),
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. How Mobile Agents Connect Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Hub,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = s.agentConnectedStandardsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = s.agentConnectedStandardsBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
            }

            // 5. Recent AI Agent Activity Log
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = s.agentActivityLogTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (state.agentActivityLog.isEmpty()) {
                        Text(
                            text = s.agentActivityEmpty,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.mutedText
                        )
                    } else {
                        state.agentActivityLog.take(8).forEachIndexed { idx, entry ->
                            val summary = if (s.language == AppLanguage.TA) entry.summaryTa else entry.summaryEn
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (entry.orderId != null) {
                                            Modifier.clickable { onOpenOrderDetail(entry.orderId) }
                                        } else Modifier
                                    )
                                    .padding(vertical = 6.dp, horizontal = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (entry.success) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = if (entry.success) ext.savingsText else ext.errorPanelText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = summary,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = "${entry.toolName} • ${entry.timestampLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.subtleText
                                    )
                                }
                                if (entry.orderId != null) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = s.orderTrackingTitle,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (idx < state.agentActivityLog.take(8).lastIndex) {
                                HorizontalDivider(color = ext.border)
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}
