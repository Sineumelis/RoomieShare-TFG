package com.example.sinpaga.screens.c_Second

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

//Desde esta pantalla podremos unirnos a grupos mediante su código único
@Composable
fun JoinScreen(
    auth: FirebaseAuth,
    setCurrentGroupCode: (String) -> Unit = {},
    navigateToHome: () -> Unit = {},
    navigateToGroup: () -> Unit = {}
) {
    var code by remember { mutableStateOf("") }
    var groupJoined by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }

    val db = FirebaseFirestore.getInstance()
    val user = auth.currentUser
    val email = user?.email

    LaunchedEffect(groupJoined) {
        groupJoined?.let {
            setCurrentGroupCode(it)
            navigateToGroup()
            groupJoined = null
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
        IconButton(onClick = navigateToHome) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp)
                    .padding(top = 26.dp)
                    .padding(bottom = 50.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(text = "Unirme a un Grupo")

                    Divider(
                        color = Color.LightGray,
                        thickness = 1.dp,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    TextField(
                        value = code,
                        onValueChange = { code = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Código") },
                        singleLine = true
                    )

                    //El botón, tras comprobar que haya código y que exista en la base de datos,
                    //Añadirá el email del usuario en el grupo, dándole acceso a este desde la lista
                    //De grupos y llevándole hasta la pantalla del grupo en cuestión por primera vez
                    Button(
                        onClick = {
                            if (code.isBlank()) {
                                errorMessage = "Debes introducir un código"
                                return@Button
                            }
                            if (email == null) {
                                errorMessage = "Debes iniciar sesión para unirte a un grupo"
                                return@Button
                            }

                            errorMessage = null
                            successMessage = null

                            val docRef = db.collection("groups").document(code)
                            docRef.get()
                                .addOnSuccessListener { snapshot ->
                                    if (!snapshot.exists()) {
                                        errorMessage = "Grupo no encontrado"
                                        return@addOnSuccessListener
                                    }

                                    val members = (snapshot.get("miembros") as? List<String>)?.toMutableList() ?: mutableListOf()

                                    if (members.contains(email)) {
                                        successMessage = "Ya estás en este grupo"
                                        groupJoined = code
                                        return@addOnSuccessListener
                                    }

                                    members.add(email)
                                    docRef.update("miembros", members)
                                        .addOnSuccessListener {
                                            successMessage = "Te has unido al grupo"
                                            groupJoined = code
                                        }
                                        .addOnFailureListener { e ->
                                            errorMessage = "Error al unirte: ${e.message}"
                                        }
                                }
                                .addOnFailureListener { e ->
                                    errorMessage = "Error al buscar grupo: ${e.message}"
                                }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(70.dp)
                            .clip(RoundedCornerShape(30.dp))
                    ) {
                        Text(
                            "Unirme",
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    }

                    errorMessage?.let {
                        Text(text = it, color = Color.Red, fontSize = 16.sp)
                    }
                    successMessage?.let {
                        Text(text = it, color = Color.Green, fontSize = 16.sp)
                    }
                }
            }
        }
    }
}
