package com.bedrockcompanion.launcher

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver

private const val MINECRAFT_PACKAGE = "com.mojang.minecraftpe"

private val BgCharcoal = Color(0xFF0F1419)
private val CardSlate = Color(0xFF1A222C)
private val AccentEmerald = Color(0xFF22C55E)
private val AccentEmeraldLight = Color(0xFF4ADE80)
private val StatusAmber = Color(0xFFF59E0B)
private val StatusAmberLight = Color(0xFFFCD34D)
private val TextPrimary = Color(0xFFF1F5F9)
private val TextMuted = Color(0xFF94A3B8)

private val LauncherColorScheme = darkColorScheme(
    primary = AccentEmerald,
    onPrimary = Color(0xFF052E16),
    background = BgCharcoal,
    onBackground = TextPrimary,
    surface = CardSlate,
    onSurface = TextPrimary,
    surfaceVariant = CardSlate,
    onSurfaceVariant = TextMuted
)

data class GameStatus(
    val isInstalled: Boolean,
    val versionName: String? = null
)

private data class NavTab(
    val id: String,
    val label: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            MaterialTheme(colorScheme = LauncherColorScheme) {
                LauncherApp()
            }
        }
    }
}

@Composable
private fun LauncherApp() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var gameStatus by remember { mutableStateOf(checkMinecraftStatus(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                gameStatus = checkMinecraftStatus(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    val navTabs = listOf(
        NavTab("home", "Home", Icons.Rounded.Home),
        NavTab("packs", "Packs", Icons.Rounded.List),
        NavTab("servers", "Servers", Icons.Rounded.Star),
        NavTab("settings", "Settings", Icons.Rounded.Settings)
    )

    Scaffold(
        containerColor = BgCharcoal,
        bottomBar = {
            NavigationBar(
                containerColor = CardSlate,
                tonalElevation = 0.dp
            ) {
                navTabs.forEach { tab ->
                    val isSelected = tab.id == "home"
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (!isSelected) {
                                Toast.makeText(
                                    context,
                                    "Tab ${tab.label} bakal kita tambahin di Tahap 2!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        icon = { Icon(imageVector = tab.icon, contentDescription = tab.label) },
                        label = {
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AccentEmerald,
                            selectedTextColor = AccentEmerald,
                            indicatorColor = AccentEmerald.copy(alpha = 0.16f),
                            unselectedIconColor = TextMuted,
                            unselectedTextColor = TextMuted
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Halo, Crafter",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Bedrock Companion",
                        color = TextPrimary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(
                    onClick = {
                        gameStatus = checkMinecraftStatus(context)
                        val info = if (gameStatus.isInstalled) {
                            "Minecraft terdeteksi!"
                        } else {
                            "Minecraft belum terpasang."
                        }
                        Toast.makeText(context, info, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CardSlate)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Cek ulang game",
                        tint = TextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            StatusPill(status = gameStatus)

            Spacer(modifier = Modifier.height(20.dp))

            VoxelSunsetBanner()

            Spacer(modifier = Modifier.height(22.dp))

            Button(
                onClick = { launchMinecraft(context) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentEmerald,
                    contentColor = Color(0xFF052E16)
                ),
                contentPadding = PaddingValues(horizontal = 24.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "PLAY",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ShortcutCard(
                    title = "Add-ons",
                    subtitle = "Kelola pack",
                    icon = Icons.Rounded.Build,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        Toast.makeText(
                            context,
                            "Pengelola Add-ons hadir di Tahap 2!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
                ShortcutCard(
                    title = "Worlds",
                    subtitle = "Koleksi map",
                    icon = Icons.Rounded.Place,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        Toast.makeText(
                            context,
                            "Pengelola Worlds hadir di Tahap 2!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CardSlate
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Info Build MVP",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (gameStatus.isInstalled) {
                            "Target paket: $MINECRAFT_PACKAGE\nVersi terpasang: ${gameStatus.versionName ?: "-"}"
                        } else {
                            "Target paket: $MINECRAFT_PACKAGE\nPasang Minecraft Bedrock resmi dari Play Store agar tombol PLAY aktif."
                        },
                        color = TextMuted,
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusPill(status: GameStatus) {
    val dotColor = if (status.isInstalled) AccentEmerald else StatusAmber
    val textColor = if (status.isInstalled) AccentEmeraldLight else StatusAmberLight
    val label = if (status.isInstalled) {
        val ver = status.versionName?.let { " • v$it" } ?: ""
        "Siap Dimainkan$ver"
    } else {
        "Minecraft Belum Terpasang"
    }

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(dotColor.copy(alpha = 0.16f))
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun VoxelSunsetBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(22.dp))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF2B2142),
                        Color(0xFF8B4C62),
                        Color(0xFFF09052),
                        Color(0xFFF9D07C)
                    )
                ),
                size = Size(w, h)
            )

            val sunSize = h * 0.34f
            val sunLeft = (w - sunSize) / 2f
            val sunTop = h * 0.28f
            drawRect(
                color = Color(0xFFFFF5D1).copy(alpha = 0.25f),
                topLeft = Offset(sunLeft - 14f, sunTop - 14f),
                size = Size(sunSize + 28f, sunSize + 28f)
            )
            drawRect(
                color = Color(0xFFFFFBEB),
                topLeft = Offset(sunLeft, sunTop),
                size = Size(sunSize, sunSize)
            )

            val cloudColor = Color(0xFFFFE4C4).copy(alpha = 0.45f)
            drawRect(cloudColor, Offset(w * 0.08f, h * 0.16f), Size(w * 0.20f, h * 0.07f))
            drawRect(cloudColor, Offset(w * 0.70f, h * 0.12f), Size(w * 0.22f, h * 0.08f))
            drawRect(cloudColor, Offset(w * 0.62f, h * 0.22f), Size(w * 0.14f, h * 0.06f))

            val farHill = Color(0xFF47374F)
            drawRect(farHill, Offset(0f, h * 0.60f), Size(w * 0.32f, h * 0.40f))
            drawRect(farHill, Offset(w * 0.24f, h * 0.66f), Size(w * 0.22f, h * 0.34f))
            drawRect(farHill, Offset(w * 0.66f, h * 0.56f), Size(w * 0.34f, h * 0.44f))

            val dirt = Color(0xFF2B1F1B)
            val grass = Color(0xFF2E6E3E)
            val grassHighlight = Color(0xFF49A85E)
            drawRect(dirt, Offset(0f, h * 0.74f), Size(w, h * 0.26f))
            drawRect(grass, Offset(0f, h * 0.72f), Size(w, h * 0.08f))
            drawRect(grassHighlight, Offset(0f, h * 0.72f), Size(w * 0.28f, h * 0.03f))
            drawRect(grassHighlight, Offset(w * 0.68f, h * 0.68f), Size(w * 0.32f, h * 0.03f))
            drawRect(dirt, Offset(w * 0.68f, h * 0.71f), Size(w * 0.32f, h * 0.06f))

            val trunk = Color(0xFF3E2A1E)
            val leafDark = Color(0xFF1F5130)
            val leafLight = Color(0xFF2E7D46)
            drawRect(trunk, Offset(w * 0.12f, h * 0.50f), Size(w * 0.035f, h * 0.24f))
            drawRect(leafDark, Offset(w * 0.06f, h * 0.36f), Size(w * 0.155f, h * 0.16f))
            drawRect(leafLight, Offset(w * 0.08f, h * 0.31f), Size(w * 0.115f, h * 0.08f))

            drawRect(trunk, Offset(w * 0.84f, h * 0.46f), Size(w * 0.035f, h * 0.22f))
            drawRect(leafDark, Offset(w * 0.78f, h * 0.32f), Size(w * 0.155f, h * 0.16f))
            drawRect(leafLight, Offset(w * 0.80f, h * 0.27f), Size(w * 0.115f, h * 0.08f))
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(14.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(BgCharcoal.copy(alpha = 0.68f))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = "Minecraft Bedrock",
                color = TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun ShortcutCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = CardSlate
    ) {
        Column(
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentEmerald.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = AccentEmerald,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = TextMuted,
                fontSize = 12.sp
            )
        }
    }
}

private fun checkMinecraftStatus(context: Context): GameStatus {
    return try {
        val pm = context.packageManager
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getPackageInfo(MINECRAFT_PACKAGE, PackageManager.PackageInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getPackageInfo(MINECRAFT_PACKAGE, 0)
        }
        GameStatus(isInstalled = true, versionName = packageInfo.versionName)
    } catch (_: PackageManager.NameNotFoundException) {
        GameStatus(isInstalled = false)
    }
}

private fun launchMinecraft(context: Context) {
    try {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(MINECRAFT_PACKAGE)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
        } else {
            Toast.makeText(
                context,
                "Minecraft Bedrock belum terpasang di HP ini.",
                Toast.LENGTH_SHORT
            ).show()
        }
    } catch (_: Exception) {
        Toast.makeText(
            context,
            "Gagal membuka Minecraft. Pastikan gamenya sudah terpasang dengan benar.",
            Toast.LENGTH_SHORT
        ).show()
    }
}
