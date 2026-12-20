package bd.abusaeed.milkywayvpn

import android.os.Bundle
import android.app.Activity
import android.net.VpnService
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Space = Color(0xFF060911)
private val Panel = Color(0xFF121829)
private val Cyan = Color(0xFF22D3EE)
private val Violet = Color(0xFF7C3AED)
private val Muted = Color(0xFF94A3B8)
private val White = Color(0xFFF8FAFC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(6, 9, 17)
        window.navigationBarColor = android.graphics.Color.rgb(11, 15, 26)
        AppLogger.initialize(applicationContext)
        AppLogger.info(applicationContext, "MainActivity", "Application activity created")
        setContent { MilkyWayApp() }
    }
}

private enum class AppTab { HOME, SERVERS, SETTINGS }

@Composable
private fun MilkyWayApp() {
    var selectedTab by remember { mutableStateOf(AppTab.HOME) }
    val context = LocalContext.current
    val controller = remember(context) { WireGuardController(context) }
    var profileReady by remember { mutableStateOf(controller.hasProfile()) }
    var isConnected by remember { mutableStateOf(false) }
    var connectionStatus by remember { mutableStateOf(if (profileReady) "Ready to connect" else "Setup required") }

    val connectTunnel: () -> Unit = {
        controller.connect { connected, message ->
            isConnected = connected
            connectionStatus = message
            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
        }
    }
    val vpnPermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            connectTunnel()
        } else {
            connectionStatus = "VPN permission not granted"
            Toast.makeText(context, connectionStatus, Toast.LENGTH_LONG).show()
        }
    }
    val profilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            controller.importProfile(uri) { imported, message ->
                profileReady = imported || controller.hasProfile()
                connectionStatus = if (profileReady) "WireGuard profile ready" else message
                Toast.makeText(context, message, Toast.LENGTH_LONG).show()
            }
        }
    }
    val exportLogs = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            val exported = AppLogger.export(context, uri)
            if (exported) {
                AppLogger.info(context, "Diagnostics", "Diagnostic log exported by user")
                Toast.makeText(context, "Diagnostic log exported", Toast.LENGTH_LONG).show()
            } else {
                AppLogger.error(context, "Diagnostics", "Diagnostic log export failed")
                Toast.makeText(context, "Could not export diagnostic log", Toast.LENGTH_LONG).show()
            }
        }
    }

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Space
        ) {
            Box(Modifier.fillMaxSize()) {
                CosmicBackdrop()
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        when (selectedTab) {
                            AppTab.HOME -> HomeScreen(
                                isConnected = isConnected,
                                connectionStatus = connectionStatus,
                                onConnect = {
                                    if (isConnected) {
                                        controller.disconnect { disconnected, message ->
                                            isConnected = !disconnected
                                            connectionStatus = message
                                            Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                                        }
                                    } else if (!profileReady) {
                                        profilePicker.launch(arrayOf("text/plain", "application/octet-stream"))
                                    } else {
                                        val permissionIntent = VpnService.prepare(context)
                                        if (permissionIntent != null) vpnPermission.launch(permissionIntent)
                                        else connectTunnel()
                                    }
                                },
                                onServers = {
                                    AppLogger.info(context, "Navigation", "Opened Servers screen")
                                    selectedTab = AppTab.SERVERS
                                }
                            )
                            AppTab.SERVERS -> ServersScreen(profileReady = profileReady)
                            AppTab.SETTINGS -> SettingsScreen(
                                profileReady = profileReady,
                                connectionStatus = connectionStatus,
                                onImportProfile = { profilePicker.launch(arrayOf("text/plain", "application/octet-stream")) },
                                onExportLogs = {
                                    AppLogger.info(context, "Diagnostics", "User requested diagnostic log export")
                                    exportLogs.launch("milkyway-vpn-diagnostics.txt")
                                }
                            )
                        }
                    }
                    BottomNavigation(selectedTab = selectedTab, onSelect = {
                        AppLogger.info(context, "Navigation", "Selected tab: $it")
                        selectedTab = it
                    })
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(isConnected: Boolean, connectionStatus: String, onConnect: () -> Unit, onServers: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrandMark()
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text("MilkyWay", color = White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("VPN", color = Cyan, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            }
            Text(
                "EARLY ACCESS",
                color = Cyan,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Cyan.copy(alpha = .09f))
                    .border(1.dp, Cyan.copy(alpha = .25f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            )
        }

        Spacer(Modifier.height(30.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Panel)
                .border(1.dp, White.copy(alpha = .09f), RoundedCornerShape(50))
                .padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Box(Modifier.size(7.dp).background(Color(0xFF64748B), CircleShape))
            Spacer(Modifier.width(8.dp))
            Text(connectionStatus, color = if (isConnected) Cyan else Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Text(if (isConnected) "WireGuard tunnel is active" else "Your connection is not protected", color = White, fontSize = 13.sp)
        Spacer(Modifier.weight(1f))
        OrbitPowerButton(isConnected = isConnected, onClick = onConnect)
        Spacer(Modifier.weight(1f))
        ServerQuickCard(onClick = onServers)
        Spacer(Modifier.height(13.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(9.dp)) {
            MetricCard("DOWNLOAD", "—", "Mbps", Modifier.weight(1f))
            MetricCard("UPLOAD", "—", "Mbps", Modifier.weight(1f))
            MetricCard("SESSION", "—", "TIME", Modifier.weight(1f))
        }
        Spacer(Modifier.height(18.dp))
        Text(
            "A private connection. A wider universe.",
            color = Muted.copy(alpha = .8f),
            fontSize = 10.sp,
            letterSpacing = .3.sp
        )
    }
}

@Composable
private fun BrandMark() {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Brush.linearGradient(listOf(Color(0xFF102A4C), Color(0xFF171331))))
            .border(1.dp, Cyan.copy(alpha = .25f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        Image(painter = painterResource(R.drawable.milkyway_logo), contentDescription = "MilkyWay VPN", modifier = Modifier.size(44.dp))
    }
}

@Composable
private fun OrbitPowerButton(isConnected: Boolean, onClick: () -> Unit) {
    val transition = rememberInfiniteTransition(label = "orbit")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
        label = "orbitRotation"
    )
    Box(
        modifier = Modifier.size(252.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val center = this.center
            val rings = listOf(
                size.minDimension * .47f to Cyan.copy(alpha = .48f),
                size.minDimension * .39f to Violet.copy(alpha = .42f),
                size.minDimension * .31f to Cyan.copy(alpha = .22f)
            )
            rings.forEachIndexed { index, (radius, color) ->
                drawCircle(
                    color = color,
                    radius = radius,
                    style = Stroke(width = if (index == 0) 2.dp.toPx() else 1.dp.toPx())
                )
            }
            drawArc(
                brush = Brush.sweepGradient(listOf(Cyan, Color.Transparent, Violet, Color.Transparent, Cyan)),
                startAngle = rotation,
                sweepAngle = 92f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(center.x - size.width * .235f, center.y - size.height * .235f),
                size = androidx.compose.ui.geometry.Size(size.width * .47f, size.height * .47f),
                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
            )
            drawCircle(Cyan, radius = 4.dp.toPx(), center = androidx.compose.ui.geometry.Offset(center.x, center.y - size.height * .235f))
        }
        Column(
            modifier = Modifier
                .size(138.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF1A2944), Color(0xFF101426))))
                .border(2.dp, White.copy(alpha = .16f), CircleShape)
                .clickable(onClick = onClick),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Outlined.Shield, contentDescription = null, tint = Cyan, modifier = Modifier.size(42.dp))
            Spacer(Modifier.height(7.dp))
            Text(if (isConnected) "DISCONNECT" else "CONNECT", color = White, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
        }
    }
}

