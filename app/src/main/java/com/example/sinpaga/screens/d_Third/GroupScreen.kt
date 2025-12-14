package com.example.sinpaga.screens.d_Third

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.foundation.clickable

@Composable
fun GroupScreen(
    auth: FirebaseAuth,
    groupCode: String,
    navigateToGroupList:() -> Unit = {},
    navigateToMember:() -> Unit = {},
    navigateToAddPago:() -> Unit = {},
    navigateToPago:() -> Unit = {},
    navigateToHome:() -> Unit = {}
){
    var groupName by remember { mutableStateOf("Nombre del Grupo") }
    var code by remember { mutableStateOf(groupCode) }
    var description by remember { mutableStateOf("") }
    val db = FirebaseFirestore.getInstance()
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(groupCode) {
        db.collection("groups")
            .document(groupCode)
            .get()
            .addOnSuccessListener { doc ->
                if (doc.exists()) {
                    groupName = doc.getString("nombre") ?: "Nombre del Grupo"
                    code = doc.id
                    description = doc.getString("descripcion") ?: ""
                }
            }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp)
            .padding(horizontal = 32.dp)
    ) {
        IconButton(
            onClick = navigateToGroupList
        ) {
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
            verticalArrangement = Arrangement.spacedBy(15.dp, Alignment.CenterVertically)
        ){
            Text(
                text = groupName,
                fontSize = 32.sp,
                fontWeight = Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Text(
                text = description,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            Divider(
                color = Color.LightGray,
                thickness = 1.dp,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            val clipboard = LocalClipboardManager.current
            Text(
                text = code,
                fontSize = 24.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        clipboard.setText(AnnotatedString(code))
                    },
                textAlign = TextAlign.Center
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(40.dp, Alignment.CenterVertically)
            ){
                Button(
                    onClick = navigateToMember,
                    modifier = Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(30.dp))
                ) {
                    Text("Ver Miembros del Grupo", color = Color.White, fontSize = 20.sp)
                }
                Button(
                    onClick = navigateToAddPago,
                    modifier = Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(30.dp))
                ) {
                    Text("Añadir Pago", color = Color.White, fontSize = 20.sp)
                }
                Button(
                    onClick = navigateToPago,
                    modifier = Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(30.dp))
                ) {
                    Text("Ver Pagos", color = Color.White, fontSize = 20.sp)
                }
                Button(
                    onClick = {
                        val groupRef = db.collection("groups").document(groupCode)
                        val currentUserEmail = auth.currentUser?.email

                        if (currentUserEmail != null) {
                            groupRef.get().addOnSuccessListener { doc ->
                                if (doc.exists()) {
                                    val saldos = doc.get("saldos") as? Map<String, Double> ?: emptyMap()
                                    val saldoUsuario = saldos[currentUserEmail] ?: 0.0

                                    if (saldoUsuario == 0.0) {
                                        groupRef.update("miembros", com.google.firebase.firestore.FieldValue.arrayRemove(currentUserEmail))
                                            .addOnSuccessListener {
                                                groupRef.get().addOnSuccessListener { docAfter ->
                                                    val miembros = docAfter.get("miembros") as? List<String> ?: emptyList()
                                                    if (miembros.isEmpty()) {
                                                        groupRef.delete()
                                                    }
                                                    navigateToHome()
                                                }
                                            }
                                    } else {
                                        errorMessage = "Salda tus deudas primero."
                                    }
                                }
                            }.addOnFailureListener { e ->
                                errorMessage = "Error al comprobar saldo: ${e.message}"
                            }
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
                    Text("Salir del Grupo", color = Color.White, fontSize = 20.sp)
                }
                errorMessage?.let {
                    Text(
                        text = it,
                        color = Color.Red,
                        fontSize = 16.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
