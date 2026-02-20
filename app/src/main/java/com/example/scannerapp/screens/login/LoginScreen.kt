package com.example.scannerapp.screens.login

import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

private const val TAG = "LOGIN_SCANNERAPP"

@Composable
fun LoginScreen(onLoginSuccess: (email: String) -> Unit) {
    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()

    Log.d(TAG, "Iniciando construcción de LoginScreen")

    val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
        .requestIdToken("986196595897-93tdkf5cue3i9i0ml490j70q9f60v3cc.apps.googleusercontent.com") // ← TU CLIENT ID REAL
        .requestEmail()
        .build()

    val googleSignInClient = GoogleSignIn.getClient(context, gso)

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d(TAG, "Resultado recibido del launcher. Código: ${result.resultCode}")

        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            Log.d(TAG, "Cuenta obtenida correctamente")
            Log.d(TAG, "Email: ${account?.email}")
            Log.d(TAG, "DisplayName: ${account?.displayName}")
            Log.d(TAG, "IdToken existe: ${account?.idToken != null}")
            Log.d(TAG, "IdToken length: ${account?.idToken?.length ?: 0}")

            if (account?.idToken != null) {
                val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                auth.signInWithCredential(credential)
                    .addOnCompleteListener { firebaseTask ->
                        if (firebaseTask.isSuccessful) {
                            val user = auth.currentUser
                            Log.d(TAG, "LOGIN EXITOSO con Firebase! Email: ${user?.email}")
                            onLoginSuccess(user?.email.orEmpty())
                        } else {
                            Log.e(TAG, "FALLO Firebase: ${firebaseTask.exception?.message}")
                            firebaseTask.exception?.printStackTrace()
                        }
                    }
            } else {
                Log.e(TAG, "idToken es NULL → esto causa el error 10")
            }
        } catch (e: ApiException) {
            Log.e(TAG, "EXCEPCIÓN Google SignIn → Código: ${e.statusCode}")
            Log.e(TAG, "Mensaje: ${e.message}")
            e.printStackTrace()
            when (e.statusCode) {
                10 -> Log.e(TAG, "ERROR 10 = DEVELOPER_ERROR → SHA-1 / paquete / credencial mal configurada")
                12500 -> Log.e(TAG, "ERROR 12500 = CANCELADO por el usuario")
                7 -> Log.e(TAG, "ERROR 7 = NETWORK_ERROR")
                else -> Log.e(TAG, "Otro error desconocido: ${e.statusCode}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Excepción inesperada: ${e.message}")
            e.printStackTrace()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Sistema de Préstamo de Libros",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(100.dp))

        Button(
            onClick = {
                Log.d(TAG, "Botón pulsado → lanzando Google SignIn")
                googleSignInClient.signOut().addOnCompleteListener {
                    Log.d(TAG, "signOut() completado → lanzando intent")
                    launcher.launch(googleSignInClient.signInIntent)
                }
            },
            modifier = Modifier.fillMaxWidth(0.85f).height(60.dp)
        ) {
            Text("Iniciar sesión con Google", fontSize = 19.sp)
        }

        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = "Solo cuentas autorizadas",
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
        )
    }
}