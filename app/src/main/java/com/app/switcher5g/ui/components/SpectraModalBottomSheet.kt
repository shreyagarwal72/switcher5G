package com.app.switcher5g.ui.components

import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider

/**
 * Spectra-style M3E ModalBottomSheet with window background blur (Android 12+)
 * and translucent surface container.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpectraModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    blurEnabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val containerColor = if (blurEnabled) {
        scheme.surfaceContainerHigh.copy(alpha = 0.88f)
    } else {
        scheme.surfaceContainerHigh
    }
    val scrimColor = scheme.scrim.copy(alpha = if (blurEnabled) 0.28f else 0.42f)

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = containerColor,
        scrimColor = scrimColor,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        if (blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val view = LocalView.current
            SideEffect {
                val window = (view.parent as? DialogWindowProvider)?.window
                if (window != null) {
                    window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
                    window.attributes = window.attributes.apply {
                        blurBehindRadius = 48
                    }
                }
            }
        }
        content()
    }
}
