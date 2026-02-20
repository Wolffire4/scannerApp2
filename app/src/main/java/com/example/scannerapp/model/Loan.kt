package com.example.scannerapp.model

import java.util.Date

/**
 * Representa un préstamo de libro en el sistema
 */
data class Loan(
    val bookName: String = "Desconocido",      // Nombre extraído del QR
    val loanDateTime: Date = Date(),           // Fecha y hora cuando se prestó
    val userEmail: String = "",                // Quién lo prestó (del login)
    val returnDate: Date? = null,              // Fecha límite de devolución (opcional en Sheets)
    val status: String = "Prestado"            // "Prestado", "Devuelto", "Vencido"
)