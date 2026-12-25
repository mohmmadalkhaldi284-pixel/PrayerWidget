package com.prayer.widget

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    private val targetUrl = "https://stunning-granita-b620f3.netlify.app/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            setBackgroundColor(0xFF070C14.toInt())

            webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    if (request?.isForMainFrame == true) {
                        showOfflineFallback()
                    }
                }
            }
            loadUrl(targetUrl)
        }

        setContentView(webView)
    }

    private fun showOfflineFallback() {
        val s = PrayerCalculator.getStatus()
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(48, 48, 48, 48)
            setBackgroundColor(0xFF0F172A.toInt())
        }
        fun addText(text: String, size: Float, color: Int) {
            root.addView(TextView(this).apply {
                this.text = text
                textSize = size
                setTextColor(color)
                gravity = Gravity.CENTER
                setPadding(0, 12, 0, 12)
            })
        }
        addText("المفرق • وضع عدم الاتصال", 18f, 0xFF94A3B8.toInt())
        addText("${s.next.name}  •  ${s.next.formatted()}", 30f, 0xFF10B981.toInt())
        addText("متبقي: ${s.remainingText}", 22f, 0xFFFFFFFF.toInt())
        addText("مضى على ${s.prev.name}: ${s.elapsedText}", 18f, 0xFFF59E0B.toInt())
        s.prayers.forEach { addText("${it.name} : ${it.formatted()}", 18f, 0xFFE2E8F0.toInt()) }
        setContentView(root)
    }
}
