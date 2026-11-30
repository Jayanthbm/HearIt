package com.jayanth.hearit.devices

import android.Manifest
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BluetoothConnected
import androidx.compose.material.icons.rounded.Cable
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.GetApp
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.jayanth.hearit.wear.WearCompanionState
import com.jayanth.hearit.wear.WearDataLayerSync
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.jayanth.hearit.R
import com.jayanth.hearit.core.common.model.AudioOutputKind

/**
 * Entry point of the Devices feature (master prompt §6, phase P14).
 *
 * Re-reads connected outputs whenever the screen resumes.
 */
@Composable
fun DevicesRoute(viewModel: DevicesViewModel, modifier: Modifier = Modifier) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val lifecycleOwner = context as? LifecycleOwner

    DisposableEffect(lifecycleOwner, context) {
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: android.content.Context?, intent: android.content.Intent?) {
                viewModel.onRefresh()
            }
        }
        val filter = android.content.IntentFilter().apply {
            addAction(android.bluetooth.BluetoothDevice.ACTION_ACL_CONNECTED)
            addAction(android.bluetooth.BluetoothDevice.ACTION_ACL_DISCONNECTED)
            addAction(android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY)
            addAction(android.media.AudioManager.ACTION_HEADSET_PLUG)
        }
        context.registerReceiver(receiver, filter)

        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) viewModel.onRefresh()
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)

        onDispose {
            try {
                context.unregisterReceiver(receiver)
            } catch (_: Exception) {}
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }

    DevicesScreen(
        state = state,
        onRefresh = viewModel::onRefresh,
        onCategoryAllowed = viewModel::onCategoryAllowed,
        onDeviceAllowed = viewModel::onDeviceAllowed,
        onForgetDevice = viewModel::onForgetDevice,
        onToggleAmbientNoiseBoost = viewModel::onToggleAmbientNoiseBoost,
        onAmbientNoiseThresholdChanged = viewModel::onAmbientNoiseThresholdChanged,
        onAmbientNoiseBoostPercentChanged = viewModel::onAmbientNoiseBoostPercentChanged,
        onRefreshMicPermission = viewModel::refreshRecordAudioPermission,
        onDeviceMultipointCapable = viewModel::onToggleDeviceMultipointCapable,
        onDeviceCheckinChanged = viewModel::onToggleDeviceCheckin,
        onDeviceCheckinOptionChanged = viewModel::onToggleDeviceCheckinOption,
        onWiredCheckinChanged = viewModel::onToggleWiredCheckin,
        onCheckinHoursChanged = viewModel::onCheckinHoursChanged,
        onCheckinIntervalChanged = viewModel::onCheckinIntervalChanged,
        onTestCheckin = viewModel::onTestCheckin,
        modifier = modifier,
    )
}

/**
 * Modern Material 3 Expressive Devices Screen.
 */
