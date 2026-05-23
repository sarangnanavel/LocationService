package com.cvs.findlocation.ui

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.zxing.integration.android.IntentIntegrator
import java.text.SimpleDateFormat
import java.util.Locale
import androidx.camera.core.Preview
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items

class ScannerActivity : ComponentActivity() {

    private lateinit var imageCapture: ImageCapture

    private var capturedImages =
        mutableStateListOf<Bitmap>()

    private var scannedResult by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                ScannerScreen()
            }
        }
    }

    @Composable
    fun ScannerScreen() {

        val context = LocalContext.current

        val previewView = remember {

            PreviewView(context)
        }

        val permissionLauncher =
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { granted ->

                if (granted) {

                    startCamera(previewView)

                } else {

                    Toast.makeText(
                        context,
                        "Camera Permission Denied",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

        LaunchedEffect(Unit) {

            if (
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            ) {

                startCamera(previewView)

            } else {

                permissionLauncher.launch(
                    Manifest.permission.CAMERA
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color(0xFFF1F5FF),
                            Color.White
                        )
                    )
                )
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(15.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Text(
                text = "QR & Barcode Scanner",
                fontSize = 28.sp
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),

                shape = RoundedCornerShape(24.dp)
            ) {

                AndroidView(

                    factory = {

                        previewView
                    },

                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )

            Button(

                onClick = {

                    startScanner()
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.QrCodeScanner,
                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Text(
                    text = "Scan QR / Barcode"
                )
            }

            Spacer(
                modifier = Modifier.height(15.dp)
            )

            Button(

                onClick = {

                    captureImage()
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)
            ) {

                Icon(
                    imageVector = Icons.Default.Camera,
                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier.width(10.dp)
                )

                Text(
                    text = "Capture Image"
                )
            }

            if (scannedResult.isNotEmpty()) {

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                ElevatedCard(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        Text(
                            text = "Scanned Result",
                            fontSize = 18.sp
                        )

                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )

                        Text(
                            text = scannedResult
                        )
                    }
                }
            }

            if (capturedImages.isNotEmpty()) {

                Spacer(
                    modifier = Modifier.height(20.dp)
                )

                Text(
                    text = "Captured Images",
                    fontSize = 20.sp
                )

                Spacer(
                    modifier = Modifier.height(15.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {

                    items(
                        capturedImages.size
                    ) { index ->

                        val bitmap =
                            capturedImages[index]

                        ElevatedCard(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(250.dp)
                                )

                                Spacer(
                                    modifier = Modifier.height(10.dp)
                                )

                                Text(
                                    text = "Captured Image ${index + 1}",

                                    modifier = Modifier.padding(12.dp),

                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    private fun startCamera(
        previewView: PreviewView
    ) {

        try {

            val cameraProviderFuture =
                ProcessCameraProvider.getInstance(this)

            cameraProviderFuture.addListener({

                val cameraProvider =
                    cameraProviderFuture.get()

                val preview =
                    Preview.Builder().build()

                preview.setSurfaceProvider(
                    previewView.surfaceProvider
                )

                imageCapture =
                    ImageCapture.Builder().build()

                val cameraSelector =
                    CameraSelector.DEFAULT_BACK_CAMERA

                cameraProvider.unbindAll()

                cameraProvider.bindToLifecycle(

                    this,

                    cameraSelector,

                    preview,

                    imageCapture
                )

                Log.d(
                    "ScannerActivity",
                    "Camera Started Successfully"
                )

            }, ContextCompat.getMainExecutor(this))

        } catch (e: Exception) {

            Log.e(
                "ScannerActivity",
                "Camera Start Error : ${e.message}",
                e
            )
        }
    }

    private fun captureImage() {

        try {

            val values =
                ContentValues().apply {

                    put(
                        MediaStore.Images.Media.DISPLAY_NAME,

                        SimpleDateFormat(
                            "yyyyMMdd_HHmmss",
                            Locale.getDefault()
                        ).format(System.currentTimeMillis())
                    )

                    put(
                        MediaStore.Images.Media.MIME_TYPE,
                        "image/jpeg"
                    )

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

                        put(
                            MediaStore.Images.Media.RELATIVE_PATH,
                            "Pictures/ScannerImages"
                        )
                    }
                }

            val outputOptions =
                ImageCapture.OutputFileOptions.Builder(

                    contentResolver,

                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,

                    values

                ).build()

            imageCapture.takePicture(

                outputOptions,

                ContextCompat.getMainExecutor(this),

                object : ImageCapture.OnImageSavedCallback {

                    override fun onImageSaved(
                        outputFileResults: ImageCapture.OutputFileResults
                    ) {

                        val uri =
                            outputFileResults.savedUri

                        uri?.let {

                            val inputStream =
                                contentResolver.openInputStream(it)

                            val bitmap =
                                BitmapFactory.decodeStream(inputStream)

                            capturedImages.add(0, bitmap)

                            Toast.makeText(
                                this@ScannerActivity,
                                "Image Saved Successfully",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    override fun onError(
                        exception: ImageCaptureException
                    ) {

                        Log.e(
                            "ScannerActivity",
                            exception.message ?: "Capture Error"
                        )

                        Toast.makeText(
                            this@ScannerActivity,
                            exception.message,
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            )

        } catch (e: Exception) {

            Log.e(
                "ScannerActivity",
                "Capture Exception : ${e.message}",
                e
            )
        }
    }

    private fun startScanner() {

        val integrator =
            IntentIntegrator(this)

        integrator.setDesiredBarcodeFormats(
            IntentIntegrator.ALL_CODE_TYPES
        )

        integrator.setPrompt(
            "Scan QR or Barcode"
        )

        integrator.setBeepEnabled(true)

        integrator.setOrientationLocked(false)

        integrator.initiateScan()
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: android.content.Intent?
    ) {

        val result =
            IntentIntegrator.parseActivityResult(
                requestCode,
                resultCode,
                data
            )

        if (result != null) {

            if (result.contents != null) {

                scannedResult = result.contents

            }

        } else {

            super.onActivityResult(
                requestCode,
                resultCode,
                data
            )
        }
    }
}