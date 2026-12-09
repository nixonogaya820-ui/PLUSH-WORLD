package com.dripscallion.plushworld

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class PlushKeyboardService : InputMethodService() {
    private var upperCase = false
    private var symbols = false

    override fun onCreateInputView(): View {
        val prefs = getSharedPreferences("plush_world_settings", MODE_PRIVATE)
        val palette = prefs.getInt("palette", 0)
        val language = prefs.getString("keyboard_language", "English") ?: "English"
        val soundEnabled = prefs.getBoolean("key_sound", false)
        val vibrationEnabled = prefs.getBoolean("key_vibration", true)
        val palettePink = when (palette) {
            1 -> Color.rgb(158, 220, 247)
            2 -> Color.rgb(188, 169, 234)
            3 -> Color.rgb(239, 220, 200)
            4 -> Color.rgb(242, 169, 207)
            else -> Color.rgb(244, 169, 207)
        }
        val paletteBlue = when (palette) {
            1 -> Color.rgb(205, 239, 252)
            2 -> Color.rgb(220, 205, 246)
            3 -> Color.rgb(200, 233, 247)
            4 -> Color.rgb(158, 220, 244)
            else -> Color.rgb(169, 221, 245)
        }

        val furStrength = prefs.getFloat("fur_level", 0.75f).coerceIn(0.2f, 1f)
        val pinkHighlight = blend(Color.WHITE, palettePink, furStrength * 0.72f)
        val blueHighlight = blend(Color.WHITE, paletteBlue, furStrength * 0.72f)
        val pinkShade = blend(palettePink, Color.BLACK, 0.08f * furStrength)
        val blueShade = blend(paletteBlue, Color.BLACK, 0.08f * furStrength)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(6, 8, 6, 8)
            background = FurTextureDrawable(Color.rgb(248, 222, 238), 22f, furStrength)
        }

        val rows = if (symbols) {
            listOf(
                listOf("1","2","3","4","5","6","7","8","9","0"),
                listOf("@","#","$","%","&","-","+","(",")","/"),
                listOf("*","\\\"","'",":",";","!","?"),
                listOf("ABC","⌫","space","↵")
            )
        } else {
            val letterRows = when (language) {
                "French" -> listOf(
                    listOf("a","z","e","r","t","y","u","i","o","p"),
                    listOf("q","s","d","f","g","h","j","k","l","m"),
                    listOf("⇧","w","x","c","v","b","n","⌫")
                )
                "Spanish" -> listOf(
                    listOf("q","w","e","r","t","y","u","i","o","p"),
                    listOf("a","s","d","f","g","h","j","k","l","ñ"),
                    listOf("⇧","z","x","c","v","b","n","m","⌫")
                )
                "German" -> listOf(
                    listOf("q","w","e","r","t","z","u","i","o","p"),
                    listOf("a","s","d","f","g","h","j","k","l","ß"),
                    listOf("⇧","y","x","c","v","b","n","m","⌫")
                )
                "Turkish" -> listOf(
                    listOf("q","w","e","r","t","y","u","ı","o","p"),
                    listOf("a","s","d","f","g","h","j","k","l","ş"),
                    listOf("⇧","z","x","c","v","b","n","m","⌫")
                )
                else -> listOf(
                    listOf("q","w","e","r","t","y","u","i","o","p"),
                    listOf("a","s","d","f","g","h","j","k","l"),
                    listOf("⇧","z","x","c","v","b","n","m","⌫")
                )
            }
            letterRows + listOf(listOf("?123",",","🌐","space",".","↵"))
        }

        // Quick plush emoji strip for fast expressive typing.
        val emojiStrip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(2, 2, 2, 5)
        }
        listOf("🐰", "🌸", "⭐", "💗", "✨", "🧸", "🌷").forEach { emoji ->
            val emojiKey = Button(this).apply {
                text = emoji
                textSize = 18f
                isAllCaps = false
                setTextColor(Color.rgb(75, 54, 73))
                background = FurTextureDrawable(blueHighlight, 16f, furStrength)
                setOnClickListener {
                    if (soundEnabled) playSoundEffect(android.view.SoundEffectConstants.CLICK)
                    if (vibrationEnabled) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    currentInputConnection?.commitText(emoji, 1)
                }
            }
            emojiStrip.addView(emojiKey, LinearLayout.LayoutParams(0, 40, 1f).apply {
                setMargins(2, 1, 2, 1)
            })
        }
        root.addView(emojiStrip)

        rows.forEachIndexed { rowIndex, labels ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            labels.forEach { label ->
                val wide = label in setOf("space", "⇧", "⌫", "↵", "?123", "ABC", "🌐")
                val shown = when (label) {
                    "space" -> language
                    "🌐" -> "🌐"
                    else -> if (upperCase && label.length == 1) label.uppercase() else label
                }
                val key = Button(this).apply {
                    text = shown
                    textSize = if (wide) 11f else 15f
                    typeface = Typeface.DEFAULT_BOLD
                    isAllCaps = false
                    setTextColor(Color.rgb(75, 54, 73))
                    background = FurTextureDrawable(
                        when {
                            label in setOf("space", "⇧", "⌫", "↵", "?123", "ABC", "🌐") -> Color.rgb(255, 239, 224)
                            rowIndex % 3 == 0 -> blueHighlight
                            rowIndex % 3 == 1 -> pinkHighlight
                            else -> Color.rgb(255, 239, 224)
                        },
                        18f,
                        furStrength
                    )
                    setOnClickListener {
                        if (soundEnabled) playSoundEffect(android.view.SoundEffectConstants.CLICK)
                        if (vibrationEnabled) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                        handleKey(label)
                    }
                }
                val weight = when (label) {
                    "space" -> 4f
                    "⇧", "⌫", "↵", "?123", "ABC", "🌐" -> 1.35f
                    else -> 1f
                }
                line.addView(key, LinearLayout.LayoutParams(0, 48, weight).apply {
                    setMargins(2, 3, 2, 3)
                })
            }
            root.addView(line)
        }
        return root
    }

    private fun handleKey(label: String) {
        val connection = currentInputConnection ?: return
        when (label) {
            "⌫" -> connection.deleteSurroundingText(1, 0)
            "↵" -> {
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                if (action != null && action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    connection.performEditorAction(action)
                } else connection.commitText("\n", 1)
            }
            "space" -> connection.commitText(" ", 1)
            "⇧" -> { upperCase = !upperCase; setInputView(onCreateInputView()) }
            "?123" -> { symbols = true; setInputView(onCreateInputView()) }
            "ABC" -> { symbols = false; setInputView(onCreateInputView()) }
            "🌐" -> {
                try { switchToNextInputMethod(false) } catch (_: Exception) { }
            }
            else -> connection.commitText(if (upperCase) label.uppercase() else label, 1)
        }
    }
}

private fun blend(from: Int, to: Int, amount: Float): Int {
    val t = amount.coerceIn(0f, 1f)
    val inverse = 1f - t
    return Color.rgb(
        (Color.red(from) * inverse + Color.red(to) * t).toInt(),
        (Color.green(from) * inverse + Color.green(to) * t).toInt(),
        (Color.blue(from) * inverse + Color.blue(to) * t).toInt()
    )
}
