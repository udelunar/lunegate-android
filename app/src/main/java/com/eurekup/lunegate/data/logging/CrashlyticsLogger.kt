package com.eurekup.lunegate.data.logging

import android.util.Log
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.crashreporting.logger.LogLevel

class CrashlyticsLogger(private val debuggable: Boolean = false) : CrashLogger {

    override fun log(message: String, map: Map<String, String?>, logLevel: LogLevel) {
        if (debuggable) {
            val tag = "CrashLogger"
            val msg = "$message - $map"

            printLog(tag, msg, logLevel)
        }
        sendMapToCrashlytics(map)
    }

    override fun log(exception: Throwable, map: Map<String, String?>, logLevel: LogLevel) {
        if (debuggable) {
            val tag = "CrashLogger"
            val msg = "${exception.message} - $map"

            printLog(tag, msg, logLevel)
        }
        sendMapToCrashlytics(map)
    }

    private fun printLog(tag: String, msg: String, logLevel: LogLevel) {
        when (logLevel) {
            LogLevel.DEBUG -> Log.d(tag, msg) // Timber.d(msg)
            LogLevel.INFO -> Log.i(tag, msg) // Timber.i(msg)
            LogLevel.WARN -> Log.w(tag, msg) // Timber.w(msg)
            LogLevel.ERROR -> Log.e(tag, msg) // Timber.e(msg)
        }
    }

    private fun sendMapToCrashlytics(map: Map<String, String?>) {
        map.forEach {
            // in UTF-8 each char sizes 1B
            val chunkedValue = it.value?.chunked(CRASH_ENTRY_MAX_SIZE)?.run {
                when (size) {
                    in 1..MAX_ENTRIES -> {
                        this
                    }
                    else -> {
                        take(MAX_ENTRIES / 2).union(listOf("...too much data ($size Bytes)..."))
                            .union(takeLast(MAX_ENTRIES / 2))
                    }
                }
            }

            chunkedValue?.forEachIndexed { index, string ->
                val keyIndex = if (chunkedValue.size > 1) "_$index" else ""
                FirebaseCrashlytics.getInstance().setCustomKey("${it.key}$keyIndex", string)
            }
        }
    }

    companion object {
        const val CRASH_ENTRY_MAX_SIZE = 1024
        const val MAX_ENTRIES = 10
    }
}
