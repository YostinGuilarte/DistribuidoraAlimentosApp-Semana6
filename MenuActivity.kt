package com.yga.conversor

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

/**
 * Pantalla principal del Menú.
 * Se abre tras un login exitoso.
 * Obtiene la ubicación GPS y la almacena en Realtime Database.
 */
class MenuActivity : ComponentActivity() {

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var ubicacionTexto = mutableStateOf("Esperando ubicación...")

    private val solicitarPermisos = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permisos ->
        val concedido = permisos[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permisos[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedido) {
            obtenerUbicacion()
        } else {
            Toast.makeText(this, "Permisos de ubicación denegados", Toast.LENGTH_LONG).show()
            ubicacionTexto.value = "Permisos denegados"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        solicitarPermisos.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PantallaMenu(
                        ubicacion = ubicacionTexto.value,
                        onActualizarClick = { obtenerUbicacion() },
                        onCerrarSesionClick = { cerrarSesion() }
                    )
                }
            }
        }
    }

    /**
     * Obtiene la ubicación actual del dispositivo solicitando una nueva lectura GPS.
     * Si tiene éxito, la guarda en Firebase Realtime Database.
     * Si lastLocation falla, intenta con getCurrentLocation que es más confiable.
     */
    private fun obtenerUbicacion() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ubicacionTexto.value = "Sin permisos para acceder al GPS"
            return
        }

        ubicacionTexto.value = "Obteniendo ubicación..."

        // Intentamos primero con lastLocation (rápido si ya hay datos)
        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    procesarUbicacion(location)
                } else {
                    // Si lastLocation falla, pedimos una ubicación fresca
                    solicitarUbicacionActual()
                }
            }
            .addOnFailureListener {
                solicitarUbicacionActual()
            }
    }

    /**
     * Solicita una ubicación nueva al GPS (más lento pero más confiable).
     */
    private fun solicitarUbicacionActual() {
        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ubicacionTexto.value = "Sin permisos para acceder al GPS"
            return
        }

        val cancellationTokenSource = CancellationTokenSource()

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            cancellationTokenSource.token
        )
            .addOnSuccessListener { location: Location? ->
                if (location != null) {
                    procesarUbicacion(location)
                } else {
                    ubicacionTexto.value = "GPS no disponible. Verifica que el GPS esté activado."
                }
            }
            .addOnFailureListener {
                ubicacionTexto.value = "Error al obtener ubicación: ${it.message}"
            }
    }

    /**
     * Muestra la ubicación en pantalla y la guarda en Firebase.
     */
    private fun procesarUbicacion(location: Location) {
        val texto = "Lat: ${location.latitude}\nLong: ${location.longitude}"
        ubicacionTexto.value = texto
        guardarEnFirebase(location.latitude, location.longitude)
    }

    /**
     * Almacena la latitud y longitud en Firebase Realtime Database.
     */
    private fun guardarEnFirebase(latitud: Double, longitud: Double) {
        val usuario = FirebaseAuth.getInstance().currentUser
        val uid = usuario?.uid ?: "anonimo"

        val database = FirebaseDatabase.getInstance().reference
        val nodoUbicacion = database.child("ubicaciones").child(uid)

        val datos = mapOf(
            "latitud" to latitud,
            "longitud" to longitud,
            "correo" to (usuario?.email ?: "sin correo"),
            "timestamp" to System.currentTimeMillis()
        )

        nodoUbicacion.setValue(datos)
            .addOnSuccessListener {
                Toast.makeText(this, "Ubicación guardada en Firebase", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener {
                Toast.makeText(this, "Error al guardar: ${it.message}", Toast.LENGTH_LONG).show()
            }
    }

    private fun cerrarSesion() {
        FirebaseAuth.getInstance().signOut()
        val intent = android.content.Intent(this, LoginActivity::class.java)
        startActivity(intent)
        finish()
    }
}

@Composable
fun PantallaMenu(
    ubicacion: String,
    onActualizarClick: () -> Unit,
    onCerrarSesionClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Menú Principal",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Distribuidora Alimentos",
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Ubicación GPS:",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = ubicacion,
            fontSize = 16.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onActualizarClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Actualizar Ubicación", fontSize = 16.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onCerrarSesionClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cerrar Sesión", fontSize = 16.sp)
        }
    }
}