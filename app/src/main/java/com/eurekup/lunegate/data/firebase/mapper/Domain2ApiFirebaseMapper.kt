package com.eurekup.lunegate.data.firebase.mapper

import com.eurekup.lunegate.data.firebase.model.FirebaseBlind
import com.eurekup.lunegate.data.firebase.model.FirebaseBlinds
import com.eurekup.lunegate.domain.model.Blind
import com.eurekup.lunegate.domain.model.Blinds
import com.eurekup.lunegate.domain.model.Status

fun Blinds.toApiFirebaseBlinds(): FirebaseBlinds {
    return FirebaseBlinds(
        all = all.toApiFirebaseBlindStatus(),
        blind = blind.map {
            FirebaseBlind(
                name = it.name,
                situation = it.situation,
                status = it.status.toApiFirebaseBlindStatus()
            )
        }
    )
}

fun Status.toApiFirebaseBlindStatus(): String {
    return when (this) {
        Status.MOVING_UP -> Status.UP
        Status.MOVING_DOWN -> Status.DOWN
        else -> this
    }.type
}