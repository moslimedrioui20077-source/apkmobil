package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatteryStd
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SignalCellularAlt
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BatterySnapshot
import com.example.data.ChargeSource
import com.example.data.DeviceHardwareSpecs
import com.example.data.HapticPattern
import com.example.data.NetworkState
import com.example.data.StorageSnapshot
import com.example.ui.strings.LocalizedStrings
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import com.example.ui.theme.StatusWarning
import com.example.ui.viewmodel.MainTab
import com.example.ui.viewmodel.ToolsSubTab
import java.util.Locale

@Composable
fun DeviceDashboardScreen(
    strings: LocalizedStrings,
    battery: BatterySnapshot,
    storage: StorageSnapshot,
    network: NetworkState,
    specs: DeviceHardwareSpecs,
    isTorchOn: Boolean,
    isHardwareLabOpen: Boolean,
    isScreenTestActive: Boolean,
    onToggleTorch: () -> Unit,
    onRefreshStorage: () -> Unit,
    onOpenHardwareLab: (Boolean) -> Unit,
    onSetScreenTestActive: (Boolean) -> Unit,
    onTestHaptic: (HapticPattern) -> Unit,
    onNavigateTab: (MainTab) -> Unit,
    onNavigateTool: (ToolsSubTab) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isScreenTestActive) {
        BackHandler { onSetScreenTestActive(false) }
        FullscreenPixelTestOverlay(
            hint = strings.screenTestTapHint,
            closeLabel = strings.close,
            onClose = { onSetScreenTestActive(false) }
        )
        return
    }

    if (isHardwareLabOpen) {
        BackHandler { onOpenHardwareLab(false) }
        HardwareLabScreen(
            strings = strings,
            onBack = { onOpenHardwareLab(false) },
            onLaunchScreenTest = { onSetScreenTestActive(true) },
            onTestHaptic = onTestHaptic,
            modifier = modifier
        )
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            HeroBannerCard(
                strings = strings,
                specs = specs,
                network = network
            )
        }

        item {
            BatteryTelemetryCard(
                strings = strings,
                battery = battery
            )
        }

        item {
            StorageCard(
                strings = strings,
                storage = storage,
                onRefresh = onRefreshStorage
            )
        }

        item {
            QuickHardwareActionsCard(
                strings = strings,
                hasFlashlight = specs.hasFlashlight,
                isTorchOn = isTorchOn,
                onToggleTorch = onToggleTorch,
                onOpenHardwareLab = { onOpenHardwareLab(true) }
            )
        }

        item {
            QuickShortcutsSection(
                strings = strings,
                onNavigateFocus = { onNavigateTab(MainTab.FOCUS) },
                onNavigateCalc = { onNavigateTool(ToolsSubTab.CALCULATOR) },
                onNavigateConverter = { onNavigateTool(ToolsSubTab.CONVERTER) }
            )
        }

        item {
            DeviceSpecsCard(
                strings = strings,
                specs = specs
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun HeroBannerCard(
    strings: LocalizedStrings,
    specs: DeviceHardwareSpecs,
    network: NetworkState
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_banner),
                contentDescription = strings.heroHeadline,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x55062C2B),
                                Color(0xCC062C2B)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFFF59E0B),
                        shape = RoundedCornerShape(50.dp)
                    ) {
                        Text(
                            text = strings.heroBadge,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF231400),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    NetworkStatusPill(strings = strings, network = network)
                }

                Column {
                    Text(
                        text = specs.brandModel,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFA7F3D0),
                        fontFamily = JetBrainsMonoFontFamily
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.heroHeadline,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkStatusPill(
    strings: LocalizedStrings,
    network: NetworkState
) {
    val (icon, label, tint) = when (network) {
        NetworkState.WIFI -> Triple(Icons.Rounded.Wifi, strings.networkWifi, StatusSuccess)
        NetworkState.CELLULAR -> Triple(Icons.Rounded.SignalCellularAlt, strings.networkCellular, StatusSuccess)
        NetworkState.OTHER -> Triple(Icons.Rounded.Wifi, strings.networkOther, StatusSuccess)
        NetworkState.OFFLINE -> Triple(Icons.Rounded.WifiOff, strings.networkOffline, StatusWarning)
    }

    Surface(
        color = Color(0xAA082625),
        shape = RoundedCornerShape(50.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White
            )
        }
    }
}

