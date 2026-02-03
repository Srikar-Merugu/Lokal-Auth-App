package com.lokal.authapp.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun OtpScreen(
    email: String,
    onVerifyClick: (String) -> Unit,
    onResendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var otp by rememberSaveable { mutableStateOf("") }

    // Constants
    val otpLength = 6

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Enter OTP",
            style = MaterialTheme.typography.headlineMedium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Sent to $email",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = otp,
            onValueChange = { 
                if (it.length <= otpLength && it.all { char -> char.isDigit() }) {
                    otp = it 
                }
            },
            label = { Text("6-Digit OTP") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.NumberPassword,
                imeAction = ImeAction.Done
            ),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onVerifyClick(otp) },
            enabled = otp.length == otpLength,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Verify OTP")
        }
        
        Spacer(modifier = Modifier.height(16.dp))

        TextButton(
            onClick = onResendClick
        ) {
            Text("Resend OTP")
        }
    }
}
