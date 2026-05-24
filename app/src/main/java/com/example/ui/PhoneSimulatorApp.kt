package com.example.ui

import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppItem
import com.example.model.ChatMessage
import com.example.model.NoteItem
import com.example.viewmodel.PhoneViewModel
import kotlinx.coroutines.launch
import kotlin.math.sin

// --- Helper representation mapping names to Icons ---
fun mapIconNameToVector(name: String): ImageVector {
    return when (name) {
        "SmartAssistant" -> Icons.Filled.AutoAwesome
        "Calculate" -> Icons.Filled.Calculate
        "EditNote" -> Icons.Filled.EditNote
        "Language" -> Icons.Filled.Language
        "SportsEsports" -> Icons.Filled.SportsEsports
        "SelfImprovement" -> Icons.Filled.SelfImprovement
        "PlayStore" -> Icons.Filled.PlayArrow
        "Settings" -> Icons.Filled.Settings
        "Phone" -> Icons.Filled.Phone
        "YouTube" -> Icons.Filled.SmartDisplay
        else -> Icons.Filled.Apps
    }
}

// Wallpaper gradient builder
fun getWallpaperGradient(index: Int): Brush {
    val activeList = when (index) {
        0 -> listOf(Color(0xFFD0BCFF), Color(0xFFEADDFF), Color(0xFFB69DF8)) // Vibrant Pastel Lavender (Flagship Theme)
        1 -> listOf(Color(0xFFFCD5CE), Color(0xFFF8EDEB), Color(0xFFFFAF7B)) // Peach Sunrise
        2 -> listOf(Color(0xFFFFB5A7), Color(0xFFEADDFF), Color(0xFFB69DF8)) // Soft Cotton Candy
        else -> listOf(Color(0xFF0F2027), Color(0xFF203A43), Color(0xFF2C5364)) // Aurora Deep
    }
    return Brush.linearGradient(activeList)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneSimulatorApp(viewModel: PhoneViewModel) {
    val currentTime by viewModel.currentTime.collectAsState()
    val batteryLevel by viewModel.batteryLevel.collectAsState()
    val isCharging by viewModel.isCharging.collectAsState()
    val brightness by viewModel.brightness.collectAsState()
    val wallpaperIdx by viewModel.wallpaperIndex.collectAsState()
    val isStatusBarExpanded by viewModel.isStatusBarExpanded.collectAsState()

    // Quick toggles
    val wifiEnabled by viewModel.wifiEnabled.collectAsState()
    val bluetoothEnabled by viewModel.bluetoothEnabled.collectAsState()
    val locationEnabled by viewModel.locationEnabled.collectAsState()
    val soundEnabled by viewModel.soundEnabled.collectAsState()
    val darkTheme by viewModel.darkThemeEnabled.collectAsState()
    val flashlight by viewModel.flashlightEnabled.collectAsState()
    val airplaneMode by viewModel.airplaneModeEnabled.collectAsState()

    // Security
    val isLocked by viewModel.isLocked.collectAsState()
    val lockPIN by viewModel.lockscreenPin.collectAsState()
    val enteredPIN by viewModel.enteredPin.collectAsState()
    val isPinIncorrect by viewModel.isPinIncorrect.collectAsState()

    // Launcher Installed
    val installedApps by viewModel.installedApps.collectAsState()
    val playStoreApps by viewModel.playStoreApps.collectAsState()
    val currentOpenAppId by viewModel.currentOpenAppId.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val backgroundBrush = getWallpaperGradient(wallpaperIdx)
    val scope = rememberCoroutineScope()

    var isRebuilding by remember { mutableStateOf(false) }

    // Render DIRECTLY onto the screen without any outer simulator frame or wrapper
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(backgroundBrush)
    ) {
        // Interactive desktop wallpaper content
        Column(modifier = Modifier.fillMaxSize()) {
            // Space for status bar
            Spacer(modifier = Modifier.height(30.dp))

            // Simulated Main Content
            Box(modifier = Modifier.weight(1f)) {
                if (isLocked) {
                    LockscreenView(
                        viewModel = viewModel,
                        currentTime = currentTime,
                        lockPIN = lockPIN,
                        enteredPIN = enteredPIN,
                        isPinIncorrect = isPinIncorrect,
                        batteryLevel = batteryLevel
                    )
                } else {
                    // Home Screen or Open App
                    AnimatedContent(
                        targetState = currentOpenAppId,
                        transitionSpec = {
                            fadeIn(animationSpec = tween(250)) togetherWith fadeOut(animationSpec = tween(200))
                        },
                        label = "AppTransition"
                    ) { app ->
                        if (app == null) {
                            HomeScreenGrid(
                                viewModel = viewModel,
                                installedApps = installedApps,
                                playStoreApps = playStoreApps,
                                currentTime = currentTime
                            )
                        } else {
                            AppContainer(
                                appId = app,
                                viewModel = viewModel,
                                playStoreApps = playStoreApps
                            )
                        }
                    }
                }
            }

            // Bottom Navigation Bar Pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .clickable { viewModel.closeActiveApp() },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(80.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(2.5.dp))
                        .background(Color.White.copy(alpha = 0.6f))
                )
            }
        }

        // Interactive Dropdown System Shade
        QuickSettingsShade(
            expanded = isStatusBarExpanded,
            onDismiss = { viewModel.setStatusBarExpanded(false) },
            viewModel = viewModel,
            wifi = wifiEnabled,
            bluetooth = bluetoothEnabled,
            location = locationEnabled,
            sound = soundEnabled,
            darkTheme = darkTheme,
            flashlight = flashlight,
            airplane = airplaneMode,
            brightness = brightness,
            notifications = notifications,
            battery = batteryLevel
        )

        // Unified Status Bar on Top
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(Color.Black.copy(alpha = 0.25f))
                .clickable { viewModel.setStatusBarExpanded(true) }
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = currentTime,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.testTag("status_bar_clock")
            )

            // Top center dynamic camera pill (acts like a nice modern dynamic island/punch-hole!)
            Box(
                modifier = Modifier
                    .width(62.dp)
                    .height(18.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color.Black),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(5.dp)) {
                    drawCircle(Color(0xFF0A2B4E), radius = size.minDimension / 2)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (wifiEnabled) {
                    Icon(
                        imageVector = Icons.Default.Wifi,
                        contentDescription = "WiFi Connected",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                if (airplaneMode) {
                    Icon(
                        imageVector = Icons.Default.AirplaneTicket,
                        contentDescription = "Airplane Mode",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Icon(
                    imageVector = when {
                        batteryLevel > 80 -> Icons.Default.BatteryFull
                        batteryLevel > 30 -> Icons.Default.Battery4Bar
                        else -> Icons.Default.BatteryAlert
                    },
                    contentDescription = "Battery Status",
                    tint = if (batteryLevel < 20) Color.Red else Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
                Text(
                    text = "$batteryLevel%",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        // Action Volume / Flashlight overlay
        if (flashlight) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Yellow.copy(alpha = 0.08f))
                    .pointerInput(Unit) {}
            )
        }

        // Screen brightness DIM Overlay filter
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = (1f - brightness) * 0.72f))
                .pointerInput(Unit) {}
        )
    }
}

