package com.example.ui.screens.components

import androidx.annotation.DrawableRes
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
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PuckPreferences

data class ShortcutMeta(
    val title: String,
    val subtitle: String,
    @DrawableRes val iconRes: Int,
    val color: Color
)

fun getShortcutMeta(key: String, badgeColor: Color): ShortcutMeta {
    return when (key) {
        "circle_to_search" -> ShortcutMeta("Circle to Search", "Visual AI", R.drawable.ic_puck_circle_search, badgeColor)
        "flashlight" -> ShortcutMeta("Flashlight", "Torch", R.drawable.ic_puck_flashlight, badgeColor)
        "screenshot" -> ShortcutMeta("Screenshot", "Capture", R.drawable.ic_puck_screenshot, badgeColor)
        "dnd" -> ShortcutMeta("Do Not Disturb", "Silence", R.drawable.ic_puck_dnd, badgeColor)
        "audio" -> ShortcutMeta("Audio Profile", "Volume", R.drawable.ic_puck_audio, badgeColor)
        "brightness" -> ShortcutMeta("Brightness", "Display", R.drawable.ic_puck_brightness, badgeColor)
        "auto_rotate" -> ShortcutMeta("Auto-Rotate", "Rotation", R.drawable.ic_puck_autorotate, badgeColor)
        "smart_puck_app" -> ShortcutMeta("Settings", "App", R.drawable.ic_puck_settings, badgeColor)
        "lock_screen" -> ShortcutMeta("Lock Screen", "Security", R.drawable.ic_puck_lock, badgeColor)
        else -> ShortcutMeta(key, "Action", R.drawable.ic_puck_settings, badgeColor)
    }
}

@Composable
fun ShortcutArrangementCard(
    prefs: PuckPreferences,
    isExpanded: Boolean = false,
    onToggleExpanded: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val menuOrder by prefs.menuOrderState.collectAsState()
    val menuColorMode by prefs.menuColorModeState.collectAsState()
    val puckColorInt by prefs.puckColorState.collectAsState()
    val haptic = LocalHapticFeedback.current

    val isMatchPuck = menuColorMode == PuckPreferences.MENU_COLOR_MATCH_PUCK
    val activeBadgeColor = if (isMatchPuck) Color(puckColorInt) else Color(0xFFB08968)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_menu_order"),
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
                title = "Shortcuts Menu",
                subtitle = "${menuOrder.size} shortcuts • ${if (isMatchPuck) "Match Puck" else "Classic Brown"}",
                icon = Icons.Default.GridView,
                isExpanded = isExpanded,
                onToggle = onToggleExpanded,
                accentColor = activeBadgeColor,
                badgeContent = {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(activeBadgeColor, CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                    )
                },
                headerTestTag = "header_menu_order"
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(12.dp))

                    // 2-Option Menu Color Selector + Reset Action
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Menu Color Style",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(
                            onClick = {
                                prefs.resetMenuOrder()
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                            modifier = Modifier.height(32.dp).testTag("btn_reset_menu_order")
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = "Reset",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Reset Order", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("segmented_menu_color_mode"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val colorModes = listOf(
                            Triple(PuckPreferences.MENU_COLOR_CLASSIC_BROWN, "Classic Brown", Color(0xFF795548)),
                            Triple(PuckPreferences.MENU_COLOR_MATCH_PUCK, "Match Puck", Color(puckColorInt))
                        )
                        colorModes.forEach { (modeKey, label, swatchColor) ->
                            val isSelected = menuColorMode == modeKey
                            Surface(
                                onClick = {
                                    prefs.menuColorMode = modeKey
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .testTag("chip_menu_color_$modeKey")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .background(swatchColor, CircleShape)
                                            .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                                    )
                                    Spacer(modifier = Modifier.width(7.dp))
                                    Text(
                                        text = label,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.basicMarquee()
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Clean list of shortcuts
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        menuOrder.forEachIndexed { index, itemKey ->
                            val meta = getShortcutMeta(itemKey, activeBadgeColor)
                            val isFirst = index == 0
                            val isLast = index == menuOrder.size - 1

                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.7f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("reorder_row_$itemKey")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Position Pill
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(24.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${index + 1}",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    // Unified Precision Vector Icon Badge
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(meta.color.copy(alpha = 0.14f), RoundedCornerShape(11.dp))
                                            .border(1.dp, meta.color.copy(alpha = 0.30f), RoundedCornerShape(11.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = meta.iconRes),
                                            contentDescription = meta.title,
                                            tint = meta.color,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(10.dp))

                                    // Single line non-wrapping text with basicMarquee
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = meta.title,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.basicMarquee()
                                        )
                                        Text(
                                            text = meta.subtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.basicMarquee()
                                        )
                                    }

                                    // Stepper Buttons
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                        IconButton(
                                            onClick = {
                                                if (!isFirst) {
                                                    prefs.moveMenuItem(index, index - 1)
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            },
                                            enabled = !isFirst,
                                            modifier = Modifier.size(32.dp).testTag("btn_move_up_$itemKey")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowUp,
                                                contentDescription = "Up",
                                                tint = if (!isFirst) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                if (!isLast) {
                                                    prefs.moveMenuItem(index, index + 1)
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            },
                                            enabled = !isLast,
                                            modifier = Modifier.size(32.dp).testTag("btn_move_down_$itemKey")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.KeyboardArrowDown,
                                                contentDescription = "Down",
                                                tint = if (!isLast) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
