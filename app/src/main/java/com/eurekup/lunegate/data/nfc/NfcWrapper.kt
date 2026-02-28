package com.eurekup.lunegate.data.nfc

import android.content.Context
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Left
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class NfcWrapper(private val context: Context) {
    fun readCode(): Either<Failure, String> = runBlocking {
        val channel = Channel<Either<Failure, String>>()
        NfcActivity.open(
            context,
            {
                launch { channel.send(Right(it)) }
            },
            {
                launch { channel.send(Left(it)) }
            }
        )
        // }
        channel.receive()
    }
}

/*
class NfcWrapper(private val appNavigator: AppNavigator) {
    fun readCode(): Either<Failure, String> = runBlocking {
        val channel = Channel<Either<Failure, String>>()
        when(val activity = appNavigator.activity) {
            is InvitationActivity -> {
                activity.startNfc(
                    {
                        launch { channel.send(it.right()) }
                    },
                    {
                        launch { channel.send(Left(it)) }
                    }
                )
            }
        }
        channel.receive()
    }
}
 */
