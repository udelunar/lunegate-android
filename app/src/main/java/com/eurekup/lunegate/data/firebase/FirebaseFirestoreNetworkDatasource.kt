package com.eurekup.lunegate.data.firebase

import com.eurekup.lunegate.data.logging.FirebaseException
import com.eurekup.lunegate.data.logging.FirebaseLogger
import com.eurekup.lunegate.data.network.error.NetworkFailure
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.QuerySnapshot
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.crashreporting.logger.LogLevel
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.suspendCoroutine

open class FirebaseFirestoreNetworkDatasource(
    private val crashLogger: CrashLogger
) {
    private val firestore: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    protected fun <Data> requestOneShotData(
        path: DocumentReference,
        parseSuccess: (DocumentSnapshot?) -> Either<Failure, Data>
    ): Either<Failure, Data> = runBlocking {
        suspendCoroutine<Either<Failure, Data>> { continuation ->
            requestForFirestoreSnapshot(
                path,
                onCancelled = { exception ->
                    crashLogger.log(
                        FirebaseException("requestOneShotData"),
                        FirebaseLogger.mapFromFirebaseException(exception),
                        LogLevel.ERROR
                    )
                    continuation.resumeWith(
                        Result.success(
                            Left(NetworkFailure.FirebaseEventCancelled(exception.message))
                        )
                    )
                },
                onDataChange = {
                    continuation.resumeWith(Result.success(parseSuccess(it)))
                }
            )
        }
    }

    protected fun <Data> requestOneShotData(
        path: CollectionReference,
        parseSuccess: (QuerySnapshot?) -> Either<Failure, Data>
    ): Either<Failure, Data> = runBlocking {
        suspendCoroutine<Either<Failure, Data>> { continuation ->
            requestForFirestoreSnapshot(
                path,
                onCancelled = { exception ->
                    crashLogger.log(
                        FirebaseException("requestOneShotData"),
                        FirebaseLogger.mapFromFirebaseException(exception),
                        LogLevel.ERROR
                    )
                    continuation.resumeWith(
                        Result.success(
                            Left(NetworkFailure.FirebaseEventCancelled(exception.message))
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
        path: DocumentReference,
        parseSuccess: (DocumentSnapshot?) -> Either<Failure, Data>
    ): Either<Failure, Data> = runBlocking {
        val channel = Channel<Either<Failure, Data>>()
        requestForFirestoreSnapshot(
            path,
            onCancelled = { exception ->
                crashLogger.log(
                    FirebaseException("requestChannelData"),
                    FirebaseLogger.mapFromFirebaseException(exception),
                    LogLevel.ERROR
                )
                launch {
                    channel.send(
                        Left(NetworkFailure.FirebaseEventCancelled(exception.message))
                    )
                }
            },
            onDataChange = {
                launch { channel.send(parseSuccess(it)) }
            }
        )
        channel.receive()
    }

    protected fun <Data> requestChannelData(
        path: CollectionReference,
        parseSuccess: (QuerySnapshot?) -> Either<Failure, Data>
    ): Either<Failure, Data> = runBlocking {
        val channel = Channel<Either<Failure, Data>>()
        requestForFirestoreSnapshot(
            path,
            onCancelled = { exception ->
                crashLogger.log(
                    FirebaseException("requestChannelData"),
                    FirebaseLogger.mapFromFirebaseException(exception),
                    LogLevel.ERROR
                )
                launch {
                    channel.send(
                        Left(NetworkFailure.FirebaseEventCancelled(exception.message))
                    )
                }
            },
            onDataChange = {
                launch { channel.send(parseSuccess(it)) }
            }
        )
        channel.receive()
    }

    protected fun <Data> streamFlowData(
        path: DocumentReference,
        parseSuccess: (DocumentSnapshot?) -> Either<Failure, Data>
    ): Flow<Either<Failure, Data>> = callbackFlow<Either<Failure, Data>> {
        val listener = requestForFirestoreSnapshot(
            path,
            onCancelled = { exception ->
                crashLogger.log(
                    FirebaseException("streamFlowData"),
                    FirebaseLogger.mapFromFirebaseException(exception),
                    LogLevel.ERROR
                )
                trySend(Left(NetworkFailure.FirebaseEventCancelled(exception.message)))
            },
            onDataChange = {
                trySend(parseSuccess(it))
            }
        )

        awaitClose {
            listener.remove()
            cancel()
        }
    }

    protected fun <Data> streamFlowData(
        path: CollectionReference,
        parseSuccess: (QuerySnapshot?) -> Either<Failure, Data>
    ): Flow<Either<Failure, Data>> = callbackFlow<Either<Failure, Data>> {
        val listener = requestForFirestoreSnapshot(
            path,
            onCancelled = { exception ->
                crashLogger.log(
                    FirebaseException("streamFlowData"),
                    FirebaseLogger.mapFromFirebaseException(exception),
                    LogLevel.ERROR
                )
                trySend(Left(NetworkFailure.FirebaseEventCancelled(exception.message)))
            },
            onDataChange = {
                trySend(parseSuccess(it))
            }
        )

        awaitClose {
            listener.remove()
            cancel()
        }
    }

    private fun requestForFirestoreSnapshot(
        path: CollectionReference,
        onCancelled: (FirebaseFirestoreException) -> Unit,
        onDataChange: (QuerySnapshot?) -> Unit
    ): ListenerRegistration {
        return path.addSnapshotListener { querySnapshot, exception ->
            when {
                exception != null -> {
                    crashLogger.log(
                        FirebaseException("requestForFirestoreSnapshot"),
                        FirebaseLogger.mapFromFirebaseException(exception),
                        LogLevel.ERROR
                    )
                    onCancelled(exception)
                }
                querySnapshot != null && !querySnapshot.isEmpty -> onDataChange(querySnapshot)
                else -> onDataChange(null)
            }
        }
    }

    private fun requestForFirestoreSnapshot(
        path: DocumentReference,
        onCancelled: (FirebaseFirestoreException) -> Unit,
        onDataChange: (DocumentSnapshot?) -> Unit
    ): ListenerRegistration {
        return path.addSnapshotListener { documentSnapshot, exception ->
            when {
                exception != null -> {
                    crashLogger.log(
                        FirebaseException("requestForFirestoreSnapshot"),
                        FirebaseLogger.mapFromFirebaseException(exception),
                        LogLevel.ERROR
                    )
                    onCancelled(exception)
                }
                documentSnapshot != null && documentSnapshot.exists() -> onDataChange(
                    documentSnapshot
                )
                else -> onDataChange(null)
            }
        }
    }
}
