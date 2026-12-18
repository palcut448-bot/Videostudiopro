package com.videostudiopro.editor

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(15, 17, 25)
        window.navigationBarColor = Color.rgb(15, 17, 25)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 20)
            setBackgroundColor(Color.rgb(15, 17, 25))
        }

        val title = TextView(this).apply {
            text = "VIDEO STUDIO PRO"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        root.addView(title)

        val preview = TextView(this).apply {
            text = "▶\n\nPREVIEW MEDIA\n\nMulai proyek editing kamu"
            textSize = 19f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(35, 39, 55))
        }

        root.addView(preview, LinearLayout.LayoutParams(-1, 240))

        fun addButton(label: String) {
            val button = Button(this).apply {
                text = label
                setOnClickListener {
                    Toast.makeText(context, label, Toast.LENGTH_SHORT).show()
                }
            }
            root.addView(button)
        }

        addButton("EDIT FOTO")
        addButton("EDIT VIDEO")
        addButton("AUDIO & MUSIK")
        addButton("PENGATURAN")

        setContentView(root)
    }
}
