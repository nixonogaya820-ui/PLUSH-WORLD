package com.dripscallion.plushworld

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.view.View
import android.widget.Button
import android.widget.LinearLayout

class PlushKeyboardService : InputMethodService() {
    override fun onCreateInputView(): View {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(5, 8, 5, 8)
            setBackgroundColor(Color.rgb(248, 222, 238))
        }
        listOf("1234567890", "QWERTYUIOP", "ASDFGHJKL", "⇧ZXCVBNM⌫", "🌐 , English   space   ↵").forEachIndexed { index, row ->
            val line = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
            row.forEach { character ->
                val key = Button(this).apply {
                    text = character.toString()
                    textSize = if (character == ' ') 10f else 14f
                    setTextColor(Color.rgb(75, 54, 73))
                    background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        intArrayOf(Color.WHITE, if(index % 2 == 0) Color.rgb(255,224,241) else Color.rgb(211,239,251))).apply {
                        cornerRadius = 16f
                        setStroke(2, Color.WHITE)
                    }
                    setOnClickListener {
                        val connection = currentInputConnection ?: return@setOnClickListener
                        when (character) {
                            '⌫' -> connection.deleteSurroundingText(1, 0)
                            '↵' -> connection.commitText("\n", 1)
                            ' ' -> connection.commitText(" ", 1)
                            '⇧', '🌐' -> Unit
                            else -> connection.commitText(character.toString().lowercase(), 1)
                        }
                    }
                }
                line.addView(key, LinearLayout.LayoutParams(0, 48, 1f).apply { setMargins(2, 2, 2, 2) })
            }
            root.addView(line)
        }
        return root
    }
}
