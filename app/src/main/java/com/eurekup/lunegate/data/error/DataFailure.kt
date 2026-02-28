package com.eurekup.lunegate.data.error

import com.rocket.core.domain.error.Failure

sealed class DataFailure(val message: String? = null) : Failure.FeatureFailure(message) {
    object NoPermissionGranted : DataFailure()
    object NoSession : DataFailure()

    // Chat
    object MessageNotSent : DataFailure()

    // Images
    class UploadingImage(val msg: String?) : DataFailure(msg)
    object LoadingImage : DataFailure()
    object NoFileSelected : DataFailure()

    // Nfc
    object NfcDisabled : DataFailure()
    object NfcNotSupported : DataFailure()
    class NfcReadError(val msg: String?) : DataFailure(msg)

    // Speech
    class SpeechError(val msg: String?) : DataFailure(msg)
}
