package com.eurekup.lunegate.data.audio

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.eurekup.lunegate.data.datasource.PreferencesDatasource
import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.domain.model.VoiceActionType
import com.eurekup.lunegate.domain.model.VoiceRecognizeStatus
import com.gigigo.ggglib.permissions.PermissionsActivity
import com.gigigo.ggglib.permissions.groups.PermissionGroupMicrophone
import com.gigigo.ggglib.permissions.permission.PermissionMicrophone
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.util.Locale

class VoiceActionManager(
    private val context: Context,
    private val speechRecognizer: SpeechRecognizer,
    private val preferencesDatasource: PreferencesDatasource,
    private val crashLogger: CrashLogger
) {
    @ExperimentalCoroutinesApi
    private var voiceStream =
        MutableStateFlow<Either<Failure, VoiceRecognizeStatus>>(Right(VoiceRecognizeStatus.FINALIZED))

    private var _voiceAction: VoiceActionType = VoiceActionType.NONE

    private val speechRecognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
    }

    private val speechRecognitionListener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            crashLogger.log("VoiceActionManager onReadyForSpeech")
            voiceStream.value = Right(VoiceRecognizeStatus.READY_FOR_SPEECH)
        }

        override fun onRmsChanged(rmsdB: Float) {
        }

        override fun onBufferReceived(buffer: ByteArray?) {
            crashLogger.log("VoiceActionManager onBufferReceived")
        }

        override fun onPartialResults(partialResults: Bundle?) {
        }

        override fun onEvent(eventType: Int, params: Bundle?) {
        }

        override fun onBeginningOfSpeech() {
            crashLogger.log("VoiceActionManager onBeginningOfSpeech")
            voiceStream.value = Right(VoiceRecognizeStatus.BEGINNING_SPEECH)
        }

        override fun onEndOfSpeech() {
            crashLogger.log("VoiceActionManager onEndOfSpeech")
            voiceStream.value = Right(VoiceRecognizeStatus.END_SPEECH)
        }

        override fun onError(error: Int) {
            val errorMessage = when (error) {
                SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                SpeechRecognizer.ERROR_CLIENT -> "Other client side errors"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                SpeechRecognizer.ERROR_NETWORK -> "Other network related errors"
                SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network operation timed out"
                SpeechRecognizer.ERROR_NO_MATCH -> "No recognition result matched"
                SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "RecognitionService busy"
                SpeechRecognizer.ERROR_SERVER -> "Server sends error status"
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "No speech input"
                else -> "Didn't understand, please try again."
            }
            crashLogger.log("VoiceActionManager onError $errorMessage")
            voiceStream.value = Left(DataFailure.SpeechError("$error"))
        }

        override fun onResults(bundle: Bundle?) {
            val data = bundle?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
            val scores = bundle?.getFloatArray(SpeechRecognizer.CONFIDENCE_SCORES)

            crashLogger.log("VoiceActionManager onResults $data")
            data?.let {
                it[0]?.let { action ->
                    voiceStream.value = Right(VoiceRecognizeStatus.FINALIZED)
                    persistVoiceAction(_voiceAction, action)
                    stopRecognition()
                }
            }
        }
    }

    @ExperimentalCoroutinesApi
    fun recognizeAndPersistVoiceAction(voiceAction: VoiceActionType): Flow<Either<Failure, VoiceRecognizeStatus>> {
        PermissionsActivity.open(
            context = context,
            permission = PermissionMicrophone(
                PermissionGroupMicrophone.RECORD_AUDIO,
                rationale = "SPEECH2TEXT"
            ),
            onSuccess = { speechRecognizeAction(voiceAction) },
            onError = { voiceStream.value = Left(DataFailure.NoPermissionGranted) }
        )

        return voiceStream
    }

    fun tryToRecognizeVoiceAction(action: String) {
        PermissionsActivity.open(
            context = context,
            permission = PermissionMicrophone(
                PermissionGroupMicrophone.RECORD_AUDIO,
                rationale = "SPEECH2TEXT"
            ),
            onSuccess = { executeVoiceAction(action) },
            onError = { }
        )
    }

    @ExperimentalCoroutinesApi
    private fun speechRecognizeAction(voiceAction: VoiceActionType) {
        _voiceAction = voiceAction
        speechRecognizer.setRecognitionListener(speechRecognitionListener)
        startRecognition()
    }

    private fun startRecognition() {
        speechRecognizer.startListening(speechRecognizerIntent)
    }

    private fun stopRecognition() {
        speechRecognizer.stopListening()
    }

    private fun persistVoiceAction(voiceAction: VoiceActionType, action: String) {
        preferencesDatasource.saveVoiceRecognizedAction(action, voiceAction.type)
    }

    private fun executeVoiceAction(action: String) {
        preferencesDatasource.getVoiceRecognizedAction(action)?.let {
            VoiceActionType.convertStringToEnum(it)
            /*
            when (voiceAction) {
               VoiceActionType.HEATING_ON -> turnOnHeater(TurnOnHeater.Params.forStatus(true))
               VoiceActionType.HEATING_OFF -> turnOnHeater(TurnOnHeater.Params.forStatus(false))
               VoiceActionType.COOLER_ON -> turnOnCooler(TurnOnCooler.Params.forStatus(true))
               VoiceActionType.COOLER_OFF -> turnOnCooler(TurnOnCooler.Params.forStatus(false))
               VoiceActionType.BLINDS_UP_ALL -> moveAllBlindsUp()
               VoiceActionType.BLINDS_DOWN_ALL -> moveAllBlindsDown()
               VoiceActionType.SECURITY_ON -> turnOnSecurity()
               VoiceActionType.NONE -> {
               }
            }
            */
        } ?: run {
            crashLogger.log("Unsupported voice action command")
        }
    }
}