// --- Home Screen View ---
@Composable
fun HomeScreenGrid(
    viewModel: PhoneViewModel,
    installedApps: List<AppItem>,
    playStoreApps: List<AppItem>,
    currentTime: String
) {
    var searchInput by remember { mutableStateOf("") }
    val wallpaperIdx by viewModel.wallpaperIndex.collectAsState()

    val isLight = wallpaperIdx == 0 || wallpaperIdx == 1
    val textColor = if (isLight) Color(0xFF21005D) else Color.White
    val secondaryTextColor = if (isLight) Color(0xFF21005D).copy(alpha = 0.75f) else Color.White.copy(alpha = 0.85f)
    val labelColor = if (isLight) Color(0xFF21005D).copy(alpha = 0.65f) else Color.White.copy(alpha = 0.6f)
    val textShadow = if (isLight) null else Shadow(Color.Black, blurRadius = 3f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Small decorative Top Clock widget
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = currentTime,
            color = textColor,
            fontSize = 42.sp,
            fontWeight = FontWeight.Light,
            style = androidx.compose.ui.text.TextStyle(
                shadow = textShadow
            )
        )
        Text(
            text = "Saturday, May 23",
            color = secondaryTextColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        // Integrated Google Search Bar Widget styled perfectly matching the design HTML
        TextField(
            value = searchInput,
            onValueChange = { searchInput = it },
            placeholder = { Text("Search virtual web...", color = if (isLight) Color(0xFF21005D).copy(alpha = 0.61f) else Color.White.copy(alpha = 0.6f)) },
            leadingIcon = { 
                Icon(
                    imageVector = Icons.Default.Search, 
                    contentDescription = "Search", 
                    tint = if (isLight) Color(0xFF21005D).copy(alpha = 0.65f) else Color.LightGray
                ) 
            },
            trailingIcon = {
                if (searchInput.isNotEmpty()) {
                    IconButton(onClick = { searchInput = "" }) {
                        Icon(
                            imageVector = Icons.Default.Clear, 
                            contentDescription = "Clear", 
                            tint = if (isLight) Color(0xFF21005D) else Color.White
                        )
                    }
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                if (searchInput.isNotBlank()) {
                    viewModel.openApp("com.instabrowse.web")
                    viewModel.searchBrowser(searchInput)
                    searchInput = ""
                }
            }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = if (isLight) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.45f),
                unfocusedContainerColor = if (isLight) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.35f),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = textColor,
                unfocusedTextColor = textColor
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .border(1.dp, if (isLight) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f), RoundedCornerShape(24.dp))
                .testTag("launcher_search_bar")
        )

        Spacer(modifier = Modifier.height(28.dp))

        // System Core shortcuts
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            AppShortcutIcon(name = "Play Store", iconVec = Icons.Default.PlayArrow, color = Color(0xFF00E676), textColor = textColor) {
                viewModel.openApp("play_store")
            }
            AppShortcutIcon(name = "Google", iconVec = Icons.Default.Language, color = Color(0xFF4285F4), textColor = textColor) {
                viewModel.openApp("com.instabrowse.web")
            }
            AppShortcutIcon(name = "Settings", iconVec = Icons.Default.Settings, color = Color(0xFF9E9E9E), textColor = textColor) {
                viewModel.openApp("settings")
            }
            AppShortcutIcon(name = "Dialer", iconVec = Icons.Default.Phone, color = Color(0xFF00B0FF), textColor = textColor) {
                viewModel.openApp("dialer")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Grid listing Installed apps from Play Store, or Empty Dotted placeholders for downloadable apps
        Text(
            text = "Downloaded Apps",
            color = labelColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(vertical = 4.dp, horizontal = 4.dp)
        )

        Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
            val virtualAppsList = playStoreApps
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(top = 8.dp)
            ) {
                items(virtualAppsList) { app ->
                    val vector = mapIconNameToVector(app.iconName)
                    if (app.isInstalled) {
                        AppShortcutIcon(
                            name = app.name,
                            iconVec = vector,
                            textColor = textColor,
                            color = when (app.category) {
                                "AI & Chat" -> Color(0xFFAB47BC)
                                "Games" -> Color(0xFFFF7043)
                                "Productivity" -> Color(0xFFFFCA28)
                                else -> Color(0xFF26A69A)
                            }
                        ) {
                            viewModel.openApp(app.id)
                        }
                    } else {
                        // Placeholders indicating available download items
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.openApp("play_store")
                                    viewModel.setPlayStoreSelectedApp(app.id)
                                }
                                .padding(vertical = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isLight) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.25f))
                                    .border(
                                        width = 1.dp,
                                        brush = Brush.linearGradient(listOf(if (isLight) Color.White.copy(0.45f) else Color.White.copy(0.12f), Color.Transparent)),
                                        shape = RoundedCornerShape(14.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = vector,
                                    contentDescription = "Not Installed",
                                    tint = if (isLight) Color(0xFF21005D).copy(alpha = 0.35f) else Color.White.copy(alpha = 0.25f),
                                    modifier = Modifier.size(22.dp)
                                )
                                // Tiny plus symbol to download represent
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = 2.dp, y = 2.dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF6750A4)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Install App",
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                             }
                             Spacer(modifier = Modifier.height(6.dp))
                             Text(
                                 text = app.name,
                                 color = if (isLight) Color(0xFF21005D).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.5f),
                                 fontSize = 10.sp,
                                 maxLines = 1,
                                 overflow = TextOverflow.Ellipsis,
                                 textAlign = TextAlign.Center
                             )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AppShortcutIcon(
    name: String,
    iconVec: ImageVector,
    color: Color,
    textColor: Color = Color.White,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.radialGradient(listOf(color.copy(alpha = 0.85f), color.copy(alpha = 0.55f))))
                .shadow(4.dp, RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = iconVec,
                contentDescription = name,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            color = textColor,
            fontSize = 11.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(64.dp)
        )
    }
}

