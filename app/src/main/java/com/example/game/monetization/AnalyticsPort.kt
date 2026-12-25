package com.example.game.monetization

import android.util.Log

/**
 * Clean telemetry port for tracking retention, economy balance, and future ad pacing.
 * Ready to back with Firebase Analytics or another Play-compliant analytics SDK later.
 */
interface AnalyticsPort {
    fun logEvent(name: String, params: Map<String, String> = emptyMap())
}

class LocalAnalyticsPort : AnalyticsPort {
    override fun logEvent(name: String, params: Map<String, String>) {
        if (params.isEmpty()) {
            Log.d(TAG, "event=$name")
        } else {
            val formatted = params.entries.joinToString(", ") { "${it.key}=${it.value}" }
            Log.d(TAG, "event=$name {$formatted}")
        }
    }

    private companion object {
        const val TAG = "MetropolisAnalytics"
    }
}
