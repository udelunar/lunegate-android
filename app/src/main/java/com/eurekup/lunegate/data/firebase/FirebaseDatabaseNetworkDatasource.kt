package com.eurekup.lunegate.data.firebase

import com.eurekup.lunegate.data.logging.FirebaseException
import com.eurekup.lunegate.data.logging.FirebaseLogger
import com.eurekup.lunegate.data.network.error.NetworkFailure
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.crashreporting.logger.LogLevel
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.suspendCoroutine

open class FirebaseDatabaseNetworkDatasource(
    private val crashLogger: CrashLogger
) {
    private val database: FirebaseDatabase by lazy { FirebaseDatabase.getInstance() }

    // Warning: IllegalStateException on next resume
    protected fun <Data> requestOneShotData(
        path: String,
        parseSuccess: (DataSnapshot) -> Either<Failure, Data>
    ): Either<Failure, Data> = runBlocking {
        suspendCoroutine<Either<Failure, Data>> { continuation ->
            requestForDatabaseReference(
                path,
                onCancelled = { databaseError ->
                    crashLogger.log(
                        FirebaseException("requestOneShotData"),
                        FirebaseLogger.mapFromDatabaseError(databaseError),
                        LogLevel.ERROR
                    )
                    continuation.resumeWith(
                        Result.success(
                            Left(NetworkFailure.FirebaseEventCancelled(databaseError.message))
                        )
                    )
                },
                onDataChange = {
                    continuation.resumeWith(Result.success(parseSuccess(it)))
                }
            )
        }
    }

    protected fun <Data> requestChannelData(
        path: String,
        parseSuccess: (DataSnapshot) -> Either<Failure, Data>
    ): Either<Failure, Data> = runBlocking {
        val channel = Channel<Either<Failure, Data>>()
        requestForDatabaseReference(
            path,
            onCancelled = { databaseError ->
                crashLogger.log(
                    FirebaseException("requestChannelData"),
                    FirebaseLogger.mapFromDatabaseError(databaseError),
                    LogLevel.ERROR
                )
                launch {
                    channel.send(
                        Left(NetworkFailure.FirebaseEventCancelled(databaseError.message))
                    )
                }
            },
            onDataChange = {
                launch { channel.send(parseSuccess(it)) }
            }
        )
        channel.receive()
    }

    protected fun requestForDatabaseReference(
        path: String,
        onCancelled: (DatabaseError) -> Unit,
        onDataChange: (DataSnapshot) -> Unit
    ) = database.getReference(path)
        .addValueEventListener(object : ValueEventListener {
            override fun onCancelled(databaseError: DatabaseError) {
                crashLogger.log(
                    FirebaseException("requestForDatabaseReference"),
                    FirebaseLogger.mapFromDatabaseError(databaseError),
                    LogLevel.ERROR
                )
                onCancelled(databaseError)
            }

            override fun onDataChange(dataSnapshot: DataSnapshot) {
                onDataChange(dataSnapshot)
            }
        })

    protected fun <Data> setData(
        path: String,
        value: Data,
        parseSuccess: (Data) -> Either<Failure, Data>
    ): Either<Failure, Data> = runBlocking {
        suspendCoroutine<Either<Failure, Data>> { continuation ->
            setForDatabaseReference(
                path,
                value,
                onFailure = { exception ->
                    crashLogger.log(
                        FirebaseException("setData"),
                        mapOf(FirebaseLogger.LOG_RESPONSE_MESSAGE to exception),
                        LogLevel.ERROR
                    )
                    continuation.resumeWith(
                        Result.success(
                            Left(NetworkFailure.FirebaseFailure(exception))
                        )
                    )
                },
                onSuccess = {
                    continuation.resumeWith(Result.success(parseSuccess(value)))
                }
            )
        }
    }

    private fun <Data> setForDatabaseReference(
        path: String,
        value: Data,
        onFailure: (String?) -> Unit,
        onSuccess: () -> Unit
    ) = database.getReference(path)
        .setValue(value)
        .addOnFailureListener { exception ->
            crashLogger.log(
                FirebaseException("setForDatabaseReference"),
                mapOf(FirebaseLogger.LOG_RESPONSE_MESSAGE to exception.message),
                LogLevel.ERROR
            )
            onFailure(exception.message)
        }
        .addOnSuccessListener {
            onSuccess()
        }
}
