package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.BelowMinimumRule
import com.example.core.model.ScreenSimulationMode
import com.example.ui.AmmanUiState
import com.example.ui.AppViewModel
import com.example.ui.theme.LocalAmmanColors

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DemoControlsSheet(
    state: AmmanUiState,
    viewModel: AppViewModel,
    onDismiss: () -> Unit
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("demo_controls_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = s.demoLabTitle, style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = s.demoLabSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.mutedText
                    )
                }
                TextButton(
                    onClick = { viewModel.resetAllExperimentDefaults() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text(text = s.demoResetAll)
                }
            }

            // 1. User Journeys (UJ-1 & UJ-2)
            Text(text = s.demoJourneysSection, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.launchJourneyLakshmiUj1() },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("demo_uj1_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(text = s.presetLakshmiTa)
                }
                OutlinedButton(
                    onClick = { viewModel.launchJourneyKarthikUj2() },
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("demo_uj2_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(text = s.presetKarthikNew)
                }
            }

            HorizontalDivider(color = ext.border)

            // 2. Screen & Network States
            Text(text = s.demoScreenStateSection, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScreenSimulationMode.entries.forEach { mode ->
                    FilterChip(
                        selected = state.simulationMode == mode,
                        onClick = { viewModel.setSimulationMode(mode) },
                        label = { Text(mode.name) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    )
                }
            }

            // System toggles
            DemoSwitchRow(
                label = "Shop Open (8 AM – 10 PM)",
                checked = state.shopSettings.isOpenNow,
                onCheckedChange = { open -> viewModel.updateShopSettings { it.copy(isOpenNow = open) } }
            )
            DemoSwitchRow(
                label = "Shop Paused Orders",
                checked = state.shopSettings.paused,
                onCheckedChange = { paused -> viewModel.updateShopSettings { it.copy(paused = paused) } }
            )
            DemoSwitchRow(
                label = "Maintenance Mode",
                checked = state.shopSettings.maintenanceMode,
                onCheckedChange = { m -> viewModel.updateShopSettings { it.copy(maintenanceMode = m) } }
            )
            DemoSwitchRow(
                label = "Blocked Phone Number",
                checked = state.session.isBlocked,
                onCheckedChange = { b -> viewModel.setCustomerBlocked(b) }
            )

            HorizontalDivider(color = ext.border)

            // 3. Shop Rules & Payments
            Text(text = s.demoShopRulesSection, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            DemoSwitchRow(
                label = "Pay-Now UPI Enabled",
                checked = state.shopSettings.payNowUpiEnabled,
                onCheckedChange = { enabled ->
                    viewModel.updateShopSettings { it.copy(payNowUpiEnabled = enabled) }
                }
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.shopSettings.belowMinimumRule == BelowMinimumRule.FREE_ALL,
                    onClick = {
                        viewModel.updateShopSettings {
                            it.copy(belowMinimumRule = BelowMinimumRule.FREE_ALL, freeDeliveryMinPaise = 0)
                        }
                    },
                    label = { Text("Min ₹0 (All Free)") }
                )
                FilterChip(
                    selected = state.shopSettings.belowMinimumRule == BelowMinimumRule.CHARGE_FEE,
                    onClick = {
                        viewModel.updateShopSettings {
                            it.copy(
                                belowMinimumRule = BelowMinimumRule.CHARGE_FEE,
                                freeDeliveryMinPaise = 30000,
                                deliveryFeePaise = 3000
                            )
                        }
                    },
                    label = { Text("Min ₹300 (+₹30 Fee)") }
                )
                FilterChip(
                    selected = state.shopSettings.belowMinimumRule == BelowMinimumRule.BLOCK,
                    onClick = {
                        viewModel.updateShopSettings {
                            it.copy(
                                belowMinimumRule = BelowMinimumRule.BLOCK,
                                freeDeliveryMinPaise = 30000
                            )
                        }
                    },
                    label = { Text("Min ₹300 (Block)") }
                )
            }

            HorizontalDivider(color = ext.border)

            // 4. Checkout & Order Edge Cases
            Text(text = s.demoEdgeTriggersSection, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.simulatePriceChangeInBasket() },
                    border = BorderStroke(1.dp, ext.warningStroke),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("+₹12 Price Change")
                }
                OutlinedButton(
                    onClick = { viewModel.simulateItemUnavailableInBasket() },
                    border = BorderStroke(1.dp, ext.errorPanelText),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Mark Item Unavailable")
                }
                OutlinedButton(
                    onClick = { viewModel.seedTwoOpenOrders() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Seed 2 Open Orders")
                }
                OutlinedButton(
                    onClick = { viewModel.triggerSubstitutionOnLatestOpenOrder() },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Trigger Substitution (5m)")
                }
            }
        }
    }
}

@Composable
private fun DemoSwitchRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
