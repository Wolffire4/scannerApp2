package com.example.scannerapp.screens.scan

import android.Manifest
import android.app.AlarmManager
import android.app.DatePickerDialog
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.firebase.auth.FirebaseAuth
import com.example.scannerapp.model.Loan
import com.example.scannerapp.utils.GoogleSheetsHelper
import com.example.scannerapp.ReminderReceiver
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.Executors

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    onBack: () -> Unit = {},
    onComplete: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    val cameraPermissionState = rememberPermissionState(Manifest.permission.CAMERA)

    var detectedBook by remember { mutableStateOf<String?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val auth = FirebaseAuth.getInstance()
    val userEmail = auth.currentUser?.email ?: "Anónimo"

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Escanear QR del Libro") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        // Icono de flecha atrás
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.Center
        ) {
            if (cameraPermissionState.status.isGranted) {
                CameraPreviewWithQR(
                    onQrDetected = { qrText ->
                        if (qrText != null && !isProcessing && !isSaving) {
                            isProcessing = true
                            detectedBook = qrText
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )

                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        "Apunta la cámara al código QR del libro",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    if (isProcessing || isSaving) CircularProgressIndicator(color = Color.White)
                }
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Se necesita permiso de cámara para escanear")
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = { cameraPermissionState.launchPermissionRequest() }) {
                        Text("Dar permiso")
                    }
                }
            }

            detectedBook?.let { bookName ->
                AlertDialog(
                    onDismissRequest = {
                        detectedBook = null
                        isProcessing = false
                    },
                    title = { Text("Libro Detectado") },
                    text = {
                        Column {
                            Text("Título: $bookName")
                            Text("Usuario: $userEmail")
                            Text("¿Registrar préstamo?")
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    isSaving = true
                                    val loan = Loan(
                                        bookName = bookName,
                                        userEmail = userEmail
                                    )

                                    val initialSuccess = GoogleSheetsHelper.insertLoan(loan)

                                    if (initialSuccess) {
                                        // Mostrar DatePicker
                                        showDatePicker(context) { calendar ->
                                            // Dentro del callback, lanzar coroutine para llamar suspend
                                            coroutineScope.launch {
                                                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                                                val returnDateStr = sdf.format(calendar.time)

                                                val finalSuccess = GoogleSheetsHelper.insertLoan(loan, returnDateStr)

                                                if (finalSuccess) {
                                                    setReminder(context, calendar, bookName)
                                                    detectedBook = null
                                                    isProcessing = false
                                                    isSaving = false
                                                    onComplete()
                                                    Toast.makeText(context, "Préstamo registrado con fecha de entrega", Toast.LENGTH_SHORT).show()
                                                } else {
                                                    errorMessage = "Error al guardar fecha de entrega"
                                                    isSaving = false
                                                }
                                            }
                                        }
                                    } else {
                                        errorMessage = "No se pudo registrar el préstamo"
                                        detectedBook = null
                                        isProcessing = false
                                        isSaving = false
                                    }
                                }
                            },
                            enabled = !isSaving
                        ) {
                            if (isSaving) CircularProgressIndicator(modifier = Modifier.size(20.dp))
                            else Text("Confirmar")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            detectedBook = null
                            isProcessing = false
                        }) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            errorMessage?.let { msg ->
                AlertDialog(
                    onDismissRequest = { errorMessage = null },
                    title = { Text("Error") },
                    text = { Text(msg) },
                    confirmButton = {
                        TextButton(onClick = { errorMessage = null }) { Text("OK") }
                    }
                )
            }
        }
    }
}

// CameraPreviewWithQR (sin cambios)
@Composable
fun CameraPreviewWithQR(
    onQrDetected: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysis ->
                        analysis.setAnalyzer(Executors.newSingleThreadExecutor()) { imageProxy ->
                            val mediaImage = imageProxy.image
                            if (mediaImage != null) {
                                val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
                                BarcodeScanning.getClient().process(inputImage)
                                    .addOnSuccessListener { barcodes ->
                                        barcodes.firstOrNull()?.rawValue?.let { qr ->
                                            onQrDetected(qr)
                                        }
                                    }
                                    .addOnCompleteListener { imageProxy.close() }
                            } else {
                                imageProxy.close()
                            }
                        }
                    }

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        CameraSelector.DEFAULT_BACK_CAMERA,
                        preview,
                        imageAnalysis
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(ctx))

            previewView
        },
        modifier = modifier
    )
}

// showDatePicker (sin cambios)
private fun showDatePicker(context: Context, onSelected: (Calendar) -> Unit) {
    val calendar = Calendar.getInstance()
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val selected = Calendar.getInstance().apply {
                set(year, month, dayOfMonth, 20, 0, 0)
            }
            onSelected(selected)
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    ).apply {
        datePicker.minDate = System.currentTimeMillis()
    }.show()
}

// setReminder (sin cambios)
private fun setReminder(context: Context, calendar: Calendar, bookName: String) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    val intent = Intent(context, ReminderReceiver::class.java).apply {
        putExtra("book_name", bookName)
    }

    val pendingIntent = PendingIntent.getBroadcast(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
        Toast.makeText(context, "Permite alarmas exactas en Ajustes", Toast.LENGTH_LONG).show()
        return
    }

    alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.timeInMillis, pendingIntent)
    Toast.makeText(context, "Recordatorio programado", Toast.LENGTH_SHORT).show()
}