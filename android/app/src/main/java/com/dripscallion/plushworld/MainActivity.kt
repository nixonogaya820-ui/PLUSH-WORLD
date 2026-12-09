package com.dripscallion.plushworld

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
        setContent { PlushApp(onKeyboard = { startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS)) }) }
    }
}

@Composable
private fun PlushApp(onKeyboard: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("plush_world_settings", android.content.Context.MODE_PRIVATE) }
    var selectedIndex by remember { mutableIntStateOf(prefs.getInt("palette", 0).coerceIn(palettes.indices)) }
    var language by remember { mutableStateOf(prefs.getString("keyboard_language", "English") ?: "English") }
    var sound by remember { mutableStateOf(prefs.getBoolean("key_sound", false)) }
    var vibration by remember { mutableStateOf(prefs.getBoolean("key_vibration", true)) }
    var furLevel by remember { mutableFloatStateOf(prefs.getFloat("fur_level", 0.75f)) }
    var settingsOpen by remember { mutableStateOf(false) }
    var languageMenu by remember { mutableStateOf(false) }
    val selected = palettes[selectedIndex]

    MaterialTheme {
        Surface(Modifier.fillMaxSize(), color = selected.base) {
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
                OutlinedButton(onClick = { settingsOpen = true }) { Text("⚙ Settings") }
                Text("Your theme choices are saved on this device. Android only allows system-wide changes in supported areas.", fontSize = 12.sp, color = Color(0xFF765B73), modifier = Modifier.padding(top=8.dp))
            }
        }
    }

    if (settingsOpen) {
        AlertDialog(
            onDismissRequest = { settingsOpen = false },
            title = { Text("PLUSH WORLD Settings") },
            text = {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                    Text("Keyboard language", fontWeight = FontWeight.Bold)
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
                }
            },
            confirmButton = { TextButton(onClick = { settingsOpen = false }) { Text("Done") } },
            dismissButton = { TextButton(onClick = onKeyboard) { Text("Keyboard settings") } }
        )
    }
}

@Composable
private fun PlushPreview(p: PlushPalette, furLevel: Float) {
    Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(p.pink,p.base,p.blue)), RoundedCornerShape(30.dp)).padding(14.dp)) {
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
        Box(Modifier.padding(vertical=4.dp).background(Brush.linearGradient(listOf(Color.White,color)), RoundedCornerShape(22.dp)).border(1.dp,Color.White.copy(alpha=.8f),RoundedCornerShape(22.dp)).padding(horizontal=14.dp, vertical=11.dp)) {
            Text(text, color=Color(0xFF493B4B), fontSize=13.sp)
        }
    }
}

@Composable
private fun FurKey(label:String, modifier:Modifier, p:PlushPalette, furLevel:Float) {
    Box(modifier.height(38.dp).background(Brush.linearGradient(listOf(Color.White,p.base)), RoundedCornerShape(11.dp)).border((1f + furLevel).dp,Color.White.copy(alpha=.9f),RoundedCornerShape(11.dp)), contentAlignment=Alignment.Center) {
        Text(label, fontWeight=FontWeight.Bold, color=Color(0xFF493B4B))
    }
}
