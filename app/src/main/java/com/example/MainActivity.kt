package com.example

import android.app.Activity
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.model.OsTab
import com.example.model.VpnConnectionState
import com.example.ui.components.MiniAppBottomSheet
import com.example.ui.components.QuickSearchSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ShieldHubScreen
import com.example.ui.screens.WidgetsScreen
import com.example.ui.theme.AbsoluteOsTheme
import com.example.ui.theme.LocalAbsoluteColors
import com.example.viewmodel.AbsoluteViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AbsoluteOsApp()
        }
    }
}

@Composable
fun AbsoluteOsApp(
    viewModel: AbsoluteViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val pagerState = rememberPagerState(initialPage = OsTab.HOME.index, pageCount = { OsTab.entries.size })

    val ovpnLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val content = runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()
            if (!content.isNullOrBlank()) {
                val displayName = resolveDisplayName(context, uri)
                viewModel.importOvpnContent(content, displayName, isSample = false)
            }
        }
    }

    val launchOvpnPicker = {
        ovpnLauncher.launch(arrayOf("*/*"))
    }

    // Keep system bars legible against dark/light wallpaper
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !state.isDarkTheme
            controller.isAppearanceLightNavigationBars = !state.isDarkTheme
        }
    }

    // Sync pager -> ViewModel
    LaunchedEffect(pagerState.currentPage) {
        val target = OsTab.entries.firstOrNull { it.index == pagerState.currentPage } ?: OsTab.HOME
        if (target != state.currentTab) viewModel.selectTab(target)
    }

    // Show toast/snackbar for imported .ovpn configs
    LaunchedEffect(state.importMessage) {
        val msg = state.importMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearImportMessage()
    }

    val navigateToTab: (OsTab) -> Unit = { tab ->
        viewModel.selectTab(tab)
        scope.launch { pagerState.animateScrollToPage(tab.index) }
    }

    // Handle back button smoothly across sheets and tabs
    BackHandler(enabled = state.activeMiniApp != null || state.searchOpen || state.currentTab != OsTab.HOME) {
        when {
            state.activeMiniApp != null -> viewModel.closeMiniApp()
            state.searchOpen -> viewModel.closeSearch()
            state.currentTab != OsTab.HOME -> navigateToTab(OsTab.HOME)
        }
    }

    AbsoluteOsTheme(darkTheme = state.isDarkTheme) {
        val ext = LocalAbsoluteColors.current
        val wallpaperRes = if (state.isDarkTheme) {
            R.drawable.img_shoreline_dark_1798567239533
        } else {
            R.drawable.img_shoreline_light_1798567238064
        }
        val wallpaperPreview = if (LocalInspectionMode.current) painterResource(wallpaperRes) else null

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
        ) {
            // Full-bleed monochrome shoreline wallpaper
            AsyncImage(
                model = wallpaperRes,
                contentDescription = stringResource(
                    if (state.isDarkTheme) R.string.cd_wallpaper_dark else R.string.cd_wallpaper_light
                ),
                placeholder = wallpaperPreview,
                error = wallpaperPreview,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
            // Subtle readability scrim over wallpaper
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(ext.scrimTop, ext.scrimBottom),
                        )
                    )
            )

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars),
            ) {
                val isWide = maxWidth >= 700.dp

                if (isWide) {
                    // Expanded/tablet layout: phone canvas beside minimal quick-control rail
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .widthIn(max = 520.dp)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(32.dp))
                                .border(1.dp, ext.cardBorder, RoundedCornerShape(32.dp)),
                        ) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize(),
                            ) { page ->
                                when (page) {
                                    0 -> HomeScreen(
                                        state = state,
                                        onOpenSearch = viewModel::openSearch,
                                        onToggleTheme = viewModel::toggleTheme,
                                        onOpenShield = { navigateToTab(OsTab.SHIELD) },
                                        onLaunchApp = viewModel::openMiniApp,
                                    )
                                    1 -> WidgetsScreen(
                                        state = state,
                                        onToggleClockFormat = viewModel::toggleClockFormat,
                                        onSelectNode = viewModel::selectVpnNode,
                                    )
                                    else -> ShieldHubScreen(
                                        state = state,
                                        onToggleVpn = viewModel::toggleVpn,
                                        onImportOvpn = launchOvpnPicker,
                                        onLoadSampleOvpn = viewModel::loadSampleOvpn,
                                        onUpdateShield = viewModel::updateShieldToggle,
                                        onToggleAppFirewall = viewModel::toggleAppFirewall,
                                        onTriggerBurst = viewModel::triggerTestBurst,
                                    )
                                }
                            }
                        }

                        // Minimal Quick-Control Rail
                        QuickControlRail(
                            currentTab = state.currentTab,
                            isDarkTheme = state.isDarkTheme,
                            vpnConnected = state.vpnState == VpnConnectionState.CONNECTED,
                            onSelectTab = navigateToTab,
                            onToggleTheme = viewModel::toggleTheme,
                            onTriggerBurst = viewModel::triggerTestBurst,
                            onImportOvpn = launchOvpnPicker,
                            modifier = Modifier
                                .width(192.dp)
                                .navigationBarsPadding(),
                        )
                    }
                } else {
                    // Compact handheld layout: full-viewport swipeable OS + floating pill dock
                    Box(modifier = Modifier.fillMaxSize()) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                        ) { page ->
                            when (page) {
                                0 -> HomeScreen(
                                    state = state,
                                    onOpenSearch = viewModel::openSearch,
                                    onToggleTheme = viewModel::toggleTheme,
                                    onOpenShield = { navigateToTab(OsTab.SHIELD) },
                                    onLaunchApp = viewModel::openMiniApp,
                                )
                                1 -> WidgetsScreen(
                                    state = state,
                                    onToggleClockFormat = viewModel::toggleClockFormat,
                                    onSelectNode = viewModel::selectVpnNode,
                                )
                                else -> ShieldHubScreen(
                                    state = state,
                                    onToggleVpn = viewModel::toggleVpn,
                                    onImportOvpn = launchOvpnPicker,
                                    onLoadSampleOvpn = viewModel::loadSampleOvpn,
                                    onUpdateShield = viewModel::updateShieldToggle,
                                    onToggleAppFirewall = viewModel::toggleAppFirewall,
                                    onTriggerBurst = viewModel::triggerTestBurst,
                                )
                            }
                        }

                        // Floating monochrome bottom navigation pill
                        FloatingOsDock(
                            currentTab = state.currentTab,
                            vpnConnected = state.vpnState == VpnConnectionState.CONNECTED,
                            onSelectTab = navigateToTab,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 24.dp, vertical = 14.dp),
                        )
                    }
                }
            }

            // Snackbar overlay
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = 86.dp, start = 20.dp, end = 20.dp),
            )
        }

        // Quick Search Modal
        if (state.searchOpen) {
            QuickSearchSheet(
                query = state.searchQuery,
                apps = state.apps,
                onQueryChange = viewModel::updateSearchQuery,
                onDismiss = viewModel::closeSearch,
                onLaunchApp = viewModel::openMiniApp,
                onOpenShield = { navigateToTab(OsTab.SHIELD) },
            )
        }

        // Working in-OS Mini-App Sheets
        state.activeMiniApp?.let { appId ->
            MiniAppBottomSheet(
                appId = appId,
                state = state,
                onDismiss = viewModel::closeMiniApp,
                onSelectBrowserUrl = viewModel::setBrowserUrl,
                onTriggerBurst = viewModel::triggerTestBurst,
                onDialDigit = viewModel::appendDialDigit,
                onDialDelete = viewModel::deleteDialDigit,
                onToggleCall = viewModel::toggleVoipCall,
                onSendMessage = viewModel::sendEncryptedMessage,
                onToggleCameraGrid = viewModel::toggleCameraGrid,
                onCapturePhoto = viewModel::capturePhoto,
                onImportOvpn = launchOvpnPicker,
                onLoadSampleOvpn = viewModel::loadSampleOvpn,
                onToggleTheme = viewModel::toggleTheme,
                onToggleClockFormat = viewModel::toggleClockFormat,
                onResetFirewall = viewModel::resetFirewallRules,
            )
        }
    }
}

