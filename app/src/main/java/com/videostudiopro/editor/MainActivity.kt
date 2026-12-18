package com.videostudiopro.editor

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.*

class MainActivity : Activity() {

    private lateinit var imagePreview: ImageView
    private lateinit var videoPreview: VideoView
    private lateinit var emptyPreview: TextView

    private val photoRequest = 101
    private val videoRequest = 102

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(15, 17, 27)
        window.navigationBarColor = Color.rgb(15, 17, 27)

        val background = Color.rgb(15, 17, 27)
        val accent = Color.rgb(115, 85, 255)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(24), dp(20), dp(24))
            setBackgroundColor(background)
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        val header = TextView(this).apply {
            text = "VIDEO STUDIO PRO"
            textSize = 24f
            setTextColor(Color.WHITE)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
        }
        root.addView(header)

        val subtitle = TextView(this).apply {
            text = "Kreativitas tanpa batas."
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(6), 0, dp(22))
        }
        root.addView(subtitle)

        val section = TextView(this).apply {
            text = "PRATINJAU MEDIA"
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(180, 180, 200))
            setPadding(0, 0, 0, dp(10))
        }
        root.addView(section)

        val previewBox = FrameLayout(this).apply {
            setBackground(rounded(Color.rgb(32, 35, 50), 18))
        }

        emptyPreview = TextView(this).apply {
            text = "▶\n\nPilih foto atau video\nuntuk memulai proyek"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        imagePreview = ImageView(this).apply {
            visibility = View.GONE
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        videoPreview = VideoView(this).apply {
            visibility = View.GONE
        }

        previewBox.addView(emptyPreview, FrameLayout.LayoutParams(-1, -1))
        previewBox.addView(imagePreview, FrameLayout.LayoutParams(-1, -1))
        previewBox.addView(videoPreview, FrameLayout.LayoutParams(-1, -1))

        root.addView(
            previewBox,
            LinearLayout.LayoutParams(-1, dp(230)).apply {
                bottomMargin = dp(24)
            }
        )

        addSection(root, "MULAI EDITING")

        addActionButton(root, "＋  Pilih Foto", accent) {
            openGallery("image/*", photoRequest)
        }

        addActionButton(root, "▶  Pilih Video", Color.rgb(45, 145, 220)) {
            openGallery("video/*", videoRequest)
        }

        addSection(root, "FITUR STUDIO")

        addActionButton(root, "Audio & Musik", Color.rgb(45, 49, 67)) {
            showMessage("Fitur audio sedang dalam pengembangan")
        }

        addActionButton(root, "Efek & Filter", Color.rgb(45, 49, 67)) {
            showMessage("Fitur efek sedang dalam pengembangan")
        }

        addActionButton(root, "Teks & Subtitle", Color.rgb(45, 49, 67)) {
            showMessage("Fitur teks sedang dalam pengembangan")
        }

        addActionButton(root, "AI Studio", Color.rgb(45, 49, 67)) {
            showMessage("AI Studio akan dikembangkan pada tahap berikutnya")
        }

        val footer = TextView(this).apply {
            text = "VIDEO STUDIO PRO  •  VERSION 1.0"
            textSize = 11f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
            setPadding(0, dp(24), 0, dp(8))
        }
        root.addView(footer)

        setContentView(scroll)
    }

    private fun rounded(color: Int, radius: Int): GradientDrawable {
        return GradientDrawable().apply {
            setColor(color)
            cornerRadius = dp(radius).toFloat()
        }
    }

    private fun addSection(parent: LinearLayout, label: String) {
        val text = TextView(this).apply {
            this.text = label
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(5), 0, dp(12))
        }
        parent.addView(text)
    }

    private fun addActionButton(
        parent: LinearLayout,
        label: String,
        color: Int,
        action: () -> Unit
    ) {
        val button = TextView(this).apply {
            text = label
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            setPadding(dp(18), 0, dp(18), 0)
            background = rounded(color, 13)
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(-1, dp(54)).apply {
                bottomMargin = dp(11)
            }
        )
    }

    private fun openGallery(type: String, requestCode: Int) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            this.type = type
        }

        try {
            startActivityForResult(intent, requestCode)
        } catch (e: Exception) {
            showMessage("Galeri tidak dapat dibuka")
        }
    }

    @Deprecated("Deprecated in Android, retained for compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK || data?.data == null) return

        val uri = data.data!!

        try {
            when (requestCode) {
                photoRequest -> {
                    videoPreview.stopPlayback()
                    videoPreview.visibility = View.GONE
                    imagePreview.setImageURI(uri)
                    imagePreview.visibility = View.VISIBLE
                    emptyPreview.visibility = View.GONE
                }

                videoRequest -> {
                    imagePreview.setImageURI(null)
                    imagePreview.visibility = View.GONE
                    videoPreview.visibility = View.VISIBLE
                    emptyPreview.visibility = View.GONE

                    videoPreview.setVideoURI(uri)
                    videoPreview.setOnPreparedListener { player ->
                        player.start()
                    }
                    videoPreview.setOnErrorListener { _, _, _ ->
                        showMessage("Video tidak dapat diputar")
                        true
                    }
                }
            }
        } catch (e: Exception) {
            showMessage("Gagal membuka media")
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    override fun onPause() {
        super.onPause()
        if (::videoPreview.isInitialized && videoPreview.isPlaying) {
            videoPreview.pause()
        }
    }
}
