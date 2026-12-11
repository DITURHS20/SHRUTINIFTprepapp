package com.nift.prepblocker

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.TextUtils
import android.webkit.JavascriptInterface
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Restore saved allowed packages on startup
        StudyBlockerAccessibilityService.loadSavedAllowedApps(this)

        webView = WebView(this)
        setContentView(webView)

        val settings: WebSettings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true

        webView.webViewClient = WebViewClient()
        webView.addJavascriptInterface(AndroidBridge(this), "AndroidBridge")
        webView.loadUrl("file:///android_asset/index.html")

        promptAccessibilityIfDisabled()
    }

    private fun promptAccessibilityIfDisabled() {
        if (!isAccessibilityEnabled()) {
            AlertDialog.Builder(this)
                .setTitle("Enable Study Focus Lock")
                .setMessage("To block all non-study apps while your timer is running, enable 'NIFT Prep Blocker' in Accessibility Settings.")
                .setPositiveButton("Open Settings") { _, _ ->
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                .setNegativeButton("Later", null)
                .show()
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val service = "$packageName/${StudyBlockerAccessibilityService::class.java.canonicalName}"
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        val splitter = TextUtils.SimpleStringSplitter(':')
        splitter.setString(enabled)
        while (splitter.hasNext()) {
            if (splitter.next().equals(service, ignoreCase = true)) return true
        }
        return false
    }

    class AndroidBridge(private val context: Context) {
        @JavascriptInterface
        fun startFocusLock() {
            StudyBlockerAccessibilityService.isFocusLockActive = true
            (context as? AppCompatActivity)?.runOnUiThread {
                Toast.makeText(context, "Focus Lock ON: Only your chosen study apps allowed!", Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun stopFocusLock() {
            StudyBlockerAccessibilityService.isFocusLockActive = false
            (context as? AppCompatActivity)?.runOnUiThread {
                Toast.makeText(context, "Focus Lock OFF", Toast.LENGTH_SHORT).show()
            }
        }

        @JavascriptInterface
        fun getInstalledAppsJson(): String {
            val pm = context.packageManager
            val intent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val apps = pm.queryIntentActivities(intent, 0)
                .mapNotNull { info ->
                    val pkg = info.activityInfo.packageName ?: return@mapNotNull null
                    if (pkg == context.packageName) return@mapNotNull null
                    val label = info.loadLabel(pm).toString()
                    Pair(label, pkg)
                }
                .distinctBy { it.second }
                .sortedBy { it.first.lowercase() }

            val jsonArray = JSONArray()
            for ((label, pkg) in apps) {
                val obj = JSONObject()
                obj.put("name", label)
                obj.put("pkg", pkg)
                jsonArray.put(obj)
            }
            return jsonArray.toString()
        }

        @JavascriptInterface
        fun setAllowedApps(csvPackages: String) {
            val pkgs = csvPackages.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()
            StudyBlockerAccessibilityService.saveAllowedApps(context, pkgs)
        }
    }
}