@Composable
private fun FloatingOsDock(
    currentTab: OsTab,
    vpnConnected: Boolean,
    onSelectTab: (OsTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAbsoluteColors.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 360.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(ext.darkHeader.copy(alpha = 0.92f))
            .border(1.dp, ext.cardBorder, RoundedCornerShape(32.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DockItem(
            icon = Icons.Filled.Home,
            label = "HOME",
            selected = currentTab == OsTab.HOME,
            showDot = false,
            onClick = { onSelectTab(OsTab.HOME) },
            testTag = "nav_home",
            modifier = Modifier.weight(1f),
        )
        DockItem(
            icon = Icons.Filled.Dashboard,
            label = "WIDGETS",
            selected = currentTab == OsTab.WIDGETS,
            showDot = false,
            onClick = { onSelectTab(OsTab.WIDGETS) },
            testTag = "nav_widgets",
            modifier = Modifier.weight(1f),
        )
        DockItem(
            icon = Icons.Filled.Shield,
            label = "SHIELD",
            selected = currentTab == OsTab.SHIELD,
            showDot = vpnConnected,
            onClick = { onSelectTab(OsTab.SHIELD) },
            testTag = "nav_shield",
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DockItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    showDot: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAbsoluteColors.current
    Row(
        modifier = modifier
            .testTag(testTag)
            .height(48.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) ext.accent else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else ext.darkHeaderText.copy(alpha = 0.65f),
                modifier = Modifier.size(18.dp),
            )
            if (showDot && !selected) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .align(Alignment.TopEnd)
                        .clip(CircleShape)
                        .background(ext.accent)
                )
            }
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else ext.darkHeaderText.copy(alpha = 0.65f),
            maxLines = 1,
        )
    }
}

