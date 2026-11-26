package com.example.ui.screens.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.IconStyleUtils
import kotlin.math.roundToInt

@Composable
fun PuckStudioCard(
    currentColorInt: Int,
    currentSize: Int,
    currentOpacity: Int,
    currentIconStyle: String,
    currentShape: String,
    currentStyle: String,
    currentMenuColorMode: String = com.example.data.PuckPreferences.MENU_COLOR_CLASSIC_BROWN,
    currentHudColorMode: String = com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN,
    currentHudColorInt: Int = 0xFF795548.toInt(),
    onColorSelected: (Int) -> Unit,
    onSizeChange: (Int) -> Unit,
    onOpacityChange: (Int) -> Unit,
    onIconStyleChange: (String) -> Unit,
    onShapeChange: (String) -> Unit,
    onStyleChange: (String) -> Unit,
    onMenuColorModeChange: (String) -> Unit = {},
    onHudColorModeChange: (String) -> Unit = {},
    onHudColorSelected: (Int) -> Unit = {},
    isExpanded: Boolean = false,
    onToggleExpanded: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isCharging by remember { mutableStateOf(false) }
    var selectedStudioTab by remember { mutableIntStateOf(0) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
                val plugged = intent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1) ?: 0
                isCharging = (status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL ||
                        plugged > 0)
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_POWER_CONNECTED)
            addAction(Intent.ACTION_POWER_DISCONNECTED)
            addAction(Intent.ACTION_BATTERY_CHANGED)
        }
        val sticky = try { context.registerReceiver(receiver, filter) } catch (_: Exception) { null }
        sticky?.let { intent ->
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
            isCharging = (status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL ||
                    plugged > 0)
        }
        onDispose {
            try { context.unregisterReceiver(receiver) } catch (_: Exception) {}
        }
    }

    val previewShape = when (currentShape) {
        "rounded_square" -> RoundedCornerShape(16.dp)
        "squircle" -> RoundedCornerShape(24.dp)
        else -> CircleShape
    }

    val previewBorder = if (currentStyle == "frosted_glass") {
        BorderStroke(2.5.dp, Color.White.copy(alpha = 0.85f))
    } else {
        BorderStroke(2.dp, Color.White.copy(alpha = 0.6f))
    }

    val previewBackgroundBrush = if (currentStyle == "frosted_glass") {
        Brush.radialGradient(
            listOf(
                Color(currentColorInt).copy(alpha = 0.70f),
                Color(0xFF2B1E19).copy(alpha = 0.85f)
            )
        )
    } else {
        Brush.linearGradient(
            listOf(
                Color(currentColorInt),
                Color(currentColorInt)
            )
        )
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_puck_studio"),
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
                title = "Puck Studio",
                subtitle = "${currentSize}dp • $currentOpacity% • ${currentShape.replace('_', ' ')}",
                icon = Icons.Default.Palette,
                isExpanded = isExpanded,
                onToggle = onToggleExpanded,
                accentColor = Color(currentColorInt),
                badgeContent = {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(Color(currentColorInt), CircleShape)
                            .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                    )
                },
                headerTestTag = "header_puck_studio"
            )

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Stage
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLowest,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(115.dp)
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(
                                                Color(currentColorInt).copy(alpha = 0.25f),
                                                Color.Transparent
                                            )
                                        ),
                                        CircleShape
                                    )
                            )

                            Box(
                                modifier = Modifier
                                    .size(currentSize.dp.coerceIn(40.dp, 80.dp))
                                    .alpha(currentOpacity / 100f)
                                    .background(previewBackgroundBrush, previewShape)
                                    .border(previewBorder, previewShape)
                                    .shadow(8.dp, previewShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isCharging) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_electric_clock),
                                        contentDescription = "Clock",
                                        modifier = Modifier.size((currentSize * 0.52f).dp),
                                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
                                    )
                                } else {
                                    Image(
                                        painter = painterResource(id = IconStyleUtils.getIconRes(currentIconStyle)),
                                        contentDescription = null,
                                        modifier = Modifier.size((currentSize * 0.45f).dp.coerceIn(16.dp, 36.dp)),
                                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color.White)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                            ) {
                                Text(
                                    text = "${currentSize}dp • $currentOpacity% • ${if (isCharging) "⚡" else currentShape}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                        .basicMarquee(),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Sub-Tabs
                    val tabTitles = listOf("🎨 Color", "📐 Shape", "📏 Scale", "✦ Emblem")
                    TabRow(
                        selectedTabIndex = selectedStudioTab,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        divider = {},
                        indicator = {}
                    ) {
                        tabTitles.forEachIndexed { index, title ->
                            val isSelected = selectedStudioTab == index
                            Surface(
                                onClick = { selectedStudioTab = index },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                modifier = Modifier
                                    .padding(horizontal = 2.dp)
                                    .height(34.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        text = title,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.basicMarquee()
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Tab Content
                    AnimatedContent(
                        targetState = selectedStudioTab,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "studio_tab_content"
                    ) { tab ->
                        when (tab) {
                            0 -> ColorPaletteSection(
                                currentColorInt = currentColorInt,
                                currentMenuColorMode = currentMenuColorMode,
                                currentHudColorMode = currentHudColorMode,
                                currentHudColorInt = currentHudColorInt,
                                onColorSelected = onColorSelected,
                                onMenuColorModeChange = onMenuColorModeChange,
                                onHudColorModeChange = onHudColorModeChange,
                                onHudColorSelected = onHudColorSelected
                            )
                            1 -> ShapeAndStyleSection(
                                currentShape = currentShape,
                                currentStyle = currentStyle,
                                onShapeChange = onShapeChange,
                                onStyleChange = onStyleChange
                            )
                            2 -> DimensionsSection(
                                currentSize = currentSize,
                                currentOpacity = currentOpacity,
                                onSizeChange = onSizeChange,
                                onOpacityChange = onOpacityChange
                            )
                            3 -> EmblemGridSection(
                                currentIconStyle = currentIconStyle,
                                onIconStyleChange = onIconStyleChange
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorPaletteSection(
    currentColorInt: Int,
    currentMenuColorMode: String,
    currentHudColorMode: String,
    currentHudColorInt: Int,
    onColorSelected: (Int) -> Unit,
    onMenuColorModeChange: (String) -> Unit,
    onHudColorModeChange: (String) -> Unit,
    onHudColorSelected: (Int) -> Unit
) {
    val colorSwatches = com.example.data.PuckPreferences.PUCK_COLOR_SWATCHES

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Ball Color Swatches
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Ball Color",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.testTag("row_puck_color_swatches")
            ) {
                items(colorSwatches) { colorInt ->
                    val isSelected = colorInt == currentColorInt
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(Color(colorInt), CircleShape)
                            .border(
                                width = if (isSelected) 3.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.2f),
                                shape = CircleShape
                            )
                            .clickable { onColorSelected(colorInt) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // 2. Shortcuts Menu Color Mode (Classic Brown vs Match Ball Color)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "Shortcuts Menu Color",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val modes = listOf(
                    Triple(com.example.data.PuckPreferences.MENU_COLOR_CLASSIC_BROWN, "Classic Brown", Color(0xFF795548)),
                    Triple(com.example.data.PuckPreferences.MENU_COLOR_MATCH_PUCK, "Match Ball", Color(currentColorInt))
                )
                modes.forEach { (modeKey, label, dotColor) ->
                    val isSelected = currentMenuColorMode == modeKey
                    Surface(
                        onClick = { onMenuColorModeChange(modeKey) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("studio_menu_color_$modeKey")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(dotColor, CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 11.sp,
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
        }

        // 3. Sound & Brightness Preview Pill Section (Transferred to Floating Puck settings with independent color choice)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("section_hud_preview_color")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = stringResource(R.string.hud_color_title),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.basicMarquee()
                )
                Text(
                    text = stringResource(R.string.hud_color_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 11.sp
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Live Mini-HUD Preview
                val effectivePreviewColor = when (currentHudColorMode) {
                    com.example.data.PuckPreferences.HUD_COLOR_MATCH_PUCK -> currentColorInt
                    com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN -> 0xFF795548.toInt()
                    else -> currentHudColorInt
                }
                HudMiniPreview(
                    hudColorMode = currentHudColorMode,
                    effectiveColorInt = effectivePreviewColor
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Modes: "Match Ball" vs "Classic Brown"
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("segmented_hud_color_mode"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isMatchPuck = currentHudColorMode == com.example.data.PuckPreferences.HUD_COLOR_MATCH_PUCK
                    val isClassic = currentHudColorMode == com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN

                    // Match Ball
                    Surface(
                        onClick = { onHudColorModeChange(com.example.data.PuckPreferences.HUD_COLOR_MATCH_PUCK) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isMatchPuck) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isMatchPuck) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("chip_hud_color_match_puck")
                            .semantics {
                                selected = isMatchPuck
                                contentDescription = "Match Ball"
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color(currentColorInt), CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.hud_color_match_puck),
                                fontSize = 11.sp,
                                fontWeight = if (isMatchPuck) FontWeight.Bold else FontWeight.Medium,
                                color = if (isMatchPuck) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.basicMarquee()
                            )
                        }
                    }

                    // Classic Brown
                    Surface(
                        onClick = { onHudColorModeChange(com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isClassic) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (isClassic) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 44.dp)
                            .testTag("chip_hud_color_classic_brown")
                            .semantics {
                                selected = isClassic
                                contentDescription = "Classic Brown"
                            }
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(Color(0xFF795548), CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.hud_color_classic_brown),
                                fontSize = 11.sp,
                                fontWeight = if (isClassic) FontWeight.Bold else FontWeight.Medium,
                                color = if (isClassic) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.basicMarquee()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = stringResource(R.string.hud_color_independent_label),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(4.dp))

                // The exact same colors of the ball, available independently for the preview pill!
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.testTag("row_hud_color_swatches")
                ) {
                    items(colorSwatches) { colorInt ->
                        val isSelected = currentHudColorMode == com.example.data.PuckPreferences.HUD_COLOR_CUSTOM && currentHudColorInt == colorInt
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color(colorInt), CircleShape)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { onHudColorSelected(colorInt) }
                                .testTag("swatch_hud_color_${Integer.toHexString(colorInt)}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudMiniPreview(
    hudColorMode: String,
    effectiveColorInt: Int
) {
    val isClassic = hudColorMode == com.example.data.PuckPreferences.HUD_COLOR_CLASSIC_BROWN && effectiveColorInt == 0xFF795548.toInt()
    val pillFill: Color
    val pillStroke: Color
    val iconTint: Color
    val trackFill: Color
    val barFill: Color
    val textColor: Color

    if (isClassic) {
        pillFill = Color(0xEE251A15)
        pillStroke = Color(0xFF46352C)
        iconTint = Color(0xFFD6C5B6)
        trackFill = Color(0x458C7A6B)
        barFill = Color(0xFFF0E3D5)
        textColor = Color(0xFFF5EBE1)
    } else {
        val tint = androidx.core.graphics.ColorUtils.setAlphaComponent(effectiveColorInt, 255)
        val darkBase = 0xFF131417.toInt()
        pillFill = Color(androidx.core.graphics.ColorUtils.setAlphaComponent(androidx.core.graphics.ColorUtils.blendARGB(darkBase, tint, 0.24f), 0xEE))
        pillStroke = Color(androidx.core.graphics.ColorUtils.blendARGB(0xFF2C2E35.toInt(), tint, 0.50f))
        iconTint = Color(androidx.core.graphics.ColorUtils.blendARGB(0xFFEAECEF.toInt(), tint, 0.34f))
        trackFill = Color(androidx.core.graphics.ColorUtils.setAlphaComponent(androidx.core.graphics.ColorUtils.blendARGB(0xFF2C2E35.toInt(), tint, 0.44f), 0x66))
        barFill = Color(androidx.core.graphics.ColorUtils.blendARGB(0xFFFFFFFF.toInt(), tint, 0.16f))
        textColor = Color(androidx.core.graphics.ColorUtils.blendARGB(0xFFF7F8FA.toInt(), tint, 0.10f))
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = pillFill,
            border = BorderStroke(1.2.dp, pillStroke),
            modifier = Modifier
                .width(160.dp)
                .height(36.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_hud_volume_on),
                    contentDescription = "Volume Icon",
                    modifier = Modifier.size(18.dp),
                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(iconTint)
                )
                Box(
                    modifier = Modifier
                        .width(50.dp)
                        .height(4.dp)
                        .background(trackFill, RoundedCornerShape(2.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.7f)
                            .background(barFill, RoundedCornerShape(2.dp))
                    )
                }
                Text(
                    text = "70%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
        }
    }
}

@Composable
private fun ShapeAndStyleSection(
    currentShape: String,
    currentStyle: String,
    onShapeChange: (String) -> Unit,
    onStyleChange: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // Shapes
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("segmented_puck_shape")
        ) {
            val shapes = listOf(
                Triple("circle", "Circle", "●"),
                Triple("rounded_square", "Square", "■"),
                Triple("squircle", "Squircle", "◆")
            )
            shapes.forEach { (shapeKey, shapeLabel, shapeIcon) ->
                val isSelected = currentShape == shapeKey
                Surface(
                    onClick = { onShapeChange(shapeKey) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.weight(1f).height(40.dp).testTag("chip_shape_$shapeKey")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                        Text(
                            text = "$shapeIcon $shapeLabel",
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

        // Finishes
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth().testTag("segmented_puck_style")
        ) {
            val finishes = listOf(
                Pair("solid", "Solid"),
                Pair("frosted_glass", "✨ Frosted")
            )
            finishes.forEach { (styleKey, styleLabel) ->
                val isSelected = currentStyle == styleKey
                Surface(
                    onClick = { onStyleChange(styleKey) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                    border = BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.weight(1f).height(40.dp).testTag("chip_style_$styleKey")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp)) {
                        Text(
                            text = styleLabel,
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
    }
}

@Composable
private fun DimensionsSection(
    currentSize: Int,
    currentOpacity: Int,
    onSizeChange: (Int) -> Unit,
    onOpacityChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Size
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Size",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                softWrap = false
            )
            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = "${currentSize}dp",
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
            value = currentSize.toFloat(),
            onValueChange = { onSizeChange(it.roundToInt()) },
            valueRange = 36f..100f,
            modifier = Modifier.testTag("slider_puck_size")
        )

        // Opacity
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Opacity",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                softWrap = false
            )
            Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                Text(
                    text = "$currentOpacity%",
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
            value = currentOpacity.toFloat(),
            onValueChange = { onOpacityChange(it.roundToInt()) },
            valueRange = 20f..100f,
            modifier = Modifier.testTag("slider_puck_opacity")
        )
    }
}

@Composable
private fun EmblemGridSection(
    currentIconStyle: String,
    onIconStyleChange: (String) -> Unit
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        items(IconStyleUtils.ALL_SHAPES) { item ->
            val isSelected = currentIconStyle == item.key
            Surface(
                onClick = { onIconStyleChange(item.key) },
                shape = RoundedCornerShape(12.dp),
                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest,
                border = BorderStroke(
                    1.dp,
                    if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                ),
                modifier = Modifier.height(40.dp).testTag("chip_icon_${item.key}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = item.resId),
                        contentDescription = item.label,
                        modifier = Modifier.size(18.dp),
                        colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(
                            if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = item.label,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.basicMarquee()
                    )
                }
            }
        }
    }
}
