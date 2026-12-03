package com.app.switcher5g.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.switcher5g.network.WifiBandManager
import com.app.switcher5g.network.WifiBandTarget
import com.app.switcher5g.network.WifiConnectionStatus
import com.app.switcher5g.ui.theme.PetalMaterialShapes
import kotlinx.coroutines.launch

/**
 * M3E Wi-Fi Band Switcher card for Switcher 5G.
 * Displays live Wi-Fi SSID, frequency, and band, and lets the user lock/prefer 2.4 GHz, 5 GHz, or 6 GHz.
 */
@Composable
fun WifiBandCard(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var wifiStatus by remember { mutableStateOf(WifiConnectionStatus()) }
    var selectedBand by remember { mutableStateOf(WifiBandTarget.AUTO) }
    var feedbackText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        wifiStatus = WifiBandManager.getCurrentStatus(context)
    }

    PetalGroup(
        title = "Wi-Fi Band Switcher",
        modifier = modifier,
    ) {
        PetalGroupItem(
            position = PetalGroupPosition.TOP,
            icon = Icons.Rounded.Wifi,
            iconShape = PetalMaterialShapes.Clover4Leaf,
            title = if (wifiStatus.isConnected) wifiStatus.ssid else "Wi-Fi Not Connected",
            subtitle = if (wifiStatus.isConnected) {
                "${wifiStatus.currentBandLabel} • ${wifiStatus.frequencyMhz} MHz • ${wifiStatus.rssiDbm} dBm"
            } else {
                "Connect to a Wi-Fi network to lock frequency band"
            },
            trailing = {
                FilledTonalIconButton(
                    onClick = { wifiStatus = WifiBandManager.getCurrentStatus(context) },
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh Wi-Fi",
                        modifier = Modifier.size(20.dp),
                    )
                }
            },
        )

        PetalGroupItem(
            position = PetalGroupPosition.BOTTOM,
            title = "Preferred Wi-Fi Band",
            subtitle = feedbackText ?: "Pin your device to 5 GHz / 6 GHz or let Android choose automatically",
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PetalChoiceButtonGroup(
                    selected = selectedBand,
                    onSelect = { target ->
                        selectedBand = target
                        scope.launch {
                            val res = WifiBandManager.applyBandPreference(
                                context = context,
                                ssid = wifiStatus.ssid,
                                target = target,
                            )
                            feedbackText = res.getOrElse { "Failed: ${it.message}" }
                        }
                    },
                    options = WifiBandTarget.entries.map {
                        PetalButtonGroupItem(it, it.shortLabel)
                    },
                )
            }
        }
    }
}
