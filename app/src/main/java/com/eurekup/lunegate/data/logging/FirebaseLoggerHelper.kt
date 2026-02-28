package com.eurekup.lunegate.data.logging

import com.google.firebase.database.DatabaseError
import com.google.firebase.firestore.FirebaseFirestoreException

object FirebaseLogger {
    const val LOG_RESPONSE_CODE = "RESPONSE_CODE"
    const val LOG_RESPONSE_DETAILS = "RESPONSE_DETAILS"
    const val LOG_RESPONSE_MESSAGE = "RESPONSE_MESSAGE"

    fun mapFromDatabaseError(databaseError: DatabaseError): MutableMap<String, String?> =
        mutableMapOf(
            LOG_RESPONSE_CODE to "${databaseError.code}",
            LOG_RESPONSE_DETAILS to databaseError.details,
            LOG_RESPONSE_MESSAGE to databaseError.message
        )

    fun mapFromFirebaseException(exception: FirebaseFirestoreException): MutableMap<String, String?> =
        mutableMapOf(
            LOG_RESPONSE_CODE to "${exception.code}",
            LOG_RESPONSE_MESSAGE to exception.message
        )
}

class FirebaseException(msg: String = "") : Exception(msg)
