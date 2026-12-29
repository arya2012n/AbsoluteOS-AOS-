package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.OvpnParser
import com.example.model.AbsoluteUiState
import com.example.model.BlockLogEntry
import com.example.model.ChatMessage
import com.example.model.DailyThreatStat
import com.example.model.MiniAppId
import com.example.model.OsApp
import com.example.model.OsTab
import com.example.model.ShieldToggles
import com.example.model.ThreatCategory
import com.example.model.VpnConnectionState
import com.example.model.VpnNode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class AbsoluteViewModel : ViewModel() {

    private val initialNodes = listOf(
        VpnNode("zrh", "Zurich", "Switzerland", "CH", "185.156.174.42", "ch-zrh-04.absolute.vpn", 0.525f, 0.255f, 18, 22),
        VpnNode("rey", "Reykjavik", "Iceland", "IS", "193.32.248.19", "is-rey-01.absolute.vpn", 0.440f, 0.175f, 34, 15),
        VpnNode("nyc", "New York", "United States", "US", "146.70.118.91", "us-nyc-09.absolute.vpn", 0.285f, 0.305f, 76, 48),
        VpnNode("tyo", "Tokyo", "Japan", "JP", "138.199.21.64", "jp-tyo-03.absolute.vpn", 0.875f, 0.330f, 142, 31),
        VpnNode("sin", "Singapore", "Singapore", "SG", "89.187.163.105", "sg-sin-02.absolute.vpn", 0.775f, 0.510f, 128, 39),
        VpnNode("sao", "Sao Paulo", "Brazil", "BR", "169.150.219.12", "br-sao-01.absolute.vpn", 0.355f, 0.675f, 165, 27),
    )

    private val initialApps = listOf(
        OsApp(MiniAppId.BROWSER, "Absolute Browser", "Zero-telemetry web engine", "os.abs.browser", 1842, true),
        OsApp(MiniAppId.PHONE, "Phone", "Encrypted VoIP dialer", "os.abs.dialer", 142, true),
        OsApp(MiniAppId.MESSAGES, "Messages", "End-to-end sealed chat", "os.abs.signal", 318, true),
        OsApp(MiniAppId.CAMERA, "Camera", "EXIF-strip optical sensor", "os.abs.optics", 96, false),
        OsApp(MiniAppId.GALLERY, "Gallery", "Metadata-free media vault", "os.abs.vault.img", 214, false),
        OsApp(MiniAppId.MAPS, "Maps", "Offline vector cartography", "os.abs.atlas", 734, true),
        OsApp(MiniAppId.FILES, "Files", "AES-256 local storage", "os.abs.fs", 129, false),
        OsApp(MiniAppId.SETTINGS, "Settings", "System preferences & build", "os.abs.sys", 337, true),
    )

    private val initialWeekly = listOf(
        DailyThreatStat("MON", 520),
        DailyThreatStat("TUE", 690),
        DailyThreatStat("WED", 615),
        DailyThreatStat("THU", 840),
        DailyThreatStat("FRI", 760),
        DailyThreatStat("SAT", 645),
        DailyThreatStat("SUN", 742),
    )

    private val threatCatalog = listOf(
        Triple("telemetry.adnet.io", ThreatCategory.TRACKER, MiniAppId.BROWSER),
        Triple("pixel.metrics-cdn.net", ThreatCategory.AD, MiniAppId.BROWSER),
        Triple("fp.canvas-probe.org", ThreatCategory.FINGERPRINT, MiniAppId.BROWSER),
        Triple("graph.social-sdk.com", ThreatCategory.TRACKER, MiniAppId.MESSAGES),
        Triple("beacon.location-ping.co", ThreatCategory.DNS, MiniAppId.MAPS),
        Triple("crash.analytics-hub.dev", ThreatCategory.TRACKER, MiniAppId.SETTINGS),
        Triple("ads.banner-exchange.io", ThreatCategory.AD, MiniAppId.BROWSER),
        Triple("sync.cloud-telemetry.net", ThreatCategory.FIREWALL, MiniAppId.FILES),
        Triple("call.carrier-lookup.org", ThreatCategory.DNS, MiniAppId.PHONE),
        Triple("exif.geo-upload.cc", ThreatCategory.FIREWALL, MiniAppId.CAMERA),
        Triple("thumb.cdn-tracker.biz", ThreatCategory.TRACKER, MiniAppId.GALLERY),
    )

    private var logSequence = 100L
    private var messageSequence = 10L

    private val initialMessages = listOf(
        ChatMessage(1, "K. VANCE", "Key rotation verified on node CH-04.", "09:12", false),
        ChatMessage(2, "YOU", "Confirmed. Fingerprinting shield is locked.", "09:14", true),
        ChatMessage(3, "SEC-OPS", "Weekly block audit hit 99.4% containment.", "09:42", false),
    )

    private val _uiState = MutableStateFlow(
        AbsoluteUiState(
            nodes = initialNodes,
            apps = initialApps,
            weeklyStats = initialWeekly,
            totalBlocked = initialApps.sumOf { it.blockedCount } + 1000,
            blockLogs = buildInitialLogs(),
            chatMessages = initialMessages,
        )
    )
    val uiState: StateFlow<AbsoluteUiState> = _uiState.asStateFlow()

    init {
        startClockLoop()
        autoConnectVpnOnLaunch()
        startAmbientShieldFeed()
    }

    private fun buildInitialLogs(): List<BlockLogEntry> {
        val now = currentTimeShort()
        return listOf(
            BlockLogEntry(++logSequence, now, "Absolute Browser", "fp.canvas-probe.org", ThreatCategory.FINGERPRINT),
            BlockLogEntry(++logSequence, now, "Maps", "beacon.location-ping.co", ThreatCategory.DNS),
            BlockLogEntry(++logSequence, now, "Absolute Browser", "pixel.metrics-cdn.net", ThreatCategory.AD),
            BlockLogEntry(++logSequence, now, "Messages", "graph.social-sdk.com", ThreatCategory.TRACKER),
            BlockLogEntry(++logSequence, now, "Settings", "crash.analytics-hub.dev", ThreatCategory.TRACKER),
        )
    }

    private fun startClockLoop() {
        viewModelScope.launch {
            while (true) {
                val now = Date()
                val dayFmt = SimpleDateFormat("EEEE", Locale.US)
                val dateFmt = SimpleDateFormat("MMM dd", Locale.US)
                val hour24Fmt = SimpleDateFormat("HH", Locale.US)
                val hour12Fmt = SimpleDateFormat("hh", Locale.US)
                val minFmt = SimpleDateFormat("mm", Locale.US)
                val secFmt = SimpleDateFormat("ss", Locale.US)
                val amPmFmt = SimpleDateFormat("a", Locale.US)

                _uiState.update { state ->
                    val hour = if (state.is24HourClock) hour24Fmt.format(now) else hour12Fmt.format(now)
                    val nextSession = if (state.vpnState == VpnConnectionState.CONNECTED) {
                        state.vpnSessionSeconds + 1L
                    } else {
                        state.vpnSessionSeconds
                    }
                    state.copy(
                        dayOfWeek = dayFmt.format(now).uppercase(Locale.US),
                        dateLabel = dateFmt.format(now).uppercase(Locale.US),
                        hourText = hour,
                        minuteText = minFmt.format(now),
                        secondsValue = secFmt.format(now).toIntOrNull() ?: 0,
                        amPmLabel = amPmFmt.format(now).uppercase(Locale.US),
                        vpnSessionSeconds = nextSession,
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun autoConnectVpnOnLaunch() {
        viewModelScope.launch {
            delay(850L)
            if (_uiState.value.shieldToggles.autoConnectOnBoot) {
                _uiState.update {
                    it.copy(
                        vpnState = VpnConnectionState.CONNECTED,
                        vpnSessionSeconds = 0L,
                    )
                }
            } else {
                _uiState.update { it.copy(vpnState = VpnConnectionState.DISCONNECTED) }
            }
        }
    }

    private fun startAmbientShieldFeed() {
        viewModelScope.launch {
            while (true) {
                delay(Random.nextLong(4200L, 6800L))
                val state = _uiState.value
                if (state.vpnState == VpnConnectionState.CONNECTED &&
                    (state.shieldToggles.globalAdBlocker || state.shieldToggles.crossAppTrackerShield)
                ) {
                    recordBlockedThreat()
                }
            }
        }
    }

    fun selectTab(tab: OsTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun toggleTheme() {
        _uiState.update { it.copy(isDarkTheme = !it.isDarkTheme) }
    }

    fun toggleClockFormat() {
        _uiState.update { state ->
            val next24 = !state.is24HourClock
            val now = Date()
            val fmt = SimpleDateFormat(if (next24) "HH" else "hh", Locale.US)
            state.copy(is24HourClock = next24, hourText = fmt.format(now))
        }
    }

    fun toggleVpn() {
        val current = _uiState.value.vpnState
        when (current) {
            VpnConnectionState.CONNECTED, VpnConnectionState.CONNECTING -> {
                _uiState.update {
                    it.copy(vpnState = VpnConnectionState.DISCONNECTED, vpnSessionSeconds = 0L)
                }
            }
            VpnConnectionState.DISCONNECTED -> {
                _uiState.update { it.copy(vpnState = VpnConnectionState.CONNECTING) }
                viewModelScope.launch {
                    delay(900L)
                    _uiState.update {
                        it.copy(vpnState = VpnConnectionState.CONNECTED, vpnSessionSeconds = 0L)
                    }
                }
            }
        }
    }

    fun selectVpnNode(nodeId: String) {
        _uiState.update { state ->
            val node = state.nodes.find { it.id == nodeId } ?: return@update state
            state.copy(
                activeNodeId = node.id,
                vpnState = VpnConnectionState.CONNECTED,
                weather = state.weather.copy(city = node.city.uppercase(Locale.US)),
            )
        }
    }

    fun updateShieldToggle(transform: (ShieldToggles) -> ShieldToggles) {
        _uiState.update { it.copy(shieldToggles = transform(it.shieldToggles)) }
    }

    fun toggleAppFirewall(appId: MiniAppId) {
        _uiState.update { state ->
            val updated = state.apps.map { app ->
                if (app.id == appId) app.copy(firewallAllowed = !app.firewallAllowed) else app
            }
            state.copy(apps = updated)
        }
    }

    fun importOvpnContent(content: String, fileName: String, isSample: Boolean = false) {
        val parsed = OvpnParser.parse(content, fileName, isSample)
        _uiState.update { state ->
            state.copy(
                ovpnProfile = parsed,
                importMessage = "Loaded ${parsed.fileName} (${parsed.proto} ${parsed.remotePort})",
                vpnState = VpnConnectionState.CONNECTING,
            )
        }
        viewModelScope.launch {
            delay(750L)
            _uiState.update {
                it.copy(vpnState = VpnConnectionState.CONNECTED, vpnSessionSeconds = 0L)
            }
        }
    }

    fun loadSampleOvpn() {
        importOvpnContent(
            content = OvpnParser.SAMPLE_OVPN_CONTENT,
            fileName = "ch-zrh-04-absolute.ovpn",
            isSample = true,
        )
    }

    fun triggerTestBurst() {
        if (_uiState.value.burstInProgress) return
        viewModelScope.launch {
            _uiState.update { it.copy(burstInProgress = true) }
            repeat(12) {
                recordBlockedThreat()
                delay(110L)
            }
            _uiState.update { it.copy(burstInProgress = false) }
        }
    }

    private fun recordBlockedThreat() {
        val (domain, category, appId) = threatCatalog.random()
        val timeStr = currentTimeShort()
        _uiState.update { state ->
            val targetApp = state.apps.find { it.id == appId }
            val appName = targetApp?.name ?: "System"
            val updatedApps = state.apps.map {
                if (it.id == appId) it.copy(blockedCount = it.blockedCount + 1) else it
            }
            val updatedWeekly = state.weeklyStats.mapIndexed { idx, stat ->
                if (idx == state.weeklyStats.lastIndex) stat.copy(blocked = stat.blocked + 1) else stat
            }
            val entry = BlockLogEntry(++logSequence, timeStr, appName, domain, category)
            val updatedLogs = (listOf(entry) + state.blockLogs).take(18)
            state.copy(
                apps = updatedApps,
                weeklyStats = updatedWeekly,
                totalBlocked = state.totalBlocked + 1,
                blockLogs = updatedLogs,
                browserBlockedOnPage = if (appId == MiniAppId.BROWSER) {
                    state.browserBlockedOnPage + 1
                } else {
                    state.browserBlockedOnPage
                },
            )
        }
    }

    fun openSearch() {
        _uiState.update { it.copy(searchOpen = true, searchQuery = "") }
    }

    fun closeSearch() {
        _uiState.update { it.copy(searchOpen = false, searchQuery = "") }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun openMiniApp(id: MiniAppId) {
        _uiState.update { it.copy(activeMiniApp = id, searchOpen = false) }
    }

    fun closeMiniApp() {
        _uiState.update { it.copy(activeMiniApp = null, activeCallLabel = null) }
    }

    fun setBrowserUrl(url: String) {
        _uiState.update {
            it.copy(browserUrl = url, browserBlockedOnPage = Random.nextInt(8, 34))
        }
    }

    fun appendDialDigit(digit: String) {
        _uiState.update { state ->
            if (state.dialNumber.length < 15) state.copy(dialNumber = state.dialNumber + digit) else state
        }
    }

    fun deleteDialDigit() {
        _uiState.update { state ->
            if (state.dialNumber.isNotEmpty()) state.copy(dialNumber = state.dialNumber.dropLast(1)) else state
        }
    }

    fun toggleVoipCall() {
        _uiState.update { state ->
            if (state.activeCallLabel != null) {
                state.copy(activeCallLabel = null)
            } else {
                val target = state.dialNumber.ifBlank { "+41 44 580 09 11" }
                state.copy(activeCallLabel = target)
            }
        }
    }

    fun sendEncryptedMessage(text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val msg = ChatMessage(++messageSequence, "YOU", clean, currentTimeShort(), true)
        _uiState.update { state ->
            state.copy(chatMessages = state.chatMessages + msg)
        }
    }

    fun toggleCameraGrid() {
        _uiState.update { it.copy(cameraGridEnabled = !it.cameraGridEnabled) }
    }

    fun capturePhoto() {
        _uiState.update { it.copy(cameraShutterCount = it.cameraShutterCount + 1) }
    }

    fun resetFirewallRules() {
        _uiState.update { state ->
            state.copy(
                apps = state.apps.map { it.copy(firewallAllowed = true) },
                shieldToggles = ShieldToggles(),
            )
        }
    }

    fun clearImportMessage() {
        _uiState.update { it.copy(importMessage = null) }
    }

    private fun currentTimeShort(): String {
        return SimpleDateFormat("HH:mm:ss", Locale.US).format(Date())
    }
}
