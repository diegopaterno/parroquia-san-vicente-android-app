package com.parroquiasanvicenteferrer.app

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.parroquiasanvicenteferrer.app.ui.theme.ParroquiaSanVicenteFerrerTheme

class MainActivity : ComponentActivity() {

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ParroquiaSanVicenteFerrerTheme {
                var webView by remember { mutableStateOf<WebView?>(null) }

                BackHandler(enabled = webView?.canGoBack() == true) {
                    webView?.goBack()
                }

                AndroidView(
                    modifier = Modifier.fillMaxSize(),
                    factory = { context ->
                        WebView(context).apply {
                            webView = this

                            webViewClient = object : WebViewClient() {

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    request: WebResourceRequest?
                                ): Boolean {
                                    val url = request?.url.toString()
                                    return handleSpecialUrl(url)
                                }

                                override fun shouldOverrideUrlLoading(
                                    view: WebView?,
                                    url: String?
                                ): Boolean {
                                    return handleSpecialUrl(url)
                                }


                                private fun handleSpecialUrl(url: String?): Boolean {
                                    if (url.isNullOrBlank()) return false

                                    val lowerUrl = url.lowercase()

                                    // Abrir PDFs fuera de la app
                                    if (lowerUrl.endsWith(".pdf") || lowerUrl.contains(".pdf?")) {
                                        openExternal(url)
                                        return true
                                    }

                                    // Abrir WhatsApp fuera de la app
                                    if (
                                        lowerUrl.startsWith("whatsapp://") ||
                                        lowerUrl.contains("wa.me/") ||
                                        lowerUrl.contains("api.whatsapp.com/")
                                    ) {
                                        openExternal(url)
                                        return true
                                    }

                                    // Abrir teléfono fuera de la app
                                    if (lowerUrl.startsWith("tel:")) {
                                        openExternal(url)
                                        return true
                                    }

                                    // Abrir email fuera de la app
                                    if (lowerUrl.startsWith("mailto:")) {
                                        openExternal(url)
                                        return true
                                    }

                                    // Abrir mapas fuera de la app
                                    if (
                                        lowerUrl.startsWith("geo:") ||
                                        lowerUrl.contains("maps.google.com") ||
                                        lowerUrl.contains("google.com/maps")
                                    ) {
                                        openExternal(url)
                                        return true
                                    }

                                    return false
                                }

                                private fun openExternal(url: String) {
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
                                        startActivity(intent)
                                    } catch (e: Exception) {
                                        // Si no hay app disponible, no romper la app
                                        e.printStackTrace()
                                    }
                                }
                            }

                            settings.javaScriptEnabled = true
                            settings.domStorageEnabled = true
                            settings.cacheMode = WebSettings.LOAD_DEFAULT
                            settings.loadsImagesAutomatically = true
                            settings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW

                            loadUrl("https://parroquiasanvicenteferrer.com.ar/")
                        }
                    }
                )
            }
        }
    }
}