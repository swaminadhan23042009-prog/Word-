package com.swami.docreader

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Base64
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var web: WebView
    private var pendingName: String? = null
    private var pendingMime: String? = null
    private var pendingBase64: String? = null
    private var pageReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        web = WebView(this)
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.addJavascriptInterface(this, "SwamiAndroid")
        web.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                pageReady = true
                deliverPendingFile()
            }
        }
        setContentView(web)
        web.loadUrl("file:///android_asset/www/index.html")
        handleIncoming(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncoming(intent)
    }

    private fun handleIncoming(intent: Intent?) {
        if (intent == null) return
        val uri: Uri? = if (intent.action == Intent.ACTION_SEND) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM)
        } else intent.data
        if (uri == null) return

        val name = queryName(uri) ?: "Shared document"
        val mime = intent.type ?: contentResolver.getType(uri) ?: ""
        if (name.lowercase().endsWith(".pdf") || mime == "application/pdf") {
            startActivity(Intent(this, PdfActivity::class.java).setData(uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
            return
        }
        if (!name.lowercase().endsWith(".docx") &&
            mime != "application/vnd.openxmlformats-officedocument.wordprocessingml.document") {
            Toast.makeText(this, "Please open a .docx or PDF file.", Toast.LENGTH_LONG).show()
            return
        }
        try {
            val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Cannot read this file")
            pendingName = name
            pendingMime = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
            pendingBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
            if (::web.isInitialized) deliverPendingFile()
        } catch (e: Exception) {
            Toast.makeText(this, "Could not open document: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun deliverPendingFile() {
        if (!pageReady) return
        val name = pendingName ?: return
        val mime = pendingMime ?: return
        val data = pendingBase64 ?: return
        val safeName = org.json.JSONObject.quote(name)
        val safeMime = org.json.JSONObject.quote(mime)
        web.evaluateJavascript("window.receiveSharedFile && window.receiveSharedFile($safeName,$safeMime,'$data');", null)
        pendingName = null
        pendingMime = null
        pendingBase64 = null
    }

    private fun queryName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)?.use {
                if (it.moveToFirst()) it.getString(0) else null
            }
        } catch (_: Exception) { null }
    }

    override fun onBackPressed() {
        if (web.canGoBack()) web.goBack() else super.onBackPressed()
    }
}