@Composable
private fun BatteryTelemetryCard(
    strings: LocalizedStrings,
    battery: BatterySnapshot
) {
    val animatedLevel by animateFloatAsState(
        targetValue = (battery.levelPercent / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "battery_sweep"
    )
    val gaugeColor = when {
        battery.isCharging -> StatusSuccess
        battery.levelPercent <= 20 -> StatusError
        battery.levelPercent <= 45 -> StatusWarning
        else -> MaterialTheme.colorScheme.primary
    }
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    val chargeText = when (battery.chargeSource) {
        ChargeSource.AC -> strings.chargingAc
        ChargeSource.USB -> strings.chargingUsb
        ChargeSource.WIRELESS -> strings.chargingWireless
        ChargeSource.FULL -> strings.batteryFull
        ChargeSource.NONE -> strings.discharging
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Box(
                modifier = Modifier.size(96.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = gaugeColor,
                        startAngle = -90f,
                        sweepAngle = 360f * animatedLevel,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (battery.isCharging) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = chargeText,
                            tint = gaugeColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "${battery.levelPercent}%",
                            style = MaterialTheme.typography.titleLarge,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (battery.isCharging) Icons.Rounded.BatteryChargingFull else Icons.Rounded.BatteryStd,
                        contentDescription = strings.batteryTitle,
                        tint = gaugeColor,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.batteryTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = chargeText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TelemetryMiniChip(
                        label = strings.batteryTemp,
                        value = String.format(Locale.US, "%.1f°C", battery.temperatureC)
                    )
                    TelemetryMiniChip(
                        label = strings.batteryVoltage,
                        value = String.format(Locale.US, "%.2fV", battery.voltageV)
                    )
                }

                Text(
                    text = if (battery.isHealthy) strings.batteryHealthGood else strings.batteryHealthFair,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (battery.isHealthy) StatusSuccess else StatusWarning
                )
            }
        }
    }
}

