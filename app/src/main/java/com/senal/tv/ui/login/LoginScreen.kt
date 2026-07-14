package com.senal.tv.ui.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text as M3Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.Button
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.ui.components.ElegantErrorBanner
import com.senal.tv.ui.components.LoadingSpinner
import com.senal.tv.ui.theme.GraphiteBlack
import com.senal.tv.ui.theme.SenalPurple
import com.senal.tv.ui.theme.SenalTurquoise
import com.senal.tv.ui.theme.SenalWhite

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state = viewModel.uiState

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBlack),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 420.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "SEÑAL",
                style = MaterialTheme.typography.displayLarge,
                color = SenalWhite,
            )
            Spacer(Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .width(64.dp)
                    .height(4.dp)
                    .background(SenalTurquoise),
            )
            Spacer(Modifier.height(40.dp))

            OutlinedTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChange,
                label = { M3Text("Usuario") },
                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                singleLine = true,
                colors = senalTextFieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = { M3Text("Contraseña") },
                leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                colors = senalTextFieldColors(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth(),
            )

            Spacer(Modifier.height(28.dp))

            if (state.isLoading) {
                LoadingSpinner()
            } else {
                Button(
                    onClick = { viewModel.login(onLoginSuccess) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = "ENTRAR", modifier = Modifier.padding(vertical = 6.dp))
                }
            }

            AnimatedVisibility(visible = state.errorMessage != null) {
                Column {
                    Spacer(Modifier.height(20.dp))
                    ElegantErrorBanner(message = state.errorMessage.orEmpty(), modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun senalTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = SenalPurple,
    unfocusedBorderColor = Color(0xFF3A3A45),
    focusedTextColor = SenalWhite,
    unfocusedTextColor = SenalWhite,
    cursorColor = SenalTurquoise,
    focusedLabelColor = SenalPurple,
)
