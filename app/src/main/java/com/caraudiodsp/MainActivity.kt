package com.caraudiodsp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.caraudiodsp.model.AppSection
import com.caraudiodsp.model.FaultActionType
import com.caraudiodsp.model.FaultSeverity
import com.caraudiodsp.ui.components.AppSettingsView
import com.caraudiodsp.ui.components.CarAudioSplashScreen
import com.caraudiodsp.ui.components.DspProcessorView
import com.caraudiodsp.ui.components.EpicAmbientBackdrop
import com.caraudiodsp.ui.components.HomeDashboardView
import com.caraudiodsp.ui.components.MiniPlayerBar
import com.caraudiodsp.ui.components.PlayerView
import com.caraudiodsp.ui.components.VisualizerView
import com.caraudiodsp.ui.theme.CarAudioAppTheme
import com.caraudiodsp.viewmodel.CarAudioViewModel
import com.caraudiodsp.widget.WidgetUpdateHelper

class MainActivity : ComponentActivity() {
    private var requestedSectionRoute by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        requestedSectionRoute = intent?.getStringExtra(WidgetUpdateHelper.EXTRA_TARGET_SECTION)
        setContent {
            val viewModel: CarAudioViewModel = viewModel()
            val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()

            LaunchedEffect(requestedSectionRoute) {
                val route = requestedSectionRoute
                if (!route.isNullOrBlank()) {
                    val target = AppSection.entries.firstOrNull { it.route == route }
                    if (target != null) {
                        viewModel.selectSection(target)
                        viewModel.dismissSplashScreen()
                    }
                    requestedSectionRoute = null
                }
            }

            CarAudioAppTheme(themeType = currentTheme) {
                CarAudioAppRoot(viewModel = viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        requestedSectionRoute = intent.getStringExtra(WidgetUpdateHelper.EXTRA_TARGET_SECTION)
    }
}

private fun sectionIcon(section: AppSection): ImageVector = when (section) {
    AppSection.HOME -> Icons.Default.Home
    AppSection.PLAYER -> Icons.Default.PlayCircle
    AppSection.DSP -> Icons.Default.Equalizer
    AppSection.VISUALIZER -> Icons.Default.GraphicEq
    AppSection.SETTINGS -> Icons.Default.Settings
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarAudioAppRoot(
    viewModel: CarAudioViewModel
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentTheme by viewModel.currentTheme.collectAsStateWithLifecycle()
    val selectedSection by viewModel.selectedSection.collectAsStateWithLifecycle()
    val dspSettings by viewModel.dspSettings.collectAsStateWithLifecycle()
    val equalizerSettings by viewModel.equalizerSettings.collectAsStateWithLifecycle()
    val showSplashScreen by viewModel.showSplashScreen.collectAsStateWithLifecycle()
    val keepScreenOn by viewModel.keepScreenOn.collectAsStateWithLifecycle()
    val outputDeviceStatus by viewModel.outputDeviceStatus.collectAsStateWithLifecycle()
    val latestBannerAlert by viewModel.latestBannerAlert.collectAsStateWithLifecycle()
    val externalSession by viewModel.externalSessionState.collectAsStateWithLifecycle()
    val sessionArtwork by viewModel.sessionArtwork.collectAsStateWithLifecycle()
    val sourceAppIcon by viewModel.sourceAppIcon.collectAsStateWithLifecycle()
    val isAnyAudioPlaying by viewModel.isAnyAudioPlaying.collectAsStateWithLifecycle()

    var lastObservedNavRoute by remember { mutableStateOf<String?>(null) }

    val navigateToSection: (AppSection) -> Unit = { target ->
        viewModel.selectSection(target)
        val startDestId = runCatching { navController.graph.findStartDestination().id }.getOrNull()
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (!showSplashScreen && startDestId != null && currentRoute != target.route) {
            navController.navigate(target.route) {
                popUpTo(startDestId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    LaunchedEffect(selectedSection, showSplashScreen) {
        if (showSplashScreen) {
            lastObservedNavRoute = null
            return@LaunchedEffect
        }
        val startDestId = runCatching { navController.graph.findStartDestination().id }.getOrNull()
            ?: return@LaunchedEffect
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        if (currentRoute != selectedSection.route) {
            navController.navigate(selectedSection.route) {
                popUpTo(startDestId) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    LaunchedEffect(navBackStackEntry?.destination?.route, showSplashScreen) {
        if (showSplashScreen) return@LaunchedEffect
        val route = navBackStackEntry?.destination?.route ?: return@LaunchedEffect
        val previousRoute = lastObservedNavRoute
        lastObservedNavRoute = route
        if (previousRoute != null && route != previousRoute) {
            val matched = AppSection.entries.firstOrNull { it.route == route }
            if (matched != null && matched != selectedSection) {
                viewModel.selectSection(matched)
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> viewModel.setUiActive(true)
                Lifecycle.Event.ON_STOP -> viewModel.setUiActive(false)
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activity = context as? ComponentActivity
    LaunchedEffect(keepScreenOn) {
        if (keepScreenOn) {
            activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted -> viewModel.onNotificationPermissionResult(isGranted) }

    val requestNotificationPermission: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.onNotificationPermissionResult(true)
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        viewModel.onRecordAudioPermissionResult(isGranted)
        if (isGranted) viewModel.toggleMicRta(true)
    }

    val requestRecordAudioPermission: () -> Unit = {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMic) viewModel.onRecordAudioPermissionResult(true)
        else recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    val handleToggleMicRta: () -> Unit = {
        val hasMic = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasMic) viewModel.toggleMicRta(true)
        else recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    // SAF JSON Backup Export / Import Launchers
    val exportJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            try {
                val json = viewModel.exportBackupJsonString()
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            } catch (t: Throwable) {
                viewModel.reportSystemFault(
                    title = "Error al exportar respaldo JSON",
                    message = t.localizedMessage ?: "No se pudo escribir el archivo.",
                    severity = FaultSeverity.WARNING,
                    sendSystemNotification = false
                )
            }
        }
    }

    val importJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            try {
                val json = context.contentResolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader().readText()
                }.orEmpty()
                viewModel.importBackupJsonString(json)
            } catch (t: Throwable) {
                viewModel.reportSystemFault(
                    title = "Error al importar respaldo JSON",
                    message = t.localizedMessage ?: "No se pudo leer el archivo.",
                    severity = FaultSeverity.WARNING,
                    sendSystemNotification = false
                )
            }
        }
    }

    if (showSplashScreen) {
        CarAudioSplashScreen(
            theme = currentTheme,
            onEnterApp = { viewModel.dismissSplashScreen() }
        )
        return
    }

    val navSections = AppSection.entries

    EpicAmbientBackdrop(theme = currentTheme) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                topBar = {
                    Column {
                        TopAppBar(
                            title = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_car_audio_pro_logo),
                                        contentDescription = "Car Audio DSP Pro",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .border(
                                                1.3.dp,
                                                Brush.linearGradient(
                                                    listOf(currentTheme.silverDetailColor, currentTheme.primaryColor)
                                                ),
                                                CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = selectedSection.title,
                                            color = currentTheme.textColor,
                                            fontSize = 16.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (dspSettings.dspMasterEnabled) {
                                                "DSP ON • ${outputDeviceStatus.label}"
                                            } else {
                                                "BYPASS • ${outputDeviceStatus.label}"
                                            },
                                            color = if (dspSettings.dspMasterEnabled) currentTheme.accentColor else currentTheme.textSecondaryColor,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .padding(4.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (dspSettings.dspMasterEnabled) {
                                                    Brush.radialGradient(
                                                        listOf(
                                                            currentTheme.primaryColor.copy(alpha = 0.35f),
                                                            currentTheme.accentColor.copy(alpha = 0.16f)
                                                        )
                                                    )
                                                } else {
                                                    Brush.linearGradient(
                                                        listOf(currentTheme.cardColor, currentTheme.surfaceColor)
                                                    )
                                                }
                                            )
                                            .border(
                                                1.dp,
                                                if (dspSettings.dspMasterEnabled) currentTheme.accentColor.copy(alpha = 0.85f) else currentTheme.borderColor,
                                                CircleShape
                                            )
                                            .clickable { viewModel.toggleDspPower(!dspSettings.dspMasterEnabled) }
                                            .testTag("top_master_power_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PowerSettingsNew,
                                            contentDescription = "Encendido Maestro DSP",
                                            tint = if (dspSettings.dspMasterEnabled) currentTheme.accentColor else currentTheme.textSecondaryColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = currentTheme.surfaceColor.copy(alpha = 0.90f)
                            ),
                            windowInsets = WindowInsets.statusBars
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            currentTheme.primaryColor.copy(alpha = 0.60f),
                                            currentTheme.silverDetailColor.copy(alpha = 0.25f),
                                            currentTheme.accentColor.copy(alpha = 0.60f)
                                        )
                                    )
                                )
                        )
                    }
                },
                bottomBar = {
                    if (!useNavigationRail) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            AnimatedVisibility(
                                visible = isAnyAudioPlaying && selectedSection != AppSection.PLAYER,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                MiniPlayerBar(
                                    externalSession = externalSession,
                                    outputDeviceStatus = outputDeviceStatus,
                                    activePresetName = equalizerSettings.activePresetName,
                                    theme = currentTheme,
                                    onOpenPlayer = { navigateToSection(AppSection.PLAYER) },
                                    onTogglePlayPause = { viewModel.toggleSystemPlayPause() },
                                    onNextTrack = { viewModel.nextSystemTrack() },
                                    sessionArtwork = sessionArtwork,
                                    sourceAppIcon = sourceAppIcon
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(
                                                currentTheme.primaryColor.copy(alpha = 0.60f),
                                                currentTheme.silverDetailColor.copy(alpha = 0.25f),
                                                currentTheme.accentColor.copy(alpha = 0.60f)
                                            )
                                        )
                                    )
                            )
                            NavigationBar(
                                containerColor = currentTheme.surfaceColor.copy(alpha = 0.94f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .testTag("main_bottom_nav"),
                                tonalElevation = 8.dp
                            ) {
                                navSections.forEach { section ->
                                    val selected = selectedSection == section
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToSection(section) },
                                        icon = { Icon(sectionIcon(section), contentDescription = section.shortTitle) },
                                        label = {
                                            Text(
                                                text = section.shortTitle,
                                                fontSize = 9.5.sp,
                                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = currentTheme.onPrimaryColor,
                                            indicatorColor = currentTheme.primaryColor,
                                            selectedTextColor = currentTheme.accentColor,
                                            unselectedIconColor = currentTheme.textSecondaryColor,
                                            unselectedTextColor = currentTheme.textSecondaryColor
                                        ),
                                        modifier = Modifier.testTag("nav_tab_${section.route}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = currentTheme.surfaceColor.copy(alpha = 0.92f),
                            modifier = Modifier
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                                .testTag("tablet_navigation_rail")
                        ) {
                            navSections.forEach { section ->
                                NavigationRailItem(
                                    selected = selectedSection == section,
                                    onClick = { navigateToSection(section) },
                                    icon = { Icon(sectionIcon(section), contentDescription = section.title) },
                                    label = { Text(section.shortTitle, fontSize = 10.sp, maxLines = 1) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = currentTheme.onPrimaryColor,
                                        indicatorColor = currentTheme.primaryColor,
                                        selectedTextColor = currentTheme.accentColor,
                                        unselectedIconColor = currentTheme.textSecondaryColor,
                                        unselectedTextColor = currentTheme.textSecondaryColor
                                    ),
                                    modifier = Modifier.testTag("rail_tab_${section.route}")
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 860.dp)
                        ) {
                            AnimatedVisibility(
                                visible = latestBannerAlert != null,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                latestBannerAlert?.let { alert ->
                                    val sevColor = when (alert.severity) {
                                        FaultSeverity.ERROR -> currentTheme.errorColor
                                        FaultSeverity.WARNING -> currentTheme.clipAlertColor
                                        FaultSeverity.INFO -> currentTheme.accentColor
                                    }
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 6.dp)
                                            .testTag("fault_alert_banner"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = currentTheme.cardColor),
                                        border = BorderStroke(1.dp, sevColor)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = when (alert.severity) {
                                                    FaultSeverity.ERROR -> Icons.Default.Error
                                                    FaultSeverity.WARNING -> Icons.Default.Warning
                                                    FaultSeverity.INFO -> Icons.Default.Info
                                                },
                                                contentDescription = alert.title,
                                                tint = sevColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(alert.title, color = currentTheme.textColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                                Text(alert.message, color = currentTheme.textSecondaryColor, fontSize = 10.5.sp)
                                            }
                                            if (alert.actionLabel != null && alert.actionType != FaultActionType.NONE) {
                                                TextButton(
                                                    onClick = {
                                                        when (alert.actionType) {
                                                            FaultActionType.ENABLE_LIMITER -> viewModel.toggleLimiter(true)
                                                            FaultActionType.REQUEST_AUDIO_PERMISSION -> requestRecordAudioPermission()
                                                            FaultActionType.REQUEST_NOTIFICATION_PERMISSION -> requestNotificationPermission()
                                                            FaultActionType.OPEN_DIAGNOSTICS -> navigateToSection(AppSection.SETTINGS)
                                                            FaultActionType.NONE -> Unit
                                                        }
                                                        viewModel.dismissBannerAlert()
                                                    }
                                                ) {
                                                    Text(alert.actionLabel, color = currentTheme.accentColor, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            IconButton(onClick = { viewModel.dismissBannerAlert() }, modifier = Modifier.size(48.dp)) {
                                                Icon(Icons.Default.Close, contentDescription = "Cerrar alerta", tint = currentTheme.textSecondaryColor)
                                            }
                                        }
                                    }
                                }
                            }

                            val initialNavRoute = remember { selectedSection.route }
                            NavHost(
                                navController = navController,
                                startDestination = initialNavRoute,
                                enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 18 } },
                                exitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { -it / 24 } },
                                popEnterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 18 } },
                                popExitTransition = { fadeOut(tween(180)) + slideOutHorizontally(tween(180)) { it / 24 } },
                                modifier = Modifier.weight(1f)
                            ) {
                                composable(AppSection.HOME.route) {
                                    val capabilityReport by viewModel.capabilityReport.collectAsStateWithLifecycle()
                                    val bassMode by viewModel.bassMode.collectAsStateWithLifecycle()
                                    val eqPresets by viewModel.eqPresets.collectAsStateWithLifecycle()
                                    val bassEnergy by viewModel.bassEnergy.collectAsStateWithLifecycle()
                                    val midEnergy by viewModel.midEnergy.collectAsStateWithLifecycle()
                                    val trebleEnergy by viewModel.trebleEnergy.collectAsStateWithLifecycle()
                                    val liteVisuals by viewModel.liteVisualsEnabled.collectAsStateWithLifecycle()

                                    HomeDashboardView(
                                        theme = currentTheme,
                                        dspSettings = dspSettings,
                                        equalizerSettings = equalizerSettings,
                                        capabilityReport = capabilityReport,
                                        externalSession = externalSession,
                                        outputDeviceStatus = outputDeviceStatus,
                                        bassMode = bassMode,
                                        presets = eqPresets,
                                        bassEnergy = bassEnergy,
                                        midEnergy = midEnergy,
                                        trebleEnergy = trebleEnergy,
                                        liteVisuals = liteVisuals,
                                        onNavigateSection = navigateToSection,
                                        onTogglePlayPause = { viewModel.toggleSystemPlayPause() },
                                        onNextTrack = { viewModel.nextSystemTrack() },
                                        onPreviousTrack = { viewModel.previousSystemTrack() },
                                        onLaunchMusicApp = { viewModel.launchDeviceMusicApp() },
                                        onSelectBassMode = { viewModel.setBassMode(it) },
                                        onSelectPreset = { viewModel.selectPreset(it) },
                                        onToggleDspMaster = { viewModel.toggleDspMaster() },
                                        sessionArtwork = sessionArtwork,
                                        sourceAppIcon = sourceAppIcon
                                    )
                                }

                                composable(AppSection.PLAYER.route) {
                                    val sessionTarget by viewModel.sessionTarget.collectAsStateWithLifecycle()
                                    val volumeLevel by viewModel.volumeLevel.collectAsStateWithLifecycle()
                                    val bassEnergy by viewModel.bassEnergy.collectAsStateWithLifecycle()
                                    val midEnergy by viewModel.midEnergy.collectAsStateWithLifecycle()
                                    val trebleEnergy by viewModel.trebleEnergy.collectAsStateWithLifecycle()
                                    val liteVisuals by viewModel.liteVisualsEnabled.collectAsStateWithLifecycle()

                                    PlayerView(
                                        theme = currentTheme,
                                        externalSession = externalSession,
                                        sessionTarget = sessionTarget,
                                        outputDeviceStatus = outputDeviceStatus,
                                        volumeLevel = volumeLevel,
                                        bassEnergy = bassEnergy,
                                        midEnergy = midEnergy,
                                        trebleEnergy = trebleEnergy,
                                        liteVisuals = liteVisuals,
                                        onPlayPause = { viewModel.toggleSystemPlayPause() },
                                        onNext = { viewModel.nextSystemTrack() },
                                        onPrevious = { viewModel.previousSystemTrack() },
                                        onRefreshSession = { viewModel.refreshSystemSession() },
                                        onVolumeChange = { viewModel.setVolume(it) },
                                        onLaunchMusicApp = { viewModel.launchDeviceMusicApp() },
                                        onOpenDsp = { navigateToSection(AppSection.DSP) },
                                        onOpenVisualizer = { navigateToSection(AppSection.VISUALIZER) },
                                        sessionArtwork = sessionArtwork,
                                        sourceAppIcon = sourceAppIcon
                                    )
                                }

                                composable(AppSection.DSP.route) {
                                    val bassMode by viewModel.bassMode.collectAsStateWithLifecycle()
                                    val eqPresets by viewModel.eqPresets.collectAsStateWithLifecycle()
                                    val customProfiles by viewModel.customSoundProfiles.collectAsStateWithLifecycle()
                                    val capabilityReport by viewModel.capabilityReport.collectAsStateWithLifecycle()
                                    val bassEnergy by viewModel.bassEnergy.collectAsStateWithLifecycle()
                                    val trebleEnergy by viewModel.trebleEnergy.collectAsStateWithLifecycle()
                                    val liteVisuals by viewModel.liteVisualsEnabled.collectAsStateWithLifecycle()
                                    val abSlotA by viewModel.abSlotA.collectAsStateWithLifecycle()
                                    val abSlotB by viewModel.abSlotB.collectAsStateWithLifecycle()
                                    val activeAbSlot by viewModel.activeAbSlot.collectAsStateWithLifecycle()

                                    DspProcessorView(
                                        theme = currentTheme,
                                        dspSettings = dspSettings,
                                        equalizerSettings = equalizerSettings,
                                        bassMode = bassMode,
                                        eqPresets = eqPresets,
                                        customProfiles = customProfiles,
                                        capabilityReport = capabilityReport,
                                        isAnyAudioPlaying = isAnyAudioPlaying,
                                        bassEnergy = bassEnergy,
                                        trebleEnergy = trebleEnergy,
                                        liteVisuals = liteVisuals,
                                        abSlotA = abSlotA,
                                        abSlotB = abSlotB,
                                        activeAbSlot = activeAbSlot,
                                        onToggleDspMaster = { viewModel.toggleDspPower(it) },
                                        onToggleEqPower = { viewModel.toggleEqualizerPower(it) },
                                        onUpdateBand10 = { idx, gain -> viewModel.updateEqualizerBand10(idx, gain) },
                                        onUpdateBand31 = { idx, gain -> viewModel.updateEqualizerBand31(idx, gain) },
                                        onUpdateEqMasterGain = { viewModel.updateEqualizerMasterGain(it) },
                                        onUpdateParametricBand = { id, f, g, q, t, en ->
                                            viewModel.updateParametricBand(id, f, g, q, t, en)
                                        },
                                        onToggleParametricBand = { id, en -> viewModel.toggleParametricBand(id, en) },
                                        onResetEqFlat = { viewModel.resetEqualizerFlat() },
                                        onSelectBassMode = { viewModel.setBassMode(it) },
                                        onSetPreampGain = { viewModel.setDspPreampGain(it) },
                                        onSetBassGain = { viewModel.setDspBassGain(it) },
                                        onSetBassBoost = { en, db, hz -> viewModel.setBassBoost(en, db, hz) },
                                        onSetSubBass = { en, db, hz -> viewModel.setSubBass(en, db, hz) },
                                        onSetSubsonicFilter = { en, hz -> viewModel.setSubsonicFilter(en, hz) },
                                        onSetBassPunch = { viewModel.setBassPunch(it) },
                                        onSetFilterHpf = { en, hz, slope, q -> viewModel.setFilterHpf(en, hz, slope, q) },
                                        onSetFilterLpf = { en, hz, slope, q -> viewModel.setFilterLpf(en, hz, slope, q) },
                                        onSetBalancePan = { viewModel.setBalancePan(it) },
                                        onSetStereoWidth = { viewModel.setStereoWidth(it) },
                                        onSetLoudness = { en, db -> viewModel.setLoudness(en, db) },
                                        onSetHiResQuality = { viewModel.setHiResQuality(it) },
                                        onSetTubeWarmth = { viewModel.setTubeWarmth(it) },
                                        onSetPresence = { en, lvl -> viewModel.setPresence(en, lvl) },
                                        onSetClarity = { en, lvl -> viewModel.setClarity(en, lvl) },
                                        onSetExciter = { en, lvl -> viewModel.setExciter(en, lvl) },
                                        onToggleCompressor = { viewModel.toggleCompressor(it) },
                                        onSetCompressorParams = { th, rat, att, rel ->
                                            viewModel.setCompressorParams(th, rat, att, rel)
                                        },
                                        onToggleLimiter = { viewModel.toggleLimiter(it) },
                                        onSetLimiterCeiling = { viewModel.setLimiterCeiling(it) },
                                        onSelectPreset = { viewModel.selectPreset(it) },
                                        onDeletePreset = { viewModel.deletePreset(it) },
                                        onSaveSoundProfile = { name, desc -> viewModel.saveCustomSoundProfile(name, desc) },
                                        onApplySoundProfile = { viewModel.applyCustomSoundProfile(it) },
                                        onDeleteSoundProfile = { viewModel.deleteCustomSoundProfile(it) },
                                        onCaptureAbSlot = { viewModel.captureAbSlot(it) },
                                        onApplyAbSlot = { viewModel.applyAbSlot(it) },
                                        onToggleAbComparison = { viewModel.toggleAbComparison() },
                                        onSetMasterGain = { viewModel.setMasterGain(it) },
                                        onSetMidGain = { viewModel.setDspMidGain(it) },
                                        onSetTrebleGain = { viewModel.setDspTrebleGain(it) }
                                    )
                                }

                                composable(AppSection.VISUALIZER.route) {
                                    val rtaBands by viewModel.rtaBands.collectAsStateWithLifecycle()
                                    val oscilloscopeWave by viewModel.oscilloscopeWave.collectAsStateWithLifecycle()
                                    val leftVu by viewModel.leftVu.collectAsStateWithLifecycle()
                                    val rightVu by viewModel.rightVu.collectAsStateWithLifecycle()
                                    val rmsDb by viewModel.rmsDb.collectAsStateWithLifecycle()
                                    val splDb by viewModel.splDb.collectAsStateWithLifecycle()
                                    val isClippingDetected by viewModel.isClippingDetected.collectAsStateWithLifecycle()
                                    val clipEventsCount by viewModel.clipEventsCount.collectAsStateWithLifecycle()
                                    val isMicRta by viewModel.isMicRta.collectAsStateWithLifecycle()
                                    val bassEnergy by viewModel.bassEnergy.collectAsStateWithLifecycle()
                                    val midEnergy by viewModel.midEnergy.collectAsStateWithLifecycle()
                                    val trebleEnergy by viewModel.trebleEnergy.collectAsStateWithLifecycle()
                                    val liteVisuals by viewModel.liteVisualsEnabled.collectAsStateWithLifecycle()
                                    val powerTelemetry by viewModel.devicePowerTelemetry.collectAsStateWithLifecycle()
                                    val splWeighting by viewModel.splWeighting.collectAsStateWithLifecycle()

                                    VisualizerView(
                                        theme = currentTheme,
                                        rtaBands = rtaBands,
                                        oscilloscopeWave = oscilloscopeWave,
                                        leftVu = leftVu,
                                        rightVu = rightVu,
                                        rmsDb = rmsDb,
                                        splDb = splDb,
                                        isClippingDetected = isClippingDetected,
                                        clipEventsCount = clipEventsCount,
                                        isMicRtaActive = isMicRta,
                                        isAnyAudioPlaying = isAnyAudioPlaying,
                                        bassEnergy = bassEnergy,
                                        midEnergy = midEnergy,
                                        trebleEnergy = trebleEnergy,
                                        dspMasterEnabled = dspSettings.dspMasterEnabled,
                                        liteVisuals = liteVisuals,
                                        outputDeviceStatus = outputDeviceStatus,
                                        powerTelemetry = powerTelemetry,
                                        onToggleLiteVisuals = { viewModel.setLiteVisualsEnabled(it) },
                                        onToggleMicRta = {
                                            if (isMicRta) viewModel.toggleMicRta(false)
                                            else handleToggleMicRta()
                                        },
                                        onRefreshTelemetry = { viewModel.refreshDevicePowerTelemetry() },
                                        splWeighting = splWeighting,
                                        onSelectSplWeighting = { viewModel.setSplWeighting(it) }
                                    )
                                }

                                composable(AppSection.SETTINGS.route) {
                                    val liteVisuals by viewModel.liteVisualsEnabled.collectAsStateWithLifecycle()
                                    val sessionTarget by viewModel.sessionTarget.collectAsStateWithLifecycle()
                                    val capabilityReport by viewModel.capabilityReport.collectAsStateWithLifecycle()
                                    val hasRecordAudioPermission by viewModel.hasRecordAudioPermission.collectAsStateWithLifecycle()
                                    val hasNotificationPermission by viewModel.hasNotificationPermission.collectAsStateWithLifecycle()
                                    val faultAlerts by viewModel.faultAlerts.collectAsStateWithLifecycle()
                                    val autoProfileByOutput by viewModel.autoProfileByOutput.collectAsStateWithLifecycle()
                                    val savedOutputProfileKinds by viewModel.savedOutputProfileKinds.collectAsStateWithLifecycle()
                                    val backupStatusMessage by viewModel.backupStatusMessage.collectAsStateWithLifecycle()
                                    val updateCheckState by viewModel.updateCheckState.collectAsStateWithLifecycle()

                                    AppSettingsView(
                                        theme = currentTheme,
                                        liteVisuals = liteVisuals,
                                        onToggleLiteVisuals = { viewModel.setLiteVisualsEnabled(it) },
                                        keepScreenOn = keepScreenOn,
                                        onToggleKeepScreenOn = { viewModel.setKeepScreenOn(it) },
                                        onReplayIntro = { viewModel.openSplashScreen() },
                                        onResetDspDefaults = { viewModel.resetDspToDefaults() },
                                        outputDeviceStatus = outputDeviceStatus,
                                        sessionTarget = sessionTarget,
                                        capabilityReport = capabilityReport,
                                        hasAudioPermission = hasRecordAudioPermission,
                                        hasNotificationPermission = hasNotificationPermission,
                                        faultAlerts = faultAlerts,
                                        onRequestNotificationPermission = requestNotificationPermission,
                                        onRequestAudioPermission = requestRecordAudioPermission,
                                        onRefreshDiagnostics = { viewModel.refreshSystemHealth() },
                                        onClearFaults = { viewModel.clearFaultHistory() },
                                        autoProfileByOutput = autoProfileByOutput,
                                        onToggleAutoProfileByOutput = { viewModel.setAutoProfileByOutput(it) },
                                        savedOutputProfileKinds = savedOutputProfileKinds,
                                        onSaveProfileForCurrentOutput = { viewModel.saveProfileForCurrentOutput() },
                                        onClearProfileForOutput = { viewModel.clearProfileForOutput(it) },
                                        onExportJsonBackup = {
                                            exportJsonLauncher.launch("car_audio_dsp_pro_backup.json")
                                        },
                                        onImportJsonBackup = {
                                            importJsonLauncher.launch(arrayOf("application/json", "text/plain"))
                                        },
                                        backupStatusMessage = backupStatusMessage,
                                        onClearBackupStatus = { viewModel.clearBackupStatus() },
                                        updateCheckState = updateCheckState,
                                        onCheckForUpdates = { viewModel.checkForUpdates() }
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
