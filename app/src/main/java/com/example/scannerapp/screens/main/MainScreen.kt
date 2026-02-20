package com.example.scannerapp.screens.main

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun MainScreen(
    onNavigateToScan: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Bienvenido a la Biblioteca", style = MaterialTheme.typography.headlineLarge)

        Spacer(modifier = Modifier.height(80.dp))

        Button(
            onClick = onNavigateToScan,
            modifier = Modifier.fillMaxWidth().height(70.dp)
        ) {
            Text("Registrar Préstamo (Escanear QR)")
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onNavigateToHistory,
            modifier = Modifier.fillMaxWidth().height(60.dp)
        ) {
            Text("Ver Historial de Préstamos")
        }
    }
}