// --- App Container Frame ---
@Composable
fun AppContainer(
    appId: String,
    viewModel: PhoneViewModel,
    playStoreApps: List<AppItem>
) {
    val appTitle = when (appId) {
        "play_store" -> "Google Play Store"
        "com.youtube" -> "YouTube"
        "settings" -> "Device Settings"
        "dialer" -> "Phone Calling"
        "com.assistant.ai" -> "Gemini Chat"
        "com.retro.calculator" -> "Glass Calculator"
        "com.aipad.notes" -> "My AIPad"
        "com.instabrowse.web" -> "InstaBrowse URL"
        "com.colorpong.game" -> "Neon Games: Pong"
        "com.zengarden" -> "Self Zen Garden"
        else -> AppItem.getPlayStoreApps().find { it.id == appId }?.name ?: "Application"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF17171C))
    ) {
        // App header containing close triggers
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.dp)
                .background(Color(0xFF23232C))
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = { viewModel.closeActiveApp() },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Exit to Desktop",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = appTitle,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (appId != "play_store" && appId != "settings" && appId != "dialer" && appId != "com.instabrowse.web") {
                IconButton(
                    onClick = { viewModel.uninstallApp(appId) },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Uninstall",
                        tint = Color.Red.copy(0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Divider(color = Color.White.copy(0.08f), thickness = 1.dp)

        // Frame Applets
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            when (appId) {
                "play_store" -> PlayStoreApplet(viewModel = viewModel)
                "com.youtube" -> YouTubeApplet(viewModel = viewModel)
                "settings" -> SettingsApplet(viewModel = viewModel)
                "dialer" -> DialerApplet(viewModel = viewModel)
                "com.assistant.ai" -> GeminiAssistantApplet(viewModel = viewModel)
                "com.retro.calculator" -> CalculatorApplet()
                "com.aipad.notes" -> NotesApplet(viewModel = viewModel)
                "com.instabrowse.web" -> BrowserApplet(viewModel = viewModel)
                "com.colorpong.game" -> PongGameApplet(viewModel = viewModel)
                "com.zengarden" -> ZenBreathingApplet(viewModel = viewModel)
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Android,
                            contentDescription = "No Workspace",
                            tint = Color.Gray,
                            modifier = Modifier.size(62.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Simulated App Workspace Active", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// --- Applet 1: Play Store ---
@Composable
fun PlayStoreApplet(viewModel: PhoneViewModel) {
    val playStoreApps by viewModel.playStoreApps.collectAsState()
    val selectedAppId by viewModel.selectedPlayStoreAppId.collectAsState()
    val isGoogleSignedIn by viewModel.isGoogleSignedIn.collectAsState()
    val googleEmail by viewModel.googleEmail.collectAsState()
    val googleName by viewModel.googleName.collectAsState()

    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var emailError by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var showProfileModal by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    if (!isGoogleSignedIn) {
        // Render Google play services Sign In layout
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFEF7FF)) // Classic Light Material Google Page
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(20.dp))
            
            // Colorful Google "G" representation
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .shadow(4.dp, CircleShape)
                    .border(1.dp, Color(0xFFEADDFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "G",
                    color = Color(0xFF6750A4), // Deep Purple Accent Cohesive Theme
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Sign in with Google",
                color = Color(0xFF1D1B20),
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(
                text = "Access Google Play Services, download virtual applications, and backup user app data safely.",
                color = Color(0xFF49454F),
                fontSize = 11.sp,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (isVerifying) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF6750A4),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        text = "Verifying with Google Play Services...",
                        color = Color(0xFF49454F),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                // Email input
                OutlinedTextField(
                    value = emailInput,
                    onValueChange = { 
                        emailInput = it
                        emailError = null
                    },
                    label = { Text("Email (e.g. user@gmail.com)") },
                    isError = emailError != null,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFF79747E),
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F),
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("google_email_input")
                )
                if (emailError != null) {
                    Text(emailError!!, color = Color.Red, fontSize = 11.sp, modifier = Modifier.align(Alignment.Start))
                }

                // Name input
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { 
                        nameInput = it
                        nameError = null
                    },
                    label = { Text("Display Name") },
                    isError = nameError != null,
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6750A4),
                        unfocusedBorderColor = Color(0xFF79747E),
                        focusedLabelColor = Color(0xFF6750A4),
                        unfocusedLabelColor = Color(0xFF49454F),
                        focusedTextColor = Color(0xFF1D1B20),
                        unfocusedTextColor = Color(0xFF1D1B20)
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("google_name_input")
                )
                if (nameError != null) {
                    Text(nameError!!, color = Color.Red, fontSize = 11.sp, modifier = Modifier.align(Alignment.Start))
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Actions Button Row
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Button(
                        onClick = {
                            if (emailInput.isBlank()) {
                                emailError = "Email cannot be blank"
                            } else if (!emailInput.contains("@") || !emailInput.contains(".")) {
                                emailError = "Invalid email formatting"
                            }
                            if (nameInput.isBlank()) {
                                nameError = "Name cannot be blank"
                            }

                            if (emailError == null && nameError == null && emailInput.isNotBlank() && nameInput.isNotBlank()) {
                                scope.launch {
                                    isVerifying = true
                                    delay(1600)
                                    isVerifying = false
                                    viewModel.googleSignIn(emailInput.trim(), nameInput.trim())
                                    emailInput = ""
                                    nameInput = ""
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF6750A4)
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("google_login_next_button")
                    ) {
                        Text("Connect Google Service Account", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    TextButton(
                        onClick = {
                            scope.launch {
                                isVerifying = true
                                delay(1200)
                                isVerifying = false
                                viewModel.googleSignIn("aistudio.coder@gmail.com", "Studio Coder")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().testTag("google_sandbox_auth_button")
                    ) {
                        Text("⚡ Instant Developer Sandbox Sign-In", color = Color(0xFF6750A4), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    } else {
        // Signed In Main view wraps catalog details and app listing list.
        Box(modifier = Modifier.fillMaxSize()) {
            if (selectedAppId != null) {
                val app = playStoreApps.find { it.id == selectedAppId }
                if (app != null) {
                    // App Details View page inside simulated store
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF101014))
                            .padding(16.dp)
                    ) {
                        item {
                            Row(
                                modifier = Modifier.clickable { viewModel.setPlayStoreSelectedApp(null) },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Search results / Main catalog", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(0.08f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = mapIconNameToVector(app.iconName),
                                        contentDescription = app.name,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(42.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = app.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                    Text(text = app.developer, color = Color.LightGray, fontSize = 12.sp)
                                    Text(text = app.category, color = Color.Gray, fontSize = 11.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        item {
                            // Ratings row
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${app.rating} ★", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Rating", color = Color.Gray, fontSize = 10.sp)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(app.size, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Download Size", color = Color.Gray, fontSize = 10.sp)
                                }
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(app.downloadCount, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text("Downloads", color = Color.Gray, fontSize = 10.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        item {
                            // Installation status button triggers
                            if (app.isInstalled) {
                                Button(
                                    onClick = { viewModel.openApp(app.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("OPEN APP", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            } else if (app.isDownloading) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    LinearProgressIndicator(
                                        progress = app.installProgress,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                            .clip(RoundedCornerShape(4.dp)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = Color.DarkGray
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "Downloading... ${(app.installProgress * 100).toInt()}%",
                                        color = Color.LightGray,
                                        fontSize = 11.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            } else {
                                Button(
                                    onClick = { viewModel.installApp(app.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("INSTALL VIRTUAL APP", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        item {
                            Text("About this app", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(text = app.description, color = Color.LightGray, fontSize = 12.sp, lineHeight = 16.sp)
                        }
                    }
                }
            } else {
                // Main Play Store View. Show a searchable looking header and listings
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF13131A))
                        .padding(12.dp)
                ) {
                    item {
                        // Play Store Header Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .clip(RoundedCornerShape(24.dp))
                                // Highlight matching color
                                .background(Color(0xFF1F1F26))
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search icon",
                                    tint = Color.LightGray,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Search simulations...",
                                    color = Color.LightGray,
                                    fontSize = 13.sp
                                )
                            }

                            // Google Profile Account Button Avatar
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF6750A4))
                                    .clickable { showProfileModal = true }
                                    .testTag("google_profile_avatar_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                val letter = if (googleName.isNotEmpty()) googleName.take(1).uppercase() else "G"
                                Text(
                                    text = letter,
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            "Featured Simulations",
                            color = Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    items(playStoreApps) { app ->
                        Card(
                            onClick = { viewModel.setPlayStoreSelectedApp(app.id) },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1F26)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 5.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color.White.copy(0.06f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = mapIconNameToVector(app.iconName),
                                        contentDescription = app.name,
                                        tint = Color(0xFFFF9800),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = app.name, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                    Text(text = app.developer, color = Color.Gray, fontSize = 10.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${app.rating} ★", color = Color(0xFFFFD54F), fontSize = 10.sp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(app.size, color = Color.Gray, fontSize = 10.sp)
                                    }
                                }

                                if (app.isInstalled) {
                                    Text(
                                        "Installed",
                                        color = Color(0xFF00E676),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = "Download link",
                                        tint = Color.LightGray,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Beautiful bounds-restricted Floating Google Service account options Dialog overlay
            if (showProfileModal) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.6f))
                        .clickable { showProfileModal = false },
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .wrapContentHeight()
                            .clickable(enabled = false) {}, // prevent click-through
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1F1B24)),
                        shape = RoundedCornerShape(24.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Header Google Account Play Services
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color.White),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("G", color = Color(0xFF6750A4), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "Google Account Info",
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // User info panel
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.White.copy(0.04f))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF6750A4)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val letter = if (googleName.isNotEmpty()) googleName.take(1).uppercase() else "G"
                                    Text(
                                        text = letter,
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column {
                                    Text(googleName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(googleEmail, color = Color.Gray, fontSize = 11.sp)
                                }
                            }

                            // Info details
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                RowDividerValue("Play Services", "Active • Sandbox API 36")
                                RowDividerValue("Play Protect", "Shield Synced 🛡️")
                                RowDividerValue("Storage Quota", "15 GB Virtual Google Drive")
                            }

                            // Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                TextButton(
                                    onClick = { 
                                        viewModel.googleSignOut()
                                        showProfileModal = false
                                    },
                                    colors = ButtonDefaults.textButtonColors(contentColor = Color.Red.copy(0.8f))
                                ) {
                                    Text("SIGN OUT", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                Button(
                                    onClick = { showProfileModal = false },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4))
                                ) {
                                    Text("Done", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Applet 2: Device Settings ---
@Composable
fun SettingsApplet(viewModel: PhoneViewModel) {
    val wallpaperIdx by viewModel.wallpaperIndex.collectAsState()
    val isLocked by viewModel.isLocked.collectAsState()
    val lockPIN by viewModel.lockscreenPin.collectAsState()
    var pinTextSource by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111115))
            .padding(16.dp)
    ) {
        item {
            Text("Simulator Customizer", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
        }

        item {
            // Wallpaper Selection Cards
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A22)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Select Background Graphic", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        for (i in 0..3) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(getWallpaperGradient(i))
                                    .border(
                                        width = if (wallpaperIdx == i) 2.dp else 1.dp,
                                        color = if (wallpaperIdx == i) MaterialTheme.colorScheme.primary else Color.Transparent,
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable {
                                        // Change wallpaper direct
                                        repeat((i - wallpaperIdx + 4) % 4) {
                                            viewModel.changeWallpaper()
                                        }
                                    }
                            )
                        }
                    }
                }
            }
        }

        item {
            // Device LOCK / PIN code Settings
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A22)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Device PIN Code Lock", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Currently: ${if (lockPIN.isEmpty()) "Slide to unlock (No PIN code)" else "Locked via PIN: `$lockPIN`"}",
                        color = Color.LightGray,
                        fontSize = 11.sp
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    TextField(
                        value = pinTextSource,
                        onValueChange = { input ->
                            if (input.all { it.isDigit() } && input.length <= 4) {
                                pinTextSource = input
                            }
                        },
                        placeholder = { Text("Enter 4-digit PIN", fontSize = 11.sp, color = Color.Gray) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Black.copy(0.2f),
                            unfocusedContainerColor = Color.Black.copy(0.2f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = {
                            viewModel.setPinCode("")
                            pinTextSource = ""
                        }) {
                            Text("REMOVE PIN", color = Color.Red.copy(alpha = 0.8f), fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                if (pinTextSource.length == 4) {
                                    viewModel.setPinCode(pinTextSource)
                                    pinTextSource = ""
                                }
                            },
                            enabled = pinTextSource.length == 4,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("SAVE PIN", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        item {
            // Simulator Specs Section
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A22)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Virtual Smartphone Specs", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    RowDividerValue("Model Name", "AStudio Emulator v2")
                    RowDividerValue("Processor Size", "Octa-Core AI Engine")
                    RowDividerValue("Total Virtual RAM", "12 GB LPDDR5X")
                    RowDividerValue("Local Sandbox Size", "512 GB Storage")
                    RowDividerValue("Android Version", "OS 16 (API 36)")
                }
            }
        }
    }
}

@Composable
fun RowDividerValue(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.Gray, fontSize = 11.sp)
        Text(value, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

// --- Applet 3: Dialer calling screen ---
@Composable
fun DialerApplet(viewModel: PhoneViewModel) {
    val dialerNumber by viewModel.dialerNumber.collectAsState()
    val activeCallContact by viewModel.activeCallContact.collectAsState()
    val activeCallStatus by viewModel.activeCallStatus.collectAsState()

    if (activeCallContact != null) {
        // Active dial screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF091F2C))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceAround
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(82.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, contentDescription = "^", tint = Color.White, modifier = Modifier.size(42.dp))
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(activeCallContact!!, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = activeCallStatus,
                    color = Color.LightGray,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Decline call button
            IconButton(
                onClick = { viewModel.endCall() },
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(Color.Red)
            ) {
                Icon(Icons.Default.CallEnd, contentDescription = "End Call", tint = Color.White, modifier = Modifier.size(28.dp))
            }
        }
    } else {
        // Calculator Keypad for Dialer
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF101014))
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Digits Display
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Text(
                        text = dialerNumber,
                        color = Color.White,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (dialerNumber.isNotEmpty()) {
                        IconButton(onClick = { viewModel.backspaceDialer() }) {
                            Icon(Icons.Default.Backspace, contentDescription = "Delete", tint = Color.LightGray)
                        }
                    }
                }
            }

            // Keypad numbers
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("*", "0", "#")
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (row in keys) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (key in row) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(0.06f))
                                    .clickable { viewModel.appendDialerDigit(key) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(key, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Dial Call Green trigger Button
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    IconButton(
                        onClick = { viewModel.initiateCall() },
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E676))
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "Place Call", tint = Color.Black, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }
    }
}

// --- Applet 4: Gemini AI Assistant chat ---
@Composable
fun GeminiAssistantApplet(viewModel: PhoneViewModel) {
    val chatMessages by viewModel.assistantChat.collectAsState()
    val assistantInput by viewModel.assistantInput.collectAsState()
    val isTyping by viewModel.isAssistantTyping.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF100F14))
    ) {
        // Branded AI core top ribbon
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(listOf(Color(0xFF673AB7), Color(0xFF9C27B0))))
                .padding(vertical = 4.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "*", tint = Color.White, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Gemini Flash Core", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(
                onClick = { viewModel.clearAssistantChat() },
                colors = ButtonDefaults.textButtonColors(contentColor = Color.White)
            ) {
                Text("Clear History", fontSize = 10.sp)
            }
        }

        // Message Thread Bubble List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(chatMessages) { message ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (message.isUser) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 280.dp)
                            .clip(
                                RoundedCornerShape(
                                    topStart = 14.dp,
                                    topEnd = 14.dp,
                                    bottomStart = if (message.isUser) 14.dp else 4.dp,
                                    bottomEnd = if (message.isUser) 4.dp else 14.dp
                                )
                            )
                            .background(
                                if (message.isUser) MaterialTheme.colorScheme.primary else Color(
                                    0xFF24242D
                                )
                            )
                            .padding(10.dp)
                    ) {
                        Text(
                            text = message.text,
                            color = if (message.isUser) Color.Black else Color.White,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            if (isTyping) {
                item {
                    Text(
                        "Gemini is generating response...",
                        color = Color.LightGray.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }
        }

        Divider(color = Color.White.copy(0.06f), thickness = 1.dp)

        // Typing input entry bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = assistantInput,
                onValueChange = { viewModel.setAssistantInput(it) },
                placeholder = { Text("Ask Gemini...", color = Color.Gray, fontSize = 12.sp) },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF1E1E24),
                    unfocusedContainerColor = Color(0xFF1E1E24),
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(1.dp, Color.White.copy(0.08f), RoundedCornerShape(24.dp)),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { viewModel.sendAssistantMessage() })
            )
            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = { viewModel.sendAssistantMessage() },
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = Color.Black,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

// --- Applet 5: Glass Calculator ---
@Composable
fun CalculatorApplet() {
    var displayExpression by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf("") }

    // Evaluates expression list string
    fun appendValue(value: String) {
        if (value == "C") {
            displayExpression = ""
            resultText = ""
        } else if (value == "⌫") {
            if (displayExpression.isNotEmpty()) {
                displayExpression = displayExpression.dropLast(1)
            }
        } else if (value == "=") {
            // Simple robust sum evaluator
            try {
                if (displayExpression.isNotEmpty()) {
                    var sanitized = displayExpression.replace("×", "*").replace("÷", "/")
                    val evaluated = quickEvaluateSimpleMath(sanitized)
                    resultText = "=$evaluated"
                }
            } catch (e: Exception) {
                resultText = "Error"
            }
        } else {
            displayExpression += value
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0F13))
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Computational readout
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = displayExpression.ifEmpty { "0" },
                color = Color.White,
                fontSize = 32.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.End,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = resultText,
                color = MaterialTheme.colorScheme.primary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.End
            )
        }

        // Visual board grid calculation buttons
        val gridKeys = listOf(
            listOf("C", "÷", "⌫"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (row in gridKeys) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (key in row) {
                        val isOp = key in listOf("÷", "×", "-", "+", "=")
                        val isClear = key in listOf("C", "⌫")
                        val weightMultiplier = if (key == "C" || key == "=") 2f else 1f

                        val containerColor = when {
                            isOp && key == "=" -> MaterialTheme.colorScheme.primary
                            isOp -> Color(0xFFE91E63).copy(alpha = 0.15f)
                            isClear -> Color.Gray.copy(alpha = 0.15f)
                            else -> Color.White.copy(alpha = 0.05f)
                        }

                        val textColor = when {
                            isOp && key == "=" -> Color.Black
                            isOp -> Color(0xFFFF4081)
                            else -> Color.White
                        }

                        Box(
                            modifier = Modifier
                                .weight(weightMultiplier)
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(containerColor)
                                .clickable { appendValue(key) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = key,
                                color = textColor,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

// Simple arithmetic parser for calculator applet
private fun quickEvaluateSimpleMath(expression: String): String {
    // Evaluates simple strings like "12+45-5" or "5*30"
    // Regex or simple character split
    try {
        if (expression.contains("+")) {
            val parts = expression.split("+")
            return (parts[0].trim().toDouble() + parts[1].trim().toDouble()).toString()
        }
        if (expression.contains("-")) {
            val parts = expression.split("-")
            return (parts[0].trim().toDouble() - parts[1].trim().toDouble()).toString()
        }
        if (expression.contains("*")) {
            val parts = expression.split("*")
            return (parts[0].trim().toDouble() * parts[1].trim().toDouble()).toString()
        }
        if (expression.contains("/")) {
            val parts = expression.split("/")
            return (parts[0].trim().toDouble() / parts[1].trim().toDouble()).toString()
        }
        return expression
    } catch (e: Exception) {
        return "Error"
    }
}

// --- Applet 6: AIPad Note Taking app ---
@Composable
fun NotesApplet(viewModel: PhoneViewModel) {
    val notesList by viewModel.notes.collectAsState()
    var isEditing by remember { mutableStateOf<NoteItem?>(null) }
    var editTitle by remember { mutableStateOf("") }
    var editContent by remember { mutableStateOf("") }

    if (isEditing != null) {
        // Detailed Notepad editor
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF131317))
                .padding(12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Back and Delete row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { isEditing = null }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.LightGray)
                    }
                    Text("Editor Space", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = {
                        viewModel.deleteNote(isEditing!!.id)
                        isEditing = null
                    }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(0.7f))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextField(
                    value = editTitle,
                    onValueChange = { editTitle = it },
                    placeholder = { Text("Note Title", color = Color.Gray, fontSize = 14.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(10.dp))

                TextField(
                    value = editContent,
                    onValueChange = { editContent = it },
                    placeholder = { Text("Write details here...", color = Color.Gray, fontSize = 12.sp) },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedTextColor = Color.LightGray,
                        unfocusedTextColor = Color.LightGray
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }

            Button(
                onClick = {
                    if (editTitle.isNotBlank() || editContent.isNotBlank()) {
                        viewModel.updateNote(isEditing!!.id, editTitle, editContent)
                    }
                    isEditing = null
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
            ) {
                Text("SAVE Stick Note", color = Color.Black)
            }
        }
    } else {
        // Main List view of Sticky notes inside Notepad
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF131317))
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved Memos", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)

                IconButton(
                    onClick = {
                        val freshNote = NoteItem(title = "", content = "")
                        viewModel.addNote(freshNote.title, freshNote.content)
                        isEditing = freshNote
                        editTitle = ""
                        editContent = ""
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "New Note", tint = Color.Black)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (notesList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No memos. Click + to add your first memo!", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(notesList) { note ->
                        Card(
                            onClick = {
                                isEditing = note
                                editTitle = note.title
                                editContent = note.content
                            },
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E24)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = note.title.ifEmpty { "Untitled Memo" },
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = note.content,
                                    color = Color.LightGray,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Applet 7: Interactive InstaBrowse Simulated Browser ---
@Composable
fun BrowserApplet(viewModel: PhoneViewModel) {
    val browserUrl by viewModel.browserUrl.collectAsState()
    val searchInputQuery by viewModel.browserSearchQuery.collectAsState()
    var inputUrl by remember { mutableStateOf("https://google.com") }

    fun processExplore(query: String) {
        viewModel.searchBrowser(query)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121216))
    ) {
        // Simulated Browser Address Bar UI Frame
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF202028))
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Language, contentDescription = "Web logo", tint = Color.LightGray, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))

            TextField(
                value = inputUrl,
                onValueChange = { inputUrl = it },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Black.copy(0.2f),
                    unfocusedContainerColor = Color.Black.copy(0.2f),
                    focusedIndicatorColor = Color.Transparent,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp),
                modifier = Modifier
                    .weight(1f)
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp)),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = {
                    processExplore(inputUrl)
                })
            )

            Spacer(modifier = Modifier.width(6.dp))
            IconButton(
                onClick = { processExplore(inputUrl) },
                modifier = Modifier.size(32.dp)
            ) {
                Icon(Icons.Default.ArrowForward, contentDescription = "Go", tint = MaterialTheme.colorScheme.primary)
            }
        }

        Divider(color = Color.White.copy(0.08f))

        // Document Canvas simulation
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .verticalScroll(androidx.compose.foundation.rememberScrollState())
        ) {
            if (browserUrl.startsWith("search")) {
                val keyword = searchInputQuery.lowercase()
                Text("Search: `$searchInputQuery` results:", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))

                // Generates dynamic mock output based on input queries
                val descriptionText = when {
                    keyword.contains("cat") || keyword.contains("kitten") -> {
                        "**The Cat Hub (Wikipedia Info)**\n\nThe domestic cat is a small, typically furry, carnivorous mammal. They are valued by humans for companionship and their ability to hunt pests."
                    }
                    keyword.contains("ai") || keyword.contains("gemini") || keyword.contains("google") -> {
                        "**AI Studio Core Docs**\n\nGoogle Gemini is a suite of multimodal AI models that represent state-of-the-art reasoning of text, images, visual, and code tokens."
                    }
                    keyword.contains("weather") -> {
                        "**Virtual Weather report**\n\nSunny, 28°C with mild coastal breeze and 62% humidity index. Perfect weather to deploy Android updates!"
                    }
                    keyword.contains("sri lanka") || keyword.contains("sinhala") -> {
                        "**Explore Sri Lanka Portal**\n\nSri Lanka is a gorgeous tropical island nation in South Asia, famous for tea, heritage sites, beaches, and friendly greetings like Ayubowan! 💕"
                    }
                    else -> {
                        "**Dynamic Query Summary Card**\n\nWe crawled the virtual emulator database but found no explicit match. Try typing 'Cat', 'AI Studio', or 'Weather'"
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E26)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Top Web Result", color = MaterialTheme.colorScheme.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(descriptionText, color = Color.White, fontSize = 11.sp, lineHeight = 15.sp)
                    }
                }
            } else {
                // Mock Browser Home landing page
                Text("Browser Hub Simulator", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text("Explore popular links inside your phone sandbox:", color = Color.Gray, fontSize = 11.sp)
                Spacer(modifier = Modifier.height(16.dp))

                QuickBrowserLink("Wiki Cat Care Guide 🐈") {
                    inputUrl = "Wiki Cat"
                    processExplore("Cat Care")
                }
                QuickBrowserLink("Google AI Studio Console 💻") {
                    inputUrl = "AI Studio"
                    processExplore("Google Gemini AI Studio")
                }
                QuickBrowserLink("Weather World Broadcast ☀️") {
                    inputUrl = "Local Weather"
                    processExplore("Weather Report")
                }
                QuickBrowserLink("Sri Lankan Beaches 🏝️") {
                    inputUrl = "Sri Lanka"
                    processExplore("Sri Lanka")
                }
            }
        }
    }
}

@Composable
fun QuickBrowserLink(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
        Icon(Icons.Default.ChevronRight, contentDescription = "^", tint = Color.Gray, modifier = Modifier.size(16.dp))
    }
    Divider(color = Color.White.copy(0.04f))
}

