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

//Esta pantalla sirve para crear grupos, con un código irrepetible que servirá para unirse a ellos
@Composable
fun CreateScreen(
    auth: FirebaseAuth,
    setCurrentGroupCode: (String) -> Unit = {},
    navigateToHome: () -> Unit = {},
    navigateToGroup: () -> Unit = {}
) {
    var groupName by remember { mutableStateOf("") }
    var groupDescription by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var successMessage by remember { mutableStateOf<String?>(null) }
    var groupCreated by remember { mutableStateOf<String?>(null) }

    val db = FirebaseFirestore.getInstance()

    LaunchedEffect(groupCreated) {
        groupCreated?.let {
            setCurrentGroupCode(it)
            navigateToGroup()
            groupCreated = null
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
                    .padding(5.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                //Columna con los campos a rellenar, dentro de una Card por comodidad de ajuste
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Text(text = "Crear Grupo", fontSize = 22.sp)

                    TextField(
                        value = groupName,
                        onValueChange = {
                            if (it.length <= 20) {
                                groupName = it
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Nombre del Grupo") },
                        singleLine = true
                    )

                    TextField(
                        value = groupDescription,
                        onValueChange = { new ->
                            val lines = new.split("\n") //Para limitar los saltos de linea
                            if (lines.size <= 3 && new.length <= 200) {
                                groupDescription = new
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("Descripción del Grupo") },
                        maxLines = 3
                    )

                    //Esto es sobretodo visual para saber cuántos caracteres más puedes poner en la descripción
                    Text(
                        text = "${groupDescription.length}/200",
                        fontSize = 12.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    //Botón que, tras verificar que el nombre y descripción estén completos y correctos,
                    //Creará en la base de datos un grupo con un código único, añadiendo como miembro
                    //El email del usuario que lo creó.
                    //Hay una comprobación de estar loggeado en caso de que se pueda acceder de alguna
                    //Manera por error hasta aquí sin tener la sesión iniciada
                    Button(
                        onClick = {
                            if (groupName.isBlank() || groupDescription.isBlank()) {
                                errorMessage = "Debes completar todos los campos"
                                return@Button
                            }

                            val email = auth.currentUser?.email
                            if (email == null) {
                                errorMessage = "Debes iniciar sesión para crear un grupo"
                                return@Button
                            }

                            errorMessage = null
                            successMessage = null

                            val codeRandom = generateRandomCode()

                            //Mapa con los datos de los grupos en Firebase
                            val groupData = hashMapOf(
                                "nombre" to groupName,
                                "descripcion" to groupDescription,
                                "creadorUid" to email,
                                "miembros" to listOf(email)
                            )

                            //Creación de colección en "groups" junto a su código único
                            db.collection("groups")
                                .document(codeRandom)
                                .set(groupData)
                                .addOnSuccessListener {
                                    successMessage = "Grupo creado con éxito: $codeRandom"
                                    groupCreated = codeRandom
                                }
                                //En caso de error dirá el motivo (solo se me ocurre que todos los
                                //Códigos únicos hayan sido creados y falle, lo cual es complicado porque
                                //Son 36^10 posibilidades distintas, así que seguramente antes fallase
                                //Porque se ha ocupado por completo el espacio en la base de datos)
                                .addOnFailureListener { e ->
                                    errorMessage = "Error al crear grupo: ${e.message}"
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
                            text = "Crear",
                            color = Color.White,
                            fontSize = 20.sp
                        )
                    }
                    //Mensaje que aparecerá indicando el error en caso de ello o el éxito de la
                    //creación en caso contrario
                    errorMessage?.let { Text(text = it, color = Color.Red, fontSize = 16.sp) }
                    successMessage?.let { Text(text = it, color = Color.Green, fontSize = 16.sp) }
                }
            }
        }
    }
}

// Generación de código aleatorio de 10 caracteres
fun generateRandomCode(): String {
    val char = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    return (1..10).map { char.random() }.joinToString("")
}