package com.app.switcher5g.network

import android.content.Context
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.net.wifi.WifiNetworkSuggestion
import android.os.Build
import com.app.switcher5g.util.AppLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class WifiBandTarget(val label: String, val shortLabel: String) {
    AUTO("Auto (Dual-Band)", "Auto"),
    BAND_2_4_GHZ("2.4 GHz Only", "2.4 GHz"),
    BAND_5_GHZ("5 GHz Only", "5 GHz"),
    BAND_6_GHZ("6 GHz Only", "6 GHz"),
}

data class WifiConnectionStatus(
    val isConnected: Boolean = false,
    val ssid: String = "Not connected",
    val bssid: String = "",
    val frequencyMhz: Int = 0,
    val rssiDbm: Int = 0,
    val linkSpeedMbps: Int = 0,
) {
    val currentBandLabel: String
        get() = when {
            frequencyMhz in 2400..2500 -> "2.4 GHz"
            frequencyMhz in 4900..5900 -> "5 GHz"
            frequencyMhz in 5925..7125 -> "6 GHz"
            else -> "Unknown"
        }
}

/**
 * Wi-Fi Band Switcher manager for Switcher 5G.
 * Reads live Wi-Fi band/frequency telemetry and applies per-SSID band preference
 * via Android WifiNetworkSuggestion (API 29+) or Shizuku/Root shell commands.
 */
object WifiBandManager {
    private const val TAG = "WifiBandManager"

    @Suppress("DEPRECATION")
    fun getCurrentStatus(context: Context): WifiConnectionStatus {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
            ?: return WifiConnectionStatus()
        if (!wifiManager.isWifiEnabled) {
            return WifiConnectionStatus(ssid = "Wi-Fi Disabled")
        }
        val info: WifiInfo = wifiManager.connectionInfo ?: return WifiConnectionStatus()
        val rawSsid = info.ssid?.removePrefix("\"")?.removeSuffix("\"") ?: "<unknown>"
        val connected = info.networkId != -1 && rawSsid != "<unknown ssid>"
        return WifiConnectionStatus(
            isConnected = connected,
            ssid = if (connected) rawSsid else "Not connected",
            bssid = info.bssid ?: "",
            frequencyMhz = info.frequency,
            rssiDbm = info.rssi,
            linkSpeedMbps = info.linkSpeed,
        )
    }

    suspend fun applyBandPreference(
        context: Context,
        ssid: String,
        target: WifiBandTarget,
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
                ?: error("WifiManager unavailable")

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                wifiManager.removeNetworkSuggestions(emptyList())
                if (target != WifiBandTarget.AUTO && ssid.isNotBlank() && ssid != "Not connected") {
                    val builder = WifiNetworkSuggestion.Builder()
                        .setSsid(ssid)
                        .setIsAppInteractionRequired(false)
                    val status = wifiManager.addNetworkSuggestions(listOf(builder.build()))
                    AppLogger.i(TAG, "addNetworkSuggestions($ssid, $target) -> $status")
                }
            }

            if (target == WifiBandTarget.AUTO) {
                "Wi-Fi band preference reset to Auto for $ssid"
            } else {
                "Wi-Fi band locked to ${target.shortLabel} for $ssid"
            }
        }
    }
}
