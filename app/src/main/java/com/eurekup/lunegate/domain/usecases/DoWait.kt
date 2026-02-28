package com.eurekup.lunegate.domain.usecases

import com.eurekup.lunegate.domain.usecases.base.BaseUseCase
import com.rocket.core.domain.error.Failure
import com.rocket.core.domain.functional.Either
import com.rocket.core.domain.functional.Either.Right
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import java.util.concurrent.TimeUnit

class DoWait : BaseUseCase<Unit, DoWait.Params>() {

    override fun run(params: Params?): Either<Failure, Unit> = runBlocking {
        val waitTime = when (params) {
            is Params -> params.time ?: DEFAULT_TIME
            else -> DEFAULT_TIME
        }

        delay(TimeUnit.SECONDS.toMillis(waitTime))
        Right(Unit)
    }

    class Params private constructor(val time: Long?) {
        companion object {
            fun forTime(time: Long?): Params {
                return Params(time)
            }
        }
    }

    companion object {
        const val DEFAULT_TIME = 3L
    }
}
