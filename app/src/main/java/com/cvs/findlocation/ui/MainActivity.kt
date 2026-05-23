package com.cvs.findlocation.ui

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.cvs.findlocation.di.api.RetrofitClient
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContent {

            MaterialTheme {

                LoginScreen { username, password ->

                    loginApi(
                        username,
                        password
                    )
                }
            }
        }
    }

    private fun loginApi(
        username: String,
        password: String
    ) {

        lifecycleScope.launch {

            try {

                val response =
                    RetrofitClient.api.login(
                        username,
                        password
                    )

                if (response.isSuccessful) {

                    val body = response.body()

                    if (body?.userId != null) {

                        Toast.makeText(
                            this@MainActivity,
                            body.message,
                            Toast.LENGTH_SHORT
                        ).show()

                        val intent =
                            Intent(
                                this@MainActivity,
                                HomeActivity::class.java
                            )

                        intent.putExtra(
                            "USER_ID",
                            body.userId
                        )

                        startActivity(intent)

                        finish()

                    } else {

                        Toast.makeText(
                            this@MainActivity,
                            body?.message ?: "Login Failed",
                            Toast.LENGTH_LONG
                        ).show()
                    }

                } else {

                    Toast.makeText(
                        this@MainActivity,
                        "API Failed",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: Exception) {

                Toast.makeText(
                    this@MainActivity,
                    e.message,
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    @Composable
    fun LoginScreen(
        onLoginClick: (String, String) -> Unit
    ) {

        var username by remember {
            mutableStateOf("")
        }

        var password by remember {
            mutableStateOf("")
        }

        var isLoading by remember {
            mutableStateOf(false)
        }

        Box(
            modifier = Modifier.Companion
                .fillMaxSize()
                .background(
                    brush = Brush.Companion.verticalGradient(
                        colors = listOf(
                            Color(0xFF1565C0),
                            Color(0xFF42A5F5)
                        )
                    )
                )
        ) {

            Card(
                modifier = Modifier.Companion
                    .fillMaxWidth(0.90f)
                    .wrapContentHeight()
                    .align(Alignment.Companion.Center),

                shape = RoundedCornerShape(24.dp)
            ) {

                Column(
                    modifier = Modifier.Companion
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment = Alignment.Companion.CenterHorizontally
                ) {

                    Text(
                        text = "Login",
                        fontSize = 30.sp
                    )

                    Spacer(
                        modifier = Modifier.Companion.height(24.dp)
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = {
                            username = it
                        },

                        label = {
                            Text("Username")
                        },

                        singleLine = true,

                        modifier = Modifier.Companion.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.Companion.height(16.dp)
                    )

                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                        },

                        label = {
                            Text("Password")
                        },

                        singleLine = true,

                        visualTransformation =
                            PasswordVisualTransformation(),

                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Companion.Password
                        ),

                        modifier = Modifier.Companion.fillMaxWidth()
                    )

                    Spacer(
                        modifier = Modifier.Companion.height(24.dp)
                    )

                    Button(
                        onClick = {

                            isLoading = true

                            onLoginClick(
                                username,
                                password
                            )
                        },

                        modifier = Modifier.Companion
                            .fillMaxWidth()
                            .height(55.dp),

                        shape = androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                    ) {

                        if (isLoading) {

                            CircularProgressIndicator(
                                color = Color.Companion.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.Companion.size(24.dp)
                            )

                        } else {

                            Text(
                                text = "LOGIN",
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }
        }
    }
}