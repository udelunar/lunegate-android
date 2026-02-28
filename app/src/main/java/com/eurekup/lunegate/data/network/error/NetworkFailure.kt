package com.eurekup.lunegate.data.network.error

import com.rocket.core.domain.error.Failure

sealed class NetworkFailure(val message: String? = null) : Failure.FeatureFailure(message) {

    // Firebase
    class FirebaseParserError(val msg: String?) : NetworkFailure(msg)
    class FirebaseEventCancelled(val msg: String?) : NetworkFailure(msg)
    class FirebaseFailure(val msg: String?) : NetworkFailure(msg)
}
