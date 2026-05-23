package com.cvs.findlocation.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.cvs.findlocation.ui.service.LocationForegroundService
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.*
import com.google.maps.android.compose.*
import androidx.core.net.toUri

class MapActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val userId =
            intent.getIntExtra(
                "USER_ID",
                0
            )

        startLocationService(userId)
        setContent {
            MaterialTheme {
                ModernGoogleMapScreen(this)
            }
        }
    }

    private fun startLocationService(
        userId: Int
    ) {

        val intent =
            Intent(
                this,
                LocationForegroundService::class.java
            )

        intent.putExtra(
            "USER_ID",
            userId
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            ContextCompat.startForegroundService(
                this,
                intent
            )

        } else {
            startService(intent)
        }
    }


    @Composable
    fun ModernGoogleMapScreen(
        activity: ComponentActivity
    ) {
        var currentLocation by remember {
            mutableStateOf(
                LatLng(12.9716, 77.5946)
            )
        }

        val cameraPositionState =
            rememberCameraPositionState {
                position =
                    CameraPosition.fromLatLngZoom(
                        currentLocation,
                        15f
                    )
            }

        LaunchedEffect(Unit) {
            if (
                ActivityCompat.checkSelfPermission(
                    activity,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
            ) {

                val fusedLocationClient =
                    LocationServices.getFusedLocationProviderClient(
                        activity
                    )

                fusedLocationClient.lastLocation
                    .addOnSuccessListener { location ->
                        location?.let {
                            currentLocation =
                                LatLng(
                                    it.latitude,
                                    it.longitude
                                )

                            cameraPositionState.move(
                                CameraUpdateFactory.newLatLngZoom(
                                    currentLocation,
                                    16f
                                )
                            )
                        }
                    }
            }
        }

        Box(
            modifier = Modifier.fillMaxSize()
        ) {

            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState =
                    cameraPositionState,

                properties = MapProperties(
                    isMyLocationEnabled = true
                )

            ) {
                Marker(
                    state = MarkerState(
                        position = currentLocation
                    ),

                    title = "My Current Location",

                    snippet =
                        "${currentLocation.latitude}, ${currentLocation.longitude}"
                )
                Marker(
                    state = MarkerState(
                        position = LatLng(
                            currentLocation.latitude + 0.002,
                            currentLocation.longitude + 0.002
                        )
                    ),
                    title = "Nearby Shop",
                    snippet = "Tap to View"
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp),

                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                FloatingActionButton(
                    onClick = {
                        val shareIntent =
                            Intent(Intent.ACTION_SEND)
                        shareIntent.type = "text/plain"
                        shareIntent.putExtra(
                            Intent.EXTRA_TEXT,
                            "https://maps.google.com/?q=${currentLocation.latitude},${currentLocation.longitude}"
                        )

                        activity.startActivity(
                            Intent.createChooser(
                                shareIntent,
                                "Share Location"
                            )
                        )
                    },

                    containerColor = Color.White
                ) {

                    Icon(
                        Icons.Default.Share,
                        contentDescription = null
                    )
                }

                FloatingActionButton(
                    onClick = {
                        val uri =
                            "google.navigation:q=${currentLocation.latitude},${currentLocation.longitude}".toUri()

                        val intent =
                            Intent(
                                Intent.ACTION_VIEW,
                                uri
                            )

                        intent.setPackage(
                            "com.google.android.apps.maps"
                        )

                        activity.startActivity(intent)
                    },

                    containerColor = Color.White
                ) {

                    Icon(
                        Icons.Default.Directions,
                        contentDescription = null
                    )
                }

                FloatingActionButton(
                    onClick = {
                        val gmmIntentUri =
                            "geo:${currentLocation.latitude},${currentLocation.longitude}?q=shops".toUri()

                        val mapIntent =
                            Intent(
                                Intent.ACTION_VIEW,
                                gmmIntentUri
                            )

                        mapIntent.setPackage(
                            "com.google.android.apps.maps"
                        )

                        activity.startActivity(mapIntent)
                    },

                    containerColor = Color.White
                ) {

                    Icon(
                        Icons.Default.Place,
                        contentDescription = null
                    )
                }

                FloatingActionButton(
                    onClick = {
                        cameraPositionState.move(
                            CameraUpdateFactory.newLatLngZoom(
                                currentLocation,
                                16f
                            )
                        )
                    },

                    containerColor = Color.White
                ) {

                    Icon(
                        Icons.Default.MyLocation,
                        contentDescription = null
                    )
                }
            }

            Card(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(16.dp)
                    .shadow(8.dp),

                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp)
                ) {

                    Text(
                        text = "Current Location",
                        style =
                            MaterialTheme.typography.titleMedium
                    )

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text =
                            "Latitude : ${currentLocation.latitude}"
                    )

                    Text(
                        text =
                            "Longitude : ${currentLocation.longitude}"
                    )
                }
            }
        }
    }
}

