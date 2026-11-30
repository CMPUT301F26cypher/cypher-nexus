package com.example.campsitereservationsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.graphics.Color

/**
 * LoginScreen.kt
 *
 *     Existing users can log in with email and password,
 *     or by clicking "log in with this device" button
 *
 *     To log in with device ID, the user must already have an account.
 *     Device ID is stored in firebase
 *
 *     @param error: Error message to display.
 *     @param onLogin: Callback to log in.
 *     @param onDeviceLogin: Callback to log in with device ID.
 *     @param onCreateAccount: Callback to create an account.
 */

@Composable
fun LoginScreen(
    error: String?,
    onLogin: (email: String, password: String) -> Unit,
    onDeviceLogin: () -> Unit,
    onCreateAccount: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    val buttonColors = ButtonDefaults.buttonColors(
        containerColor = Color(0xFF819F5C),
        contentColor = Color.Black
    )

    val textButtonColors = ButtonDefaults.textButtonColors(
        contentColor = Color.Black
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Login")
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Password") }, singleLine = true,
            visualTransformation =
                if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                TextButton(
                    onClick = { showPassword = !showPassword },
                    colors = textButtonColors
                ) {
                    Text(if (showPassword) "Hide" else "Show")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        if (error != null) {
            Spacer(Modifier.height(8.dp))
            // Auto completed code by android studio's built in gemini
            Text(error, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onLogin(email.trim(), password) },
            enabled = email.isNotBlank() && password.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
            colors = buttonColors
        ) {
            Text("Login")
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onDeviceLogin,
            modifier = Modifier.fillMaxWidth(),
            colors = buttonColors
        ) {
            Text("Login with Device ID")
        }
        TextButton(
            onClick = onCreateAccount,
            colors = textButtonColors
        ) {
            Text("Create Account")
        }
    }
}

