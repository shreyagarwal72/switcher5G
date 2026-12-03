package com.app.switcher5g.ui.components

import android.content.Context
import android.os.PowerManager
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Progressive bottom scrim & depth fade on the bottom [height] of the element,
 * so content scrolling behind the floating navbar blends cleanly.
 */
fun Modifier.spectraBottomBlur(
    enabled: Boolean,
    height: Dp,
    @Suppress("UNUSED_PARAMETER") maxRadius: Dp = 15.dp,
    scrim: Color = Color.Transparent,
): Modifier = composed {
    val context = LocalContext.current
    val density = LocalDensity.current
    val powerSave = remember(context) {
        (context.getSystemService(Context.POWER_SERVICE) as? PowerManager)?.isPowerSaveMode == true
    }
    if (!enabled || powerSave || height <= 0.dp) {
        return@composed this
    }
    val heightPx = with(density) { height.toPx() }

    this.drawWithContent {
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color.Transparent, scrim),
                startY = (size.height - heightPx).coerceAtLeast(0f),
                endY = size.height,
            ),
        )
    }
}
