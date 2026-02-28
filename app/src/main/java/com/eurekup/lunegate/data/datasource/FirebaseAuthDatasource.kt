package com.eurekup.lunegate.data.datasource

import com.eurekup.lunegate.data.error.DataFailure
import com.google.firebase.auth.FirebaseAuth
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.suspendCoroutine

class FirebaseAuthDatasource {
    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    fun getUuid(): Either<Failure, String> = runBlocking {
        suspendCoroutine<Either<Failure, String>> { continuation ->
            auth.signInAnonymously()
                .addOnSuccessListener {
                    val uuid = it.user?.uid?.let { id -> Right(id) } ?: Left(DataFailure.NoSession)
                    continuation.resumeWith(Result.success(uuid))
                }
                .addOnCanceledListener {
                    continuation.resumeWith(Result.success(Left(DataFailure.NoSession)))
                }
        }
    }
}
