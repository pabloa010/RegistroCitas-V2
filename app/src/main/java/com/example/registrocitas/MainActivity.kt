package com.example.registrocitas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.registrocitas.ui.theme.RegistroCitasTheme
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase
import kotlinx.coroutines.launch
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview

// Data class for Firestore documents
data class Appointment(val id: String = "", val title: String = "", val date: String = "")

// Main Activity
class MainActivity : ComponentActivity() {
    private val db: FirebaseFirestore = Firebase.firestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RegistroCitasTheme {
                AppointmentScreen(db)
            }
        }
    }
}

// Composable for the main screen
@Composable
fun AppointmentScreen(db: FirebaseFirestore) {
    var appointments by remember { mutableStateOf<List<Appointment>>(emptyList()) }
    var title by remember { mutableStateOf(TextFieldValue("")) }
    var date by remember { mutableStateOf(TextFieldValue("")) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val coroutineScope = rememberCoroutineScope()

    // Fetch appointments from Firestore
    LaunchedEffect(Unit) {
        isLoading = true
        db.collection("appointments")
            .get()
            .addOnSuccessListener { result ->
                appointments = result.documents.mapNotNull { doc ->
                    doc.toObject(Appointment::class.java)?.copy(id = doc.id)
                }
                isLoading = false
            }
            .addOnFailureListener { exception ->
                errorMessage = "Error fetching data: ${exception.message}"
                isLoading = false
            }
    }

    // Elegant UI with a modern color palette
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFFF5F7FA) // Soft off-white background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                text = "Appointment Manager",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A3C6D), // Deep blue
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Input form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Appointment Title") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1A3C6D),
                            unfocusedBorderColor = Color(0xFF8A94A6)
                        )
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it },
                        label = { Text("Date (e.g., 2025-08-08)") },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF1A3C6D),
                            unfocusedBorderColor = Color(0xFF8A94A6)
                        )
                    )
                    Button(
                        onClick = {
                            if (title.text.isNotBlank() && date.text.isNotBlank()) {
                                val appointment = Appointment(title = title.text, date = date.text)
                                coroutineScope.launch {
                                    isLoading = true
                                    db.collection("appointments")
                                        .add(appointment)
                                        .addOnSuccessListener {
                                            title = TextFieldValue("")
                                            date = TextFieldValue("")
                                            isLoading = false
                                        }
                                        .addOnFailureListener { exception ->
                                            errorMessage = "Error adding appointment: ${exception.message}"
                                            isLoading = false
                                        }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1A3C6D),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("Add Appointment", fontSize = 16.sp)
                    }
                }
            }

            // Error message
            errorMessage?.let {
                Text(
                    text = it,
                    color = Color(0xFFD32F2F), // Red for errors
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            // Loading indicator
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    color = Color(0xFF1A3C6D)
                )
            }

            // Appointment list
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(appointments) { appointment ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = appointment.title,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF1A3C6D)
                            )
                            Text(
                                text = "Date: ${appointment.date}",
                                fontSize = 14.sp,
                                color = Color(0xFF8A94A6)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AppointmentScreenPreview() {
    RegistroCitasTheme {
        AppointmentScreen(Firebase.firestore)
    }
}