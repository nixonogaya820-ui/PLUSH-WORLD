package com.dripscallion.plushworld

import android.app.WallpaperManager
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.Shader
import android.graphics.LinearGradient
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.graphics.BitmapFactory
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke

private data class PlushPalette(val name:String, val pink:Color, val blue:Color, val base:Color)
private val palettes = listOf(
    PlushPalette("Pink Bunny", Color(0xFFF4A9CF), Color(0xFFA9DDF5), Color(0xFFFFE7F3)),
    PlushPalette("Baby Blue", Color(0xFFF6B9D9), Color(0xFF9EDCF7), Color(0xFFE4F6FF)),
    PlushPalette("Purple Cloud", Color(0xFFE9B9E0), Color(0xFFBCA9EA), Color(0xFFF1E9FF)),
    PlushPalette("White Teddy", Color(0xFFEFDCC8), Color(0xFFC8E9F7), Color(0xFFFFF4E5)),
    PlushPalette("Rainbow Cotton", Color(0xFFF2A9CF), Color(0xFF9EDCF4), Color(0xFFFFE9D5))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PlushApp(onKeyboard = { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }, onWallpaper = { paletteIndex, lock -> applyPlushWallpaper(paletteIndex, lock) }) }
    }
}

@Composable
private fun PlushApp(onKeyboard: () -> Unit, onWallpaper: (Int, Boolean) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("plush_world_settings", android.content.Context.MODE_PRIVATE) }
    var selectedIndex by remember { mutableIntStateOf(prefs.getInt("palette", 0).coerceIn(palettes.indices)) }
    var language by remember { mutableStateOf(prefs.getString("keyboard_language", "English") ?: "English") }
    var sound by remember { mutableStateOf(prefs.getBoolean("key_sound", false)) }
    var vibration by remember { mutableStateOf(prefs.getBoolean("key_vibration", true)) }
    var furLevel by remember { mutableFloatStateOf(prefs.getFloat("fur_level", 0.75f)) }
    var settingsOpen by remember { mutableStateOf(true) }
    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) try {
            val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            if (bitmap != null) {
                WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, WallpaperManager.FLAG_SYSTEM)
                android.widget.Toast.makeText(context, "Gallery wallpaper applied to Home Screen", android.widget.Toast.LENGTH_SHORT).show()
            }
        } catch (error: Exception) {
            android.widget.Toast.makeText(context, "Could not apply wallpaper: ${error.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
    var languageMenu by remember { mutableStateOf(false) }
    val selected = palettes[selectedIndex]

    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            PlushPatternBackdrop(selected)
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🧸 PLUSH WORLD", fontSize = 29.sp, fontWeight = FontWeight.Black, color = Color(0xFF54384F))
                Text("Your Device. Your Style. Your Language.", color = Color(0xFF765B73))
                Spacer(Modifier.height(18.dp))
                Text("Choose your plush style", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                LazyVerticalGrid(columns = GridCells.Fixed(2), modifier = Modifier.height(154.dp), horizontalArrangement = Arrangement.spacedBy(9.dp), verticalArrangement = Arrangement.spacedBy(9.dp), userScrollEnabled = false) {
                    items(palettes) { palette ->
                        Button(onClick = {
                            selectedIndex = palettes.indexOf(palette)
                            prefs.edit().putInt("palette", selectedIndex).apply()
                        }, colors = ButtonDefaults.buttonColors(containerColor = palette.pink), shape = RoundedCornerShape(18.dp)) {
                            Text((if (selected == palette) "✓ " else "") + palette.name, color = Color(0xFF50384B))
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                PlushPreview(selected, furLevel)
                Spacer(Modifier.height(14.dp))
                Button(onClick = onKeyboard, colors = ButtonDefaults.buttonColors(containerColor = selected.blue)) {
                    Text("Set up PLUSH WORLD Keyboard", color = Color(0xFF3F4250), fontWeight = FontWeight.Bold)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { onWallpaper(selectedIndex, false) }) { Text("Apply home wallpaper") }
                    OutlinedButton(onClick = { onWallpaper(selectedIndex, true) }) { Text("Lock screen") }
                }
                OutlinedButton(onClick = { settingsOpen = true }) { Text("⚙ Settings") }
                Text("Your theme choices are saved on this device. Android only allows system-wide changes in supported areas.", fontSize = 12.sp, color = Color(0xFF765B73), modifier = Modifier.padding(top=8.dp))
            }
        }
    }

    if (settingsOpen) {
        AlertDialog(
            onDismissRequest = { settingsOpen = false },
            title = { Text("⚙ PLUSH WORLD Launcher Settings") },
            text = {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Text("WALLPAPER", fontWeight = FontWeight.Bold)
                    Button(onClick = { galleryPicker.launch("image/*") }, modifier = Modifier.fillMaxWidth()) { Text("Choose wallpaper from Gallery") }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onWallpaper(selectedIndex, false) }, modifier = Modifier.weight(1f)) { Text("Home screen") }
                        OutlinedButton(onClick = { onWallpaper(selectedIndex, true) }, modifier = Modifier.weight(1f)) { Text("Lock screen") }
                    }
                    Divider()
                    Text("THEME & LAUNCHER", fontWeight = FontWeight.Bold)
                    Text("Choose a plush palette below. It updates the PLUSH WORLD launcher background and supported launcher surfaces.")
                    Text("KEYBOARD", fontWeight = FontWeight.Bold)
                    Box {
                        OutlinedButton(onClick = { languageMenu = true }) { Text("Language: $language  ▾") }
                        DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                            listOf("English", "Kiswahili", "French", "German", "Spanish", "Portuguese", "Italian", "Turkish", "Dutch").forEach { option ->
                                DropdownMenuItem(text = { Text(option) }, onClick = {
                                    language = option
                                    prefs.edit().putString("keyboard_language", option).apply()
                                    languageMenu = false
                                })
                            }
                        }
                    }
                    Text("Latin-script keyboard layouts are available here. For Arabic, Chinese, Japanese and Korean, use the Android keyboard switcher to select a dedicated input method.", fontSize = 12.sp, color = Color(0xFF765B73))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Key sounds", Modifier.weight(1f))
                        Switch(checked = sound, onCheckedChange = { sound = it; prefs.edit().putBoolean("key_sound", it).apply() })
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Key vibration", Modifier.weight(1f))
                        Switch(checked = vibration, onCheckedChange = { vibration = it; prefs.edit().putBoolean("key_vibration", it).apply() })
                    }
                    Text("Plush texture strength: ${(furLevel * 100).toInt()}%")
                    Slider(value = furLevel, onValueChange = { furLevel = it; prefs.edit().putFloat("fur_level", it).apply() }, valueRange = 0.2f..1f)
                    Text("To activate the keyboard, enable PLUSH WORLD Keyboard in Android Settings and select it as your active keyboard.")
                    Text("Launcher icons and layout are controlled inside PLUSH WORLD. Other apps can only be recoloured where Android or the app supports them.")
                }
            },
            confirmButton = { TextButton(onClick = { settingsOpen = false }) { Text("Done") } },
            dismissButton = { TextButton(onClick = onKeyboard) { Text("Keyboard settings") } }
        )
    }
}

