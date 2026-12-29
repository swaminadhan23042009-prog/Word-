package com.swami.docreader

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.ImageView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

class PdfActivity : Activity() {
    private var descriptor: ParcelFileDescriptor? = null
    private var renderer: PdfRenderer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setBackgroundColor(Color.rgb(15, 20, 29)) }
        val title = TextView(this).apply {
            text = "SWAMI DOC READER  •  PDF"
            setTextColor(Color.WHITE); textSize = 16f; setPadding(18, 18, 18, 18)
        }
        root.addView(title)
        val scroll = ScrollView(this)
        val pages = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER_HORIZONTAL }
        scroll.addView(pages)
        root.addView(scroll, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)

        try {
            val uri = intent.data ?: throw IllegalArgumentException("No PDF selected")
            val file = File(cacheDir, "incoming-document.pdf")
            contentResolver.openInputStream(uri)?.use { input -> FileOutputStream(file).use { input.copyTo(it) } }
                ?: throw IllegalStateException("Cannot read PDF")
            descriptor = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            renderer = PdfRenderer(descriptor!!)
            title.text = "SWAMI DOC READER  •  ${renderer!!.pageCount} pages"
            for (index in 0 until renderer!!.pageCount) {
                val page = renderer!!.openPage(index)
                val width = resources.displayMetrics.widthPixels - 24
                val height = (width.toFloat() * page.height / page.width).toInt().coerceAtLeast(1)
                val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                bitmap.eraseColor(Color.WHITE)
                page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                pages.addView(ImageView(this).apply {
                    setImageBitmap(bitmap)
                    adjustViewBounds = true
                    setPadding(0, 8, 0, 8)
                }, LinearLayout.LayoutParams(width, ViewGroup.LayoutParams.WRAP_CONTENT))
            }
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open PDF: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    override fun onDestroy() {
        renderer?.close()
        descriptor?.close()
        super.onDestroy()
    }
}