@Composable
private fun ServerQuickCard(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(19.dp))
            .background(Panel.copy(alpha = .94f))
            .border(1.dp, White.copy(alpha = .08f), RoundedCornerShape(19.dp))
            .clickable(onClick = onClick)
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(42.dp).clip(RoundedCornerShape(13.dp)).background(Cyan.copy(alpha = .1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Public, contentDescription = null, tint = Cyan)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Private server", color = White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text("WireGuard profile not added", color = Muted, fontSize = 10.sp)
        }
        Text("SET UP", color = Cyan, fontWeight = FontWeight.Bold, fontSize = 10.sp, letterSpacing = .7.sp)
    }
}

@Composable
private fun MetricCard(title: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Panel.copy(alpha = .9f))
            .border(1.dp, White.copy(alpha = .06f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 13.dp)
    ) {
        Text(title, color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Medium, letterSpacing = .4.sp)
        Spacer(Modifier.height(7.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, color = White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.width(3.dp))
            Text(unit, color = Muted, fontSize = 8.sp, modifier = Modifier.padding(bottom = 3.dp))
        }
    }
}

@Composable
private fun ServersScreen(profileReady: Boolean) {
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 20.dp)) {
        Text("Servers", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Your private encrypted gateway", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp, bottom = 22.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Panel)
                .border(1.dp, Cyan.copy(alpha = .28f), RoundedCornerShape(20.dp)).padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Public, contentDescription = null, tint = Cyan, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(13.dp))
            Column(Modifier.weight(1f)) {
                Text("Private WireGuard server", color = White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text(if (profileReady) "Profile imported; handshake not yet verified" else "Not configured", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
            }
            Text("PENDING", color = Color(0xFFFBBF24), fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(16.dp))
        Text(
            "MilkyWay VPN starts with one self-managed server. Additional locations will only appear when real infrastructure is configured and tested.",
            color = Muted,
            fontSize = 12.sp,
            lineHeight = 19.sp
        )
    }
}

@Composable
private fun SettingsScreen(profileReady: Boolean, connectionStatus: String, onImportProfile: () -> Unit, onExportLogs: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 22.dp, vertical = 20.dp)) {
        Text("Settings", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Privacy and application preferences", color = Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 5.dp, bottom = 22.dp))
        SettingsRow(Icons.Outlined.Shield, "VPN protocol", "Official WireGuard userspace backend")
        SettingsRow(Icons.Outlined.Speed, "Connection profile", if (profileReady) "Imported; endpoint not yet verified" else "Not configured")
        SettingsRow(Icons.Outlined.Tune, "Security options", "Leak protection and kill switch not yet verified")
        SettingsRow(Icons.Outlined.Shield, "Profile storage", "App-private storage; never included in diagnostics")
        SettingsRow(Icons.Outlined.Settings, "Connection", connectionStatus)
        Button(
            onClick = onImportProfile,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF123344), contentColor = Cyan),
            shape = RoundedCornerShape(15.dp)
        ) {
            Icon(Icons.Outlined.FileDownload, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Import WireGuard profile", fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        SettingsRow(Icons.Outlined.Settings, "App version", "0.1.0 • Foundation build")
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onExportLogs,
            modifier = Modifier.fillMaxWidth().height(54.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF123344), contentColor = Cyan),
            shape = RoundedCornerShape(15.dp)
        ) {
            Icon(Icons.Outlined.FileDownload, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Export diagnostic log", fontWeight = FontWeight.SemiBold)
        }
        Text(
            "Share this file with the developer when reporting a problem. Logs are stored privately on this device until you export them.",
            color = Muted,
            fontSize = 10.sp,
            lineHeight = 16.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
        )
        Spacer(Modifier.height(18.dp))
        Text(
            "No kill switch, ad blocker, or auto-connect feature is enabled in this foundation build. These will be added only with working Android VPN behavior and tests.",
            color = Muted,
            fontSize = 11.sp,
            lineHeight = 18.sp,
            modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Panel).padding(14.dp)
        )
        Spacer(Modifier.height(18.dp))
        Image(
            painter = painterResource(R.drawable.milkyway_logo),
            contentDescription = "Official MilkyWay VPN Galaxy and Shield logo",
            modifier = Modifier.fillMaxWidth().height(132.dp)
        )
        Text(
            "MilkyWay VPN",
            color = White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            "Galaxy + Shield - Version 0.1.0",
            color = Muted,
            fontSize = 10.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 3.dp)
        )
    }
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Row(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(17.dp))
            .background(Panel).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Cyan, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(13.dp))
        Column {
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Muted, fontSize = 10.sp, modifier = Modifier.padding(top = 3.dp))
        }
    }
}