@Composable
private fun TelemetryMiniChip(
    label: String,
    value: String
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun StorageCard(
    strings: LocalizedStrings,
    storage: StorageSnapshot,
    onRefresh: () -> Unit
) {
    val animatedFraction by animateFloatAsState(
        targetValue = storage.usedFraction,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "storage_bar"
    )
    val usedGb = storage.usedBytes / (1024.0 * 1024.0 * 1024.0)
    val freeGb = storage.availableBytes / (1024.0 * 1024.0 * 1024.0)
    val totalGb = storage.totalBytes / (1024.0 * 1024.0 * 1024.0)

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = strings.storageTitle,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.storageTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("refresh_storage_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = strings.storageTitle,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            LinearProgressIndicator(
                progress = { animatedFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(RoundedCornerShape(5.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StorageStatColumn(strings.storageUsed, String.format(Locale.US, "%.1f GB", usedGb))
                StorageStatColumn(strings.storageFree, String.format(Locale.US, "%.1f GB", freeGb))
                StorageStatColumn(strings.storageTotal, String.format(Locale.US, "%.1f GB", totalGb))
            }
        }
    }
}

@Composable
private fun StorageStatColumn(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickHardwareActionsCard(
    strings: LocalizedStrings,
    hasFlashlight: Boolean,
    isTorchOn: Boolean,
    onToggleTorch: () -> Unit,
    onOpenHardwareLab: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = strings.quickActionsTitle,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FilledTonalButton(
                    onClick = onToggleTorch,
                    enabled = hasFlashlight,
                    colors = if (isTorchOn) {
                        ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    } else {
                        ButtonDefaults.filledTonalButtonColors()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("torch_toggle_button")
                ) {
                    Icon(
                        imageVector = if (isTorchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        contentDescription = strings.flashlightOff,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            !hasFlashlight -> strings.flashlightUnsupported
                            isTorchOn -> strings.flashlightOn
                            else -> strings.flashlightOff
                        },
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onOpenHardwareLab,
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("hardware_lab_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = strings.hardwareCheckTitle,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.hardwareCheckTitle,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickShortcutsSection(
    strings: LocalizedStrings,
    onNavigateFocus: () -> Unit,
    onNavigateCalc: () -> Unit,
    onNavigateConverter: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = strings.quickShortcutsTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShortcutTile(
                title = strings.navFocus,
                icon = Icons.Rounded.Timer,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onClick = onNavigateFocus,
                testTag = "shortcut_focus",
                modifier = Modifier.weight(1f)
            )
            ShortcutTile(
                title = strings.calculatorTab,
                icon = Icons.Rounded.Calculate,
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = onNavigateCalc,
                testTag = "shortcut_calculator",
                modifier = Modifier.weight(1f)
            )
            ShortcutTile(
                title = strings.converterTab,
                icon = Icons.Rounded.SwapHoriz,
                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                onClick = onNavigateConverter,
                testTag = "shortcut_converter",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ShortcutTile(
    title: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        contentColor = contentColor,
        shape = MaterialTheme.shapes.medium,
        modifier = modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DeviceSpecsCard(
    strings: LocalizedStrings,
    specs: DeviceHardwareSpecs
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneAndroid,
                    contentDescription = strings.deviceSpecsTitle,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = strings.deviceSpecsTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            SpecRow(label = strings.specModel, value = specs.brandModel)
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SpecRow(label = strings.specOs, value = "${specs.androidVersion} (API ${specs.sdkInt})")
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SpecRow(label = strings.specScreen, value = "${specs.screenResolution} • ${specs.densityDpi} dpi")
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            SpecRow(label = strings.specCpu, value = specs.cpuAbi)
        }
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun HardwareLabScreen(
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onLaunchScreenTest: () -> Unit,
    onTestHaptic: (HapticPattern) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = strings.hardwareCheckTitle,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.hardwareCheckSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("close_hardware_lab")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.close
                    )
                }
            }
        }

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Smartphone,
                            contentDescription = strings.screenTestTitle,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = strings.screenTestTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = strings.screenTestDesc,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onLaunchScreenTest,
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("start_screen_test_button")
                    ) {
                        Text(strings.startScreenTest)
                    }
                }
            }
        }

        item {
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Vibration,
                            contentDescription = strings.hapticTestTitle,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = strings.hapticTestTitle,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onTestHaptic(HapticPattern.TAP) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("haptic_tap_button")
                        ) {
                            Text(strings.hapticTap, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onTestHaptic(HapticPattern.DOUBLE_PULSE) },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .testTag("haptic_pulse_button")
                        ) {
                            Text(strings.hapticPulse, maxLines = 1)
                        }
                    }
                    FilledTonalButton(
                        onClick = { onTestHaptic(HapticPattern.ALERT) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("haptic_alert_button")
                    ) {
                        Text(strings.hapticAlert)
                    }
                }
            }
        }
    }
}

@Composable
private fun FullscreenPixelTestOverlay(
    hint: String,
    closeLabel: String,
    onClose: () -> Unit
) {
    val testColors = remember {
        listOf(
            Color(0xFFEF4444),
            Color(0xFF10B981),
            Color(0xFF3B82F6),
            Color.White,
            Color.Black
        )
    }
    var index by remember { mutableIntStateOf(0) }
    val currentColor = testColors[index % testColors.size]
    val textColor = if (currentColor == Color.White) Color.Black else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(currentColor)
            .clickable { index = (index + 1) % testColors.size }
            .testTag("pixel_test_canvas")
    ) {
        Surface(
            color = Color.Black.copy(alpha = 0.45f),
            shape = RoundedCornerShape(50.dp),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(24.dp)
        ) {
            Text(
                text = hint,
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .background(Color.Black.copy(alpha = 0.35f), CircleShape)
                .minimumInteractiveComponentSize()
                .testTag("exit_pixel_test_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = closeLabel,
                tint = Color.White
            )
        }
    }
}
