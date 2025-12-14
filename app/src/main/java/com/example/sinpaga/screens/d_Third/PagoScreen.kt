package com.example.sinpaga.screens.d_Third

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun PagoScreen(
    auth: FirebaseAuth,
    groupCode: String,
    navigateToGroup: () -> Unit = {},
    navigateToPagoDetail: (String) -> Unit // ahora recibirá el id del pago
) {
    val db = FirebaseFirestore.getInstance()
    val emailUser = auth.currentUser?.email ?: ""

    var saldoUsuario by remember { mutableStateOf(0.0) }
    var pagos by remember { mutableStateOf(listOf<Map<String, Any>>()) }

    LaunchedEffect(groupCode) {
        db.collection("groups")
            .document(groupCode)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null && snapshot.exists()) {

                    val saldos = snapshot.get("saldos") as? Map<String, Double> ?: emptyMap()
                    saldoUsuario = saldos[emailUser] ?: 0.0

                    snapshot.reference
                        .collection("pagos")
                        .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
                        .addSnapshotListener { pagosSnap, _ ->
                            if (pagosSnap != null) {
                                pagos = pagosSnap.documents.map { it.data!!.plus("id" to it.id) }
                            }
                        }
                }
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

        //Indicador de tu saldo actual (el resto de saldos se ven en la lista de miembros)
        val saldoColor = if (saldoUsuario >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)

        Text(
            text = "${"%.2f".format(saldoUsuario)}€",
            fontSize = 50.sp,
            fontWeight = Bold,
            modifier = Modifier.fillMaxWidth(),
            color = saldoColor,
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
            if (pagos.isEmpty()) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "No hay pagos registrados aún",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        fontSize = 20.sp
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {

                    items(pagos.size) { index ->
                        val pago = pagos[index]
                        val id = pago["id"] as String
                        val pagador = pago["pagador"] as String
                        val cantidad = pago["cantidadTotal"] as Double

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { navigateToPagoDetail(id) }
                                .padding(vertical = 16.dp, horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Pago de $pagador",
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 22.sp,
                                modifier = Modifier
                                    .weight(3f)
                            )
                            if (cantidad > 0){
                                Text(
                                    text = "%.2f€".format(cantidad), //formateado a 2 decimales
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = 22.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .weight(2f)
                                )
                            }
                            //Esto era antes de que configurase bien el pago "Personalizado"
                            //Se puede ver en AddPago el 0.0 comentado
                            /*else{
                                Text(
                                    text = "Pers.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontSize = 22.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .weight(2f)
                                )
                            }*/
                        }

                        if (index < pagos.size - 1) {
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