// --- Applet: Simulated Interactive YouTube Video Client ---
data class VideoMock(
    val id: String,
    val title: String,
    val channel: String,
    val views: String,
    val timeAgo: String,
    val duration: String,
    val colorAccent: Color,
    val description: String,
    val initialLikes: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YouTubeApplet(viewModel: PhoneViewModel) {
    val videos = listOf(
        VideoMock("1", "Jetpack Compose: Build responsive design in 10 mins", "Google Developers", "1.2M views", "2 days ago", "10:15", Color(0xFF6750A4), "Learn modern responsive layout techniques with LazyGrid and BoxWithConstraints in Material 3.", 8400),
        VideoMock("2", "Android 15 Developer Flagship Hands-On Review", "MKBHD Tech", "4.5M views", "1 week ago", "15:42", Color(0xFF3B5998), "Exploratory hands-on of the new Android operating system, AI services, and dynamic animations.", 45000),
        VideoMock("3", "Synthwave Lo-Fi Beats for Coding & Chill 🎧", "Retro Chill Station", "15M views", "3 months ago", "24:00", Color(0xFF0F9D58), "Relaxing synth music loops to maximize your deep focus and programming sessions.", 120000),
        VideoMock("4", "Sri Lankan Street Food Tour: Spicy Kottu Roti!", "Ceylon Explorer", "340K views", "5 days ago", "22:10", Color(0xFFFF9800), "A culinary adventure down the streets of Colombo trying street food and curries.", 3100)
    )

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("All") }
    var selectedVideo by remember { mutableStateOf<VideoMock?>(null) }
    
    // Video player states
    var isPlaying by remember { mutableStateOf(true) }
    var playProgress by remember { mutableStateOf(0.35f) }
    var videoLikes by remember { mutableStateOf(0) }
    var likedVideoIds by remember { mutableStateOf(setOf<String>()) }

    // Comments storage
    var customComments by remember { mutableStateOf(mapOf<String, List<String>>()) }
    var newCommentText by remember { mutableStateOf("") }

    // Simulate video playing progress
    LaunchedEffect(isPlaying, selectedVideo) {
        if (selectedVideo != null) {
            videoLikes = selectedVideo!!.initialLikes + (if (likedVideoIds.contains(selectedVideo!!.id)) 1 else 0)
        }
        while (isPlaying && selectedVideo != null) {
            delay(1000)
            playProgress = (playProgress + 0.015f)
            if (playProgress >= 1f) {
                playProgress = 0f
            }
        }
    }

    val filteredList = videos.filter {
        it.title.contains(searchQuery, ignoreCase = true) &&
        (selectedFilter == "All" || 
         (selectedFilter == "Music" && it.title.contains("Beats")) ||
         (selectedFilter == "Android" && it.title.contains("Android")) ||
         (selectedFilter == "Compose" && it.title.contains("Compose")) ||
         (selectedFilter == "Food" && it.title.contains("Food")))
    }

    Scaffold(
        containerColor = Color(0xFF0F0F0F),
        topBar = {
            if (selectedVideo == null) {
                Column(modifier = Modifier.background(Color(0xFF0F0F0F))) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Red)
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayArrow,
                                    contentDescription = "Cast play icon",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "YouTube",
                                color = Color.White,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = (-0.5).sp
                            )
                        }
                        
                        // Fake cast icons
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Icon(Icons.Filled.Share, contentDescription = "Cast", tint = Color.White, modifier = Modifier.size(20.dp))
                            Icon(Icons.Filled.Notifications, contentDescription = "Notifs", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }

                    // Search input
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 2.dp)
                            .height(48.dp),
                        placeholder = { Text("Search YouTube...", color = Color.Gray, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search", tint = Color.Gray, modifier = Modifier.size(16.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF212121),
                            unfocusedContainerColor = Color(0xFF212121),
                            focusedBorderColor = Color.Red,
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        singleLine = true
                    )

                    // Capsule list filters
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listOf("All", "Music", "Compose", "Android", "Food")) { filter ->
                            val isSelected = selectedFilter == filter
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSelected) Color.White else Color(0xFF272727))
                                    .clickable { selectedFilter = filter }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = filter,
                                    color = if (isSelected) Color.Black else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (selectedVideo == null) {
                // Video Listing Feed
                if (filteredList.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().weight(1f), contentAlignment = Alignment.Center) {
                        Text("No matching videos found.", color = Color.Gray, fontSize = 13.sp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {
                        items(filteredList) { video ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedVideo = video
                                        isPlaying = true
                                        playProgress = 0f
                                    }
                            ) {
                                // Thumbnail box with beautiful gradient color
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(video.colorAccent, video.colorAccent.copy(alpha = 0.6f))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Simulated video play circle
                                    Icon(
                                        imageVector = Icons.Filled.PlayCircle,
                                        contentDescription = "play",
                                        tint = Color.White.copy(0.85f),
                                        modifier = Modifier.size(54.dp)
                                    )
                                    
                                    // Duration stamp
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(8.dp)
                                            .background(Color.Black.copy(0.8f))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(video.duration, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                
                                // Channel & details row
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Publisher Avatar stamp
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(CircleShape)
                                            .background(video.colorAccent.copy(0.4f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(video.channel.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                    
                                    // Title data
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = video.title,
                                            color = Color.White,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${video.channel} • ${video.views} • ${video.timeAgo}",
                                            color = Color.Gray,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Video Detail Playback panel
                val activeVideo = selectedVideo!!
                
                // BACK Navigation row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.Black)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { selectedVideo = null }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back Feed", tint = Color.White)
                    }
                    Text("YouTube Video Feed", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                // Interactive Player Window Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    // Video Backdrop Gradient
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(activeVideo.colorAccent.copy(alpha = 0.45f), Color.Black)
                                )
                            )
                    )

                    // Video center icons depending on isPlaying
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier.size(54.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                            contentDescription = "play-pause",
                            tint = Color.White.copy(0.9f),
                            modifier = Modifier.size(54.dp)
                        )
                    }

                    // Bottom progress timeline controls
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Playback", color = Color.LightGray, fontSize = 10.sp)
                            Text(activeVideo.duration, color = Color.LightGray, fontSize = 10.sp)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        // Real progress slider bar representation
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.5.dp))
                                .background(Color.White.copy(0.24f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(playProgress)
                                    .fillMaxHeight()
                                    .background(Color.Red)
                            )
                        }
                    }
                }

                // Metadata Title Card details
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    item {
                        Text(activeVideo.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("${activeVideo.views} • ${activeVideo.timeAgo}", color = Color.Gray, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    item {
                        // Quick Action Buttons (Like, Share, Download, Comment jump)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isLiked = likedVideoIds.contains(activeVideo.id)
                            // LIKE Button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFF272727))
                                    .clickable {
                                        if (isLiked) {
                                            likedVideoIds = likedVideoIds - activeVideo.id
                                            videoLikes--
                                        } else {
                                            likedVideoIds = likedVideoIds + activeVideo.id
                                            videoLikes++
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(
                                        imageVector = if (isLiked) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Like",
                                        tint = if (isLiked) Color.Red else Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("$videoLikes", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // SHARE button
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xFF272727))
                                    .clickable { /* trigger share notification simulation */ }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Share, contentDescription = "Share", tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text("Share", color = Color.White, fontSize = 11.sp)
                                }
                            }

                            // CHANNEL subscribe card
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Column {
                                    Text(activeVideo.channel, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    Text("Subscribers", color = Color.Gray, fontSize = 9.sp)
                                }
                                Button(
                                    onClick = { /* mock subscribe success */ },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp),
                                    shape = RoundedCornerShape(15.dp)
                                ) {
                                    Text("Join", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Divider(color = Color.White.copy(0.08f))
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Comments section (Fully functioning inside active JVM context!)
                    item {
                        Text("Comments", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))

                        // Add Comment input row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = newCommentText,
                                onValueChange = { newCommentText = it },
                                modifier = Modifier.weight(1f).height(46.dp),
                                placeholder = { Text("Add a comment...", color = Color.Gray, fontSize = 11.sp) },
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedBorderColor = Color.White.copy(0.2f),
                                    focusedBorderColor = Color.Red,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                shape = RoundedCornerShape(8.dp),
                                singleLine = true
                            )
                            IconButton(
                                onClick = {
                                    if (newCommentText.trim().isNotEmpty()) {
                                        val existing = customComments[activeVideo.id] ?: emptyList()
                                        customComments = customComments + (activeVideo.id to (listOf(newCommentText.trim()) + existing))
                                        newCommentText = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                            ) {
                                Icon(Icons.Filled.Send, contentDescription = "Add", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Display comments
                    val videoComments = customComments[activeVideo.id] ?: emptyList()
                    val staticComments = listOf(
                        "This video is incredibly helpful, wow, thanks a lot! 🚀",
                        "Great tutorial. Everything detailed step by step.",
                        "Subscribed. Best content channel on this topic so far."
                    )
                    val allComments = videoComments + staticComments

                    items(allComments) { comment ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.DarkGray),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (videoComments.contains(comment)) "Me" else "U",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = if (videoComments.contains(comment)) "Active User • Just now" else "User • 1 hour ago",
                                    color = Color.Gray,
                                    fontSize = 10.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(comment, color = Color.White, fontSize = 12.sp)
                            }
                        }
                        Divider(color = Color.White.copy(0.04f))
                    }
                }
            }
        }
    }
}

// --- Applet 8: Fully playable Retro Pong Arcade Game ---
@Composable
fun PongGameApplet(viewModel: PhoneViewModel) {
    val playerScore by viewModel.pongPlayerScore.collectAsState()
    val aiScore by viewModel.pongAiScore.collectAsState()
    val ballX by viewModel.pongBallX.collectAsState()
    val ballY by viewModel.pongBallY.collectAsState()
    val paddlePlayer by viewModel.pongPaddlePlayer.collectAsState()
    val paddleAi by viewModel.pongPaddleAi.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF07070F))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Scoreboard
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PLAYER", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("$playerScore", color = Color(0xFF00E676), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
            Text("VS", color = Color.Gray, fontSize = 11.sp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("PHONE AI", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Text("$aiScore", color = Color(0xFFFF4081), fontSize = 24.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Pong Canvas Arena Area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
                .border(2.dp, Color.White.copy(0.12f), RoundedCornerShape(12.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Center dashed divider lane
                drawLine(
                    color = Color.White.copy(0.08f),
                    start = Offset(w / 2, 0f),
                    end = Offset(w / 2, h),
                    strokeWidth = 2f
                )

                // Player paddle left (Y coordinates offset)
                drawRoundRect(
                    color = Color(0xFF00E676),
                    topLeft = Offset(w * 0.08f - 5f, h * paddlePlayer - 25f),
                    size = androidx.compose.ui.geometry.Size(10f, 50f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                )

                // AI paddle right
                drawRoundRect(
                    color = Color(0xFFFF4081),
                    topLeft = Offset(w * 0.92f - 5f, h * paddleAi - 25f),
                    size = androidx.compose.ui.geometry.Size(10f, 50f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f)
                )

                // Bouncing active ball
                drawCircle(
                    color = Color.White,
                    radius = 8f,
                    center = Offset(w * ballX, h * ballY)
                )
            }
        }

        // Pad Controller slider finger triggers below
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("DRAG SLIDER BELOW TO MOVE PADDLE", color = Color.LightGray, fontSize = 9.sp)
            Spacer(modifier = Modifier.height(10.dp))

            Slider(
                value = paddlePlayer,
                onValueChange = { viewModel.movePongPlayer(it) },
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF00E676),
                    activeTrackColor = Color(0xFF00E676).copy(alpha = 0.5f),
                    inactiveTrackColor = Color.DarkGray
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
        }
    }
}

// --- Applet 9: Zen Mindfulness Breathing ---
@Composable
fun ZenBreathingApplet(viewModel: PhoneViewModel) {
    var phaseText by remember { mutableStateOf("Breathe In") }
    var scaleStep by remember { mutableStateOf(1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "ZenLoop")
    val animScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.8f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "BreathSize"
    )

    // Derived phrase phase based on scale direction
    val scaleFormatted = ((animScale - 1f) / 0.8f)
    phaseText = when {
        scaleFormatted > 0.8f -> "Hold Breaths"
        scaleFormatted > 0.35f && animScale > scaleStep -> "Breathe In 🌬️..."
        scaleFormatted > 0.35f -> "Breathe Out 🍃..."
        else -> "Relax & Focus"
    }
    scaleStep = animScale

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF081216))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Zen Breathing", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Align your inner soul heartbeat", color = Color.Gray, fontSize = 11.sp)

        Spacer(modifier = Modifier.height(48.dp))

        // Large pulse bubble circle
        Box(
            modifier = Modifier
                .size(160.dp),
            contentAlignment = Alignment.Center
        ) {
            // Echo rings halo outer
            Box(
                modifier = Modifier
                    .size(110.dp * animScale)
                    .clip(CircleShape)
                    .background(Color(0xFF00BCD4).copy(alpha = (2f - animScale) * 0.15f))
            )

            // Inner solid breath bubble
            Box(
                modifier = Modifier
                    .size(92.dp * (1f + (animScale - 1f) * 0.4f))
                    .clip(CircleShape)
                    .background(Brush.radialGradient(listOf(Color(0xFF00E5FF), Color(0xFF0097A7))))
                    .shadow(12.dp, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.SelfImprovement, contentDescription = "Lotus", tint = Color.Black, modifier = Modifier.size(32.dp))
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Text(
            text = phaseText,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}

// --- Lock Screen View Overlay Component ---
@Composable
fun LockscreenView(
    viewModel: PhoneViewModel,
    currentTime: String,
    lockPIN: String,
    enteredPIN: String,
    isPinIncorrect: Boolean,
    batteryLevel: Int
) {
    val wallpaperIdx by viewModel.wallpaperIndex.collectAsState()
    val isLight = wallpaperIdx == 0 || wallpaperIdx == 1
    val textColor = if (isLight) Color(0xFF21005D) else Color.White
    val secondaryTextColor = if (isLight) Color(0xFF21005D).copy(alpha = 0.75f) else Color.White.copy(alpha = 0.85f)
    val textShadow = if (isLight) null else Shadow(Color.Black, blurRadius = 3f)
    val textShadowSub = if (isLight) null else Shadow(Color.Black, blurRadius = 2f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 28.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Lock, 
                contentDescription = "^", 
                tint = if (isLight) Color(0xFF21005D).copy(alpha = 0.5f) else Color.White.copy(alpha = 0.5f), 
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = currentTime,
                color = textColor,
                fontSize = 52.sp,
                fontWeight = FontWeight.Light,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = textShadow
                )
            )
            Text(
                text = "Saturday, May 23",
                color = secondaryTextColor,
                fontSize = 13.sp,
                style = androidx.compose.ui.text.TextStyle(
                    shadow = textShadowSub
                )
            )
        }

        if (lockPIN.isEmpty()) {
            // General sliding unlock prompt
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.swipeUnlock() }
                    .padding(vertical = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "Swipe up arrow",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "TAP HERE TO UNLOCK",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        } else {
            // Secure Lock Entry Pad
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isPinIncorrect) "INCORRECT PIN - RETRY" else "ENTER DEVICE PIN",
                    color = if (isPinIncorrect) Color.Red else Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Passdots indicators placeholders
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (i in 0..3) {
                        val active = i < enteredPIN.length
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.White.copy(alpha = 0.25f))
                                .border(1.dp, Color.Black.copy(0.2f), CircleShape)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // PIN number keys grid
                val pinKeys = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "◀")
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (row in pinKeys) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            for (key in row) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .clickable {
                                            if (key == "C") {
                                                viewModel.clearPinInput()
                                            } else if (key == "◀") {
                                                // Drop digit
                                                // ignored for simplification, can clear
                                                viewModel.clearPinInput()
                                            } else {
                                                viewModel.inputPinDigit(key)
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(key, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Sliding drop-down Quick Settings shade Panel Component ---
@Composable
fun QuickSettingsShade(
    expanded: Boolean,
    onDismiss: () -> Unit,
    viewModel: PhoneViewModel,
    wifi: Boolean,
    bluetooth: Boolean,
    location: Boolean,
    sound: Boolean,
    darkTheme: Boolean,
    flashlight: Boolean,
    airplane: Boolean,
    brightness: Float,
    notifications: List<String>,
    battery: Int
) {
    AnimatedVisibility(
        visible = expanded,
        enter = slideInVertically { -it },
        exit = slideOutVertically { -it }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFA0B0B0E))
                .padding(16.dp)
                .clickable { /* prevent clicks falling to desktop */ }
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // Shade header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("QUICK CONTROL PANEL", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Close Shade", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Settings buttons grid
            val toggles = listOf(
                Pair("Wi-Fi", wifi),
                Pair("Bluetooth", bluetooth),
                Pair("Location", location),
                Pair("Audio Sound", sound),
                Pair("Dark Theme", darkTheme),
                Pair("Flashlight", flashlight),
                Pair("Airplane", airplane)
            )

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 160.dp)
            ) {
                // Wifi
                item {
                    ShadeButtonGridCell("Wi-Fi", wifi, Icons.Default.Wifi) { viewModel.toggleWifi() }
                }
                item {
                    ShadeButtonGridCell("Bluetooth", bluetooth, Icons.Default.Bluetooth) { viewModel.toggleBluetooth() }
                }
                item {
                    ShadeButtonGridCell("Location", location, Icons.Default.LocationOn) { viewModel.toggleLocation() }
                }
                item {
                    ShadeButtonGridCell("Audio Mute", !sound, Icons.Default.VolumeMute) { viewModel.toggleSound() }
                }
                item {
                    ShadeButtonGridCell("Dark Theme", darkTheme, Icons.Default.Brightness4) { viewModel.toggleDarkTheme() }
                }
                item {
                    ShadeButtonGridCell("Flashlight", flashlight, Icons.Default.FlashlightOn) { viewModel.toggleFlashlight() }
                }
                item {
                    ShadeButtonGridCell("Airplane", airplane, Icons.Default.AirplanemodeActive) { viewModel.toggleAirplaneMode() }
                }
                item {
                    ShadeButtonGridCell("Lock Phone", false, Icons.Default.Lock) { viewModel.lockDevice() }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Brightness level slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.LightMode, contentDescription = "Brightness Low", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Slider(
                    value = brightness,
                    onValueChange = { viewModel.adjustBrightness(it) },
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.Default.LightMode, contentDescription = "Brightness High", tint = Color.White, modifier = Modifier.size(18.dp))
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Notifications log
            Text("DEVICE RECENT NOTIFICATIONS", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            if (notifications.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No pending simulated notifications.", color = Color.DarkGray, fontSize = 11.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(notifications) { note ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(0.04f), RoundedCornerShape(8.dp))
                                .padding(10.dp)
                        ) {
                            Text(text = note, color = Color.LightGray, fontSize = 11.sp, lineHeight = 14.sp)
                        }
                    }

                    item {
                        TextButton(
                            onClick = { viewModel.clearNotifications() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.textButtonColors(contentColor = Color.Red.copy(0.7f))
                        ) {
                            Text("Clear All Notifications", fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ShadeButtonGridCell(
    label: String,
    active: Boolean,
    vectorIcon: ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) MaterialTheme.colorScheme.primary else Color.White.copy(0.05f))
            .clickable(onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = vectorIcon,
                contentDescription = label,
                tint = if (active) Color.Black else Color.White,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = label,
                color = if (active) Color.Black else Color.LightGray,
                fontSize = 9.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
