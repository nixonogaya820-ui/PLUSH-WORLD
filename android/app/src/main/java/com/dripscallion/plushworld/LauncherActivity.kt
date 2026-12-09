package com.dripscallion.plushworld

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class HomeApp(val label: String, val packageName: String, val icon: Bitmap)

class LauncherActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val apps = packageManager.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0
        ).mapNotNull { info ->
            try {
                HomeApp(
                    info.loadLabel(packageManager).toString(),
                    info.activityInfo.packageName,
                    drawableBitmap(info.loadIcon(packageManager))
                )
            } catch (_: Exception) { null }
        }.distinctBy { it.packageName }.sortedBy { it.label.lowercase() }

        setContent {
            val prefs = remember { getSharedPreferences("plush_world_settings", MODE_PRIVATE) }
            val palette = prefs.getInt("palette", 0).coerceIn(0, 4)
            val colors = when (palette) {
                1 -> listOf(Color(0xFFE4F6FF), Color(0xFF9EDCF7), Color(0xFFF6B9D9))
                2 -> listOf(Color(0xFFF1E9FF), Color(0xFFBCA9EA), Color(0xFFE9B9E0))
                3 -> listOf(Color(0xFFFFF4E5), Color(0xFFEFDCC8), Color(0xFFC8E9F7))
                4 -> listOf(Color(0xFFFFE9D5), Color(0xFFF2A9CF), Color(0xFF9EDCF4))
                else -> listOf(Color(0xFFFFE7F3), Color(0xFFF4A9CF), Color(0xFFA9DDF5))
            }
            var drawerOpen by remember { mutableStateOf(false) }
            var search by remember { mutableStateOf("") }
            val shownApps = apps.filter { it.label.contains(search, ignoreCase = true) }
            MaterialTheme {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colors))) {
                    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 22.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("PLUSH WORLD", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF55364D))
                                Text("Your fluffy home 🧸", color = Color(0xFF765B73), fontSize = 12.sp)
                            }
                            Text("⚙", fontSize = 25.sp, modifier = Modifier.clickable {
                                startActivity(Intent(this@LauncherActivity, MainActivity::class.java))
                            })
                        }
                        Spacer(Modifier.height(22.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PlushShortcut("Phone", "☎", Modifier.weight(1f), colors[1]) { launchFirst(apps, listOf("dialer", "phone")) }
                            PlushShortcut("Messages", "✉", Modifier.weight(1f), colors[2]) { launchFirst(apps, listOf("messaging", "messages", "sms")) }
                            PlushShortcut("Camera", "📷", Modifier.weight(1f), colors[1]) { launchFirst(apps, listOf("camera")) }
                        }
                        Spacer(Modifier.weight(1f))
                        if (drawerOpen) {
                            Text("All apps", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF55364D))
                            OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search apps") }, singleLine = true)
                            LazyVerticalGrid(columns = GridCells.Adaptive(76.dp), modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 10.dp)) {
                                items(shownApps, key = { it.packageName }) { app ->
                                    Column(Modifier.fillMaxWidth().clickable { launchApp(app.packageName) }.padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Image(app.icon.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(48.dp))
                                        Text(app.label, color = Color(0xFF493B4B), fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                        } else {
                            Text("Your apps", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFF55364D))
                            LazyVerticalGrid(columns = GridCells.Adaptive(76.dp), modifier = Modifier.heightIn(max = 250.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                                items(apps.take(12), key = { it.packageName }) { app ->
                                    Column(Modifier.fillMaxWidth().clickable { launchApp(app.packageName) }.padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Image(app.icon.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(43.dp))
                                        Text(app.label, color = Color(0xFF493B4B), fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(Color.White.copy(.85f), colors[1], colors[2])), RoundedCornerShape(28.dp)).border(2.dp, Color.White, RoundedCornerShape(28.dp)).clickable { drawerOpen = !drawerOpen }.padding(16.dp), contentAlignment = Alignment.Center) {
                            Text(if (drawerOpen) "⌂  HOME" else "▦  ALL APPS", color = Color(0xFF55364D), fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }

    private fun launchApp(packageName: String) {
        packageManager.getLaunchIntentForPackage(packageName)?.let { startActivity(it) }
    }

    private fun launchFirst(apps: List<HomeApp>, terms: List<String>) {
        val app = apps.firstOrNull { a -> terms.any { term -> a.packageName.contains(term, true) || a.label.contains(term, true) } }
        app?.let { launchApp(it.packageName) }
    }

    private fun drawableBitmap(drawable: Drawable): Bitmap {
        val width = drawable.intrinsicWidth.coerceAtLeast(1).coerceAtMost(192)
        val height = drawable.intrinsicHeight.coerceAtLeast(1).coerceAtMost(192)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, width, height)
        drawable.draw(canvas)
        return bitmap
    }
}

@Composable
private fun PlushShortcut(label: String, symbol: String, modifier: Modifier, tint: Color, onClick: () -> Unit) {
    Column(modifier.background(Brush.linearGradient(listOf(Color.White, tint)), RoundedCornerShape(22.dp)).border(2.dp, Color.White, RoundedCornerShape(22.dp)).clickable(onClick = onClick).padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(symbol, fontSize = 24.sp)
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF55364D))
    }
}
