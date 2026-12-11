package com.nift.prepblocker

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class StudyBlockerAccessibilityService : AccessibilityService() {

    companion object {
        private const val PREFS_NAME = "nift_blocker_prefs"
        private const val KEY_ALLOWED = "allowed_pkgs"

        @Volatile
        var isFocusLockActive: Boolean = false

        private val SYSTEM_SAFE_PACKAGES = setOf(
            "com.nift.prepblocker",
            "com.android.systemui",
            "com.google.android.inputmethod.latin"
        )

        @Volatile
        var userAllowedPackages: Set<String> = setOf(
            "com.google.android.youtube",
            "com.google.android.apps.bard",
            "com.android.chrome"
        )

        fun loadSavedAllowedApps(context: Context) {
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getStringSet(KEY_ALLOWED, null)
            if (saved != null) {
                userAllowedPackages = saved.toSet()
            }
        }

        fun saveAllowedApps(context: Context, pkgs: Set<String>) {
            userAllowedPackages = pkgs
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putStringSet(KEY_ALLOWED, pkgs).apply()
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        loadSavedAllowedApps(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isFocusLockActive || event == null) return
        if (event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return

        val pkg = event.packageName?.toString() ?: return
        if (pkg in SYSTEM_SAFE_PACKAGES || pkg in userAllowedPackages || pkg.contains("launcher", ignoreCase = true)) {
            return
        }

        Toast.makeText(this, "Blocked during study timer! Only your allowed study apps work.", Toast.LENGTH_SHORT).show()
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {}
}
