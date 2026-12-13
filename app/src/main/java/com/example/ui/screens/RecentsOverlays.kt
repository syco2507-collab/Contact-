package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CallLogEntity
import com.example.data.model.CallWallpaper
import com.example.data.model.ContactEntity
import com.example.ui.components.CallWallpaperCarousel
import com.example.ui.components.ContactAvatar
import com.example.ui.components.LiquidIcons
import com.example.ui.components.LocalIsAppActive
import com.example.ui.theme.LocalLiquidColors

data class RecentCallActionTarget(
    val call: CallLogEntity,
    val contact: ContactEntity?,
    val isBlocked: Boolean
)

/**
 * Ultra-smooth Water Liquid Glass Long-Press Action Menu for Recent Calls:
 * Copy Number, Add/Edit Contact, Block/Unblock Number, and Delete Call Log.
 */
@Composable
fun RecentCallLiquidActionOverlay(
    target: RecentCallActionTarget?,
    onCopyNumber: (String) -> Unit,
    onAddContact: (phoneNumber: String, existingContact: ContactEntity?) -> Unit,
    onToggleBlock: (RecentCallActionTarget) -> Unit,
    onDeleteCall: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val haptic = LocalHapticFeedback.current

    if (target != null) {
        BackHandler(onBack = onDismiss)
    }

    val isAppActive = LocalIsAppActive.current

    AnimatedVisibility(
        visible = target != null,
        enter = fadeIn(tween(200)),
        exit = fadeOut(tween(160))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (liquid.isDark) Color(0xFF020710).copy(alpha = 0.62f)
                    else Color(0xFF0A1628).copy(alpha = 0.30f)
                )
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent(PointerEventPass.Main)
                            event.changes.forEach { it.consume() }
                        }
                    }
                }
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            target?.let { activeTarget ->
                val shimmerX = if (isAppActive) {
                    val infinite = rememberInfiniteTransition(label = "liquid_action_shimmer")
                    val animatedShimmer by infinite.animateFloat(
                        initialValue = 0f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "shimmer_x"
                    )
                    animatedShimmer
                } else {
                    0.5f
                }
                val call = activeTarget.call
                val contact = activeTarget.contact
                val title = contact?.displayName
                    ?: call.contactName?.takeIf { it.isNotBlank() }
                    ?: call.phoneNumber
                val initials = contact?.initials ?: title.firstOrNull()?.uppercase() ?: "#"
                val colorIndex = contact?.avatarColorIndex
                    ?: (call.phoneNumber.hashCode().let { if (it < 0) -it else it } % 8)

                val cardFill = if (liquid.isDark) {
                    Color(0xFF0E2136).copy(alpha = 0.94f)
                } else {
                    Color.White.copy(alpha = 0.96f)
                }
                val cardBorder = Brush.linearGradient(
                    colors = listOf(
                        if (liquid.isDark) Color.White.copy(alpha = 0.45f) else Color.White,
                        liquid.accent.copy(alpha = 0.35f),
                        if (liquid.isDark) liquid.accent.copy(alpha = 0.22f) else Color(0xFFCBD5E1)
                    )
                )

                AnimatedVisibility(
                    visible = true,
                    enter = scaleIn(
                        initialScale = 0.84f,
                        animationSpec = spring(dampingRatio = 0.70f, stiffness = 360f)
                    ) + fadeIn(tween(180)),
                    exit = scaleOut(targetScale = 0.88f, animationSpec = tween(150)) + fadeOut(tween(140))
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 380.dp)
                            .fillMaxWidth()
                            .shadow(
                                elevation = 28.dp,
                                shape = RoundedCornerShape(30.dp),
                                ambientColor = liquid.accent.copy(alpha = 0.25f),
                                spotColor = liquid.accent.copy(alpha = 0.32f)
                            )
                            .clip(RoundedCornerShape(30.dp))
                            .background(cardFill)
                            .drawBehind {
                                // Smooth liquid glass sheen drawn BEHIND content for crystal-clear text
                                drawRoundRect(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            liquid.accent.copy(alpha = if (liquid.isDark) 0.16f else 0.10f),
                                            Color.Transparent
                                        ),
                                        center = Offset(size.width * shimmerX, 0f),
                                        radius = size.width * 0.78f
                                    ),
                                    cornerRadius = CornerRadius(30.dp.toPx(), 30.dp.toPx())
                                )
                            }
                            .border(1.3.dp, cardBorder, RoundedCornerShape(30.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                            .padding(16.dp)
                            .testTag("recent_call_liquid_menu")
                    ) {
                        // Caller Identity Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ContactAvatar(
                                initials = initials,
                                colorIndex = colorIndex,
                                photoUri = contact?.photoUri,
                                size = 48.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = liquid.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = call.phoneNumber,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = liquid.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (activeTarget.isBlocked) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(liquid.missedRed.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Blocked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = liquid.missedRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(color = liquid.divider, thickness = 0.8.dp)
                        Spacer(modifier = Modifier.height(10.dp))

                        // 1. Copy Number
                        LiquidMenuActionRow(
                            icon = LiquidIcons.Copy,
                            iconTint = liquid.accent,
                            title = stringResource(R.string.recents_action_copy_number),
                            subtitle = call.phoneNumber,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onCopyNumber(call.phoneNumber)
                                onDismiss()
                            },
                            testTagName = "recent_action_copy"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // 2. Add Contact (or Edit Contact)
                        LiquidMenuActionRow(
                            icon = LiquidIcons.AddContact,
                            iconTint = liquid.callGreen,
                            title = if (contact == null) {
                                stringResource(R.string.recents_action_add_contact)
                            } else {
                                stringResource(R.string.recents_action_edit_contact)
                            },
                            subtitle = if (contact == null) {
                                "Save this number to Contacts"
                            } else {
                                "Edit ${contact.displayName}'s details"
                            },
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onAddContact(call.phoneNumber, contact)
                                onDismiss()
                            },
                            testTagName = "recent_action_add_contact"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // 3. Block / Unblock Number
                        LiquidMenuActionRow(
                            icon = LiquidIcons.SpamShield,
                            iconTint = liquid.missedRed,
                            title = if (activeTarget.isBlocked) {
                                stringResource(R.string.recents_action_unblock_number)
                            } else {
                                stringResource(R.string.recents_action_block_number)
                            },
                            subtitle = if (activeTarget.isBlocked) {
                                "Remove from Spam Shield blocklist"
                            } else {
                                "Block future calls & flag as spam"
                            },
                            isDestructive = !activeTarget.isBlocked,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onToggleBlock(activeTarget)
                                onDismiss()
                            },
                            testTagName = "recent_action_block"
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // 4. Delete Call Log Entry
                        LiquidMenuActionRow(
                            icon = LiquidIcons.Trash,
                            iconTint = liquid.textSecondary,
                            title = stringResource(R.string.action_delete),
                            subtitle = "Remove entry from Recent Calls",
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDeleteCall(call.id)
                                onDismiss()
                            },
                            testTagName = "recent_action_delete"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiquidMenuActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
    testTagName: String
) {
    val liquid = LocalLiquidColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 420f),
        label = "liquid_menu_row_scale"
    )
    val rowBg = if (liquid.isDark) {
        if (isPressed) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.06f)
    } else {
        if (isPressed) liquid.accent.copy(alpha = 0.10f) else Color(0xFFF1F5F9).copy(alpha = 0.85f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(20.dp))
            .background(rowBg)
            .border(
                width = 0.9.dp,
                color = if (liquid.isDark) Color.White.copy(alpha = 0.14f) else Color(0xFFE2E8F0),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = if (isDestructive) liquid.missedRed else liquid.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = liquid.textSecondary
            )
        }
    }
}

