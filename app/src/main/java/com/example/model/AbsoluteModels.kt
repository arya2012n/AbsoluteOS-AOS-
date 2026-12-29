package com.example.model

import androidx.compose.runtime.Immutable

enum class OsTab(val label: String, val index: Int) {
    HOME("HOME", 0),
    WIDGETS("WIDGETS", 1),
    SHIELD("SHIELD", 2),
}

enum class MiniAppId {
    BROWSER,
    PHONE,
    MESSAGES,
    CAMERA,
    GALLERY,
    MAPS,
    FILES,
    SETTINGS,
}

@Immutable
data class OsApp(
    val id: MiniAppId,
    val name: String,
    val subtitle: String,
    val packageTag: String,
    val blockedCount: Int,
    val firewallAllowed: Boolean = true,
)

@Immutable
data class VpnNode(
    val id: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val maskedIp: String,
    val host: String,
    val latNorm: Float, // 0..1 across equirectangular map
    val lonNorm: Float, // 0..1 across equirectangular map
    val latencyMs: Int,
    val loadPercent: Int,
)

@Immutable
data class OvpnProfile(
    val fileName: String,
    val remoteHost: String,
    val remotePort: Int,
    val proto: String,
    val cipher: String,
    val auth: String,
    val dev: String,
    val hasTlsAuth: Boolean,
    val hasEmbeddedCa: Boolean,
    val directiveCount: Int,
    val isSample: Boolean = false,
)

enum class ThreatCategory(val label: String) {
    AD("AD"),
    TRACKER("TRACKER"),
    DNS("DNS"),
    FINGERPRINT("FINGERPRINT"),
    FIREWALL("FIREWALL"),
}

@Immutable
data class BlockLogEntry(
    val id: Long,
    val timestamp: String,
    val appName: String,
    val domain: String,
    val category: ThreatCategory,
)

@Immutable
data class DailyThreatStat(
    val dayLabel: String,
    val blocked: Int,
)

@Immutable
data class ShieldToggles(
    val globalAdBlocker: Boolean = true,
    val crossAppTrackerShield: Boolean = true,
    val dnsOverHttps: Boolean = true,
    val killSwitch: Boolean = true,
    val antiFingerprinting: Boolean = true,
    val autoConnectOnBoot: Boolean = true,
) {
    val activeCount: Int
        get() = listOf(
            globalAdBlocker,
            crossAppTrackerShield,
            dnsOverHttps,
            killSwitch,
            antiFingerprinting,
            autoConnectOnBoot,
        ).count { it }
}

@Immutable
data class ChatMessage(
    val id: Long,
    val sender: String,
    val text: String,
    val time: String,
    val isOutgoing: Boolean,
)

@Immutable
data class WeatherSnapshot(
    val city: String,
    val tempCelsius: Int,
    val condition: String,
    val highC: Int,
    val lowC: Int,
    val humidityPercent: Int,
    val windKmh: Int,
    val uvIndex: Int,
)

enum class VpnConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
}

@Immutable
data class AbsoluteUiState(
    val isDarkTheme: Boolean = true,
    val is24HourClock: Boolean = false,
    val currentTab: OsTab = OsTab.HOME,
    val dayOfWeek: String = "TUESDAY",
    val dateLabel: String = "DEC 29",
    val hourText: String = "09",
    val minuteText: String = "59",
    val secondsValue: Int = 28,
    val amPmLabel: String = "AM",
    val vpnState: VpnConnectionState = VpnConnectionState.CONNECTING,
    val vpnSessionSeconds: Long = 0L,
    val activeNodeId: String = "zrh",
    val nodes: List<VpnNode> = emptyList(),
    val ovpnProfile: OvpnProfile? = null,
    val importMessage: String? = null,
    val shieldToggles: ShieldToggles = ShieldToggles(),
    val apps: List<OsApp> = emptyList(),
    val totalBlocked: Int = 4812,
    val burstInProgress: Boolean = false,
    val weeklyStats: List<DailyThreatStat> = emptyList(),
    val blockLogs: List<BlockLogEntry> = emptyList(),
    val weather: WeatherSnapshot = WeatherSnapshot(
        city = "ZURICH",
        tempCelsius = 6,
        condition = "OVERCAST MIST",
        highC = 9,
        lowC = 2,
        humidityPercent = 78,
        windKmh = 14,
        uvIndex = 1,
    ),
    val searchOpen: Boolean = false,
    val searchQuery: String = "",
    val activeMiniApp: MiniAppId? = null,
    val browserUrl: String = "duck.abs/search",
    val browserBlockedOnPage: Int = 14,
    val dialNumber: String = "",
    val activeCallLabel: String? = null,
    val chatMessages: List<ChatMessage> = emptyList(),
    val cameraGridEnabled: Boolean = true,
    val cameraShutterCount: Int = 12,
)
