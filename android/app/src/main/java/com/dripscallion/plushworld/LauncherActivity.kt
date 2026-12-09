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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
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
            val palette = prefs.getInt("palette", 2).coerceIn(0, 4)
            val colors = when (palette) {
                1 -> listOf(Color(0xFF09051B), Color(0xFF8D32E8), Color(0xFFFF55C8))
                2 -> listOf(Color(0xFF09051B), Color(0xFF8A24E8), Color(0xFFDA43FF))
                3 -> listOf(Color(0xFF09051B), Color(0xFFB9A4D7), Color(0xFFF3DCEB))
                4 -> listOf(Color(0xFF09051B), Color(0xFF9A35EE), Color(0xFFFF64D2))
                else -> listOf(Color(0xFF09051B), Color(0xFF8A24E8), Color(0xFFDA43FF))
            }
            var drawerOpen by remember { mutableStateOf(false) }
            val gridColumns = remember { mutableIntStateOf(prefs.getInt("grid_columns", 4).coerceIn(3, 6)) }
            val furStrength = remember { prefs.getFloat("fur_level", 0.75f).coerceIn(0.2f, 1f) }
            val iconStyle = prefs.getString("app_icon_style", "plush") ?: "plush"
            val iconShape = when (iconStyle) {
                "circle" -> CircleShape
                "squircle" -> RoundedCornerShape(28.dp)
                "rounded" -> RoundedCornerShape(15.dp)
                else -> RoundedCornerShape(22.dp)
            }
            var search by remember { mutableStateOf("") }
            val shownApps = apps.filter { it.label.contains(search, ignoreCase = true) }
            MaterialTheme {
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(colors))) {
                    PlushHomeDecor()
                    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 22.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column {
                                Text("💜 PLUSH WORLD", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Color(0xFFFFD7FF))
                                Text("Your Device. Your Style. Your Language.", color = Color(0xFFD8B5FF), fontSize = 11.sp)
                            }
                            Text("⚙", fontSize = 25.sp, color = Color(0xFFFFC7FF), modifier = Modifier.clickable {
                                startActivity(Intent(this@LauncherActivity, MainActivity::class.java))
                            })
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().height(190.dp).plushFur(Color(0xFF35105F), 30.dp, furStrength), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🐱", fontSize = 92.sp)
                                Text("PLUSH WORLD", color = Color(0xFFFFD5FF), fontSize = 21.sp, fontWeight = FontWeight.Black)
                                Text("♡ SOFT • FLUFFY • YOU ♡", color = Color(0xFFE8B8FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PlushShortcut("Phone", "☎", Modifier.weight(1f), colors[1], furStrength) { launchFirst(apps, listOf("dialer", "phone")) }
                            PlushShortcut("Messages", "✉", Modifier.weight(1f), colors[2], furStrength) { launchFirst(apps, listOf("messaging", "messages", "sms")) }
                            PlushShortcut("Camera", "📷", Modifier.weight(1f), colors[1], furStrength) { launchFirst(apps, listOf("camera")) }
                        }
                        Spacer(Modifier.weight(1f))
                        if (drawerOpen) {
                            Text("All apps", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD7FF))
                            OutlinedTextField(value = search, onValueChange = { search = it }, modifier = Modifier.fillMaxWidth(), placeholder = { Text("Search apps") }, singleLine = true)
                            LazyVerticalGrid(columns = GridCells.Fixed(gridColumns.intValue), modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 10.dp)) {
                                items(shownApps, key = { it.packageName }) { app ->
                                    Column(Modifier.fillMaxWidth().clickable { launchApp(app.packageName) }.padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(Modifier.size(54.dp).clip(iconShape).plushFur(colors[1], 18.dp, furStrength).padding(5.dp), contentAlignment = Alignment.Center) { Image(app.icon.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(42.dp)) }
                                        Text(app.label, color = Color(0xFFFFE9FF), fontSize = 11.sp, maxLines = 1)
                                    }
                                }
                            }
                        } else {
                            Text("Your apps", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD7FF))
                            LazyVerticalGrid(columns = GridCells.Fixed(gridColumns.intValue), modifier = Modifier.heightIn(max = 250.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
                                items(apps.take(12), key = { it.packageName }) { app ->
                                    Column(Modifier.fillMaxWidth().clickable { launchApp(app.packageName) }.padding(7.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(Modifier.size(50.dp).clip(iconShape).plushFur(colors[1], 16.dp, furStrength).padding(5.dp), contentAlignment = Alignment.Center) { Image(app.icon.asImageBitmap(), contentDescription = app.label, modifier = Modifier.size(38.dp)) }
                                        Text(app.label, color = Color(0xFF493B4B), fontSize = 10.sp, maxLines = 1)
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(Modifier.fillMaxWidth().plushFur(colors[1], 28.dp).clickable { drawerOpen = !drawerOpen }.padding(16.dp), contentAlignment = Alignment.Center) {
                            Text(if (drawerOpen) "⌂  HOME" else "▦  ALL APPS", color = Color(0xFFFFE7FF), fontWeight = FontWeight.ExtraBold)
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
private fun PlushShortcut(label: String, symbol: String, modifier: Modifier, tint: Color, furStrength: Float, onClick: () -> Unit) {
    Column(modifier.plushFur(tint, 22.dp, furStrength).clickable(onClick = onClick).padding(vertical = 15.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(symbol, fontSize = 24.sp)
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFE7FF))
    }
}


private fun Modifier.plushFur(base: Color, radius: androidx.compose.ui.unit.Dp, strength: Float = 0.75f): Modifier = this.drawBehind {
    val corner = radius.toPx()
    drawRoundRect(
        brush = Brush.linearGradient(listOf(Color(0xFFEBCBFF).copy(alpha = 0.98f), base, Color(0xFF45106D))),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner)
    )
    // Fine short fibers give launcher surfaces a visible soft-fur finish.
    val w = size.width
    val h = size.height
    for (i in 0 until 190) {
        val x = ((i * 73) % 997) / 997f * w
        val y = ((i * 193 + 41) % 991) / 991f * h
        val len = 2.5f + (i % 7) * 0.65f
        val alpha = 0.10f + (i % 5) * 0.025f
        val fiber = if (i % 3 == 0) Color.White.copy(alpha = alpha) else Color(0xFF2C064D).copy(alpha = alpha * 0.75f)
        drawLine(fiber, Offset(x, y), Offset(x + len * 0.35f, y - len), strokeWidth = 0.8f)
    }
    drawRoundRect(
        color = Color(0xFFFFC7FF).copy(alpha = 0.70f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner, corner),
        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.6.dp.toPx())
    )
}

@Composable
private fun PlushHomeDecor() {
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
        val w=size.width; val h=size.height
        for(i in 0..19) {
            val x=((i*137)%997)/997f*w; val y=((i*211+31)%991)/991f*h
            if(i%2==0) {
                for(j in 0..5) { val a=j*Math.PI/3; drawCircle(Color.White.copy(alpha=.72f),7f,Offset(x+kotlin.math.cos(a).toFloat()*10f,y+kotlin.math.sin(a).toFloat()*10f)) }
                drawCircle(Color(0xFFFFD66E),4f,Offset(x,y))
            } else {
                val path=androidx.compose.ui.graphics.Path()
                for(j in 0..9){val a=-Math.PI/2+j*Math.PI/5;val r=if(j%2==0)13f else 5f;val px=x+kotlin.math.cos(a).toFloat()*r;val py=y+kotlin.math.sin(a).toFloat()*r;if(j==0)path.moveTo(px,py) else path.lineTo(px,py)}
                path.close();drawPath(path,Color(0xFFFFD66E).copy(alpha=.85f))
            }
        }
        for(i in 0..2) {
            val x=w*(.2f+i*.3f);val y=h*(.28f+i*.3f)
            drawOval(Color.White.copy(alpha=.28f),Offset(x-15f,y-38f),androidx.compose.ui.geometry.Size(12f,34f))
            drawOval(Color.White.copy(alpha=.28f),Offset(x+3f,y-38f),androidx.compose.ui.geometry.Size(12f,34f))
            drawCircle(Color.White.copy(alpha=.32f),21f,Offset(x,y))
        }
    }
}
