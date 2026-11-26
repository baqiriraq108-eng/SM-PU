package com.example.ui.screens.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PuckPreferences
import kotlin.math.roundToInt

@Composable
fun GestureEngineCard(
    prefs: PuckPreferences,
    isExpanded: Boolean = false,
    onToggleExpanded: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val doubleTapEnabled by prefs.doubleTapCtsEnabledState.collectAsState()
    val doubleTapLockEnabled by prefs.doubleTapLockEnabledState.collectAsState()
    val doubleTapSpeedMode by prefs.doubleTapSpeedModeState.collectAsState()
    val doubleTapCustomDelayMs by prefs.doubleTapCustomDelayMsState.collectAsState()
    val autoDelayMs = remember { prefs.getAutomaticDoubleTapDelayMs() }

    val ctsHoldMode by prefs.ctsHoldModeState.collectAsState()
    val ctsCustomHoldDurationMs by prefs.ctsCustomHoldDurationMsState.collectAsState()
    val autoHoldDurationMs = remember { prefs.getAutomaticCtsHoldDurationMs() }

    var smoothControl by remember { mutableStateOf(prefs.smoothControl) }
    var swapAxes by remember { mutableStateOf(prefs.swapAxes) }
    val currentDeadzoneDp by prefs.deadzoneDpState.collectAsState()
    var sensitivity by remember { mutableIntStateOf(prefs.sensitivity) }
    var vibration by remember { mutableIntStateOf(prefs.vibrationStrength) }

    val doubleTapStatusLabel = when {
        doubleTapEnabled -> "Double-Tap CTS"
        doubleTapLockEnabled -> "Double-Tap Lock"
        else -> "Double-Tap Off"
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_gesture_settings"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            CollapsibleSectionHeader(
                title = "Gesture Controls",
                subtitle = "$doubleTapStatusLabel • Sensitivity $sensitivity%",
                icon = Icons.Default.TouchApp,
                isExpanded = isExpanded,
                onToggle = onToggleExpanded,
                headerTestTag = "header_gesture_settings"
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(14.dp))

            // Double-Tap Actions Card (Circle to Search / Screen Lock)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("section_double_tap_cts")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Double-Tap Circle to Search",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                                .basicMarquee()
                        )
                        Switch(
                            checked = doubleTapEnabled,
                            onCheckedChange = { enabled ->
                                prefs.doubleTapCtsEnabled = enabled
                            },
                            modifier = Modifier.testTag("switch_double_tap_cts")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    // Double-Tap Lock Screen (Available only when Double-Tap Circle to Search is disabled)
                    val isLockSwitchEnabled = !doubleTapEnabled
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.double_tap_lock_title),
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isLockSwitchEnabled) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f)
                                },
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.basicMarquee()
                            )
                            Text(
                                text = if (isLockSwitchEnabled) {
                                    stringResource(R.string.double_tap_lock_active_hint)
                                } else {
                                    stringResource(R.string.double_tap_lock_blocked_hint)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                    alpha = if (isLockSwitchEnabled) 0.9f else 0.6f
                                ),
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                        Switch(
                            checked = !doubleTapEnabled && doubleTapLockEnabled,
                            onCheckedChange = { enabled ->
                                if (!doubleTapEnabled) {
                                    prefs.doubleTapLockEnabled = enabled
                                }
                            },
                            enabled = isLockSwitchEnabled,
                            modifier = Modifier.testTag("switch_double_tap_lock")
                        )
                    }

                    AnimatedVisibility(
                        visible = doubleTapEnabled || doubleTapLockEnabled,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(10.dp))

                            // 1. Double-Tap Speed Control (Title + Badge Only)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Double-Tap Speed",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    val badgeText = if (doubleTapSpeedMode == PuckPreferences.SPEED_MODE_MANUAL) {
                                        "$doubleTapCustomDelayMs ms"
                                    } else {
                                        "Auto • $autoDelayMs ms"
                                    }
                                    Text(
                                        text = badgeText,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .testTag("badge_double_tap_delay_ms"),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("segmented_double_tap_speed_mode")
                            ) {
                                val speedModes = listOf(
                                    Triple(PuckPreferences.SPEED_MODE_AUTO, "Automatic", "btn_double_tap_mode_auto"),
                                    Triple(PuckPreferences.SPEED_MODE_MANUAL, "Manual", "btn_double_tap_mode_manual")
                                )
                                speedModes.forEach { (modeKey, modeLabel, tag) ->
                                    val isSelected = doubleTapSpeedMode == modeKey
                                    Surface(
                                        onClick = {
                                            prefs.doubleTapSpeedMode = modeKey
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.surfaceContainer
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                            }
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(36.dp)
                                            .testTag(tag)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            Text(
                                                text = modeLabel,
                                                fontSize = 12.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.onPrimaryContainer
                                                } else {
                                                    MaterialTheme.colorScheme.onSurface
                                                },
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = doubleTapSpeedMode == PuckPreferences.SPEED_MODE_MANUAL,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Spacer(modifier = Modifier.height(6.dp))

                                    Slider(
                                        value = doubleTapCustomDelayMs.toFloat(),
                                        onValueChange = { newVal ->
                                            prefs.doubleTapCustomDelayMs = newVal.roundToInt()
                                        },
                                        valueRange = PuckPreferences.MIN_DOUBLE_TAP_MS.toFloat()..PuckPreferences.MAX_DOUBLE_TAP_MS.toFloat(),
                                        modifier = Modifier.testTag("slider_double_tap_delay_ms")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // 2. Bottom Bar Hold Duration Control (Always Visible, Title + Badge Only)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Bottom Bar Hold Duration",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            softWrap = false
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            val holdBadgeText = if (ctsHoldMode == PuckPreferences.SPEED_MODE_MANUAL) {
                                "$ctsCustomHoldDurationMs ms"
                            } else {
                                "Auto • $autoHoldDurationMs ms"
                            }
                            Text(
                                text = holdBadgeText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("badge_cts_hold_duration_ms"),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("segmented_cts_hold_mode")
                    ) {
                        val holdModes = listOf(
                            Triple(PuckPreferences.SPEED_MODE_AUTO, "Automatic", "btn_cts_hold_mode_auto"),
                            Triple(PuckPreferences.SPEED_MODE_MANUAL, "Manual", "btn_cts_hold_mode_manual")
                        )
                        holdModes.forEach { (modeKey, modeLabel, tag) ->
                            val isSelected = ctsHoldMode == modeKey
                            Surface(
                                onClick = {
                                    prefs.ctsHoldMode = modeKey
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .testTag(tag)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = modeLabel,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = ctsHoldMode == PuckPreferences.SPEED_MODE_MANUAL,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Spacer(modifier = Modifier.height(6.dp))

                            Slider(
                                value = ctsCustomHoldDurationMs.toFloat(),
                                onValueChange = { newVal ->
                                    prefs.ctsCustomHoldDurationMs = newVal.roundToInt()
                                },
                                valueRange = PuckPreferences.MIN_CTS_HOLD_MS.toFloat()..PuckPreferences.MAX_CTS_HOLD_MS.toFloat(),
                                modifier = Modifier.testTag("slider_cts_hold_duration_ms")
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2D Axis Mapping Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Swap Axes",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.basicMarquee()
                        )
                        Switch(
                            checked = swapAxes,
                            onCheckedChange = {
                                swapAxes = it
                                prefs.swapAxes = it
                            },
                            modifier = Modifier.testTag("switch_swap_axes")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "↔ Horizontal",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.basicMarquee()
                                )
                                Text(
                                    text = if (!swapAxes) "☀️ Bright" else "🔊 Volume",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.basicMarquee()
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "↕ Vertical",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.basicMarquee()
                                )
                                Text(
                                    text = if (!swapAxes) "🔊 Volume" else "☀️ Bright",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.basicMarquee()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Deadzone & Gesture Precision Section
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("section_deadzone_precision")
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.deadzone_title),
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                                .basicMarquee()
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            val badgeMeaning = when (currentDeadzoneDp) {
                                4 -> stringResource(R.string.deadzone_opt_4dp_meaning)
                                8 -> stringResource(R.string.deadzone_opt_8dp_meaning)
                                14 -> stringResource(R.string.deadzone_opt_14dp_meaning)
                                20 -> stringResource(R.string.deadzone_opt_20dp_meaning)
                                else -> stringResource(R.string.deadzone_opt_8dp_meaning)
                            }
                            Text(
                                text = "\u200E$currentDeadzoneDp dp • $badgeMeaning",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("badge_deadzone_dp"),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.deadzone_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("segmented_axis_lock_threshold")
                            .testTag("segmented_deadzone_dp")
                    ) {
                        data class DeadzoneOption(
                            val dp: Int,
                            val labelRes: Int,
                            val meaningRes: Int,
                            val descRes: Int,
                            val tag: String
                        )
                        val deadzoneOptions = listOf(
                            DeadzoneOption(4, R.string.deadzone_opt_4dp, R.string.deadzone_opt_4dp_meaning, R.string.deadzone_opt_4dp_desc, "btn_deadzone_4dp"),
                            DeadzoneOption(8, R.string.deadzone_opt_8dp, R.string.deadzone_opt_8dp_meaning, R.string.deadzone_opt_8dp_desc, "btn_deadzone_8dp"),
                            DeadzoneOption(14, R.string.deadzone_opt_14dp, R.string.deadzone_opt_14dp_meaning, R.string.deadzone_opt_14dp_desc, "btn_deadzone_14dp"),
                            DeadzoneOption(20, R.string.deadzone_opt_20dp, R.string.deadzone_opt_20dp_meaning, R.string.deadzone_opt_20dp_desc, "btn_deadzone_20dp")
                        )
                        deadzoneOptions.forEach { opt ->
                            val isSelected = currentDeadzoneDp == opt.dp
                            val cd = stringResource(opt.descRes)
                            Surface(
                                onClick = {
                                    prefs.deadzoneDp = opt.dp
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primaryContainer
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainer
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag(opt.tag)
                                    .semantics {
                                        selected = isSelected
                                        contentDescription = cd
                                    }
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 2.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "\u200E${opt.dp} dp",
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = stringResource(opt.meaningRes),
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 120 FPS Fluid Drag Switch
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "120 FPS Smooth Drag",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.basicMarquee()
                    )
                    Switch(
                        checked = smoothControl,
                        onCheckedChange = {
                            smoothControl = it
                            prefs.smoothControl = it
                        },
                        modifier = Modifier.testTag("switch_smooth_control")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Sliders
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Sensitivity", style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "$sensitivity%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Slider(
                    value = sensitivity.toFloat(),
                    onValueChange = {
                        sensitivity = it.roundToInt()
                        prefs.sensitivity = sensitivity
                    },
                    valueRange = 10f..100f,
                    modifier = Modifier.testTag("slider_sensitivity")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Haptics", style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                    Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                        Text(
                            text = "$vibration%",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Slider(
                    value = vibration.toFloat(),
                    onValueChange = {
                        vibration = it.roundToInt()
                        prefs.vibrationStrength = vibration
                    },
                    valueRange = 0f..100f,
                    modifier = Modifier.testTag("slider_haptics")
                )
            }
                }
            }
        }
    }
}
