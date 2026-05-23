package com.cvs.findlocation.ui

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.InputStream

class FormReaderActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        PDFBoxResourceLoader.init(applicationContext)

        setContent {
            MaterialTheme {
                ResumeReaderScreen()
            }
        }
    }

    @Composable
    fun ResumeReaderScreen() {
        val scope = rememberCoroutineScope()
        var name by remember {
            mutableStateOf("")
        }
        var email by remember {
            mutableStateOf("")
        }
        var mobile by remember {
            mutableStateOf("")
        }
        var skills by remember {
            mutableStateOf("")
        }
        var extractedText by remember {
            mutableStateOf("")
        }
        var loading by remember {
            mutableStateOf(false)
        }
        var saveEnabled by remember {
            mutableStateOf(false)
        }
        val snackbarHostState =
            remember {
                SnackbarHostState()
            }

        val pdfPicker =
            rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                uri?.let {
                    scope.launch {
                        loading = true
                        delay(1000)
                        extractedText = extractTextFromPdf(it)
                        name = extractName(extractedText)
                        email = extractEmail(extractedText)
                        mobile = extractPhone(extractedText)
                        skills = extractSkills(extractedText)
                        saveEnabled = true
                        loading = false
                    }
                }
            }

        Scaffold(
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState
                )
            }

        ) { padding ->
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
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
                        .verticalScroll(rememberScrollState())
                        .padding(padding)
                        .padding(20.dp)
                ) {
                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )

                    Text(
                        text = "Resume Reader",
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )
                    Text(
                        text = "Upload resume and auto fill profile",
                        color = Color.Gray,
                        fontSize = 16.sp
                    )
                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            enabled =
                                name.isNotEmpty() ||
                                        email.isNotEmpty() ||
                                        mobile.isNotEmpty() ||
                                        skills.isNotEmpty(),

                            onClick = {
                                name = ""
                                email = ""
                                mobile = ""
                                skills = ""
                                extractedText = ""
                                saveEnabled = false
                                Toast.makeText(
                                    this@FormReaderActivity,
                                    "Data Cleared",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = null
                            )
                            Spacer(
                                modifier = Modifier.width(5.dp)
                            )
                            Text(
                                text = "Clear Data"
                            )
                        }
                    }

                    Spacer(
                        modifier = Modifier.height(15.dp)
                    )
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(28.dp),
                        elevation =
                            CardDefaults.elevatedCardElevation(8.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Button(
                                onClick = {
                                    openPdfPicker(
                                        pdfPicker
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp),
                                shape = RoundedCornerShape(20.dp)
                            ) {

                                Icon(
                                    imageVector = Icons.Default.UploadFile,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                Text(
                                    text = "Choose Resume PDF",
                                    fontSize = 18.sp
                                )
                            }

                            Spacer(
                                modifier = Modifier.height(30.dp)
                            )

                            ResumeField(
                                label = "Full Name",
                                value = name,
                                icon = Icons.Default.Person
                            ) {
                                name = it
                            }

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            ResumeField(
                                label = "Email Address",
                                value = email,
                                icon = Icons.Default.Email
                            ) {
                                email = it
                            }

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            ResumeField(
                                label = "Mobile Number",
                                value = mobile,
                                icon = Icons.Default.Phone
                            ) {
                                mobile = it
                            }

                            Spacer(
                                modifier = Modifier.height(16.dp)
                            )

                            ResumeField(
                                label = "Skills",
                                value = skills,
                                icon = Icons.Default.Work,
                                singleLine = false
                            ) {
                                skills = it
                            }

                            Spacer(
                                modifier = Modifier.height(25.dp)
                            )

                            Button(

                                onClick = {

                                    scope.launch {

                                        snackbarHostState.showSnackbar(
                                            "Form Saved Successfully"
                                        )
                                    }
                                },

                                enabled = saveEnabled,

                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(60.dp),

                                shape = RoundedCornerShape(20.dp)
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = null
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                Text(
                                    text = "Save Form",
                                    fontSize = 18.sp
                                )
                            }

                            AnimatedVisibility(
                                visible = extractedText.isNotEmpty()
                            ) {

                                Column {

                                    Spacer(
                                        modifier = Modifier.height(20.dp)
                                    )

                                    Text(
                                        text = "Resume Parsed Successfully",
                                        color = Color(0xFF16A34A),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (loading) {

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Color.Black.copy(alpha = 0.4f)
                            ),

                        contentAlignment = Alignment.Center
                    ) {

                        ElevatedCard(
                            shape = RoundedCornerShape(24.dp)
                        ) {

                            Column(
                                modifier = Modifier.padding(30.dp),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                CircularProgressIndicator()

                                Spacer(
                                    modifier = Modifier.height(20.dp)
                                )

                                Text(
                                    text = "Reading Resume...",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun ResumeField(
        label: String,
        value: String,
        icon: ImageVector,
        singleLine: Boolean = true,
        onValueChange: (String) -> Unit
    ) {

        OutlinedTextField(

            value = value,

            onValueChange = onValueChange,

            modifier = Modifier.fillMaxWidth(),

            singleLine = singleLine,

            shape = RoundedCornerShape(18.dp),

            leadingIcon = {

                Icon(
                    imageVector = icon,
                    contentDescription = null
                )
            },

            label = {
                Text(label)
            }
        )
    }

    private fun openPdfPicker(
        launcher: ActivityResultLauncher<Array<String>>
    ) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.READ_MEDIA_IMAGES
                ) == PackageManager.PERMISSION_GRANTED
            ) {

                launcher.launch(
                    arrayOf("application/pdf")
                )

            } else {

                permissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.READ_MEDIA_IMAGES
                    )
                )
            }

        } else {

            launcher.launch(
                arrayOf("application/pdf")
            )
        }
    }

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) {

            Toast.makeText(
                this,
                "Permission Granted",
                Toast.LENGTH_SHORT
            ).show()
        }

    private fun extractTextFromPdf(
        uri: Uri
    ): String {

        return try {

            val inputStream: InputStream? =
                contentResolver.openInputStream(uri)

            val document =
                PDDocument.load(inputStream)

            val stripper =
                PDFTextStripper()

            val text =
                stripper.getText(document)

            document.close()

            text

        } catch (e: Exception) {

            ""
        }
    }

    private fun extractEmail(
        text: String
    ): String {

        val regex =
            Regex(
                "[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+"
            )

        return regex.find(text)?.value ?: ""
    }

    private fun extractPhone(
        text: String
    ): String {

        val regex =
            Regex(
                "(\\+91[- ]?)?[0-9]{10}"
            )

        return regex.find(text)?.value ?: ""
    }

    private fun extractName(
        text: String
    ): String {

        val lines =
            text.lines()

        return lines.firstOrNull {

            it.trim().length > 3 &&
                    !it.contains("@") &&
                    !it.contains("resume", true)

        } ?: ""
    }

    private fun extractSkills(
        text: String
    ): String {

        val keywords = listOf(
            "Java",
            "Kotlin",
            "Android",
            "Jetpack Compose",
            "Room",
            "Retrofit",
            "SQLite",
            "React",
            "Firebase"
        )

        return keywords.filter {

            text.contains(
                it,
                ignoreCase = true
            )

        }.joinToString(", ")
    }
}