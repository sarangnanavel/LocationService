package com.cvs.findlocation.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.cvs.findlocation.ui.service.LocationForegroundService

class HomeActivity : ComponentActivity() {

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        val userId =
            intent.getIntExtra(
                "USER_ID",
                0
            )

        setContent {

            MaterialTheme {

                Surface(
                    modifier = Modifier.fillMaxSize()
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),

                        verticalArrangement = Arrangement.Center,

                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = "Home Screen",
                            fontSize = 28.sp
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = "User ID : $userId",
                            fontSize = 20.sp
                        )

                        Spacer(
                            modifier = Modifier.height(30.dp)
                        )

                        Button(
                            onClick = {

                                if (
                                    ContextCompat.checkSelfPermission(
                                        this@HomeActivity,
                                        Manifest.permission.ACCESS_FINE_LOCATION
                                    ) == PackageManager.PERMISSION_GRANTED
                                ) {

                                    openGoogleMapsAndStartService()

                                } else {

                                    locationPermissionLauncher.launch(
                                        arrayOf(
                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                            Manifest.permission.ACCESS_COARSE_LOCATION,
                                            Manifest.permission.POST_NOTIFICATIONS
                                        )
                                    )
                                }
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(55.dp),

                            shape = RoundedCornerShape(18.dp)
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.LocationOn,

                                contentDescription = null
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text(
                                text = "START LOCATION SYNC",
                                fontSize = 18.sp
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        Button(
                            onClick = {

                                startActivity(
                                    Intent(
                                        this@HomeActivity,
                                        FormReaderActivity::class.java
                                    )
                                )
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(55.dp),

                            shape = RoundedCornerShape(18.dp)
                        ) {

                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text(
                                text = "OPEN PDF FORM READER",
                                fontSize = 18.sp
                            )
                        }

                        Spacer(
                            modifier = Modifier.height(20.dp)
                        )

                        Button(

                            onClick = {

                                startActivity(
                                    Intent(
                                        this@HomeActivity,
                                        ScannerActivity::class.java
                                    )
                                )
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(55.dp),

                            shape = RoundedCornerShape(18.dp)

                        ) {

                            Icon(
                                imageVector = Icons.Default.Camera,
                                contentDescription = null
                            )

                            Spacer(
                                modifier = Modifier.width(10.dp)
                            )

                            Text(
                                text = "QR & BARCODE SCANNER",
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }

    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val fineLocationGranted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true

            val coarseLocationGranted =
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (
                fineLocationGranted &&
                coarseLocationGranted
            ) {

                openGoogleMapsAndStartService()
            }
        }

    private fun openGoogleMapsAndStartService() {

        val userId =
            intent.getIntExtra(
                "USER_ID",
                0
            )

        val serviceIntent =
            Intent(
                this,
                LocationForegroundService::class.java
            )

        serviceIntent.putExtra(
            "USER_ID",
            userId
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            ContextCompat.startForegroundService(
                this,
                serviceIntent
            )

        } else {

            startService(serviceIntent)
        }

        // OPTIONAL GOOGLE MAPS OPEN

        try {

            val mapIntent =
                Intent(
                    Intent.ACTION_VIEW
                )

            mapIntent.setPackage(
                "com.google.android.apps.maps"
            )

            startActivity(mapIntent)

        } catch (e: Exception) {

            Toast.makeText(
                this,
                "Google Maps Not Installed",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}