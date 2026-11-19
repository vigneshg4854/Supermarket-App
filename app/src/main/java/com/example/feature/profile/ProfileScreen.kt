package com.example.feature.profile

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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.i18n.LocalStrings
import com.example.core.model.AppLanguage
import com.example.core.model.ShopSettings
import com.example.ui.AmmanUiState
import com.example.ui.components.CallShopCard
import com.example.ui.components.formatDeliveryInfoLine
import com.example.ui.theme.LocalAmmanColors

/**
 * Screen 15: Profile / Account & Settings (Language, Saved Addresses, Shop Contact & Policy,
 * Support, Experiment Controls, Delete Account per FR-5, Logout).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: AmmanUiState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onOpenAddresses: () -> Unit,
    onOpenShopInfoPolicy: () -> Unit,
    onOpenAgentConnect: () -> Unit,
    onOpenDemoControls: () -> Unit,
    onCallShop: () -> Unit,
    onDeleteAccount: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_screen")
    ) {
        TopAppBar(
            title = { Text(text = s.profileTitle, style = MaterialTheme.typography.titleLarge) },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .padding(bottom = 80.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Signed-in Customer Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(ext.brandTint),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Column {
                        Text(
                            text = state.session.customerName.ifBlank { s.signedInAs },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "+91 ${state.session.phoneNumber.ifBlank { "9840123456" }}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ext.mutedText
                        )
                    }
                }
            }

            // Live Language Switcher (FR-3)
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
                    Text(text = s.languageSettingTitle, style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LanguageTogglePill(
                            label = "தமிழ்",
                            selected = state.language == AppLanguage.TA,
                            onClick = { onSelectLanguage(AppLanguage.TA) },
                            modifier = Modifier.weight(1f).testTag("profile_lang_ta")
                        )
                        LanguageTogglePill(
                            label = "English",
                            selected = state.language == AppLanguage.EN,
                            onClick = { onSelectLanguage(AppLanguage.EN) },
                            modifier = Modifier.weight(1f).testTag("profile_lang_en")
                        )
                    }
                }
            }

            // Menu Rows
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Rounded.LocationOn,
                        title = s.savedAddressesSetting,
                        subtitle = "${state.addresses.size}/5",
                        onClick = onOpenAddresses,
                        testTag = "profile_addresses_row"
                    )
                    HorizontalDivider(color = ext.border)
                    ProfileMenuRow(
                        icon = Icons.Rounded.Storefront,
                        title = s.shopContactAndPolicy,
                        subtitle = state.shopSettings.phone,
                        onClick = onOpenShopInfoPolicy,
                        testTag = "profile_policy_row"
                    )
                    HorizontalDivider(color = ext.border)
                    ProfileMenuRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = s.agentAccessMenuTitle,
                        subtitle = if (state.agentSettings.agentOrderingEnabled) {
                            "${s.agentReadyBadge} • ${s.agentAccessMenuSub}"
                        } else {
                            "${s.agentPausedBadge} • ${s.agentAccessMenuSub}"
                        },
                        onClick = onOpenAgentConnect,
                        tint = MaterialTheme.colorScheme.primary,
                        testTag = "profile_agent_access_row"
                    )
                    HorizontalDivider(color = ext.border)
                    ProfileMenuRow(
                        icon = Icons.Rounded.Tune,
                        title = s.experimentControlsSetting,
                        subtitle = s.experimentControlsSub,
                        onClick = onOpenDemoControls,
                        tint = MaterialTheme.colorScheme.primary,
                        testTag = "profile_demo_lab_row"
                    )
                }
            }

            // Support Card
            CallShopCard(
                phone = state.shopSettings.phone,
                subtitle = s.supportHelpSetting,
                onCall = onCallShop
            )

            // Account Actions (Logout & Delete Account FR-5)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    ProfileMenuRow(
                        icon = Icons.Rounded.Logout,
                        title = s.logoutSetting,
                        subtitle = null,
                        onClick = onLogout,
                        testTag = "profile_logout_row"
                    )
                    HorizontalDivider(color = ext.border)
                    ProfileMenuRow(
                        icon = Icons.Rounded.DeleteForever,
                        title = s.deleteAccountSetting,
                        subtitle = null,
                        onClick = { showDeleteDialog = true },
                        tint = ext.errorPanelText,
                        testTag = "profile_delete_account_row"
                    )
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(s.deleteAccountDialogTitle) },
            text = { Text(s.deleteAccountDialogBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ext.errorPanelText)
                ) { Text(s.deleteAccountConfirmBtn) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text(s.cancelAction) }
            }
        )
    }
}

@Composable
private fun LanguageTogglePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalAmmanColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) ext.brandTint else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else ext.border
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    onClick: () -> Unit,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    testTag: String
) {
    val ext = LocalAmmanColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint)
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleSmall, color = tint)
            if (!subtitle.isNullOrBlank()) {
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = ext.mutedText)
            }
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = ext.subtleText)
    }
}

/**
 * Screen 15B: Shop Contact, Hours, Delivery Rules & Store Policies.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopInfoPolicyScreen(
    settings: ShopSettings,
    onCallShop: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val s = LocalStrings.current
    val ext = LocalAmmanColors.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = s.shopInfoTitle, style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = s.backAction)
                    }
                },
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
                .testTag("shop_info_policy_screen"),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CallShopCard(
                phone = settings.phone,
                subtitle = settings.displayName(s.language),
                onCall = onCallShop
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, ext.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InfoLine(
                        label = s.storeAddressLabel,
                        value = if (s.language == AppLanguage.TA) settings.areaTa else settings.areaEn
                    )
                    InfoLine(label = s.storeHoursLabel, value = "${settings.openFrom} – ${settings.openTo}")
                    InfoLine(label = s.deliveryAreaLabel, value = String.format("%.1f km", settings.deliveryRadiusKm))
                    InfoLine(label = s.deliveryChargesLabel, value = formatDeliveryInfoLine(settings))
                }
            }

            PolicyBlock(title = s.returnsPolicyTitle, body = s.returnsPolicyBody)
            PolicyBlock(title = s.weighedPolicyTitle, body = s.weighedPolicyBody)
            PolicyBlock(title = s.paymentPolicyTitle, body = s.paymentPolicyBody)
        }
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium, color = LocalAmmanColors.current.mutedText)
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun PolicyBlock(title: String, body: String) {
    val ext = LocalAmmanColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = body, style = MaterialTheme.typography.bodyMedium, color = ext.mutedText)
        }
    }
}
