package com.app.switcher5g.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private data class NavTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
)

private val NavTabs = listOf(
    NavTabItem("home", "Home", Icons.Rounded.Home),
    NavTabItem("settings", "Settings", Icons.Rounded.Settings),
    NavTabItem("about", "About", Icons.Rounded.Info),
)

/**
 * Spectra-style M3E Floating Bottom Navigation Bar with animated liquid pill indicator,
 * solid M3E rounded icons, expanding label on active tab, and haptic feedback.
 */
@Composable
fun SpectraFloatingNavBar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val scheme = MaterialTheme.colorScheme

    val tabPositions = remember { mutableStateMapOf<String, Pair<Float, Float>>() }
    val pillOffsetX = remember { Animatable(0f) }
    val pillWidth = remember { Animatable(0f) }

    LaunchedEffect(currentRoute, tabPositions.size) {
        val pos = tabPositions[currentRoute]
        if (pos != null) {
            val (targetX, targetW) = pos
            if (pillWidth.value == 0f) {
                pillOffsetX.snapTo(targetX)
                pillWidth.snapTo(targetW)
            } else {
                pillOffsetX.animateTo(
                    targetValue = targetX,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow,
                    ),
                )
            }
        }
    }

    LaunchedEffect(currentRoute, tabPositions[currentRoute]) {
        val pos = tabPositions[currentRoute] ?: return@LaunchedEffect
        pillWidth.animateTo(
            targetValue = pos.second,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow,
            ),
        )
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = scheme.surfaceContainerHighest.copy(alpha = 0.92f),
            tonalElevation = 8.dp,
            shadowElevation = 14.dp,
            border = androidx.compose.foundation.BorderStroke(
                width = 1.dp,
                color = scheme.outlineVariant.copy(alpha = 0.35f),
            ),
        ) {
            Box(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (pillWidth.value > 0f) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(pillOffsetX.value.roundToInt(), 0) }
                            .width(with(density) { pillWidth.value.toDp() })
                            .height(44.dp)
                            .clip(CircleShape)
                            .background(scheme.primaryContainer),
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NavTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        val interactionSource = remember { MutableInteractionSource() }

                        Row(
                            modifier = Modifier
                                .height(44.dp)
                                .clip(CircleShape)
                                .onPlaced { coords ->
                                    tabPositions[tab.route] =
                                        coords.positionInParent().x to coords.size.width.toFloat()
                                }
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null,
                                ) {
                                    if (!selected) {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        onNavigate(tab.route)
                                    }
                                }
                                .padding(horizontal = if (selected) 18.dp else 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(22.dp)
                                    .scale(if (selected) 1.08f else 1.0f),
                            )
                            AnimatedVisibility(
                                visible = selected,
                                enter = fadeIn(spring(stiffness = Spring.StiffnessMediumLow)) +
                                    expandHorizontally(spring(dampingRatio = Spring.DampingRatioLowBouncy)),
                                exit = fadeOut(spring(stiffness = Spring.StiffnessMedium)) +
                                    shrinkHorizontally(spring(stiffness = Spring.StiffnessMedium)),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = scheme.onPrimaryContainer,
                                        maxLines = 1,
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