@Composable
private fun BottomNavigation(selectedTab: AppTab, onSelect: (AppTab) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().background(Panel.copy(alpha = .96f))
            .border(width = 1.dp, color = White.copy(alpha = .08f))
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceAround
    ) {
        NavItem("Home", Icons.Outlined.Shield, selectedTab == AppTab.HOME) { onSelect(AppTab.HOME) }
        NavItem("Servers", Icons.Outlined.Public, selectedTab == AppTab.SERVERS) { onSelect(AppTab.SERVERS) }
        NavItem("Settings", Icons.Outlined.Settings, selectedTab == AppTab.SETTINGS) { onSelect(AppTab.SETTINGS) }
    }
}

@Composable
private fun NavItem(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clip(RoundedCornerShape(13.dp)).clickable(onClick = onClick).padding(horizontal = 22.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) Cyan else Muted, modifier = Modifier.size(21.dp))
        Text(label, color = if (selected) Cyan else Muted, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun CosmicBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        drawRect(brush = Brush.verticalGradient(listOf(Space, Color(0xFF0A1020), Space)))
        drawCircle(
            brush = Brush.radialGradient(listOf(Cyan.copy(alpha = .10f), Color.Transparent)),
            radius = size.width * .48f,
            center = androidx.compose.ui.geometry.Offset(size.width * .08f, size.height * .17f)
        )
        drawCircle(
            brush = Brush.radialGradient(listOf(Violet.copy(alpha = .13f), Color.Transparent)),
            radius = size.width * .55f,
            center = androidx.compose.ui.geometry.Offset(size.width * .96f, size.height * .56f)
        )
        val stars = listOf(
            .08f to .12f, .22f to .08f, .79f to .13f, .91f to .23f, .15f to .34f,
            .86f to .43f, .06f to .61f, .73f to .72f, .28f to .82f, .94f to .88f,
            .48f to .19f, .58f to .91f, .37f to .56f, .12f to .93f
        )
        stars.forEachIndexed { index, (x, y) ->
            drawCircle(
                color = if (index % 3 == 0) Cyan.copy(alpha = .65f) else White.copy(alpha = .42f),
                radius = if (index % 4 == 0) 2.dp.toPx() else 1.dp.toPx(),
                center = androidx.compose.ui.geometry.Offset(size.width * x, size.height * y)
            )
        }
    }
}
