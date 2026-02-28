package com.eurekup.lunegate.data.datasource

import android.content.Context
import android.content.SharedPreferences
import com.eurekup.lunegate.BuildConfig
import com.eurekup.lunegate.domain.model.Location
import com.eurekup.lunegate.domain.model.Session
import com.eurekup.lunegate.domain.model.UserSession
import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import java.io.IOException

class PreferencesDatasource(context: Context, private val moshi: Moshi) {
    private val userSessionAdapter: JsonAdapter<UserSession> =
        moshi.adapter(UserSession::class.java)
    private val geofencesAdapter: JsonAdapter<List<Location>> = moshi.adapter(
        Types.newParameterizedType(MutableList::class.java, Location::class.java)
    )

    fun setUserSession(userSession: UserSession) {
        val currentSession = getUserSession()?.apply {
            currentHouseId = userSession.currentHouseId
        } ?: UserSession(
            uuid = userSession.uuid,
            currentHouseId = userSession.currentHouseId
        )

        userSession.currentHouseId?.let {
            currentSession.sessions.put(
                it,
                userSession.sessions[it] ?: Session()
            )
        }

        val json = userSessionAdapter.toJson(currentSession)
        preferences?.run {
            edit().putString(USER_SESSION, json).apply()
        }
    }

    fun getUserSession(): UserSession? {
        val json = preferences?.getString(USER_SESSION, null) ?: ""
        return try {
            userSessionAdapter.fromJson(json)
        } catch (error: IOException) {
            null
        }
    }

    fun getUserSessionStream(): Flow<UserSession?> {
        val json = preferences?.getString(USER_SESSION, null) ?: ""
        userSessionStream.value = try {
            userSessionAdapter.fromJson(json)
        } catch (error: IOException) {
            null
        }
        return userSessionStream
    }

    fun setGeofenceStatus(status: Boolean) {
        preferences?.run {
            edit().putBoolean(GEOFENCE_STATUS, status).apply()
        }
    }

    fun getGeofenceStatus(): Boolean {
        return preferences?.getBoolean(GEOFENCE_STATUS, false) ?: false
    }

    fun setGeofences(geofences: List<Location>) {
        preferences?.run {
            edit().putString(GEOFENCES, geofencesAdapter.toJson(geofences)).apply()
        }
    }

    fun getGeofences(): List<Location> {
        val json = preferences?.getString(GEOFENCES, null) ?: ""
        return try {
            geofencesAdapter.fromJson(json) ?: listOf()
        } catch (error: IOException) {
            listOf()
        }
    }

    fun saveVoiceRecognizedAction(voiceAction: String, action: String) {
        preferences?.run {
            edit().putString(action, voiceAction).apply()
        }
    }

    fun getVoiceRecognizedAction(action: String): String? {
        return preferences?.getString(action, null)
    }

    private val preferences: SharedPreferences? = context.getSharedPreferences(
        "${BuildConfig.APPLICATION_ID}.$KEY_STORE_ALIAS.session",
        Context.MODE_PRIVATE
    )

    private val userSessionStream = MutableStateFlow<UserSession?>(null)

    companion object {
        private const val KEY_STORE_ALIAS = "Lunegate"
        private const val USER_SESSION = "USER_SESSION"
        private const val GEOFENCE_STATUS = "GEOFENCE_STATUS"
        private const val GEOFENCES = "GEOFENCES"
    }
}