/**
 * Clean Liquid Glass Settings Sheet opened from the top-right Settings icon in Recents.
 * Guarantees crisp visibility for every setting title, subtitle, and calling wallpaper card.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecentsSettingsSheet(
    callWallpaper: CallWallpaper,
    hasRecentCalls: Boolean,
    onSelectCallWallpaper: (CallWallpaper) -> Unit,
    onOpenSpamShield: () -> Unit,
    onSimulateIncomingCall: () -> Unit,
    onOpenThemes: () -> Unit,
    onClearAllCalls: () -> Unit,
    onDismiss: () -> Unit
) {
    val liquid = LocalLiquidColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val cardBg = if (liquid.isDark) Color(0xFF102236) else Color(0xFFF6F9FC)
    val cardBorder = if (liquid.isDark) Color.White.copy(alpha = 0.16f) else Color(0xFFE2E8F0)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (liquid.isDark) Color(0xFF0A1624) else Color.White,
        contentColor = liquid.textPrimary,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.action_settings),
                style = MaterialTheme.typography.headlineLarge,
                color = liquid.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Calling wallpapers, Caller ID, themes & call history tools.",
                style = MaterialTheme.typography.bodyMedium,
                color = liquid.textSecondary
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Calling Wallpaper Section (Default Pure White + 6 Nature, Scape & Ocean)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.theme_studio_call_wallpaper).uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    color = liquid.textPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${callWallpaper.category} • ${callWallpaper.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = liquid.accent,
                    fontWeight = FontWeight.SemiBold
                )
            }
            CallWallpaperCarousel(
                selectedWallpaper = callWallpaper,
                onSelectWallpaper = onSelectCallWallpaper
            )

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "PHONE SETTINGS",
                style = MaterialTheme.typography.labelMedium,
                color = liquid.textPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
            )

            // High-Contrast Grouped Settings Card — every setting text clearly visible
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(cardBg)
                    .border(1.dp, cardBorder, RoundedCornerShape(24.dp))
            ) {
                SettingsActionRow(
                    icon = LiquidIcons.SpamShield,
                    iconTint = liquid.missedRed,
                    title = "Caller ID & Spam Shield",
                    subtitle = "Identify incoming numbers & block spam calls",
                    onClick = onOpenSpamShield,
                    testTagName = "settings_spam_shield_row"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = liquid.divider,
                    thickness = 0.8.dp
                )
                SettingsActionRow(
                    icon = LiquidIcons.IncomingRing,
                    iconTint = liquid.callGreen,
                    title = "Preview Incoming Call",
                    subtitle = "Test iPhone 18 Pro Max Caller ID screen",
                    onClick = onSimulateIncomingCall,
                    testTagName = "settings_incoming_preview_row"
                )
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = liquid.divider,
                    thickness = 0.8.dp
                )
                SettingsActionRow(
                    icon = LiquidIcons.Palette,
                    iconTint = liquid.accent,
                    title = "Themes & Liquid Glass",
                    subtitle = "Palettes, dark mode, frost depth & keypad tones",
                    onClick = onOpenThemes,
                    testTagName = "settings_themes_row"
                )
                if (hasRecentCalls) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = liquid.divider,
                        thickness = 0.8.dp
                    )
                    SettingsActionRow(
                        icon = LiquidIcons.Trash,
                        iconTint = liquid.missedRed,
                        title = stringResource(R.string.recents_clear_all),
                        subtitle = "Remove all entries from recent calls",
                        onClick = onClearAllCalls,
                        testTagName = "settings_clear_recents_row"
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTagName: String
) {
    val liquid = LocalLiquidColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp)
            .testTag(testTagName),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(iconTint.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = liquid.textPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = liquid.textSecondary
            )
        }
    }
}
