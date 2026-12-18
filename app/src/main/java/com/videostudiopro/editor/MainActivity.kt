package com.videostudiopro.editor

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.ContentValues
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity() {

    private lateinit var photoView: ImageView
    private lateinit var videoView: VideoView
    private lateinit var statusView: TextView

    private var originalBitmap: Bitmap? = null
    private var editedBitmap: Bitmap? = null

    private val photoRequest = 101
    private val videoRequest = 102

    private val purple = Color.rgb(119, 91, 255)
    private val panel = Color.rgb(35, 39, 56)

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        window.statusBarColor = Color.rgb(15, 17, 27)
        window.navigationBarColor = Color.rgb(15, 17, 27)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(22), dp(18), dp(24))
            setBackgroundColor(Color.rgb(15, 17, 27))
        }

        val scroll = ScrollView(this)
        scroll.addView(root)

        val title = TextView(this).apply {
            text = "VIDEO STUDIO PRO"
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
        }
        root.addView(title)

        val subtitle = TextView(this).apply {
            text = "Creative Editing Studio"
            textSize = 13f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(5), 0, dp(22))
        }
        root.addView(subtitle)

        addSection(root, "MEDIA PREVIEW")

        val preview = FrameLayout(this).apply {
            setBackground(rounded(panel, 16))
        }

        photoView = ImageView(this).apply {
            visibility = View.GONE
            scaleType = ImageView.ScaleType.FIT_CENTER
        }

        videoView = VideoView(this).apply {
            visibility = View.GONE
        }

        val empty = TextView(this).apply {
            text = "▶\n\nPILIH FOTO ATAU VIDEO\n\nMulai proyek editing kamu"
            textSize = 16f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
        }

        preview.addView(empty, FrameLayout.LayoutParams(-1, -1))
        preview.addView(photoView, FrameLayout.LayoutParams(-1, -1))
        preview.addView(videoView, FrameLayout.LayoutParams(-1, -1))

        root.addView(
            preview,
            LinearLayout.LayoutParams(-1, dp(230)).apply {
                bottomMargin = dp(14)
            }
        )

        statusView = TextView(this).apply {
            text = "Belum ada media dipilih"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            setPadding(0, dp(5), 0, dp(16))
        }
        root.addView(statusView)

        addSection(root, "BUAT PROYEK")

        addButton(root, "＋  Pilih Foto", purple) {
            openPicker("image/*", photoRequest)
        }

        addButton(root, "▶  Pilih Video", Color.rgb(38, 125, 205)) {
            openPicker("video/*", videoRequest)
        }

        addSection(root, "PHOTO EDITOR")

        addButton(root, "Hitam Putih", panel) {
            applyPhotoEffect("gray")
        }

        addButton(root, "Sepia", panel) {
            applyPhotoEffect("sepia")
        }

        addButton(root, "Tambah Kecerahan", panel) {
            changeBrightness(25)
        }

        addButton(root, "Kurangi Kecerahan", panel) {
            changeBrightness(-25)
        }

        addButton(root, "Putar 90 Derajat", panel) {
            rotatePhoto()
        }

        addButton(root, "Reset Foto", panel) {
            resetPhoto()
        }

        addButton(root, "Simpan Foto ke Galeri", purple) {
            savePhoto()
        }

        addSection(root, "VIDEO PLAYER")

        addButton(root, "Putar Video", panel) {
            if (videoView.visibility == View.VISIBLE) videoView.start()
            else message("Pilih video terlebih dahulu")
        }

        addButton(root, "Jeda Video", panel) {
            if (videoView.visibility == View.VISIBLE) videoView.pause()
            else message("Pilih video terlebih dahulu")
        }

        addButton(root, "Kembali ke Awal Video", panel) {
            if (videoView.visibility == View.VISIBLE) {
                videoView.seekTo(0)
                videoView.start()
            } else {
                message("Pilih video terlebih dahulu")
            }
        }

        addSection(root, "STUDIO")

        addButton(root, "Audio & Musik", panel) {
            message("Modul audio akan ditambahkan berikutnya")
        }

        addButton(root, "Timeline & Transisi", panel) {
            message("Modul timeline sedang disiapkan")
        }

        addButton(root, "Teks & Subtitle", panel) {
            message("Modul teks sedang disiapkan")
        }

        addButton(root, "AI Studio", panel) {
            message("Modul AI memerlukan model atau layanan AI")
        }

        val footer = TextView(this).apply {
            text = "VIDEO STUDIO PRO 2.0"
            gravity = Gravity.CENTER
            textSize = 11f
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
        val view = TextView(this).apply {
            text = label
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.rgb(175, 175, 205))
            setPadding(0, dp(17), 0, dp(10))
        }
        parent.addView(view)
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        color: Int,
        action: () -> Unit
    ) {
        val button = TextView(this).apply {
            text = label
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER_VERTICAL
            setTextColor(Color.WHITE)
            setPadding(dp(16), 0, dp(16), 0)
            background = rounded(color, 12)
            setOnClickListener { action() }
        }

        parent.addView(
            button,
            LinearLayout.LayoutParams(-1, dp(51)).apply {
                bottomMargin = dp(9)
            }
        )
    }

    private fun openPicker(type: String, request: Int) {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            this.type = type
        }

        try {
            startActivityForResult(intent, request)
        } catch (e: Exception) {
            message("Galeri tidak dapat dibuka")
        }
    }

    @Deprecated("Retained for Android activity result compatibility")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (resultCode != RESULT_OK) return
        val uri = data?.data ?: return

        try {
            when (requestCode) {
                photoRequest -> loadPhoto(uri)
                videoRequest -> loadVideo(uri)
            }
        } catch (e: Exception) {
            message("Gagal membuka media")
        }
    }

    private fun loadPhoto(uri: Uri) {
        val stream = contentResolver.openInputStream(uri)
        val bitmap = stream?.use {
            BitmapFactory.decodeStream(it)
        }

        if (bitmap == null) {
            message("Foto tidak dapat dibaca")
            return
        }

        originalBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)
        editedBitmap = bitmap.copy(Bitmap.Config.ARGB_8888, true)

        videoView.stopPlayback()
        videoView.visibility = View.GONE
        photoView.setImageBitmap(editedBitmap)
        photoView.visibility = View.VISIBLE

        statusView.text = "Foto siap diedit"
        message("Foto berhasil dibuka")
    }

    private fun loadVideo(uri: Uri) {
        originalBitmap = null
        editedBitmap = null

        photoView.setImageDrawable(null)
        photoView.visibility = View.GONE

        videoView.visibility = View.VISIBLE
        videoView.setVideoURI(uri)

        videoView.setOnPreparedListener {
            it.start()
            statusView.text = "Video sedang diputar"
        }

        videoView.setOnErrorListener { _, _, _ ->
            message("Format video tidak dapat diputar")
            true
        }
    }

    private fun applyPhotoEffect(effect: String) {
        val source = editedBitmap ?: run {
            message("Pilih foto terlebih dahulu")
            return
        }

        val output = source.copy(Bitmap.Config.ARGB_8888, true)

        for (y in 0 until output.height) {
            for (x in 0 until output.width) {
                val pixel = output.getPixel(x, y)

                val a = Color.alpha(pixel)
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)

                val nr: Int
                val ng: Int
                val nb: Int

                if (effect == "gray") {
                    val gray = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                    nr = gray
                    ng = gray
                    nb = gray
                } else {
                    nr = (0.393 * r + 0.769 * g + 0.189 * b).toInt()
                    ng = (0.349 * r + 0.686 * g + 0.168 * b).toInt()
                    nb = (0.272 * r + 0.534 * g + 0.131 * b).toInt()
                }

                output.setPixel(
                    x, y,
                    Color.argb(
                        a,
                        nr.coerceIn(0, 255),
                        ng.coerceIn(0, 255),
                        nb.coerceIn(0, 255)
                    )
                )
            }
        }

        editedBitmap = output
        photoView.setImageBitmap(output)
        statusView.text = "Efek berhasil diterapkan"
    }

    private fun changeBrightness(amount: Int) {
        val source = editedBitmap ?: run {
            message("Pilih foto terlebih dahulu")
            return
        }

        val output = source.copy(Bitmap.Config.ARGB_8888, true)

        for (y in 0 until output.height) {
            for (x in 0 until output.width) {
                val pixel = output.getPixel(x, y)

                output.setPixel(
                    x, y,
                    Color.argb(
                        Color.alpha(pixel),
                        (Color.red(pixel) + amount).coerceIn(0, 255),
                        (Color.green(pixel) + amount).coerceIn(0, 255),
                        (Color.blue(pixel) + amount).coerceIn(0, 255)
                    )
                )
            }
        }

        editedBitmap = output
        photoView.setImageBitmap(output)
        statusView.text = "Kecerahan berhasil diubah"
    }

    private fun rotatePhoto() {
        val source = editedBitmap ?: run {
            message("Pilih foto terlebih dahulu")
            return
        }

        val matrix = Matrix().apply {
            postRotate(90f)
        }

        editedBitmap = Bitmap.createBitmap(
            source, 0, 0,
            source.width, source.height,
            matrix, true
        )

        photoView.setImageBitmap(editedBitmap)
        statusView.text = "Foto diputar 90 derajat"
    }

    private fun resetPhoto() {
        val source = originalBitmap ?: run {
            message("Pilih foto terlebih dahulu")
            return
        }

        editedBitmap = source.copy(Bitmap.Config.ARGB_8888, true)
        photoView.setImageBitmap(editedBitmap)
        statusView.text = "Foto dikembalikan ke aslinya"
    }

    private fun savePhoto() {
        val bitmap = editedBitmap ?: run {
            message("Tidak ada foto untuk disimpan")
            return
        }

        try {
            val stamp = SimpleDateFormat(
                "yyyyMMdd_HHmmss",
                Locale.US
            ).format(Date())

            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, "VSP_$stamp.jpg")
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")

                if (Build.VERSION.SDK_INT >= 29) {
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        "Pictures/VideoStudioPro"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val uri = contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                values
            ) ?: throw Exception("Gagal membuat file")

            val saved = contentResolver.openOutputStream(uri)?.use {
                bitmap.compress(Bitmap.CompressFormat.JPEG, 95, it)
            } ?: false

            if (Build.VERSION.SDK_INT >= 29) {
                val finished = ContentValues().apply {
                    put(MediaStore.Images.Media.IS_PENDING, 0)
                }
                contentResolver.update(uri, finished, null, null)
            }

            if (saved) message("Foto berhasil disimpan ke galeri")
            else message("Gagal menyimpan foto")

        } catch (e: Exception) {
            message("Gagal menyimpan: ${e.message}")
        }
    }

    private fun message(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }

    override fun onPause() {
        super.onPause()
        if (::videoView.isInitialized && videoView.isPlaying) {
            videoView.pause()
        }
    }

    override fun onDestroy() {
        if (::videoView.isInitialized) {
            videoView.stopPlayback()
        }
        super.onDestroy()
    }
}
