package com.example.scannerapp.utils

import android.util.Log
import com.example.scannerapp.model.Loan
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

object GoogleSheetsHelper {

    // NUEVA URL (la que acabas de crear)
    private const val WEB_APP_URL = "https://script.google.com/macros/s/AKfycbzfB8nrqfhgN2Arq7aDHMTYXfP-BtVOCKTPkghEaZNPhaEai5kdANJS5nzU_ox0ATW4/exec"

    suspend fun insertLoan(loan: Loan, returnDate: String? = null): Boolean = withContext(Dispatchers.IO) {
        try {
            val sdfDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val sdfTime = SimpleDateFormat("HH:mm", Locale.getDefault())

            val json = JSONObject().apply {
                put("action", "insert_loan")
                put("bookName", loan.bookName)
                put("loanDate", sdfDate.format(loan.loanDateTime))
                put("loanTime", sdfTime.format(loan.loanDateTime))
                put("userEmail", loan.userEmail)
                put("status", loan.status)
                returnDate?.let { put("returnDate", it) }
            }

            val conn = URL(WEB_APP_URL).openConnection() as HttpURLConnection
            conn.apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 15000
                readTimeout = 15000
            }

            conn.outputStream.use { it.write(json.toString().toByteArray()) }

            val code = conn.responseCode
            val response = if (code in 200..299) conn.inputStream.bufferedReader().use { it.readText() } else "Error $code"
            Log.d("Sheets", "Insert: code $code - $response")
            code in 200..299
        } catch (e: Exception) {
            Log.e("Sheets", "Error insertLoan: ${e.message}", e)
            false
        }
    }

    suspend fun getLoans(): List<Loan> = withContext(Dispatchers.IO) {
        try {
            val conn = URL(WEB_APP_URL).openConnection() as HttpURLConnection
            conn.requestMethod = "GET"

            if (conn.responseCode != 200) {
                Log.e("Sheets", "GET falló: ${conn.responseCode}")
                return@withContext emptyList()
            }

            val response = conn.inputStream.bufferedReader().use { it.readText() }
            Log.d("Sheets", "Respuesta GET completa: $response")

            if (response.isEmpty() || response == "[]") return@withContext emptyList()

            val array = JSONArray(response)
            val list = mutableListOf<Loan>()

            val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            dateFormat.timeZone = TimeZone.getTimeZone("UTC")

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                if (obj.optString("type") == "prestamo") {
                    val returnDateStr = obj.optString("returnDate", "")
                    val returnDate = if (returnDateStr.isNotEmpty()) {
                        try {
                            dateFormat.parse(returnDateStr)
                        } catch (e: Exception) {
                            Log.w("Sheets", "Error parseando fecha '$returnDateStr': ${e.message}")
                            null
                        }
                    } else null

                    list.add(
                        Loan(
                            bookName = obj.optString("bookName", "Desconocido"),
                            loanDateTime = Date(obj.optLong("loanDateTime", System.currentTimeMillis())),
                            userEmail = obj.optString("userEmail", "Anónimo"),
                            returnDate = returnDate,
                            status = obj.optString("status", "Prestado")
                        )
                    )
                }
            }

            Log.d("Sheets", "Préstamos cargados: ${list.size}")
            list.reversed()
        } catch (e: Exception) {
            Log.e("Sheets", "Error getLoans: ${e.message}", e)
            emptyList()
        }
    }
}