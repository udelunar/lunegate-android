package com.eurekup.lunegate.data.geofencing

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.Constraints
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.eurekup.lunegate.data.geofencing.worker.TurnOnSecurityWorker
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofenceStatusCodes
import com.google.android.gms.location.GeofencingEvent
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.crashreporting.logger.LogLevel
import org.koin.core.KoinComponent
import org.koin.core.inject

class GeofenceBroadcastReceiver : BroadcastReceiver(), KoinComponent {
    private val crashLogger by inject<CrashLogger>()

    override fun onReceive(context: Context?, intent: Intent?) {
        val geofencingEvent = GeofencingEvent.fromIntent(intent)
        crashLogger.log("GeofenceBroadcastReceiver onReceive $geofencingEvent")

        if (geofencingEvent.hasError()) {
            val errorMessage = GeofenceStatusCodes.getStatusCodeString(geofencingEvent.errorCode)
            crashLogger.log("GeofenceBroadcastReceiver $errorMessage", logLevel = LogLevel.ERROR)
            return
        }

        if (leavingGeofence(geofencingEvent)) {
            val triggeringGeofences = geofencingEvent.triggeringGeofences
            crashLogger.log("GeofenceBroadcastReceiver leaving $triggeringGeofences")

            val inputData =
                workDataOf(TurnOnSecurityWorker.TURN_ON_WORKER_PARAMS to "$triggeringGeofences")
            val turnOffSecurityConstraints =
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            val uploadWorkRequest = OneTimeWorkRequestBuilder<TurnOnSecurityWorker>()
                .setConstraints(turnOffSecurityConstraints)
                .setInputData(inputData)
                .build()

            context?.let { WorkManager.getInstance(it).enqueue(uploadWorkRequest) }
        }
    }

    private fun leavingGeofence(geofencingEvent: GeofencingEvent): Boolean =
        geofencingEvent.geofenceTransition == Geofence.GEOFENCE_TRANSITION_EXIT
}
