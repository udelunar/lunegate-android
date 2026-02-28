package com.eurekup.lunegate.data.datasource

import android.net.Uri
import com.eurekup.lunegate.data.error.DataFailure
import com.eurekup.lunegate.domain.model.AtmosphereID
import com.eurekup.lunegate.domain.model.HouseID
import com.google.firebase.ktx.Firebase
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.ktx.storage
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.suspendCoroutine

class FirebaseStorageDatasource {
    private val storage: FirebaseStorage by lazy { Firebase.storage }

    companion object DatabaseRoutes {
        const val IMAGES_PATH = "images"
    }

    fun uploadImage(
        houseID: HouseID,
        atmosphereID: AtmosphereID?,
        image: String
    ): Either<Failure, String> = runBlocking {
        suspendCoroutine<Either<Failure, String>> { continuation ->
            try {
                atmosphereID?.let {
                    storage.reference.run {
                        val imageRef =
                            child(IMAGES_PATH).child(houseID).child("$atmosphereID.jpg")
                        val uri = Uri.parse(image)

                        imageRef.putFile(uri).run {
                            addOnCanceledListener {
                                continuation.resumeWith(
                                    Result.success(
                                        Left(DataFailure.UploadingImage("cancelled!"))
                                    )
                                )
                            }
                            addOnFailureListener {
                                continuation.resumeWith(
                                    Result.success(
                                        Left(DataFailure.UploadingImage(it.message))
                                    )
                                )
                            }
                            addOnSuccessListener {
                                val src = "gs://${imageRef.bucket}${it.storage.path}"
                                continuation.resumeWith(Result.success(Right(src)))
                            }
                            addOnCompleteListener {
                                it.isSuccessful
                            }
                        }
                    }
                } ?: run {
                    continuation.resumeWith(
                        Result.success(
                            Left(DataFailure.UploadingImage("no atmosphere ID"))
                        )
                    )
                }
            } catch (exception: Exception) {
                Result.success(
                    Left(DataFailure.UploadingImage(exception.message))
                )
            }
        }
    }
}