@Composable
private fun PlushPreview(p: PlushPalette, furLevel: Float) {
    Column(Modifier.fillMaxWidth().plushSurface(p.pink, 30.dp, furLevel).padding(14.dp)) {
        Text("9:41     ♡     ▰", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        FurBubble("Hey! Welcome to your fluffy world 🐰", p.blue, Alignment.Start)
        FurBubble("Everything feels soft and cute ✨", p.pink, Alignment.End)
        FurBubble("Let's type something!", p.blue, Alignment.Start)
        Spacer(Modifier.height(10.dp))
        val rows = listOf("1234567890", "QWERTYUIOP", "ASDFGHJKL", "ZXCVBNM")
        rows.forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                row.forEach { ch -> FurKey(ch.toString(), Modifier.weight(1f), p, furLevel) }
            }
            Spacer(Modifier.height(5.dp))
        }
    }
}

@Composable
private fun FurBubble(text:String, color:Color, align:Alignment.Horizontal) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if(align==Alignment.End) Arrangement.End else Arrangement.Start) {
        Box(Modifier.padding(vertical=4.dp).plushSurface(color, 22.dp, 0.9f).padding(horizontal=14.dp, vertical=11.dp)) {
            Text(text, color=Color(0xFF493B4B), fontSize=13.sp)
        }
    }
}

@Composable
private fun FurKey(label:String, modifier:Modifier, p:PlushPalette, furLevel:Float) {
    Box(modifier.height(42.dp).plushSurface(p.base, 13.dp, furLevel), contentAlignment=Alignment.Center) {
        Text(label, fontWeight=FontWeight.Bold, color=Color(0xFF493B4B))
    }
}