@Composable
fun DevicesScreen(
    state: DevicesUiState,
    onRefresh: () -> Unit,
    onCategoryAllowed: (AudioOutputKind, Boolean) -> Unit,
    onDeviceAllowed: (String, Boolean) -> Unit,
    onForgetDevice: (String) -> Unit,
    onToggleAmbientNoiseBoost: (Boolean) -> Unit = {},
    onAmbientNoiseThresholdChanged: (Int) -> Unit = {},
    onAmbientNoiseBoostPercentChanged: (Int) -> Unit = {},
    onRefreshMicPermission: () -> Unit = {},
    onDeviceMultipointCapable: (String, Boolean) -> Unit = { _, _ -> },
    onDeviceCheckinChanged: (String, Boolean) -> Unit = { _, _ -> },
    onDeviceCheckinOptionChanged: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onWiredCheckinChanged: (Boolean) -> Unit = {},
    onCheckinHoursChanged: (Int, Int) -> Unit = { _, _ -> },
    onCheckinIntervalChanged: (Int) -> Unit = {},
    onTestCheckin: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.unavailable) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.error),
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.devices_unavailable),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }

        // Section: Allowed Output Types
        SectionHeader(
            icon = Icons.Rounded.Headphones,
            title = "Allowed Output Types",
            subtitle = "Which outputs may play announcements",
            trailing = {
                IconButton(onClick = onRefresh, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.devices_refresh),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            },
        )

        OutputCategoryCard(
            icon = Icons.Rounded.Headphones,
            title = stringResource(R.string.devices_allow_bluetooth),
            subtitle = "Wireless Bluetooth headsets & earbuds",
            checked = state.audioOutput.allowBluetooth,
            onCheckedChange = { onCategoryAllowed(AudioOutputKind.BLUETOOTH, it) },
        )

        OutputCategoryCard(
            icon = Icons.Rounded.Cable,
            title = stringResource(R.string.devices_allow_wired),
            subtitle = "3.5mm headphone jack or USB-C earphones",
            checked = state.audioOutput.allowWired,
            onCheckedChange = { onCategoryAllowed(AudioOutputKind.WIRED, it) },
        )

        OutputCategoryCard(
            icon = Icons.AutoMirrored.Rounded.VolumeUp,
            title = stringResource(R.string.devices_allow_speaker),
            subtitle = "Built-in loudspeaker and earpiece",
            checked = state.audioOutput.allowPhoneSpeaker,
            onCheckedChange = { onCategoryAllowed(AudioOutputKind.PHONE_SPEAKER, it) },
        )

        OutputCategoryCard(
            icon = Icons.Rounded.DevicesOther,
            title = stringResource(R.string.devices_allow_unidentified),
            subtitle = "Fallback for unclassified or OEM audio accessories",
            checked = state.audioOutput.allowUnidentifiedOutput,
            onCheckedChange = { onCategoryAllowed(AudioOutputKind.OTHER, it) },
        )

        if (state.noBluetoothDeviceAllowed) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f),
            ) {
                Text(
                    text = stringResource(R.string.devices_no_bt_allowed),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        // Section: Wear OS Smartwatch Companion
        WearOsCompanionCard()

        // Section: Spoken Check-in (Wired & Active Hours)
        SpokenCheckinCard(
            wiredEnabled = state.isWiredCheckinEnabled,
            wiredAllowed = state.audioOutput.allowWired,
            startHour = state.checkinStartHour,
            endHour = state.checkinEndHour,
            intervalMinutes = state.checkinIntervalMinutes,
            testResult = state.checkinTestResult,
            onWiredChanged = onWiredCheckinChanged,
            onHoursChanged = onCheckinHoursChanged,
            onIntervalChanged = onCheckinIntervalChanged,
            onTestWired = { onTestCheckin(false) },
        )

        // Section: Connected Now
        SectionHeader(
            icon = Icons.Rounded.GraphicEq,
            title = "Connected Now",
            subtitle = "Outputs the phone can route audio to",
        )

        when {
            !state.loaded -> {
                Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(modifier = Modifier.size(28.dp))
                }
            }

            state.connected.isEmpty() -> {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Surface(
                            modifier = Modifier.size(48.dp),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHighest,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Headphones,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No Headphones Connected",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.devices_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                        )
                    }
                }
            }

            else -> {
                state.connected.forEach { row ->
                    ConnectedDeviceCard(
                        row = row,
                        bluetoothEnabled = state.audioOutput.allowBluetooth,
                        onAllowedChanged = { allowed ->
                            if (row.isBluetooth) {
                                onDeviceAllowed(row.id, allowed)
                            } else {
                                onCategoryAllowed(AudioOutputKind.WIRED, allowed)
                            }
                        },
                        onMultipointBusyChanged = { capable ->
                            onDeviceMultipointCapable(row.id, capable)
                        },
                        onCheckinChanged = { enabled ->
                            onDeviceCheckinChanged(row.id, enabled)
                        },
                        onCheckinOptionChanged = { option, enabled ->
                            onDeviceCheckinOptionChanged(row.id, option, enabled)
                        },
                        onTestCheckin = { onTestCheckin(true) },
                        testResult = if (row.isBluetooth) state.checkinTestResult else null,
                    )
                }
            }
        }

        // The built-in speaker is always present, so it is shown separately from the probe.
        ThisDeviceOutputCard(
            allowed = state.audioOutput.allowPhoneSpeaker,
            onAllowedChanged = { onCategoryAllowed(AudioOutputKind.PHONE_SPEAKER, it) },
        )

        // Section: Ambient Auto Volume (room loudness check before speaking)
        AmbientAutoVolumeCard(
            enabled = state.isAmbientNoiseBoostEnabled,
            thresholdDb = state.ambientNoiseThresholdDb,
            boostPercent = state.ambientNoiseBoostPercent,
            hasPermission = state.hasRecordAudioPermission,
            onToggle = onToggleAmbientNoiseBoost,
            onThresholdChanged = onAmbientNoiseThresholdChanged,
            onBoostChanged = onAmbientNoiseBoostPercentChanged,
            onPermissionResult = onRefreshMicPermission,
        )

        // Section: Previously Connected
        SectionHeader(
            icon = Icons.Rounded.History,
            title = "Previously Connected",
            subtitle = "Seen before, not connected right now",
        )

        if (state.remembered.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Bluetooth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "No Previously Connected Devices",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.devices_remembered_empty),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                    )
                }
            }
        } else {
            state.remembered.forEach { row ->
                PreviouslyConnectedDeviceCard(
                    row = row,
                    bluetoothEnabled = state.audioOutput.allowBluetooth,
                    onAllowedChanged = { allowed ->
                        if (row.isBluetooth) {
                            onDeviceAllowed(row.id, allowed)
                        } else {
                            onCategoryAllowed(AudioOutputKind.WIRED, allowed)
                        }
                    },
                    onRemove = { onForgetDevice(row.id) },
                )
            }
        }

        Text(
            text = "Android routes audio to the active output. Hear It decides whether to speak.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun OutputCategoryCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (checked) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surfaceContainer,
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (checked) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (checked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

private fun getAudioDeviceIcon(label: String, isBluetooth: Boolean): ImageVector {
    if (!isBluetooth) return Icons.Rounded.Cable
    val lower = label.lowercase()
    return when {
        lower.contains("speaker") || lower.contains("soundbar") || lower.contains("audio") || lower.contains("echo") || lower.contains("nest") -> Icons.AutoMirrored.Rounded.VolumeUp
        else -> Icons.Rounded.Headphones
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier.size(28.dp),
            shape = RoundedCornerShape(9.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        trailing?.invoke()
    }
}

@Composable
private fun ConnectedDeviceCard(
    row: DeviceRow,
    bluetoothEnabled: Boolean,
    onAllowedChanged: (Boolean) -> Unit,
    onMultipointBusyChanged: (Boolean) -> Unit = {},
    onCheckinChanged: (Boolean) -> Unit = {},
    onCheckinOptionChanged: (String, Boolean) -> Unit = { _, _ -> },
    onTestCheckin: () -> Unit = {},
    testResult: String? = null,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = getAudioDeviceIcon(row.label, row.isBluetooth),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        lineHeight = 18.sp,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Active",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                val statusSubtitle = when {
                    row.isBluetooth && !bluetoothEnabled -> "Disabled because Bluetooth category is off"
                    row.allowed -> "Allowed for announcements"
                    else -> "Muted for announcements"
                }
                Text(
                    text = statusSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (row.isBluetooth && row.canToggle) {
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = {
                        try {
                            android.media.ToneGenerator(android.media.AudioManager.STREAM_MUSIC, 70)
                                .startTone(android.media.ToneGenerator.TONE_PROP_BEEP2, 250)
                        } catch (_: Throwable) {}
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Test Audio on this device",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            if (row.canToggle || !row.isBluetooth) {
                Spacer(modifier = Modifier.width(4.dp))
                Switch(
                    checked = row.allowed,
                    enabled = if (row.isBluetooth) bluetoothEnabled else true,
                    onCheckedChange = onAllowedChanged,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
        if (row.isBluetooth && row.canToggle) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Multipoint earphone",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = "Show Pause/Resume controls when connected",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = row.isMultipointCapable,
                    enabled = bluetoothEnabled,
                    onCheckedChange = onMultipointBusyChanged,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onTertiary,
                        checkedTrackColor = MaterialTheme.colorScheme.tertiary,
                    ),
                )
            }
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Spoken check-in",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = "Periodic time, battery & summary",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                    )
                }
                TextButton(onClick = onTestCheckin) {
                    Text("Test", maxLines = 1, softWrap = false)
                }
                Switch(
                    checked = row.isCheckinEnabled,
                    enabled = bluetoothEnabled,
                    onCheckedChange = onCheckinChanged,
                )
            }
            if (row.isCheckinEnabled) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = row.checkinTime,
                        onClick = { onCheckinOptionChanged("time", !row.checkinTime) },
                        label = { Text("Time", maxLines = 1, softWrap = false) },
                    )
                    FilterChip(
                        selected = row.checkinPhoneBattery,
                        onClick = { onCheckinOptionChanged("phone", !row.checkinPhoneBattery) },
                        label = { Text("Phone", maxLines = 1, softWrap = false) },
                    )
                    FilterChip(
                        selected = row.checkinHeadsetBattery,
                        onClick = { onCheckinOptionChanged("headset", !row.checkinHeadsetBattery) },
                        label = { Text("Headset", maxLines = 1, softWrap = false) },
                    )
                    FilterChip(
                        selected = row.checkinSummary,
                        onClick = { onCheckinOptionChanged("summary", !row.checkinSummary) },
                        label = { Text("Summary", maxLines = 1, softWrap = false) },
                    )
                }
            }
            if (testResult != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                ) {
                    Text(
                        text = testResult,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThisDeviceOutputCard(
    allowed: Boolean,
    onAllowedChanged: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = RoundedCornerShape(12.dp),
                color = if (allowed) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                },
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = if (allowed) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Speaker",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (allowed) "Allowed for announcements" else "Muted for announcements",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(4.dp))
            Switch(
                checked = allowed,
                onCheckedChange = onAllowedChanged,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
    }
}

@Composable
private fun PreviouslyConnectedDeviceCard(
    row: DeviceRow,
    bluetoothEnabled: Boolean,
    onAllowedChanged: (Boolean) -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (row.allowed) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = getAudioDeviceIcon(row.label, row.isBluetooth),
                            contentDescription = null,
                            tint = if (row.allowed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        lineHeight = 18.sp,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val rememberedSubtitle = when {
                        row.isBluetooth && !bluetoothEnabled -> "Disabled because Bluetooth category is off"
                        row.allowed -> "Allowed for announcements"
                        else -> "Muted for announcements"
                    }
                    Text(
                        text = rememberedSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (row.canToggle || !row.isBluetooth) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Switch(
                        checked = row.allowed,
                        enabled = if (row.isBluetooth) bluetoothEnabled else true,
                        onCheckedChange = onAllowedChanged,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(top = 10.dp, bottom = 6.dp),
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Not connected",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                )

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Remove ${row.label}",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun WearOsCompanionCard(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val sessionStore = remember(context) { com.jayanth.hearit.service.SessionStore(context) }
    var companionState by remember {
        mutableStateOf(
            WearCompanionState(
                watchFilterApps = sessionStore.watchFilterApps,
                isForwardingEnabled = sessionStore.isWatchForwardingEnabled,
                isHapticsEnabled = sessionStore.isWatchHapticsEnabled,
            ),
        )
    }
    var isSyncing by remember { mutableStateOf(false) }
    var syncMessage by remember { mutableStateOf<String?>(null) }
    var isSuccess by remember { mutableStateOf(true) }
    var showWatchAppsPicker by remember { mutableStateOf(false) }

    val refreshStatus: () -> Unit = {
        WearDataLayerSync.checkCompanionStatus(context) { state ->
            companionState = state
        }
    }

    val triggerConfigSync: () -> Unit = {
        isSyncing = true
        syncMessage = null
        WearDataLayerSync.syncAllNow(context) { success, msg ->
            isSyncing = false
            isSuccess = success
            syncMessage = msg
            refreshStatus()
        }
    }

    LaunchedEffect(Unit) {
        refreshStatus()
    }

    val statusColor = when {
        !companionState.isConnected -> MaterialTheme.colorScheme.onSurfaceVariant
        !companionState.watchAppInstalled -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }
    val statusLabel = when {
        !companionState.isConnected -> "No watch connected"
        !companionState.watchAppInstalled -> "Watch app not installed"
        else -> "Connected"
    }

    val openWatchAppStore: () -> Unit = {
        val packageName = "com.jayanth.hearit"
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val browser = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$packageName"),
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(market) }
            .onFailure { runCatching { context.startActivity(browser) } }
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (companionState.isConnected && companionState.watchAppInstalled) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Wear Companion",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                IconButton(
                    onClick = refreshStatus,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Check watch connection",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(statusColor),
                )
                Spacer(modifier = Modifier.width(7.dp))
                Text(
                    text = statusLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = if (companionState.isConnected) statusColor else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }

            if (!companionState.watchAppInstalled) {
                FilledTonalButton(
                    onClick = openWatchAppStore,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Icon(Icons.Rounded.GetApp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Install Wear OS App")
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                thickness = 0.5.dp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Last synced",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (companionState.lastSyncTimestamp > 0L) {
                            val diff = System.currentTimeMillis() - companionState.lastSyncTimestamp
                            when {
                                diff < 60_000 -> "Just now"
                                diff < 3600_000 -> "${diff / 60_000}m ago"
                                else -> "${diff / 3600_000}h ago"
                            }
                        } else {
                            "Never"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Apps selected",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${companionState.watchFilterApps.size} / ${com.jayanth.hearit.wear.WearConfigHelper.MAX_WATCH_APPS}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                thickness = 0.5.dp,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "Notification Forwarding",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Mirror up to 4 apps to the watch, independent of phone speech",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = companionState.isForwardingEnabled,
                    enabled = companionState.watchAppInstalled,
                    onCheckedChange = { checked ->
                        sessionStore.isWatchForwardingEnabled = checked
                        companionState = companionState.copy(isForwardingEnabled = checked)
                        triggerConfigSync()
                    },
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "Haptic pulse",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Vibrate the watch when a mirrored alert arrives",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = companionState.isHapticsEnabled,
                    enabled = companionState.watchAppInstalled && companionState.isForwardingEnabled,
                    onCheckedChange = { checked ->
                        sessionStore.isWatchHapticsEnabled = checked
                        companionState = companionState.copy(isHapticsEnabled = checked)
                        triggerConfigSync()
                    },
                )
            }

            OutlinedButton(
                onClick = { showWatchAppsPicker = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Configure", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            FilledTonalButton(
                onClick = triggerConfigSync,
                enabled = companionState.watchAppInstalled && !isSyncing,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            ) {
                if (isSyncing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Syncing…")
                } else {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sync Config and Icons")
                }
            }

            if (syncMessage != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isSuccess) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                    else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = syncMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isSuccess) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }

    if (showWatchAppsPicker) {
        WearWatchAppsPickerDialog(
            initialSelected = companionState.watchFilterApps,
            watchAppInstalled = companionState.watchAppInstalled,
            onSave = { picked ->
                sessionStore.watchFilterApps = picked
                companionState = companionState.copy(watchFilterApps = picked)
                showWatchAppsPicker = false
                if (companionState.watchAppInstalled) triggerConfigSync()
            },
            onDismiss = { showWatchAppsPicker = false },
        )
    }
}

/**
 * Ambient Auto Volume: measures how loud the room is before speaking and adds gain when it is
 * noisy. Moved here from Voice & Speech because it is an output-volume behaviour.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AmbientAutoVolumeCard(
    enabled: Boolean,
    thresholdDb: Int,
    boostPercent: Int,
    hasPermission: Boolean,
    onToggle: (Boolean) -> Unit,
    onThresholdChanged: (Int) -> Unit,
    onBoostChanged: (Int) -> Unit,
    onPermissionResult: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        onPermissionResult()
        if (granted) onToggle(true)
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = if (enabled) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = if (enabled) {
                                MaterialTheme.colorScheme.tertiary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Ambient Volume",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Adds gain when the room is loud",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))
                Switch(
                    checked = enabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable && !hasPermission) {
                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        } else {
                            onToggle(wantEnable)
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }

            if (enabled) {
                Spacer(modifier = Modifier.height(10.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(65, 70, 75).forEach { db ->
                        FilterChip(
                            selected = thresholdDb == db,
                            onClick = { onThresholdChanged(db) },
                            label = { Text(">$db dB", maxLines = 1, softWrap = false) },
                        )
                    }
                    listOf(15, 20, 30).forEach { boost ->
                        FilterChip(
                            selected = boostPercent == boost,
                            onClick = { onBoostChanged(boost) },
                            label = { Text("+$boost%", maxLines = 1, softWrap = false) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpokenCheckinCard(
    wiredEnabled: Boolean,
    wiredAllowed: Boolean,
    startHour: Int,
    endHour: Int,
    intervalMinutes: Int,
    testResult: String?,
    onWiredChanged: (Boolean) -> Unit,
    onHoursChanged: (Int, Int) -> Unit,
    onIntervalChanged: (Int) -> Unit,
    onTestWired: () -> Unit,
) {
    var showCustomHoursDialog by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (wiredAllowed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Spoken Check-in (Wired)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "Announce check-ins on wired earphones",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            maxLines = 2,
                        )
                    }
                    Switch(
                        checked = wiredEnabled,
                        onCheckedChange = onWiredChanged,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Interval",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(15 to "15m", 30 to "30m", 60 to "1h", 120 to "2h").forEach { (mins, label) ->
                    FilterChip(
                        selected = intervalMinutes == mins,
                        onClick = { onIntervalChanged(mins) },
                        label = { Text(label, maxLines = 1, softWrap = false) },
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Active Hours",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                TextButton(onClick = onTestWired) {
                    Text("Test", maxLines = 1, softWrap = false)
                }
            }

            val presets = listOf(
                Triple(8, 21, "8 AM–9 PM"),
                Triple(9, 18, "9 AM–6 PM"),
                Triple(7, 22, "7 AM–10 PM"),
                Triple(0, 24, "All Day"),
            )
            val isPreset = presets.any { it.first == startHour && it.second == endHour }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { (s, e, label) ->
                    FilterChip(
                        selected = startHour == s && endHour == e,
                        onClick = { onHoursChanged(s, e) },
                        label = { Text(label, maxLines = 1, softWrap = false) },
                    )
                }
                FilterChip(
                    selected = !isPreset,
                    onClick = { showCustomHoursDialog = true },
                    label = {
                        Text(
                            text = if (!isPreset) "${formatHour(startHour)}–${formatHour(endHour)}" else "Custom",
                            maxLines = 1,
                            softWrap = false,
                        )
                    },
                )
            }

            if (testResult != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                ) {
                    Text(
                        text = testResult,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }
    }

    if (showCustomHoursDialog) {
        var draftStart by remember(startHour) { mutableStateOf(startHour) }
        var draftEnd by remember(endHour) { mutableStateOf(endHour.coerceAtLeast(startHour + 1)) }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showCustomHoursDialog = false },
            title = { Text("Custom Active Hours") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("Start: ${formatHour(draftStart)}", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { if (draftStart > 0) draftStart-- }) { Text("-") }
                            OutlinedButton(onClick = { if (draftStart < draftEnd - 1) draftStart++ }) { Text("+") }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text("End: ${formatHour(draftEnd)}", style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { if (draftEnd > draftStart + 1) draftEnd-- }) { Text("-") }
                            OutlinedButton(onClick = { if (draftEnd < 24) draftEnd++ }) { Text("+") }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onHoursChanged(draftStart, draftEnd)
                        showCustomHoursDialog = false
                    },
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomHoursDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

private fun formatHour(hour: Int): String = when {
    hour == 0 || hour == 24 -> "12 AM"
    hour < 12 -> "$hour AM"
    hour == 12 -> "12 PM"
    else -> "${hour - 12} PM"
}
