package com.winlator.cmod.ui.windows

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class DesktopItem(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun rememberClock(): Pair<String, String> {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = Date()
            delay(1000L)
        }
    }
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(now)
    val date = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(now)
    return time to date
}

@Composable
private fun WindowsLogo(logoSize: Dp = 22.dp, color: Color = Color(0xFF4FC3F7)) {
    Canvas(Modifier.size(logoSize)) {
        val gap = this.size.width * 0.06f
        val s = (this.size.width - gap) / 2f
        listOf(
            Offset(0f, 0f), Offset(s + gap, 0f),
            Offset(0f, s + gap), Offset(s + gap, s + gap)
        ).forEach { drawRect(color, topLeft = it, size = Size(s, s)) }
    }
}

@Composable
private fun TaskbarButton(
    selected: Boolean,
    onClick: () -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        Modifier
            .padding(horizontal = 2.dp)
            .size(44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color(0x33FFFFFF) else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = content
    )
}

@Composable
private fun AppTile(item: DesktopItem, onAfterClick: () -> Unit = {}) {
    Column(
        Modifier
            .padding(4.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { item.onClick(); onAfterClick() }
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(item.icon, contentDescription = item.title, tint = Color.White, modifier = Modifier.size(40.dp))
        Spacer(Modifier.height(4.dp))
        Text(
            item.title, color = Color.White, fontSize = 12.sp,
            textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun WindowsDesktopScreen(
    apps: List<DesktopItem>,
    userName: String = "Winapp",
    onOpenSettings: () -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        MaterialTheme(colorScheme = darkColorScheme()) {
            var startOpen by remember { mutableStateOf(false) }
            var query by remember { mutableStateOf("") }
            val (time, date) = rememberClock()

            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF0B3D91), Color(0xFF1E88E5), Color(0xFF7E57C2))
                        )
                    )
            ) {
                // Desktop icons
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(84.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 8.dp, top = 32.dp, end = 8.dp, bottom = 60.dp)
                ) {
                    items(apps) { AppTile(it) }
                }

                // Tap outside to close the Start menu
                if (startOpen) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) { detectTapGestures { startOpen = false } }
                    )
                }

                // Start menu
                AnimatedVisibility(
                    visible = startOpen,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 60.dp),
                    enter = slideInVertically { it / 2 } + fadeIn(),
                    exit = slideOutVertically { it / 2 } + fadeOut()
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xF2202A3A),
                        modifier = Modifier
                            .fillMaxWidth(0.94f)
                            .widthIn(max = 520.dp)
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                leadingIcon = { Icon(Icons.Filled.Search, null) },
                                placeholder = { Text("Search apps") },
                                singleLine = true,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(12.dp))
                            Text("Pinned", color = Color.White, fontSize = 14.sp)
                            Spacer(Modifier.height(4.dp))
                            val shown = apps.filter { it.title.contains(query, ignoreCase = true) }
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(76.dp),
                                modifier = Modifier.heightIn(max = 280.dp)
                            ) {
                                items(shown) { AppTile(it) { startOpen = false } }
                            }
                            Spacer(Modifier.height(8.dp))
                            HorizontalDivider(color = Color(0x33FFFFFF))
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.AccountCircle, null, tint = Color.White, modifier = Modifier.size(32.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(userName, color = Color.White, modifier = Modifier.weight(1f))
                                IconButton(onClick = { startOpen = false; onOpenSettings() }) {
                                    Icon(Icons.Filled.Settings, "Settings", tint = Color.White)
                                }
                            }
                        }
                    }
                }

                // Taskbar
                Row(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(Color(0xE6101820))
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        Modifier.weight(1f),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TaskbarButton(startOpen, { startOpen = !startOpen }) { WindowsLogo() }
                        TaskbarButton(false, { startOpen = true }) {
                            Icon(Icons.Filled.Search, "Search", tint = Color.White)
                        }
                        apps.take(3).forEach { app ->
                            TaskbarButton(false, app.onClick) {
                                Icon(app.icon, app.title, tint = Color.White)
                            }
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(time, color = Color.White, fontSize = 12.sp)
                        Text(date, color = Color.White, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

class WindowsDesktopActivity : ComponentActivity() {

    private fun openScreen(className: String) {
        try {
            startActivity(Intent().setClassName(this, className))
        } catch (e: Exception) {
            soon("Cannot open")
        }
    }

    private fun soon(msg: String = "Coming soon") {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WindowsDesktopScreen(
                apps = listOf(
                    DesktopItem("This PC", Icons.Filled.Computer) {
                        openScreen("com.winlator.cmod.MainActivity")
                    },
                    DesktopItem("Files", Icons.Filled.FolderOpen) { soon() },
                    DesktopItem("Games", Icons.Filled.SportsEsports) { soon() },
                    DesktopItem("Settings", Icons.Filled.Settings) {
                        openScreen("com.winlator.cmod.ui.settings.ContainersSettingsActivity")
                    }
                ),
                onOpenSettings = {
                    openScreen("com.winlator.cmod.ui.settings.ContainersSettingsActivity")
                }
            )
        }
    }
}