private fun ComponentActivity.applyPlushWallpaper(paletteIndex: Int, lock: Boolean) {
    val palettes = listOf(
        Triple(0xFFF4A9CF.toInt(), 0xFFA9DDF5.toInt(), 0xFFFFE7F3.toInt()),
        Triple(0xFFF6B9D9.toInt(), 0xFF9EDCF7.toInt(), 0xFFE4F6FF.toInt()),
        Triple(0xFFE9B9E0.toInt(), 0xFFBCA9EA.toInt(), 0xFFF1E9FF.toInt()),
        Triple(0xFFEFDCC8.toInt(), 0xFFC8E9F7.toInt(), 0xFFFFF4E5.toInt()),
        Triple(0xFFF2A9CF.toInt(), 0xFF9EDCF4.toInt(), 0xFFFFE9D5.toInt())
    )
    val palette = palettes[paletteIndex.coerceIn(palettes.indices)]
    val bitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = LinearGradient(0f, 0f, 1080f, 1920f, palette.first, palette.second, Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, 1080f, 1920f, paint)
    paint.shader = null
    val random = kotlin.random.Random(42)
    for (i in 0 until 18000) {
        val x = random.nextFloat() * 1080f
        val y = random.nextFloat() * 1920f
        val length = 5f + random.nextFloat() * 18f
        val alpha = 18 + random.nextInt(45)
        paint.color = if (i % 2 == 0) android.graphics.Color.argb(alpha, 255, 255, 255) else android.graphics.Color.argb(alpha, 90, 55, 95)
        paint.strokeWidth = 0.7f + random.nextFloat() * 1.3f
        canvas.drawLine(x, y, x + length * 0.25f, y - length, paint)
    }
    paint.color = android.graphics.Color.argb(70, 255, 255, 255)
    paint.style = Paint.Style.STROKE
    paint.strokeWidth = 8f
    canvas.drawCircle(540f, 760f, 310f, paint)
    paint.style = Paint.Style.FILL
    try {
        val which = if (lock) WallpaperManager.FLAG_LOCK else WallpaperManager.FLAG_SYSTEM
        WallpaperManager.getInstance(this).setBitmap(bitmap, Rect(0, 0, bitmap.width, bitmap.height), true, which)
        android.widget.Toast.makeText(this, if (lock) "PLUSH lock screen applied" else "PLUSH home wallpaper applied", android.widget.Toast.LENGTH_SHORT).show()
    } catch (error: Exception) {
        android.widget.Toast.makeText(this, "Could not apply wallpaper: ${error.message}", android.widget.Toast.LENGTH_LONG).show()
    }
}


@Composable
private fun PlushPatternBackdrop(p: PlushPalette) {
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(p.pink.copy(alpha=.72f),p.base,p.blue.copy(alpha=.68f))))) {
        androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
            val w=size.width; val h=size.height
            for(i in 0..17) {
                val x=((i*137)%997)/997f*w; val y=((i*211+45)%991)/991f*h
                if(i%2==0) {
                    for(j in 0..5) { val a=j*Math.PI/3; drawCircle(Color(0xFFFFF4F8).copy(alpha=.8f),8f,Offset(x+kotlin.math.cos(a).toFloat()*11f,y+kotlin.math.sin(a).toFloat()*11f)) }
                    drawCircle(Color(0xFFFFD56D),5f,Offset(x,y))
                } else {
                    val path=androidx.compose.ui.graphics.Path()
                    for(j in 0..9){val a=-Math.PI/2+j*Math.PI/5;val r=if(j%2==0)15f else 6f;val px=x+kotlin.math.cos(a).toFloat()*r;val py=y+kotlin.math.sin(a).toFloat()*r;if(j==0)path.moveTo(px,py) else path.lineTo(px,py)}
                    path.close();drawPath(path,Color(0xFFFFD66E).copy(alpha=.9f))
                }
            }
            for(i in 0..2) {
                val x=w*(.18f+i*.31f);val y=h*(.22f+i*.3f)
                drawOval(Color.White.copy(alpha=.58f),Offset(x-17f,y-48f),androidx.compose.ui.geometry.Size(13f,42f))
                drawOval(Color.White.copy(alpha=.58f),Offset(x+4f,y-48f),androidx.compose.ui.geometry.Size(13f,42f))
                drawCircle(Color.White.copy(alpha=.62f),24f,Offset(x,y))
                drawCircle(Color(0xFF6E9CC4),2.5f,Offset(x-7f,y-2f));drawCircle(Color(0xFF6E9CC4),2.5f,Offset(x+7f,y-2f))
                drawCircle(Color(0xFFEE9BBE),3f,Offset(x,y+5f))
            }
        }
    }
}
private fun Modifier.plushSurface(base: Color, radius: androidx.compose.ui.unit.Dp, strength: Float): Modifier = this.drawBehind {
    val r=radius.toPx()
    drawRoundRect(Brush.linearGradient(listOf(Color.White.copy(alpha=.98f),base,base.copy(alpha=.78f))),cornerRadius=androidx.compose.ui.geometry.CornerRadius(r,r))
    val w=size.width;val h=size.height
    for(i in 0 until (w*h/85f).toInt().coerceIn(50,520)) {
        val x=((i*73)%997)/997f*w;val y=((i*193+41)%991)/991f*h;val len=(2.2f+(i%6)*.65f)*strength
        drawLine(if(i%3==0)Color.White.copy(alpha=.34f) else Color(0xFF936A86).copy(alpha=.12f),Offset(x,y),Offset(x+len*.3f,y-len),strokeWidth=.75f)
    }
    drawRoundRect(Color.White.copy(alpha=.55f),cornerRadius=androidx.compose.ui.geometry.CornerRadius(r,r),style=Stroke(1.5.dp.toPx()))
}
