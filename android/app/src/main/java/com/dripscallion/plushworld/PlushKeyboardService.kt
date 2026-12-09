package com.dripscallion.plushworld

import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout

class PlushKeyboardService : InputMethodService() {
    private var upperCase = false
    private var symbols = false

    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(6, 8, 6, 8)
            setBackgroundColor(Color.rgb(248, 222, 238))
        }

        val rows = if (symbols) {
            listOf(
                listOf("1","2","3","4","5","6","7","8","9","0"),
                listOf("@","#","$","%","&","-","+","(",")","/"),
                listOf("*","\"","'",":",";","!","?"),
                listOf("ABC","⌫","space","↵")
            )
        } else {
            listOf(
                listOf("q","w","e","r","t","y","u","i","o","p"),
                listOf("a","s","d","f","g","h","j","k","l"),
                listOf("⇧","z","x","c","v","b","n","m","⌫"),
                listOf("?123",",","🌐","space",".","↵")
            )
        }

        rows.forEachIndexed { rowIndex, labels ->
            val line = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            labels.forEach { label ->
                val wide = label in setOf("space", "⇧", "⌫", "↵", "?123", "ABC", "🌐")
                val shown = when (label) {
                    "space" -> "English"
                    "🌐" -> "◎"
                    else -> if (upperCase && label.length == 1) label.uppercase() else label
                }
                val key = Button(this).apply {
                    text = shown
                    textSize = if (wide) 11f else 15f
                    typeface = Typeface.DEFAULT_BOLD
                    isAllCaps = false
                    setTextColor(Color.rgb(75, 54, 73))
                    background = GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        if (rowIndex % 2 == 0)
                            intArrayOf(Color.WHITE, Color.rgb(255, 218, 239), Color.rgb(244, 190, 222))
                        else
                            intArrayOf(Color.WHITE, Color.rgb(218, 241, 252), Color.rgb(177, 222, 245))
                    ).apply {
                        cornerRadius = 18f
                        setStroke(2, Color.WHITE)
                    }
                    setOnClickListener { handleKey(label) }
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
