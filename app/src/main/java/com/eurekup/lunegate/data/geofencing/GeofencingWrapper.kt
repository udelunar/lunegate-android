package com.eurekup.lunegate.data.geofencing

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.eurekup.lunegate.data.datasource.PreferencesDatasource
import com.eurekup.lunegate.domain.model.Location
import com.gigigo.ggglib.permissions.PermissionsActivity
import com.gigigo.ggglib.permissions.groups.PermissionGroupLocation
import com.gigigo.ggglib.permissions.permission.PermissionLocation
import com.google.android.gms.location.Geofence
import com.google.android.gms.location.GeofencingClient
import com.google.android.gms.location.GeofencingRequest
import com.rocket.core.crashreporting.logger.CrashLogger
import com.rocket.core.crashreporting.logger.LogLevel

class GeofencingWrapper(
    private val context: Context,
    private val geofencingClient: GeofencingClient?,
    private val preferencesDatasource: PreferencesDatasource,
    private val crashLogger: CrashLogger
) {

    private val geofencePendingIntent: PendingIntent by lazy {
        val intent = Intent(context, GeofenceBroadcastReceiver::class.java)
        PendingIntent.getBroadcast(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }

    fun start(location: Location) {
        PermissionsActivity.open(
            context = context,
            permission = PermissionLocation(
                PermissionGroupLocation.ACCESS_FINE_LOCATION,
                rationale = "GEOFENCE"
            ),
            onSuccess = {
                addGeofences(location)
            },
            onError = {
            }
        )
    }

    fun stop() {
        geofencingClient?.removeGeofences(geofencePendingIntent)?.run {
            addOnSuccessListener {
                crashLogger.log("GeofencingWrapper geofences removed", logLevel = LogLevel.DEBUG)
                clearGeofences()
            }
            addOnFailureListener {
                crashLogger.log(
                    "GeofencingWrapper failed to remove geofences",
                    logLevel = LogLevel.DEBUG
                )
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun addGeofences(location: Location) {
        val geofence = buildGeofence(location)
        geofencingClient?.addGeofences(buildGeofencingRequest(geofence), geofencePendingIntent)
            ?.run {
                addOnSuccessListener {
                    crashLogger.log("GeofencingWrapper geofences added", logLevel = LogLevel.DEBUG)
                    saveGeofences(
                        getGeofences().toMutableList().apply {
                            add(location)
                        }
                    )
                }
                addOnFailureListener {
                    crashLogger.log(
                        "GeofencingWrapper failed to add geofences",
                        logLevel = LogLevel.DEBUG
                    )
                }
            }
    }

    private fun buildGeofence(location: Location): Geofence {
        val latitude = location.latitude
        val longitude = location.longitude

        return Geofence.Builder()
            .setRequestId(location.hashCode().toString())
            .setCircularRegion(latitude, longitude, GEOFENCE_RADIUS_IN_METERS)
            .setTransitionTypes(Geofence.GEOFENCE_TRANSITION_EXIT)
            .setExpirationDuration(Geofence.NEVER_EXPIRE)
            .build()
    }

    private fun buildGeofencingRequest(geofence: Geofence): GeofencingRequest {
        return GeofencingRequest.Builder()
            .setInitialTrigger(GeofencingRequest.INITIAL_TRIGGER_EXIT)
            .addGeofences(listOf(geofence))
            .build()
    }

    private fun saveGeofences(list: List<Location>) {
        preferencesDatasource.setGeofences(list)
    }

    private fun clearGeofences() {
        preferencesDatasource.setGeofences(listOf())
    }

    private fun getGeofences(): List<Location> = preferencesDatasource.getGeofences()

    companion object {
        const val GEOFENCE_RADIUS_IN_METERS = 100f
    }
}
