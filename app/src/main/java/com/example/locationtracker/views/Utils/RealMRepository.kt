package com.example.locationtracker.views.Utils

import com.example.locationtracker.views.models.LocationModel
import com.example.locationtracker.views.models.SignupModel
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import io.realm.kotlin.ext.query
import io.realm.kotlin.query.Sort
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RealMRepository {
    private val config = RealmConfiguration.Builder(schema = setOf(SignupModel::class, LocationModel::class)).build()
    private val realm: Realm = Realm.open(config)

    suspend fun createUser(name: String, email: String, password: String): Boolean {
        return try {
            realm.write {
                val user = SignupModel().apply {
                    this.name = name
                    this.email = email
                    this.password = password
                }
                copyToRealm(user)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun checkEmailExists(email: String): Flow<Boolean> {
        return realm.query<SignupModel>("email == $0", email)
            .asFlow()
            .map { results -> results.list.isNotEmpty() }
    }

    fun getUserByEmail(email: String): Flow<SignupModel?> {
        return realm.query<SignupModel>("email == $0", email)
            .asFlow()
            .map { results -> results.list.firstOrNull() }
    }

    fun getAllUsers(): Flow<List<SignupModel>> {
        return realm.query<SignupModel>()
            .asFlow()
            .map { results -> results.list }
    }

    suspend fun saveLocation(userId: String, latitude: Double, longitude: Double, address: String): Boolean {
        return try {
            realm.write {
                val location = LocationModel().apply {
                    this.userId = userId
                    this.latitude = latitude
                    this.longitude = longitude
                    this.address = address
                    this.timestamp = System.currentTimeMillis()
                }
                copyToRealm(location)
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun getLocationsByUser(userId: String): Flow<List<LocationModel>> {
        return realm.query<LocationModel>("userId == $0", userId)
            .sort("timestamp", Sort.DESCENDING)
            .asFlow()
            .map { results -> results.list }
    }

    fun close(){
        realm.close()
    }
}