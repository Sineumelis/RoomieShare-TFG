package com.example.sinpaga.screens.c_Second

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.CardDefaults.cardElevation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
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

//Esta pantalla es una lista de los grupos a los que el usuario logueado está asociado,
//donde podrá acceder al menú de cada uno
@Composable
fun GroupListScreen(
    auth: FirebaseAuth,
    navigateToHome: () -> Unit = {},
    navigateToGroup: (codigoGrupo: String) -> Unit = {}
) {
    var groups by remember { mutableStateOf(listOf<Map<String, Any>>()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val db = FirebaseFirestore.getInstance()
    val email = auth.currentUser?.email

    //Filtramos para hacer una colección de los grupos que contengan el email del auth actual
    //Y Launched nos ayuda a poner la lista nada más abrir la pantalla
    LaunchedEffect(email) {
        if (email != null) {
            db.collection("groups")
                .whereArrayContains("miembros", email)
                .get()
                .addOnSuccessListener { snapshot ->
                    val list = snapshot.documents.map { doc ->
                        val data = doc.data ?: emptyMap<String, Any>()
                        data + ("code" to doc.id)
                    }
                    //Esto es para hacer que aparezcan ordenados por nombre de grupo y no por su código
                    groups = list.sortedBy { (it["nombre"] as? String ?: "").lowercase() }
                }
                .addOnFailureListener { e ->
                    errorMessage = "Error al cargar grupos: ${e.message}"
                }
        }
        //Una comprobación en el caso extraño de que el usuario esté en esta pantalla sin loguear
        else {
            errorMessage = "Usuario no logueado"
        }
    }

    //Columna que contiene la lista de los grupos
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

        Text(
            text = "Mis Grupos",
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
            elevation = cardElevation(defaultElevation = 6.dp)
        ) {
            //Aquí cargan los grupos y en caso de no haber ninguno al que estés asignado, salta el
            //Mensaje correspondiente. Se cargan como LazyColumn y cuando presionas uno, te dirigirá
            //A la pantalla correspondiente
            when {
                errorMessage != null -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(errorMessage ?: "", color = Color.Red, fontSize = 18.sp)
                }

                groups.isEmpty() -> Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No estás asignado a ningún grupo", fontSize = 18.sp)
                }

                else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(groups.size) { index ->
                        val group = groups[index]
                        val code = group["code"] as String
                        val name = group["nombre"] as? String ?: ""
                        val description = group["descripcion"] as? String ?: ""
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navigateToGroup(code) }
                                .padding(vertical = 16.dp, horizontal = 12.dp)
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 22.sp
                            )
                            Text(
                                text = description,
                                style = MaterialTheme.typography.bodyMedium,
                                fontSize = 16.sp,
                                color = Color.Gray
                            )
                        }

                        if (index < groups.size - 1) {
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
