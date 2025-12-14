package com.example.sinpaga.screens.d_Third

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

data class Member(
    val uid: String = "",
    val email: String = "",
    val dinero: Double = 0.0
)

@Composable
fun MemberListScreen(
    auth: FirebaseAuth,
    groupCode: String,
    navigateToGroup: () -> Unit = {}
) {
    var members by remember { mutableStateOf(listOf<String>()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val db = FirebaseFirestore.getInstance()
    val uid = auth.currentUser?.uid

    var saldos by remember { mutableStateOf<Map<String, Double>>(emptyMap()) }

    // Cargar miembros y saldos del grupo
    LaunchedEffect(groupCode) {
        if (uid == null) {
            errorMessage = "Debes iniciar sesión"
            return@LaunchedEffect
        }

        db.collection("groups")
            .document(groupCode)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    val memberList = doc.get("miembros") as? List<String> ?: emptyList()
                    members = memberList

                    val saldosMap = doc.get("saldos") as? Map<String, Double> ?: emptyMap()
                    saldos = saldosMap
                } else {
                    errorMessage = "El grupo no existe"
                }
            }
            .addOnFailureListener { e ->
                errorMessage = "Error al obtener miembros: ${e.message}"
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color.White, Color.LightGray),
                    startY = 0f,
                    endY = 700f
                )
            )
            .padding(top = 40.dp)
            .padding(horizontal = 32.dp)
    ) {
        IconButton(onClick = navigateToGroup) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }

        Text(
            text = "Lista de Miembros",
            fontSize = 38.sp,
            fontWeight = Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 5.dp)
                .padding(top = 26.dp)
                .padding(bottom = 50.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            when {
                errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(errorMessage ?: "", color = Color.Red, fontSize = 18.sp)
                    }
                }

                members.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No hay miembros en este grupo", fontSize = 18.sp)
                    }
                }

                else -> {
                    LazyColumn(modifier = Modifier.fillMaxSize()) {
                        items(members.size) { index ->
                            val member = members[index]
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp, horizontal = 12.dp)
                            ) {
                                //Pequeño añadido basado en la visual de otras apps para indicar el usuario activo
                                if (member == auth.currentUser?.email){
                                    Text(
                                        text = "$member (yo)",
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontSize = 22.sp,
                                        fontWeight = Bold
                                    )
                                } else {
                                    Text(
                                        text = member,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontSize = 22.sp
                                    )
                                }

                                val saldo = saldos[member] ?: 0.0
                                val color = if (saldo >= 0) Color.Green else Color.Red

                                Text(
                                    text = "Dinero: ${"%.2f".format(saldo)} €",
                                    fontSize = 16.sp,
                                    color = color,
                                    fontWeight = Bold
                                )

                            }

                            if (index < members.size - 1) {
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
        }
    }
}
