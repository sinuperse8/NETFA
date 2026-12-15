package com.netfa.app.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.FlashlightOn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.netfa.app.data.NetfaSettings
import com.netfa.app.ui.components.NetfaCard
import com.netfa.app.viewmodel.NetfaViewModel
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class NetfaTab(val label: String) {
    HOME("Home"), TOOLS("Tools"), DISPLAY("Display"), ACCESS("Access"), SETTINGS("Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(settings: NetfaSettings, viewModel: NetfaViewModel) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAod by remember { mutableStateOf(false) }
    if (showAod) {
        AodPreview(onExit = { showAod = false })
        return
    }
    Scaffold(
        topBar = { TopAppBar(title = { Text("NETFA") }) },
        bottomBar = {
            NavigationBar(windowInsets = WindowInsets.navigationBars) {
                NetfaTab.entries.forEachIndexed { index, tab ->
                    val icon = when (tab) {
                        NetfaTab.HOME -> Icons.Default.Home
                        NetfaTab.TOOLS -> Icons.Default.Build
                        NetfaTab.DISPLAY -> Icons.Default.DisplaySettings
                        NetfaTab.ACCESS -> Icons.Default.Security
                        NetfaTab.SETTINGS -> Icons.Default.Settings
                    }
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { padding ->
        AnimatedContent(targetState = selectedTab, label = "main-tabs") { tab ->
            when (NetfaTab.entries[tab]) {
                NetfaTab.HOME -> HomeTab(settings, viewModel, padding) { selectedTab = it }
                NetfaTab.TOOLS -> ToolsTab(padding)
                NetfaTab.DISPLAY -> DisplayTab(padding, onStartAod = { showAod = true })
                NetfaTab.ACCESS -> AccessTab(padding)
                NetfaTab.SETTINGS -> SettingsTab(settings, viewModel, padding)
            }
        }
    }
}

@Composable
private fun Page(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) { item { Column(verticalArrangement = Arrangement.spacedBy(14.dp), content = content) } }
}

@Composable
private fun HomeTab(settings: NetfaSettings, viewModel: NetfaViewModel, padding: androidx.compose.foundation.layout.PaddingValues, onNavigate: (Int) -> Unit) {
    Page(Modifier.padding(padding)) {
        Text("CONTROL CENTRE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text("Your Android toolbox.", style = MaterialTheme.typography.headlineMedium)
        NetfaArtwork()
        NetfaCard(settings.blurEnabled, settings.blurStrength) {
            Column(Modifier.padding(18.dp)) {
                Text("NETFA is online", style = MaterialTheme.typography.titleLarge)
                Text("Your control centre is ready. Pick a tab and start exploring.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text("QUICK ACTIONS", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction("Display", Icons.Default.DisplaySettings, Modifier.weight(1f)) { onNavigate(2) }
            QuickAction("Tools", Icons.Default.Bolt, Modifier.weight(1f)) { onNavigate(1) }
            QuickAction("Access", Icons.Default.Security, Modifier.weight(1f)) { onNavigate(3) }
        }
        Text("DEVICE SNAPSHOT", style = MaterialTheme.typography.titleMedium)
        InfoCard("Android version", "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
        InfoCard("Device", "${Build.MANUFACTURER} ${Build.MODEL}")
        Text("Tip: grant permissions only when a feature actually needs them.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun NetfaArtwork() {
    val accent = MaterialTheme.colorScheme.primary
    Card(shape = RoundedCornerShape(28.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF111119))) {
        Box(Modifier.fillMaxWidth().height(164.dp).background(Brush.linearGradient(listOf(Color(0xFF171729), Color(0xFF09090D))))) {
            Canvas(Modifier.fillMaxSize()) {
                val center = androidx.compose.ui.geometry.Offset(size.width * .78f, size.height * .5f)
                drawCircle(accent.copy(alpha = .10f), size.minDimension * .48f, center)
                drawCircle(accent.copy(alpha = .26f), size.minDimension * .31f, center, style = Stroke(width = 3.dp.toPx()))
                drawCircle(accent.copy(alpha = .8f), size.minDimension * .19f, center, style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))
                drawLine(accent, androidx.compose.ui.geometry.Offset(size.width * .08f, size.height * .72f), androidx.compose.ui.geometry.Offset(size.width * .48f, size.height * .72f), 2.dp.toPx())
                drawLine(accent.copy(alpha = .5f), androidx.compose.ui.geometry.Offset(size.width * .08f, size.height * .82f), androidx.compose.ui.geometry.Offset(size.width * .34f, size.height * .82f), 2.dp.toPx())
            }
            Column(Modifier.align(Alignment.CenterStart).padding(20.dp)) {
                Text("N E T F A", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("TOOLS. CONTROL. FREEDOM.", color = accent, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun ToolsTab(padding: androidx.compose.foundation.layout.PaddingValues) {
    val context = LocalContext.current
    var torchOn by remember { mutableStateOf(false) }
    var torchMessage by remember { mutableStateOf("Flashlight is off") }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) setTorch(context, !torchOn, onResult = { success, message -> torchOn = success; torchMessage = message })
        else torchMessage = "Camera permission denied"
    }
    Page(Modifier.padding(padding)) {
        PageHeading("TOOLS", "Useful shortcuts for your device.")
        ToolCard("Flashlight", "Toggle the rear LED flash.", Icons.Default.FlashlightOn) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                setTorch(context, !torchOn, onResult = { success, message -> torchOn = success; torchMessage = message })
            } else cameraPermission.launch(Manifest.permission.CAMERA)
        }
        Text(torchMessage, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
        ToolCard("Sound settings", "Open volume and sound controls.", Icons.Default.Bolt) { openSettings(context, Settings.ACTION_SOUND_SETTINGS) }
        ToolCard("Wi-Fi settings", "Manage connected networks.", Icons.Default.Security) { openSettings(context, Settings.ACTION_WIFI_SETTINGS) }
        ToolCard("Bluetooth settings", "Manage paired devices.", Icons.Default.Bolt) { openSettings(context, Settings.ACTION_BLUETOOTH_SETTINGS) }
        ToolCard("App info", "Open NETFA's Android app settings.", Icons.Default.Info) {
            openSettings(context, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}")
        }
        ToolCard("Battery settings", "Check battery usage and power options.", Icons.Default.Bolt) { openSettings(context, Settings.ACTION_BATTERY_SAVER_SETTINGS) }
    }
}

@Composable
private fun DisplayTab(padding: androidx.compose.foundation.layout.PaddingValues, onStartAod: () -> Unit) {
    val context = LocalContext.current
    Page(Modifier.padding(padding)) {
        PageHeading("DISPLAY LAB", "Display tools and experiments.")
        ToolCard("Always-on display", "Run a minimal clock screen while NETFA stays open.", Icons.Default.Lock, onStartAod)
        ToolCard("AOD overlay compatibility test", "Enable the experimental accessibility overlay, then lock the phone to test Samsung AOD behaviour.", Icons.Default.DisplaySettings) {
            openSettings(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)
        }
        InfoCard("Experimental test", "In Accessibility settings, enable NETFA AOD test. Then return here, lock the phone, and check whether the NETFA clock appears over Samsung's always-on display. The service removes its overlay when the screen wakes.")
        InfoCard("Compatibility", "This is an experiment, not a guaranteed replacement for Samsung's hardware/lock-screen AOD. Android may suspend app overlays during Doze, and the test does not keep the screen awake.")
        ToolCard("Display settings", "Brightness, screen timeout and refresh options.", Icons.Default.DisplaySettings) { openSettings(context, Settings.ACTION_DISPLAY_SETTINGS) }
        ToolCard("Screen timeout", "Open Android display settings to change screen timeout.", Icons.Default.Tune) { openSettings(context, Settings.ACTION_DISPLAY_SETTINGS) }
        ToolCard("Wallpaper settings", "Open your device wallpaper picker.", Icons.Default.Palette) { openSettings(context, "android.settings.WALLPAPER_SETTINGS") }
    }
}

@Composable
private fun AccessTab(padding: androidx.compose.foundation.layout.PaddingValues) {
    val context = LocalContext.current
    val activity = context as? Activity
    val shizukuInstalled = remember { isPackageInstalled(context, "moe.shizuku.privileged.api") }
    val overlayAllowed = remember { Settings.canDrawOverlays(context) }
    val notificationsGranted = Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    Page(Modifier.padding(padding)) {
        PageHeading("ACCESS & PERMISSIONS", "Connect powerful features safely.")
        Text("ANDROID PERMISSIONS", style = MaterialTheme.typography.titleMedium)
        ToolCard("Notification permission", if (notificationsGranted) "Granted / not required" else "Not granted", Icons.Default.CheckCircle) {
            if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        ToolCard("Display over other apps", if (overlayAllowed) "Allowed" else "Not allowed", Icons.Default.DisplaySettings) {
            if (Build.VERSION.SDK_INT >= 23) openSettings(context, Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}")
        }
        ToolCard("App permissions", "Review camera and other permissions in Android settings.", Icons.Default.Security) {
            openSettings(context, Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}")
        }
        HorizontalDivider()
        Text("SHIZUKU", style = MaterialTheme.typography.titleMedium)
        InfoCard("Shizuku status", if (shizukuInstalled) "Shizuku app detected. Start its service, then return here." else "Shizuku app not detected.")
        ToolCard("Open Shizuku", "Start the Shizuku service and authorize NETFA when prompted.", Icons.Default.Security) {
            val launch = context.packageManager.getLaunchIntentForPackage("moe.shizuku.privileged.api")
            if (launch != null) context.startActivity(launch)
            else openSettings(context, Intent.ACTION_VIEW, "https://shizuku.rikka.app/")
        }
        InfoCard("Safety note", "NETFA does not silently gain elevated access. Shizuku actions will require an explicit authorization step. Root support is not enabled yet.")
        Text("Overlay permission is optional. Only grant it if a future floating tool needs it.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun SettingsTab(settings: NetfaSettings, viewModel: NetfaViewModel, padding: androidx.compose.foundation.layout.PaddingValues) {
    Page(Modifier.padding(padding)) {
        PageHeading("SETTINGS", "Make NETFA feel like yours.")
        Text("APPEARANCE & PERFORMANCE", style = MaterialTheme.typography.titleMedium)
        SettingSwitch("Interface blur", "Optional blur accent. Off by default.", settings.blurEnabled, viewModel::setBlurEnabled)
        if (settings.blurEnabled) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Blur strength", Modifier.weight(1f))
                Text("${settings.blurStrength.toInt()} dp", color = MaterialTheme.colorScheme.primary)
            }
            Slider(value = settings.blurStrength, onValueChange = viewModel::setBlurStrength, valueRange = 0f..30f)
        }
        HorizontalDivider()
        SettingSwitch("Animations", "Enable subtle transitions and interface motion.", settings.animationsEnabled, viewModel::setAnimationsEnabled)
        SettingSwitch("Haptic feedback", "Tactile feedback for supported actions.", settings.hapticsEnabled, viewModel::setHapticsEnabled)
        HorizontalDivider()
        InfoCard("NETFA version", "0.2.0 • Modular Android toolbox")
        InfoCard("About", "Built for useful controls, transparent permissions and an AMOLED-first interface.")
    }
}

@Composable
private fun AodPreview(onExit: () -> Unit) {
    val context = LocalContext.current
    var clock by remember { mutableStateOf(aodTime()) }
    DisposableEffect(context) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window?.decorView?.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        }
    }
    LaunchedEffect(Unit) {
        while (true) { clock = aodTime(); delay(15_000) }
    }
    Box(Modifier.fillMaxSize().background(Color.Black).clickable { onExit() }, contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(clock.first, color = Color(0xFFD8CCFF), style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Light)
            Text(clock.second, color = Color(0xFF777780), style = MaterialTheme.typography.titleMedium)
            Text("NETFA • TAP TO EXIT", color = Color(0xFF55555D), style = MaterialTheme.typography.labelSmall)
        }
    }
}

private fun aodTime(): Pair<String, String> {
    val now = Date()
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(now) to SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now)
}

private fun setTorch(context: Context, enabled: Boolean, onResult: (Boolean, String) -> Unit) {
    try {
        val manager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val cameraId = manager.cameraIdList.firstOrNull { id ->
            manager.getCameraCharacteristics(id).get(android.hardware.camera2.CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: throw IllegalStateException("No flash found")
        manager.setTorchMode(cameraId, enabled)
        onResult(enabled, if (enabled) "Flashlight is on" else "Flashlight is off")
    } catch (error: Exception) {
        onResult(false, error.message ?: "Flashlight unavailable")
    }
}

private fun openSettings(context: Context, action: String, data: String? = null) {
    runCatching {
        val intent = Intent(action).apply {
            if (data != null) setData(Uri.parse(data))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}

private fun isPackageInstalled(context: Context, packageName: String): Boolean =
    runCatching { context.packageManager.getPackageInfo(packageName, 0); true }.getOrDefault(false)

@Composable
private fun PageHeading(title: String, subtitle: String) {
    Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    Text(subtitle, style = MaterialTheme.typography.headlineSmall)
}

@Composable
private fun QuickAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Card(modifier.clickable(onClick = onClick), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun ToolCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary.copy(alpha = .13f)), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("›", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.headlineSmall)
        }
    }
}

@Composable
private fun InfoCard(title: String, value: String) {
    Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingSwitch(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().animateContentSize(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f).padding(end = 16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