@Composable
private fun QuickControlRail(
    currentTab: OsTab,
    isDarkTheme: Boolean,
    vpnConnected: Boolean,
    onSelectTab: (OsTab) -> Unit,
    onToggleTheme: () -> Unit,
    onTriggerBurst: () -> Unit,
    onImportOvpn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val ext = LocalAbsoluteColors.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(ext.cardGlass)
            .border(1.dp, ext.cardBorder, RoundedCornerShape(24.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("ABSOLUTE OS", style = MaterialTheme.typography.labelLarge, color = ext.accent)
        Text("QUICK RAIL", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)

        OsTab.entries.forEach { tab ->
            val selected = currentTab == tab
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) ext.accent else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                    .clickable { onSelectTab(tab) }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = when (tab) {
                        OsTab.HOME -> Icons.Filled.Home
                        OsTab.WIDGETS -> Icons.Filled.Dashboard
                        OsTab.SHIELD -> Icons.Filled.Shield
                    },
                    contentDescription = tab.label,
                    tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = tab.label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        HorizontalDivider(color = ext.cardBorder, thickness = 0.8.dp)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(if (isDarkTheme) "DARK" else "LIGHT", style = MaterialTheme.typography.labelSmall)
            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = if (isDarkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = stringResource(R.string.cd_theme_toggle),
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(ext.accentSoft)
                .border(1.dp, ext.accentBorder, RoundedCornerShape(12.dp))
                .clickable(onClick = onTriggerBurst)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Filled.Bolt, contentDescription = null, tint = ext.accent, modifier = Modifier.size(18.dp))
            Text("SIM BURST", style = MaterialTheme.typography.labelSmall, color = ext.accent)
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable(onClick = onImportOvpn)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Filled.FileOpen, contentDescription = stringResource(R.string.cd_import_ovpn), modifier = Modifier.size(18.dp))
            Text(".OVPN FILE", style = MaterialTheme.typography.labelSmall)
        }

        Text(
            text = if (vpnConnected) "● TUNNEL ACTIVE" else "○ STANDBY",
            style = MaterialTheme.typography.labelSmall,
            color = if (vpnConnected) ext.accent else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun resolveDisplayName(context: Context, uri: Uri): String {
    return runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
        }
    }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "profile.ovpn"
}
