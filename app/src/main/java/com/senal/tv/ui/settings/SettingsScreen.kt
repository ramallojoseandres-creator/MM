package com.senal.tv.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.tv.material3.Button
import androidx.tv.material3.Icon
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import com.senal.tv.BuildConfig
import com.senal.tv.ui.theme.GraphiteBlack

@Composable
fun SettingsScreen(
    onLogout: () -> Unit,
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GraphiteBlack)
            .padding(32.dp),
    ) {
        Text(text = "AJUSTES", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(24.dp))

        Button(
            onClick = {
                viewModel.logout()
                onLogout()
            },
        ) {
            Icon(imageVector = Icons.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("CERRAR SESIÓN")
        }

        Spacer(Modifier.height(32.dp))
        Text(text = "SEÑAL · v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.bodyMedium)
    }
}
