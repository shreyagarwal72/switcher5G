package com.app.switcher5g.ui.components

import android.content.Context
import android.os.PowerManager
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Progressive Gaussian blur on the bottom [height] of the element (0 at the top of the strip,
 * [maxRadius] at the very bottom), plus a soft [scrim] gradient on top of it.
 *
 * Apply it to the page content, NOT to the nav bar, so only what scrolls behind the bar is blurred.
 */
fun Modifier.spectraBottomBlur(
    enabled: Boolean,
    height: Dp,
    maxRadius: Dp = 15.dp,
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

    val blurModifier = if (maxRadius > 0.dp) {
        Modifier.blur {
            edgeTreatment = BlurredEdgeTreatment.Rectangle
            val sizeHeightPx = size.height.toPx()
            radius = if (sizeHeightPx > 0f) {
                val fraction = (heightPx / sizeHeightPx).coerceIn(0f, 1f)
                BlurRadiusSpec.verticalGradient(
                    listOf(
                        BlurStop(0.0f, 0.dp),
                        BlurStop(1.0f - fraction, 0.dp),
                        BlurStop(1.0f, maxRadius),
                    ),
                )
            } else {
                BlurRadiusSpec.verticalGradient(startRadius = 0.dp, endRadius = maxRadius)
            }
        }
    } else {
        Modifier
    }

    this
        .then(blurModifier)
        .drawWithContent {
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
