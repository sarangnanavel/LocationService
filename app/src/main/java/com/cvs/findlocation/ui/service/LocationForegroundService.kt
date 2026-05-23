package com.cvs.findlocation.ui.service

import android.Manifest
import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import com.cvs.findlocation.R
import com.cvs.findlocation.di.api.RetrofitClient
import com.cvs.findlocation.di.data.post.LocationRequestModel
import com.cvs.findlocation.di.data.post.LocationRequestSyncModel
import com.cvs.findlocation.ui.utils.BatteryUtils
import com.google.android.gms.location.*
import kotlinx.coroutines.*
import java.text.SimpleDateFormat
import java.util.*

class LocationForegroundService : Service() {

    private lateinit var fusedLocationClient:
            FusedLocationProviderClient

    private lateinit var sharedPreferences:
            SharedPreferences

    private val serviceScope =
        CoroutineScope(
            Dispatchers.IO + SupervisorJob()
        )

    private var userId = 0

    private var isPosting = false

    private var isLocationStarted = false

    private var wakeLock: PowerManager.WakeLock? = null

    companion object {

        private const val CHANNEL_ID =
            "location_channel"

        private const val NOTIFICATION_ID = 1
    }

    @RequiresPermission(
        allOf = [
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ]
    )
    override fun onCreate() {
        super.onCreate()

        Log.e("SERVICE_STATUS", "SERVICE CREATED")

        sharedPreferences =
            getSharedPreferences(
                "LOCATION_PREF",
                MODE_PRIVATE
            )

        createNotificationChannel()

        startForegroundService()

        disableBatteryOptimization()

        acquireWakeLock()

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)
    }

    private fun startForegroundService() {

        val notification =
            NotificationCompat.Builder(
                this,
                CHANNEL_ID
            )
                .setContentTitle(
                    "Location Tracking"
                )
                .setContentText(
                    "Tracking live location..."
                )
                .setSmallIcon(
                    R.drawable.ic_launcher_foreground
                )
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )

        } else {

            startForeground(
                NOTIFICATION_ID,
                notification
            )
        }
    }

    @RequiresPermission(
        allOf = [
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ]
    )
    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int
    ): Int {

        userId =
            intent?.getIntExtra(
                "USER_ID",
                0
            ) ?: 0

        Log.e(
            "SERVICE_USER_ID",
            userId.toString()
        )

        if (!isLocationStarted) {

            isLocationStarted = true

            startLocationUpdates()
        }

        return START_STICKY
    }

    @RequiresPermission(
        allOf = [
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ]
    )
    private fun startLocationUpdates() {

        val locationRequest =
            LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                5 * 60 * 1000L
            )
                .setMinUpdateIntervalMillis(
                    2 * 60 * 1000L
                )
                .setWaitForAccurateLocation(false)
                .setMinUpdateDistanceMeters(0f)
                .build()

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )

        Log.e(
            "LOCATION_STATUS",
            "LOCATION UPDATE STARTED"
        )
    }

    private val locationCallback =
        object : LocationCallback() {

            override fun onLocationResult(
                result: LocationResult
            ) {

                val location =
                    result.lastLocation ?: return

                if (isPosting) {

                    Log.e(
                        "API_STATUS",
                        "API ALREADY RUNNING"
                    )

                    return
                }

                serviceScope.launch {

                    try {

                        isPosting = true

                        val battery =
                            BatteryUtils.getBatteryPercentage(
                                this@LocationForegroundService
                            )

                        val currentTime =
                            SimpleDateFormat(
                                "yyyy-MM-dd HH:mm:ss",
                                Locale.getDefault()
                            ).format(Date())

                        Log.e(
                            "LOCATION_DATA",
                            "LAT=${location.latitude} LNG=${location.longitude}"
                        )

                        val request =
                            LocationRequestModel(
                                userID = userId,
                                latitude = location.latitude,
                                longitude = location.longitude,
                                batteryPercentage = battery,
                                loggedTime = currentTime
                            )

                        val response =
                            RetrofitClient.api.postLocation(
                                request
                            )

                        if (response.isSuccessful) {

                            Log.e(
                                "POST_LOCATION",
                                "SUCCESS"
                            )

                            val syncRequest =
                                LocationRequestSyncModel(
                                    logID = 0,
                                    userID = userId,
                                    latitude = location.latitude,
                                    longitude = location.longitude,
                                    batteryPercentage = battery,
                                    loggedTime = currentTime
                                )

                            RetrofitClient.api.postLocationSync(
                                syncRequest
                            )

                        } else {

                            Log.e(
                                "POST_LOCATION",
                                response.errorBody()?.string() ?: ""
                            )
                        }

                    } catch (e: Exception) {

                        Log.e(
                            "API_EXCEPTION",
                            e.stackTraceToString()
                        )

                    } finally {

                        isPosting = false
                    }
                }
            }
        }

    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel =
                NotificationChannel(
                    CHANNEL_ID,
                    "Location Tracking",
                    NotificationManager.IMPORTANCE_LOW
                )

            channel.setSound(null, null)

            val manager =
                getSystemService(
                    NotificationManager::class.java
                )

            manager.createNotificationChannel(channel)
        }
    }

    private fun acquireWakeLock() {

        val powerManager =
            getSystemService(
                POWER_SERVICE
            ) as PowerManager

        wakeLock =
            powerManager.newWakeLock(
                PowerManager.PARTIAL_WAKE_LOCK,
                "FindLocation:WakeLock"
            )

        wakeLock?.acquire(
            10 * 60 * 1000L
        )
    }

    private fun disableBatteryOptimization() {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            val powerManager =
                getSystemService(
                    POWER_SERVICE
                ) as PowerManager

            if (
                !powerManager.isIgnoringBatteryOptimizations(
                    packageName
                )
            ) {

                val intent =
                    Intent(
                        Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS
                    )

                intent.data =
                    Uri.parse("package:$packageName")

                intent.addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                )

                startActivity(intent)
            }
        }
    }

    @SuppressLint("ScheduleExactAlarm")
    override fun onTaskRemoved(
        rootIntent: Intent?
    ) {

        Log.e(
            "SERVICE_STATUS",
            "APP REMOVED FROM RECENTS"
        )

        val restartServiceIntent =
            Intent(
                applicationContext,
                LocationForegroundService::class.java
            )

        restartServiceIntent.putExtra(
            "USER_ID",
            userId
        )

        restartServiceIntent.setPackage(
            packageName
        )

        val restartServicePendingIntent =
            PendingIntent.getForegroundService(
                this,
                1001,
                restartServiceIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

        val alarmManager =
            getSystemService(
                ALARM_SERVICE
            ) as AlarmManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {

            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + 3000,
                restartServicePendingIntent
            )

        } else {

            alarmManager.setExact(
                AlarmManager.ELAPSED_REALTIME_WAKEUP,
                SystemClock.elapsedRealtime() + 3000,
                restartServicePendingIntent
            )
        }

        super.onTaskRemoved(rootIntent)
    }

    override fun onDestroy() {

        super.onDestroy()

        Log.e(
            "SERVICE_STATUS",
            "SERVICE DESTROYED"
        )

        fusedLocationClient.removeLocationUpdates(
            locationCallback
        )

        wakeLock?.let {

            if (it.isHeld) {

                it.release()
            }
        }

        serviceScope.cancel()

        isLocationStarted = false
    }

    override fun onBind(
        intent: Intent?
    ): IBinder? = null
}