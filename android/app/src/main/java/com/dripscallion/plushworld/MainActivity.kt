package com.dripscallion.plushworld

import android.app.WallpaperManager
import android.app.role.RoleManager
import android.view.inputmethod.InputMethodManager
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
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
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
    PlushPalette("Purple Cloud", Color(0xFFFF55C8), Color(0xFF8A24E8), Color(0xFF09051B)),
    PlushPalette("White Teddy", Color(0xFFEFDCC8), Color(0xFFC8E9F7), Color(0xFFFFF4E5)),
    PlushPalette("Rainbow Cotton", Color(0xFFF2A9CF), Color(0xFF9EDCF4), Color(0xFFFFE9D5))
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { PlushApp(onKeyboard = { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }, onWallpaper = { paletteIndex, lock, style -> applyPlushWallpaper(paletteIndex, lock, style) }) }
    }
}

@Composable
private fun PlushApp(onKeyboard: () -> Unit, onWallpaper: (Int, Boolean, String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("plush_world_settings", android.content.Context.MODE_PRIVATE) }
    var selectedIndex by remember { mutableIntStateOf(prefs.getInt("palette", 0).coerceIn(palettes.indices)) }
    var language by remember { mutableStateOf(prefs.getString("keyboard_language", "English") ?: "English") }
    var sound by remember { mutableStateOf(prefs.getBoolean("key_sound", false)) }
    var vibration by remember { mutableStateOf(prefs.getBoolean("key_vibration", true)) }
    var furLevel by remember { mutableFloatStateOf(prefs.getFloat("fur_level", 0.75f)) }
    var activeTab by remember { mutableIntStateOf(0) }
    var galleryLock by remember { mutableStateOf(false) }
    var wallpaperStyle by remember { mutableStateOf(prefs.getString("wallpaper_style", "bunny") ?: "bunny") }
    var appIconStyle by remember { mutableStateOf(prefs.getString("app_icon_style", "plush") ?: "plush") }
    var languageMenu by remember { mutableStateOf(false) }
    val homeRoleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { }
    val roleManager = remember { context.getSystemService(RoleManager::class.java) }
    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) try {
            val bitmap = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
            if (bitmap != null) {
                val flag = if (galleryLock) WallpaperManager.FLAG_LOCK else WallpaperManager.FLAG_SYSTEM
                WallpaperManager.getInstance(context).setBitmap(bitmap, null, true, flag)
                android.widget.Toast.makeText(context, if (galleryLock) "Gallery wallpaper applied to Lock Screen" else "Gallery wallpaper applied to Home Screen", android.widget.Toast.LENGTH_SHORT).show()
            }
        } catch (error: Exception) {
            android.widget.Toast.makeText(context, "Could not apply wallpaper: ${error.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }
    val selected = palettes[selectedIndex]
    val tabs = listOf("Home", "Appearance", "Wallpaper", "Layout", "Keyboard", "Windows", "Settings", "Customize")
    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            PlushPatternBackdrop(selected)
            Column(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("🧸 PLUSH WORLD", fontSize = 27.sp, fontWeight = FontWeight.Black, color = Color(0xFF5B237F))
                Text("Launcher control centre", color = Color(0xFF8753A8))
                Spacer(Modifier.height(10.dp))
                ScrollableTabRow(selectedTabIndex = activeTab, edgePadding = 0.dp) {
                    tabs.forEachIndexed { index, title -> Tab(selected = activeTab == index, onClick = { activeTab = index }, text = { Text(title) }) }
                }
                Spacer(Modifier.height(12.dp))
                Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {
                    when (activeTab) {
                        0 -> {
                            PlushPreview(selected, furLevel)
                            Spacer(Modifier.height(12.dp))
                            Text("Your plush launcher is ready to personalise.", fontWeight = FontWeight.Bold)
                            Button(onClick = { activeTab = 2 }, modifier = Modifier.fillMaxWidth()) { Text("Change wallpaper") }
                            OutlinedButton(onClick = { activeTab = 1 }, modifier = Modifier.fillMaxWidth()) { Text("Customise appearance") }
                        }
                        1 -> {
                            Text("THEME PALETTE", fontWeight = FontWeight.Bold)
                            palettes.forEachIndexed { index, palette ->
                                Button(onClick = { selectedIndex = index; prefs.edit().putInt("palette", index).apply() },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = palette.pink)) {
                                    Text((if (selectedIndex == index) "✓ " else "") + palette.name, color = Color(0xFF50384B))
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("Plush texture strength: ${(furLevel * 100).toInt()}%")
                            Slider(value = furLevel, onValueChange = { furLevel = it; prefs.edit().putFloat("fur_level", it).apply() }, valueRange = 0.2f..1f)
                            Text("The palette and texture are used by PLUSH WORLD launcher surfaces and its keyboard. Other apps change only where Android or the app supports them.", fontSize = 12.sp)
                        }
                        2 -> {
                            Text("WALLPAPER", fontWeight = FontWeight.Bold)
                            Text("Choose an image from your device, or generate a matching plush wallpaper.")
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { galleryLock = false; galleryPicker.launch("image/*") }, modifier = Modifier.weight(1f)) { Text("Gallery → Home") }
                                Button(onClick = { galleryLock = true; galleryPicker.launch("image/*") }, modifier = Modifier.weight(1f)) { Text("Gallery → Lock") }
                            }
                            Button(onClick = { onWallpaper(selectedIndex, false, wallpaperStyle) }, modifier = Modifier.fillMaxWidth()) { Text("Apply PLUSH wallpaper to Home") }
                            OutlinedButton(onClick = { onWallpaper(selectedIndex, true, wallpaperStyle) }, modifier = Modifier.fillMaxWidth()) { Text("Apply PLUSH wallpaper to Lock Screen") }
                        }
                        3 -> {
                            Text("HOME SCREEN LAYOUT", fontWeight = FontWeight.Bold)
                            Text("Choose the app grid density on the launcher.")
                            var gridSize by remember { mutableIntStateOf(prefs.getInt("grid_columns", 4)) }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(3,4,5,6).forEach { count ->
                                    FilterChip(selected = gridSize == count, onClick = { gridSize = count; prefs.edit().putInt("grid_columns", count).apply() }, label = { Text("${count} columns") })
                                }
                            }
                            Text("The selected grid density is applied to both the home app grid and the All Apps drawer.", fontSize = 12.sp)
                            Text("App folders, draggable icon placement and widgets are not yet fully implemented in this build.", fontSize = 12.sp)
                        }
                        4 -> {
                            Text("PLUSH KEYBOARD", fontWeight = FontWeight.Bold)
                            Box {
                                OutlinedButton(onClick = { languageMenu = true }) { Text("Language: $language  ▾") }
                                DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                                    listOf("English", "Kiswahili", "French", "German", "Spanish", "Portuguese", "Italian", "Turkish", "Dutch").forEach { option ->
                                        DropdownMenuItem(text = { Text(option) }, onClick = { language = option; prefs.edit().putString("keyboard_language", option).apply(); languageMenu = false })
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Key sounds", Modifier.weight(1f))
                                Switch(checked = sound, onCheckedChange = { sound = it; prefs.edit().putBoolean("key_sound", it).apply() })
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Key vibration", Modifier.weight(1f))
                                Switch(checked = vibration, onCheckedChange = { vibration = it; prefs.edit().putBoolean("key_vibration", it).apply() })
                            }
                            Button(onClick = onKeyboard, modifier = Modifier.fillMaxWidth()) { Text("Open Android keyboard settings") }
                            Text("More writing systems can be selected through Android's input-method switcher.", fontSize = 12.sp)
                        }
                        5 -> {
                            Text("WINDOWS", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("PLUSH WORLD Windows controls", fontWeight = FontWeight.Bold)
                            Text("Choose the same plush style for your Windows laptop. These preferences are shown here; Windows changes must be applied on the laptop itself.")
                            Spacer(Modifier.height(10.dp))
                            listOf(
                                "🖥️  Desktop & lock-screen wallpapers" to "Choose a plush background for your Windows desktop.",
                                "🎨  Appearance & colours" to "Purple Cloud, Pink Bunny, Baby Blue Plush, White Teddy and Rainbow Cotton.",
                                "📁  Icons & folders" to "Create plush-style icons for supported Windows shortcuts.",
                                "🐾  Cursor" to "Use a matching paw-style pointer and restore the default pointer.",
                                "⌨️  On-screen keyboard" to "Open the floating plush keyboard for typing on Windows."
                            ).forEach { (heading, detail) ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.78f))
                                ) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text(heading, fontWeight = FontWeight.Bold, color = Color(0xFF5B237F))
                                        Text(detail, fontSize = 12.sp, color = Color(0xFF594B60))
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text("Important: this Android tab does not remotely control your laptop. Windows applies these settings locally when PLUSH WORLD is running on Windows.", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }

                        7 -> {
                            Text("✨ PERSONALIZE YOUR WORLD", fontWeight = FontWeight.Bold, fontSize = 19.sp)
                            Text("Pick a theme, wallpaper and app icon style. Your choices are saved on this device.", fontSize = 12.sp)
                            Spacer(Modifier.height(10.dp))
                            Text("🎨 THEMES", fontWeight = FontWeight.Bold)
                            palettes.forEachIndexed { index, palette ->
                                FilterChip(selected = selectedIndex == index, onClick = { selectedIndex = index; prefs.edit().putInt("palette", index).apply() }, label = { Text(palette.name) }, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp))
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("🖼️ WALLPAPERS", fontWeight = FontWeight.Bold)
                            val wallpaperOptions = listOf("bunny" to "⭐ Pink Bunny Fur (First)", "couples" to "💗 Swing Together — Special Photo", "waterfall" to "Waterfall Paradise", "rainforest" to "Rainforest Mist", "safari" to "African Safari Sunset", "mountain" to "Mountain Lake", "beach" to "Tropical Beach", "coast" to "Ocean Cliffs", "garden" to "Flower Garden", "bamboo" to "Bamboo Forest", "lavender" to "Lavender Fields", "valley" to "Green Valley", "city" to "City Lights", "rainy" to "Rainy Cafe", "autumn" to "Autumn Forest", "desert" to "Golden Desert", "stars" to "Starry Dunes", "aurora" to "Aurora Lake", "island" to "Island Falls")
                            wallpaperOptions.forEach { (key, label) ->
                                FilterChip(selected = wallpaperStyle == key, onClick = { wallpaperStyle = key; prefs.edit().putString("wallpaper_style", key).apply() }, label = { Text(label) }, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp))
                            }
                            Text("💗 COUPLES — SPECIAL PHOTO", fontWeight = FontWeight.Bold)
                            Image(painter = painterResource(R.drawable.couples_swing), contentDescription = "Special Couples swing photo", modifier = Modifier.fillMaxWidth().height(250.dp).clip(RoundedCornerShape(22.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                            Text("Your requested photo is included here for every PLUSH WORLD user.", fontSize = 12.sp)
                            Button(onClick = { wallpaperStyle = "couples"; prefs.edit().putString("wallpaper_style", "couples").apply() }, modifier = Modifier.fillMaxWidth()) { Text("Select this Couples photo") }
                            Text("🌍 REAL PHOTO WALLPAPER GALLERY", fontWeight = FontWeight.Bold)
                            val scenicPhotos = listOf("waterfall" to ("Waterfall Paradise" to R.drawable.wallpaper_waterfall), "beach" to ("Tropical Beach" to R.drawable.wallpaper_beach), "mountain" to ("Mountain Lake" to R.drawable.wallpaper_mountain), "bamboo" to ("Bamboo Forest" to R.drawable.wallpaper_bamboo), "aurora" to ("Aurora Lake" to R.drawable.wallpaper_aurora), "lavender" to ("Lavender Fields" to R.drawable.wallpaper_lavender))
                            scenicPhotos.chunked(2).forEach { pair ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    pair.forEach { (key, item) ->
                                        Column(Modifier.weight(1f).clickable { wallpaperStyle = key; prefs.edit().putString("wallpaper_style", key).apply() }) {
                                            Image(painter = painterResource(item.second), contentDescription = item.first, modifier = Modifier.fillMaxWidth().height(105.dp).clip(RoundedCornerShape(14.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                            Text(item.first, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(5.dp))
                                        }
                                    }
                                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                                }
                            }
                            Text("🌍 REAL PHOTO WALLPAPERS", fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Image(painter = painterResource(R.drawable.wallpaper_waterfall), contentDescription = "Waterfall Paradise", modifier = Modifier.weight(1f).height(110.dp).clip(RoundedCornerShape(14.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                Image(painter = painterResource(R.drawable.wallpaper_beach), contentDescription = "Tropical Beach", modifier = Modifier.weight(1f).height(110.dp).clip(RoundedCornerShape(14.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Image(painter = painterResource(R.drawable.wallpaper_mountain), contentDescription = "Mountain Lake", modifier = Modifier.weight(1f).height(110.dp).clip(RoundedCornerShape(14.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                Image(painter = painterResource(R.drawable.wallpaper_bamboo), contentDescription = "Bamboo Forest", modifier = Modifier.weight(1f).height(110.dp).clip(RoundedCornerShape(14.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Image(painter = painterResource(R.drawable.wallpaper_aurora), contentDescription = "Aurora Lake", modifier = Modifier.weight(1f).height(110.dp).clip(RoundedCornerShape(14.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                                Image(painter = painterResource(R.drawable.wallpaper_lavender), contentDescription = "Lavender Fields", modifier = Modifier.weight(1f).height(110.dp).clip(RoundedCornerShape(14.dp)), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
                            }
                            Text("Apply selected wallpaper", fontWeight = FontWeight.SemiBold)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { onWallpaper(selectedIndex, false, wallpaperStyle) }, modifier = Modifier.weight(1f)) { Text("Home screen") }
                                OutlinedButton(onClick = { onWallpaper(selectedIndex, true, wallpaperStyle) }, modifier = Modifier.weight(1f)) { Text("Lock screen") }
                            }
                            Spacer(Modifier.height(10.dp))
                            Text("📱 APP ICON APPEARANCE", fontWeight = FontWeight.Bold)
                            val iconOptions = listOf("plush" to "3D Plush", "rounded" to "Rounded", "squircle" to "Squircle", "circle" to "Circle")
                            iconOptions.forEach { (key, label) ->
                                FilterChip(selected = appIconStyle == key, onClick = { appIconStyle = key; prefs.edit().putString("app_icon_style", key).apply() }, label = { Text(label) }, modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp))
                            }
                            Text("LIVE PREVIEW", fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                                listOf("☎️" to "Phone", "💬" to "Chat", "📷" to "Camera", "🎵" to "Music").forEach { (emoji, label) ->
                                    val shape = when (appIconStyle) {
                                        "circle" -> CircleShape
                                        "squircle" -> RoundedCornerShape(28.dp)
                                        "rounded" -> RoundedCornerShape(15.dp)
                                        else -> RoundedCornerShape(22.dp)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(Modifier.size(58.dp).clip(shape).background(Brush.linearGradient(listOf(selected.pink, selected.blue))).border(1.dp, Color.White, shape), contentAlignment = Alignment.Center) { Text(emoji, fontSize = 23.sp) }
                                        Text(label, fontSize = 10.sp)
                                    }
                                }
                            }
                            Text("The selected icon style is used by the PLUSH WORLD launcher app grid. Other apps may keep their original icon artwork.", fontSize = 12.sp)
                        }
                        else -> {
                            Text("SETTINGS", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                            Text("PLUSH WORLD version 0.1.0")
                            Text("MAKE PLUSH WORLD YOUR DEFAULT", fontWeight = FontWeight.Bold)
                            Text("1. Set launcher: choose PLUSH WORLD as the Home app.")
                            Button(onClick = {
                                if (android.os.Build.VERSION.SDK_INT >= 29 && roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                                    homeRoleLauncher.launch(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                                } else {
                                    context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS))
                                }
                            }, modifier = Modifier.fillMaxWidth()) { Text("Set PLUSH WORLD as Launcher") }
                            Divider()
                            Text("2. Enable the keyboard: Android will show installed keyboards. Turn on PLUSH WORLD Keyboard there.")
                            Button(onClick = { context.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) { Text("Enable PLUSH WORLD Keyboard") }
                            Text("3. Select it as your active keyboard.")
                            OutlinedButton(onClick = {
                                val imm = context.getSystemService(android.content.Context.INPUT_METHOD_SERVICE) as InputMethodManager
                                imm.showInputMethodPicker()
                            }, modifier = Modifier.fillMaxWidth()) { Text("Choose PLUSH WORLD Keyboard") }
                            OutlinedButton(onClick = { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }, modifier = Modifier.fillMaxWidth()) { Text("Android Display Settings") }
                            Text("After enabling it in Android settings, tap Choose PLUSH WORLD Keyboard and select it from the list. You can switch back to another keyboard any time.", fontSize = 12.sp)
                            Text("System-wide recolouring of third-party apps depends on Android version, manufacturer theme support and each app. PLUSH WORLD cannot force unsupported apps to change.", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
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


private fun ComponentActivity.applyPlushWallpaper(paletteIndex: Int, lock: Boolean, wallpaperStyle: String) {
    val palettes = listOf(
        Triple(0xFFF4A9CF.toInt(), 0xFFA9DDF5.toInt(), 0xFFFFE7F3.toInt()),
        Triple(0xFFF6B9D9.toInt(), 0xFF9EDCF7.toInt(), 0xFFE4F6FF.toInt()),
        Triple(0xFFE9B9E0.toInt(), 0xFFBCA9EA.toInt(), 0xFFF1E9FF.toInt()),
        Triple(0xFFEFDCC8.toInt(), 0xFFC8E9F7.toInt(), 0xFFFFF4E5.toInt()),
        Triple(0xFFF2A9CF.toInt(), 0xFF9EDCF4.toInt(), 0xFFFFE9D5.toInt())
    )
    val palette = palettes[paletteIndex.coerceIn(palettes.indices)]
    val scenicRes = when (wallpaperStyle) {
        "waterfall" -> R.drawable.wallpaper_waterfall
        "beach" -> R.drawable.wallpaper_beach
        "mountain" -> R.drawable.wallpaper_mountain
        "bamboo" -> R.drawable.wallpaper_bamboo
        "aurora" -> R.drawable.wallpaper_aurora
        "lavender" -> R.drawable.wallpaper_lavender
        else -> 0
    }
    if (scenicRes != 0) {
        val scenicBitmap = BitmapFactory.decodeResource(resources, scenicRes)
        WallpaperManager.getInstance(this).setBitmap(scenicBitmap, null, true, if (lock) WallpaperManager.FLAG_LOCK else WallpaperManager.FLAG_SYSTEM)
        return
    }
    if (wallpaperStyle == "couples") {
        val photo = BitmapFactory.decodeResource(resources, R.drawable.couples_swing)
        WallpaperManager.getInstance(this).setBitmap(photo, null, true, if (lock) WallpaperManager.FLAG_LOCK else WallpaperManager.FLAG_SYSTEM)
        return
    }
    val wallpaperColors = when (wallpaperStyle) {
        "bunny" -> Triple(0xFFF9C9E2.toInt(), 0xFFF5A9D0.toInt(), 0xFF9ED8F5.toInt())
        "sky" -> Triple(0xFF82C9F2.toInt(), 0xFFE5F8FF.toInt(), 0xFFF9D9EB.toInt())
        "night" -> Triple(0xFF342B58.toInt(), 0xFF8873B8.toInt(), 0xFF211B3D.toInt())
        "flower" -> Triple(0xFFF7B7D7.toInt(), 0xFFD8C5F4.toInt(), 0xFFFFE6F2.toInt())
        "mint" -> Triple(0xFFBDEBDC.toInt(), 0xFFE5F7D8.toInt(), 0xFFC5E8F5.toInt())
        else -> Triple(0xFFF8B9D7.toInt(), 0xFFB8E5FB.toInt(), 0xFFD2C0F1.toInt())
    }
    val bitmap = Bitmap.createBitmap(1080, 1920, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    paint.shader = LinearGradient(0f, 0f, 1080f, 1920f, wallpaperColors.first, wallpaperColors.second, Shader.TileMode.CLAMP)
    canvas.drawRect(0f, 0f, 1080f, 1920f, paint)
    paint.shader = null
    if (wallpaperStyle == "bunny") {
        paint.color = android.graphics.Color.argb(95, 255, 255, 255)
        canvas.drawOval(365f, 300f, 520f, 900f, paint)
        canvas.drawOval(560f, 270f, 715f, 870f, paint)
        paint.color = android.graphics.Color.rgb(236, 202, 220)
        canvas.drawOval(350f, 580f, 730f, 1040f, paint)
        paint.color = android.graphics.Color.rgb(255, 249, 253)
        canvas.drawOval(390f, 600f, 690f, 980f, paint)
        paint.color = android.graphics.Color.rgb(91, 102, 130)
        canvas.drawCircle(480f, 780f, 13f, paint)
        canvas.drawCircle(600f, 780f, 13f, paint)
        paint.color = android.graphics.Color.rgb(238, 158, 190)
        canvas.drawCircle(540f, 820f, 13f, paint)
        paint.color = android.graphics.Color.argb(110, 255, 145, 190)
        canvas.drawCircle(435f, 835f, 24f, paint)
        canvas.drawCircle(645f, 835f, 24f, paint)
        paint.color = android.graphics.Color.argb(190, 255, 255, 255)
        for (i in 0 until 7) {
            val x = 120f + i * 135f
            val y = 1180f + (i % 2) * 220f
            for (j in 0 until 5) {
                val angle = j * (Math.PI * 2.0 / 5.0)
                canvas.drawCircle(x + kotlin.math.cos(angle).toFloat() * 27f, y + kotlin.math.sin(angle).toFloat() * 27f, 23f, paint)
            }
            paint.color = android.graphics.Color.rgb(255, 218, 125)
            canvas.drawCircle(x, y, 16f, paint)
            paint.color = android.graphics.Color.argb(190, 255, 255, 255)
        }
    }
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
