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
    private var inputView: LinearLayout? = null
    private var keySound = false
    private var keyVibration = true
    private var language = "English"
    private var furStrength = 0.75f
    private var palette = 0

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        upperCase = attribute?.let {
            it.inputType and android.text.InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS != 0 ||
            it.inputType and android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES != 0
        } ?: false
        symbols = false
    }

    override fun onCreateInputView(): View = buildKeyboard()

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        inputView = buildKeyboard()
        setInputView(inputView)
    }

    private fun buildKeyboard(): LinearLayout {
        val prefs = getSharedPreferences("plush_world_settings", MODE_PRIVATE)
        palette = prefs.getInt("palette", 0)
        language = prefs.getString("keyboard_language", "English") ?: "English"
        keySound = prefs.getBoolean("key_sound", false)
        keyVibration = prefs.getBoolean("key_vibration", true)
        furStrength = prefs.getFloat("fur_level", 0.9f).coerceIn(0.2f, 1f)

        val palettePink = when (palette) {
            1 -> Color.rgb(153, 48, 238)
            2 -> Color.rgb(145, 35, 232)
            3 -> Color.rgb(194, 155, 220)
            4 -> Color.rgb(238, 65, 197)
            else -> Color.rgb(245, 169, 208)
        }
        val paletteBlue = when (palette) {
            1 -> Color.rgb(210, 115, 255)
            2 -> Color.rgb(190, 105, 255)
            3 -> Color.rgb(224, 188, 255)
            4 -> Color.rgb(255, 120, 220)
            else -> Color.rgb(158, 216, 245)
        }
        val pinkHighlight = blend(Color.WHITE, palettePink, furStrength * 0.72f)
        val blueHighlight = blend(Color.WHITE, paletteBlue, furStrength * 0.72f)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 7, 5, 7)
            background = FurTextureDrawable(blend(Color.rgb(255, 229, 242), Color.rgb(158, 216, 245), 0.22f), 22f, furStrength)
        }
        val strip = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        listOf("🐰", "🌸", "⭐", "💗", "✨", "🧸", "🌷").forEach { emoji ->
            strip.addView(makeKey(emoji, blueHighlight, 17f) {
                currentInputConnection?.commitText(emoji, 1)
            }, LinearLayout.LayoutParams(0, 39, 1f).apply { setMargins(2, 1, 2, 3) })
        }
        root.addView(strip)

        val editorType = currentInputEditorInfo?.inputType ?: android.text.InputType.TYPE_CLASS_TEXT
        val inputClass = editorType and android.text.InputType.TYPE_MASK_CLASS
        val variation = editorType and android.text.InputType.TYPE_MASK_VARIATION
        val isPhone = inputClass == android.text.InputType.TYPE_CLASS_PHONE
        val isNumber = inputClass == android.text.InputType.TYPE_CLASS_NUMBER
        val isEmail = inputClass == android.text.InputType.TYPE_CLASS_TEXT &&
            variation == android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        val isUrl = inputClass == android.text.InputType.TYPE_CLASS_TEXT &&
            variation == android.text.InputType.TYPE_TEXT_VARIATION_URI

        val rows = when {
            symbols || isNumber -> listOf(
                listOf("1","2","3","4","5","6","7","8","9","0"),
                listOf("@","#","$","%","&","-","+","(",")","/"),
                listOf("*","\\","'",":",";","!","?"),
                listOf("ABC","⌫","space","↵")
            )
            isPhone -> listOf(
                listOf("1","2","3"), listOf("4","5","6"), listOf("7","8","9"),
                listOf("*","0","+"), listOf("⌫","↵")
            )
            isEmail || isUrl -> listOf(
                listOf("q","w","e","r","t","y","u","i","o","p"),
                listOf("a","s","d","f","g","h","j","k","l"),
                listOf("⇧","z","x","c","v","b","n","m","⌫"),
                listOf("?123","@",".","space","↵")
            )
            else -> {
                val letterRows = when (language) {
                    "French" -> listOf(listOf("a","z","e","r","t","y","u","i","o","p"),listOf("q","s","d","f","g","h","j","k","l","m"),listOf("⇧","w","x","c","v","b","n","⌫"))
                    "Spanish" -> listOf(listOf("q","w","e","r","t","y","u","i","o","p"),listOf("a","s","d","f","g","h","j","k","l","ñ"),listOf("⇧","z","x","c","v","b","n","m","⌫"))
                    "German" -> listOf(listOf("q","w","e","r","t","z","u","i","o","p"),listOf("a","s","d","f","g","h","j","k","l","ß"),listOf("⇧","y","x","c","v","b","n","m","⌫"))
                    "Turkish" -> listOf(listOf("q","w","e","r","t","y","u","ı","o","p"),listOf("a","s","d","f","g","h","j","k","l","ş"),listOf("⇧","z","x","c","v","b","n","m","⌫"))
                    else -> listOf(listOf("q","w","e","r","t","y","u","i","o","p"),listOf("a","s","d","f","g","h","j","k","l"),listOf("⇧","z","x","c","v","b","n","m","⌫"))
                }
                letterRows + listOf(listOf("?123",",","🌐","space",".","↵"))
            }
        }
        rows.forEachIndexed { rowIndex, labels ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
            labels.forEach { label ->
                val wide = label in setOf("space","⇧","⌫","↵","?123","ABC","🌐")
                val shown = when(label) {
                    "space" -> if (isEmail) "space" else language
                    else -> if (upperCase && label.length == 1) label.uppercase() else label
                }
                val weight = when(label) {
                    "space" -> 4f
                    "⇧","⌫","↵","?123","ABC","🌐" -> 1.4f
                    else -> 1f
                }
                line.addView(makeKey(shown, when {
                    wide -> blend(Color.rgb(255, 183, 218), Color.rgb(158, 216, 245), 0.5f)
                    rowIndex % 2 == 0 -> blend(Color.rgb(255, 249, 242), blueHighlight, 0.48f)
                    else -> blend(Color.rgb(255, 249, 242), pinkHighlight, 0.48f)
                }, if(wide) 11f else 15f) { handleKey(label) },
                    LinearLayout.LayoutParams(0, 47, weight).apply { setMargins(2,3,2,3) })
            }
            root.addView(line)
        }
        inputView = root
        return root
    }

    private fun makeKey(label: String, color: Int, size: Float, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            textSize = size
            typeface = Typeface.create("sans-serif-rounded", Typeface.BOLD)
            isAllCaps = false
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(91, 61, 82))
            background = FurTextureDrawable(color, 19f, (furStrength * 1.12f).coerceAtMost(1f))
            setPadding(2, 1, 2, 1)
            minHeight = 0
            minimumHeight = 0
            minWidth = 0
            minimumWidth = 0
            stateListAnimator = null
            elevation = 5f
            translationZ = 1.5f
            letterSpacing = if (label.length > 1) 0.01f else 0f
            setOnClickListener {
                if (keySound) playSoundEffect(android.view.SoundEffectConstants.CLICK)
                if (keyVibration) performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                action()
            }
        }

    private fun handleKey(label: String) {
        val connection = currentInputConnection ?: return
        when(label) {
            "⌫" -> {
                try { connection.deleteSurroundingTextInCodePoints(1,0) }
                catch (_: Exception) { connection.deleteSurroundingText(1,0) }
            }
            "↵" -> {
                val action = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
                if (action != EditorInfo.IME_ACTION_NONE && action != EditorInfo.IME_ACTION_UNSPECIFIED) {
                    connection.performEditorAction(action)
                } else connection.commitText("\n",1)
            }
            "space" -> connection.commitText(" ",1)
            "⇧" -> { upperCase = !upperCase; setInputView(buildKeyboard()) }
            "?123" -> { symbols = true; setInputView(buildKeyboard()) }
            "ABC" -> { symbols = false; setInputView(buildKeyboard()) }
            "🌐" -> { try { switchToNextInputMethod(false) } catch (_: Exception) { } }
            else -> {
                val value = if (upperCase) label.uppercase() else label
                connection.commitText(value,1)
                if (upperCase && value.any { it.isLetter() }) {
                    upperCase = false
                    setInputView(buildKeyboard())
                }
            }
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
