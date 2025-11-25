package com.example.locationtracker.views.models

import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

open class LocationModel : RealmObject {
    @PrimaryKey
    var id: ObjectId = ObjectId()
    var userId: String = ""
    var latitude: Double = 0.0
    var longitude: Double = 0.0
    var address: String = ""
    var timestamp: Long = System.currentTimeMillis()
}