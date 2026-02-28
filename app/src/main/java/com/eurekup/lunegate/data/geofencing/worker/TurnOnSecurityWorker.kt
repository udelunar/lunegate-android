package com.eurekup.lunegate.data.geofencing.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.eurekup.lunegate.domain.usecases.TurnOnSecurity
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.crashreporting.logger.LogLevel
import kotlinx.coroutines.runBlocking
import org.koin.core.KoinComponent
import org.koin.core.inject

class TurnOnSecurityWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params), KoinComponent {

    companion object {
        const val TURN_ON_WORKER_PARAMS = "location"
    }

    private val turnOnSecurity: TurnOnSecurity by inject()
    private val crashLogger: CrashLogger by inject()

    override suspend fun doWork(): Result = runBlocking {
        val locationJson = inputData.getString(TURN_ON_WORKER_PARAMS)
        crashLogger.log("TurnOnSecurityWorker doWork $locationJson")
        turnOn(locationJson)

        Result.success()
    }

    private fun turnOn(locationJson: String?) {
        turnOnSecurity(TurnOnSecurity.Params.forStatus(true)).fold(
            {
                crashLogger.log(
                    "TurnOnSecurityWorker turnOnSecurity failed: ${it.data}",
                    logLevel = LogLevel.ERROR
                )
            },
            {
                crashLogger.log("TurnOnSecurityWorker turnOnSecurity success: $it")
            }
        )
    }
}
