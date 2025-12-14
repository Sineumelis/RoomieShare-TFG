package com.example.sinpaga.screens.e_Fourth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PagoDetailScreen(
    auth: FirebaseAuth,
    groupCode: String,
    pagoId: String,
    navigateToPago: () -> Unit = {}
) {
    val db = FirebaseFirestore.getInstance()

    var userEmail by remember { mutableStateOf("") }
    var tipoPago by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf(0.0) }
    var description by remember { mutableStateOf("") }
    var afectados by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }

    var imageUrl by remember { mutableStateOf<String?>(null) }

    // Cargar datos del pago
    LaunchedEffect(pagoId) {
        db.collection("groups")
            .document(groupCode)
            .collection("pagos")
            .document(pagoId)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    userEmail = doc.getString("pagador") ?: ""
                    tipoPago = doc.getString("tipoPago") ?: ""
                    quantity = doc.getDouble("cantidadTotal") ?: 0.0
                    description = doc.getString("descripcion") ?: ""
                    afectados = doc.get("afectados") as? Map<String, Double> ?: emptyMap()
                }
            }

        val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance()
            .reference
            .child("pagos/$pagoId.jpg")

        storageRef.downloadUrl.addOnSuccessListener { uri ->
            imageUrl = uri.toString()
        }.addOnFailureListener {
            imageUrl = null
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp, bottom = 40.dp, start = 32.dp, end = 32.dp)
            //Necesario scroll para que la imagen no coma al resto de elementos
            .verticalScroll(rememberScrollState())
    ) {
        IconButton(onClick = navigateToPago) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }

        val afectadosFiltrados = afectados.keys.filter { it != userEmail }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pago de $userEmail",
                fontSize = 28.sp,
                fontWeight = Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Divider(
                color = Color.LightGray,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
            )

            Text(
                text = "$tipoPago",
                fontSize = 20.sp,
                fontWeight = Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            if (tipoPago != "Se le debe al usuario:"){
                Text(
                    text = "Cantidad: ${"%.2f".format(quantity)}€",
                    fontSize = 24.sp,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Left
                )
            }

            Text(
                text = "Miembros a los que concierne:",
                fontSize = 24.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left
            )

            if (tipoPago != "Se le debe al usuario:"){
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    if (afectadosFiltrados.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No hay afectados")
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            afectadosFiltrados.forEach { email ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp, horizontal = 12.dp)
                                ) {
                                    Text(
                                        text = email,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontSize = 22.sp
                                    )
                                }

                                Divider(
                                    color = Color.LightGray,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    if (afectadosFiltrados.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                            Text("No hay afectados")
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            afectadosFiltrados.forEach { email ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 16.dp, horizontal = 12.dp)
                                ) {
                                    Row {
                                        Text(
                                            text = email,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontSize = 22.sp,
                                            modifier = Modifier.weight(3f)
                                        )
                                        Text(
                                            text = "${"%.2f".format(afectados[email] ?: 0.0)} €",
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontSize = 22.sp,
                                            modifier = Modifier.weight(2f)
                                        )
                                    }
                                }

                                Divider(
                                    color = Color.LightGray,
                                    thickness = 1.dp,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            Text(
                text = "Descripción",
                fontSize = 24.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = CutCornerShape(4.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Text(
                    text = if (description.isBlank()) "No hay descripción" else description,
                    modifier = Modifier.padding(16.dp),
                    fontSize = 18.sp
                )
            }

            if (imageUrl != null) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Imagen del pago",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentScale = androidx.compose.ui.layout.ContentScale.FillWidth
                )
            }
        }
    }
}
