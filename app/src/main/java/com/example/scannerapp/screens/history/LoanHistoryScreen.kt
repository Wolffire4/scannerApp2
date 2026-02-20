package com.example.scannerapp.screens.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.scannerapp.model.Loan
import com.example.scannerapp.utils.GoogleSheetsHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoanHistoryScreen(onBack: () -> Unit) {
    var loans by remember { mutableStateOf<List<Loan>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()

    fun cargarHistorial() {
        isLoading = true
        errorMessage = null
        scope.launch {
            try {
                loans = GoogleSheetsHelper.getLoans()
                if (loans.isEmpty()) {
                    errorMessage = "No se encontraron préstamos (verifica la hoja)"
                }
            } catch (e: Exception) {
                errorMessage = "Error al cargar historial: ${e.message}"
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) {
        cargarHistorial()
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Historial de Préstamos") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { cargarHistorial() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when {
                isLoading -> CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                errorMessage != null -> Text(
                    errorMessage!!,
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.error
                )
                loans.isEmpty() -> Text(
                    "No hay préstamos registrados aún",
                    modifier = Modifier.align(Alignment.Center)
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(loans) { loan ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    loan.bookName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Prestado por: ${loan.userEmail}")
                                Text(
                                    "Fecha: ${
                                        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
                                            .format(loan.loanDateTime)
                                    }"
                                )
                                loan.returnDate?.let {
                                    Text(
                                        "Devolver el: ${
                                            SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(it)
                                        }",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text("Estado: ${loan.status}")
                            }
                        }
                    }
                }
            }
        }
    }
}