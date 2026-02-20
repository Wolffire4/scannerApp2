package com.example.scannerapp

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        // Obtenemos el nombre del libro desde el intent
        val bookName = intent.getStringExtra("book_name") ?: "Libro desconocido"

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Creamos canal de notificación (necesario desde Android 8.0)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "recordatorios_devolucion",
                "Recordatorios de Devolución",
                NotificationManager.IMPORTANCE_HIGH
            )
            notificationManager.createNotificationChannel(channel)
        }

        // Construimos la notificación
        val notification = NotificationCompat.Builder(context, "recordatorios_devolucion")
            .setSmallIcon(android.R.drawable.ic_dialog_info) // Icono simple (cámbialo por el tuyo)
            .setContentTitle("¡Recordatorio de devolución!")
            .setContentText("Debes devolver el libro: $bookName hoy")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true) // Se elimina al tocarla
            .build()

        // Mostramos la notificación (ID fijo 1001 para que no se acumulen)
        notificationManager.notify(1001, notification)
    }
}