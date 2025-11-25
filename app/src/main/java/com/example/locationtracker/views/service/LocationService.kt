package com.example.locationtracker.views.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.example.locationtracker.R
import com.example.locationtracker.views.Utils.RealMRepository
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale

class LocationService : Service() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var locationRequest: LocationRequest
    private var locationCallback: LocationCallback? = null

    private val repository = RealMRepository()
    private var currentUserId: String = ""

    override fun onCreate() {
        super.onCreate()
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        getCurrentUserId()
        createNotificationChannel()
        createLocationRequest()
        createLocationCallback()

        startForeground(1, createNotification())
        startLocationUpdates()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun getCurrentUserId() {
        val sharedPref = getSharedPreferences("user_prefs", Context.MODE_PRIVATE)
        currentUserId = sharedPref.getString("current_user_id", "") ?: ""
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "location_channel",
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Tracks your location every minute"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, "location_channel")
            .setContentTitle("Location Tracker Running")
            .setContentText("Tracking location in background")
            .setSmallIcon(R.drawable.location_logo)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun createLocationRequest() {
        locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            15 * 60 * 1000
        )
            .setMinUpdateIntervalMillis(15 * 60 * 1000)
            .setWaitForAccurateLocation(false)
            .setMaxUpdateDelayMillis(20 * 60 * 1000)
            .build()

    }

        private fun createLocationCallback() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let { loc ->
                    getAddressFromLocation(loc.latitude, loc.longitude)
                }
            }
        }
    }

    private fun startLocationUpdates() {
        try {
            if (ActivityCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                stopSelf()
                return
            }

            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                Looper.getMainLooper()
            )

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun getAddressFromLocation(lat: Double, lng: Double) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val geocoder = Geocoder(this@LocationService, Locale.getDefault())
                val addresses = geocoder.getFromLocation(lat, lng, 1)
                val addressLine = addresses?.firstOrNull()?.getAddressLine(0) ?: "Unknown Location"
                 repository.saveLocation(currentUserId, lat, lng, addressLine)

            } catch (e: Exception) {
                e.printStackTrace()
                repository.saveLocation(currentUserId, lat, lng, "Lat: $lat, Lng: $lng")
            }
        }
    }

    override fun onDestroy() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        super.onDestroy()
    }
}