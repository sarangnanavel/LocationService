package com.cvs.findlocation.di.data.post

data class LocationRequestSyncModel(
    val logID: Int,
    val userID: Int,
    val latitude: Double,
    val longitude: Double,
    val batteryPercentage: Int,
    val loggedTime: String
)
