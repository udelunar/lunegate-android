package com.eurekup.lunegate.data.firebase.model

data class FirebaseBlinds(
    var all: String,
    var blind: List<FirebaseBlind>
)

class FirebaseBlind(
    var name: String,
    var situation: String,
    var status: String
)