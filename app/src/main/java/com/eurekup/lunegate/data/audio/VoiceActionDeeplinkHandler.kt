package com.eurekup.lunegate.data.audio

import android.app.SearchManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.rocket.core.crashreporting.logger.CrashLogger

/*
adb shell am start -a android.intent.action.VIEW
    -d "https://lunegate.firebaseapp.com/command?voiceAction=\"Encender calefacción\""
    com.eurekup.lunegate
adb shell am start -a com.google.android.gms.actions.SEARCH_ACTION
    -e query "https://lunegate.firebaseapp.com/command?voiceAction=\"Encender calefacción\""
    com.eurekup.lunegate
*/
class VoiceActionDeeplinkHandler(
    private val context: Context,
    private val voiceActionManager: VoiceActionManager,
    private val crashLogger: CrashLogger
) {

    fun handleIntent(intent: Intent) {
        when (intent.action) {
            com.google.android.gms.actions.SearchIntents.ACTION_SEARCH -> {
                val query = intent.extras?.getString(SearchManager.QUERY)
                handleDeepLink(Uri.parse(query))
            }
            Intent.ACTION_VIEW -> {
                handleDeepLink(intent.data)
            }
            else -> {
                crashLogger.log("Unsupported intent action")
            }
        }
    }

    private fun handleDeepLink(data: Uri?) {
        when (data?.path) {
            COMMAND_PATH -> {
                val voiceAction = data.getQueryParameter(ACTION_QUERY_PARAM).orEmpty()
                voiceActionManager.tryToRecognizeVoiceAction(voiceAction)
                /*
                val actionType = when (voiceAction) {
                    context.getString(R.string.heating_on) -> VoiceActionType.HEATING_ON
                    context.getString(R.string.heating_off) -> VoiceActionType.HEATING_OFF
                    context.getString(R.string.cooler_on) -> VoiceActionType.COOLER_ON
                    context.getString(R.string.cooler_off) -> VoiceActionType.COOLER_OFF
                    context.getString(R.string.blinds_up) -> VoiceActionType.BLINDS_UP_ALL
                    context.getString(R.string.blinds_down) -> VoiceActionType.BLINDS_DOWN_ALL
                    context.getString(R.string.security_on) -> VoiceActionType.SECURITY_ON
                    context.getString(R.string.security_off) -> VoiceActionType.SECURITY_OFF
                    else -> VoiceActionType.NONE
                }
                 */
                crashLogger.log("Execute '$voiceAction' on VoiceActionManager")
            }
            else -> {
                crashLogger.log("Unsupported deeplink command")
            }
        }
    }

    companion object {
        const val COMMAND_PATH = "/command"
        const val ACTION_QUERY_PARAM = "voiceAction"
    }
}
