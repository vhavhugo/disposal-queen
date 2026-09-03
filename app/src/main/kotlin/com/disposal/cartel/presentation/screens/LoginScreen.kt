package com.disposal.cartel.presentation.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.disposal.cartel.R
import com.disposal.cartel.data.auth.AuthState
import com.disposal.cartel.presentation.theme.DQTeal
import com.disposal.cartel.presentation.viewmodel.LoginViewModel

private const val LOGO_SIZE = 240
private const val LOGO_BAR_HEIGHT = 220
private const val SPACING_4 = 4
private const val SPACING_8 = 8
private const val SPACING_12 = 12
private const val SPACING_16 = 16
private const val SPACING_24 = 24
private const val SPACING_48 = 48
private const val BUTTON_HEIGHT = 56
private const val PROGRESS_SIZE = 24
private const val LETTER_SPACING_1 = 1
private const val LETTER_SPACING_2 = 2

@Composable
fun loginScreen(
    viewModel: LoginViewModel = hiltViewModel(),
    onLoginSuccess: () -> Unit = {},
) {
    val authState by viewModel.authState.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                // .background(MaterialTheme.colorScheme.background)
                .padding(SPACING_12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        loginLogo()

        loginForm(
            isLoading = isLoading,
            onLogin = { email, password -> viewModel.login(email, password) },
        )

        if (authState is AuthState.Error) {
            errorMessage((authState as AuthState.Error).message)
        }

        LaunchedEffect(authState) {
            if (authState is AuthState.Authenticated) {
                onLoginSuccess()
            }
        }
    }
}

@Composable
private fun loginLogo() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = "DQ Logo",
                modifier = Modifier.size(LOGO_SIZE.dp),
            )
            Spacer(modifier = Modifier.width(SPACING_4.dp))
            Box(
                modifier =
                    Modifier
                        .width(SPACING_4.dp)
                        .height(LOGO_BAR_HEIGHT.dp),
                // .background(DQTeal),
            )
        }

//        Row(modifier = Modifier.padding(top = SPACING_8.dp, bottom = SPACING_48.dp)) {
//            Text(
//                "DISPOSAL",
//                style =
//                    MaterialTheme.typography.titleLarge.copy(
//                        fontWeight = FontWeight.ExtraBold,
//                        letterSpacing = LETTER_SPACING_2.sp,
//                        color = MaterialTheme.colorScheme.onBackground,
//                    ),
//            )
//            Spacer(modifier = Modifier.width(SPACING_4.dp))
//            Text(
//                "QUEEN",
//                style =
//                    MaterialTheme.typography.titleLarge.copy(
//                        fontWeight = FontWeight.ExtraBold,
//                        letterSpacing = LETTER_SPACING_2.sp,
//                        color = DQTeal,
//                    ),
//            )
//        }
    }
}

@Composable
private fun loginForm(
    isLoading: Boolean,
    onLogin: (String, String) -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SPACING_12.dp),
        tonalElevation = 2.dp,
        color = MaterialTheme.colorScheme.surface,
    ) {
        Column(modifier = Modifier.padding(SPACING_12.dp)) {
            loginHeader()

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SPACING_12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                singleLine = true,
            )

            Spacer(modifier = Modifier.height(SPACING_16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Senha") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SPACING_12.dp),
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
            )

            Spacer(modifier = Modifier.height(SPACING_24.dp))

            loginButton(
                isLoading = isLoading,
                onClick = { onLogin(email, password) },
                enabled = email.isNotEmpty() && password.isNotEmpty(),
            )
        }
    }
}

@Composable
private fun loginHeader() {
    Text(
        "Bem-vindo de volta",
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
        modifier = Modifier.padding(bottom = SPACING_8.dp),
    )
    Text(
        "Faça login para continuar",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
        modifier = Modifier.padding(bottom = SPACING_24.dp),
    )
}

@Composable
private fun loginButton(
    isLoading: Boolean,
    onClick: () -> Unit,
    enabled: Boolean,
) {
    Button(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .height(BUTTON_HEIGHT.dp),
        shape = RoundedCornerShape(SPACING_12.dp),
        colors =
            ButtonDefaults.buttonColors(
                containerColor = DQTeal,
                contentColor = Color.White,
            ),
        enabled = !isLoading && enabled,
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(PROGRESS_SIZE.dp),
                color = Color.White,
                strokeWidth = 3.dp,
            )
        } else {
            Text("Vamos lá", fontWeight = FontWeight.Bold, letterSpacing = LETTER_SPACING_1.sp)
        }
    }
}

@Composable
private fun errorMessage(message: String) {
    Text(
        text = message,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier.padding(top = SPACING_16.dp),
        style = MaterialTheme.typography.bodyMedium,
    )
}
