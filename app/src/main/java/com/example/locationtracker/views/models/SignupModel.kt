package com.example.locationtracker.views.models

import io.realm.kotlin.Realm
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import org.mongodb.kbson.ObjectId

 open class SignupModel: RealmObject {
    @PrimaryKey
    var id: ObjectId = ObjectId()
    var name: String = ""
    var email: String = ""
    var password: String = ""
    var createdAt: Long = System.currentTimeMillis()
}