package com.sarnoetics.matricmass.presentation.ui

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.navigation.NavController
import com.sarnoetics.matricmass.domain.model.AppConfig
import com.sarnoetics.matricmass.ui.theme.BgDark
import com.sarnoetics.matricmass.ui.theme.TextPrimary

@OptIn(ExperimentalMaterial3Api::class)
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun PrivacyPolicyScreen(
    navController: NavController
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Privacy Policy",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
            )
        },
        containerColor = BgDark
    ) { innerPadding ->
        AndroidView(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            factory = { context ->
                WebView(context).apply {
                    webViewClient = WebViewClient()
                    settings.javaScriptEnabled = true
                    // Loads official web privacy policy with embedded fallback HTML for full offline privacy transparency
                    val offlineHtml = """
                        <!DOCTYPE html>
                        <html>
                        <head>
                            <meta name="viewport" content="width=device-width, initial-scale=1.0">
                            <style>
                                body { font-family: -apple-system, Roboto, sans-serif; padding: 20px; line-height: 1.6; color: #1E293B; }
                                h1 { color: #585BF6; font-size: 24px; }
                                h2 { color: #0F172A; font-size: 18px; margin-top: 20px; }
                                p { font-size: 14px; color: #475569; }
                                .badge { display: inline-block; background: #EEF2FF; color: #4F46E5; padding: 4px 10px; border-radius: 6px; font-weight: bold; font-size: 12px; }
                            </style>
                        </head>
                        <body>
                            <span class="badge">Offline & Private</span>
                            <h1>MetricMass Privacy Policy</h1>
                            <p><strong>Last Updated:</strong> March 2025</p>
                            
                            <h2>1. Zero Telemetry & 100% Offline Storage</h2>
                            <p>MetricMass was built with the fundamental principle of data sovereignty. All your workout sessions, personal body measurements, sets, reps, weight logs, and nutrition metrics are stored <strong>strictly on your local device</strong> via SQLite and are never transmitted to external private servers.</p>
                            
                            <h2>2. AdMob Advertising</h2>
                            <p>MetricMass utilizes Google AdMob to deliver standard banner and interstitial ads. Google AdMob may collect device identifiers and anonymous usage data in accordance with Google's Privacy Policy.</p>
                            
                            <h2>3. Data Export & Backups</h2>
                            <p>You have full ownership of your data. You may export your entire history as a CSV or JSON file at any time from Settings.</p>
                            
                            <h2>4. Contact Us</h2>
                            <p>If you have any questions regarding your privacy, contact our team at support@metricmass.app.</p>
                        </body>
                        </html>
                    """.trimIndent()
                    loadDataWithBaseURL(null, offlineHtml, "text/html", "UTF-8", null)
                }
            }
        )
    }
}
