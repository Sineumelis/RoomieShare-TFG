package com.example.sinpaga.screens.d_Third

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

//En esta pantalla podemos añadir pagos que se asociarán dentro del grupo a los miembros que correspondan
//Actualizando el valor de saldo en cada miembro afectado
@Composable
fun AddPagoScreen(
    auth: FirebaseAuth,
    groupCode: String,
    navigateToGroup: () -> Unit = {}
) {
    var expandedMembers by remember { mutableStateOf(false) }
    var allMembers by remember { mutableStateOf(listOf<Member>()) } //Emails de Firestore
    val selectedMembers = remember { mutableStateListOf<Member>() }

    var expandedPayment by remember { mutableStateOf(false) } //Elegir el métod de pago
    var selectedOption by remember { mutableStateOf("Elige Opción de Pago") }

    var quantity by remember { mutableStateOf("") }
    var personalizedQuantity = remember { mutableStateMapOf<String, String>() }
    var description by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val db = FirebaseFirestore.getInstance()
    val email = auth.currentUser?.email

    var imageUri by remember { mutableStateOf<android.net.Uri?>(null) }
    val imagePicker = rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri ->
        imageUri = uri
    }

    //Carga de los emails de los miembros
    LaunchedEffect(groupCode) {
        if (email != null) {
        db.collection("groups")
            .document(groupCode)
            .get()
            .addOnSuccessListener { doc ->
                if (!doc.exists()) {
                    errorMessage = "El grupo no existe"
                    return@addOnSuccessListener
                }

                val memberEmail = doc.get("miembros") as? List<String> ?: emptyList()

                val currentUserEmail = auth.currentUser?.email //Para que no salga el tuyo
                allMembers = memberEmail
                    .filter { it != currentUserEmail }
                    .map { Member(email = it, dinero = 10.0) }
            }
            .addOnFailureListener { e ->
                errorMessage = "Error al obtener miembros: ${e.message}"
            }
            //Comprobación en caso de que el usuario no esté logueado
        } else {
            errorMessage = "Usuario no logueado"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color.White, Color.LightGray), 0f, 700f))
            .padding(top = 40.dp, start = 32.dp, end = 32.dp)
    ) {

        IconButton(onClick = navigateToGroup) {
            Icon(Icons.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(30.dp))
        }

        Text(
            text = "Añadir Pago",
            fontSize = 32.sp,
            fontWeight = Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = androidx.compose.ui.text.style.TextAlign.Center
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 26.dp, bottom = 50.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                /*Text(
                    text = "Destinatarios",
                    fontSize = 26.sp,
                    fontWeight = Bold,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )*/
                //Si no envuelvo estos dropdown en particular en una box
                //El texto de ambas se va a una parte aleatoria de la pantalla
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandedPayment = !expandedPayment },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(text = selectedOption)
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }

                    DropdownMenu(
                        expanded = expandedPayment,
                        onDismissRequest = { expandedPayment = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val options = listOf(
                            "Pagar cantidad a:",
                            "Deben pagarme esta cantidad:",
                            "Debo pagar esta cantidad a:",
                            "A partes iguales",
                            "Personalizado"
                        )
                        options.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    selectedOption = option
                                    expandedPayment = false
                                }
                            )
                        }
                    }
                }
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        //onClick = { expanded = !expanded },
                        onClick = { if (allMembers.isNotEmpty()) expandedMembers = !expandedMembers },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (allMembers.isEmpty()) "Sin opciones disponibles"
                            else "Elige destinatarios"
                        )
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }

                    DropdownMenu(
                        expanded = expandedMembers,
                        onDismissRequest = { expandedMembers = false },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        allMembers.forEach { member ->
                            DropdownMenuItem(
                                text = { Text(member.email) },
                                onClick = {
                                    selectedMembers.add(member)
                                    allMembers = allMembers.filter { it.email != member.email }
                                    expandedMembers = false
                                }
                            )
                        }
                    }
                }

                //Lista de miembros seleccionados
                //Primero controlamos si está en la opción personalizado porque aquí cambiamos la interfaz
                if (selectedOption == "Personalizado"){
                    Card(
                        modifier = Modifier.fillMaxWidth().weight(8f),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        if (selectedMembers.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No hay miembros seleccionados")
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(selectedMembers) { member ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column (
                                            verticalArrangement = Arrangement.Center,
                                            horizontalAlignment = Alignment.Start,
                                            modifier = Modifier.weight(3f)
                                        ){
                                            Text(
                                                text = member.email,
                                                fontSize = 18.sp,
                                                fontWeight = Bold
                                            )

                                            val actualValue = personalizedQuantity[member.email] ?: ""
                                            TextField(
                                                value = actualValue,
                                                onValueChange = { newValue ->
                                                    if (newValue.matches(Regex("^\\d{0,8}(\\.\\d{0,2})?$"))) {
                                                        personalizedQuantity[member.email] = newValue
                                                    }
                                                },
                                                modifier = Modifier.fillMaxWidth(),
                                                placeholder = { Text("Cantidad") },
                                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                selectedMembers.remove(member)
                                                allMembers = allMembers + member
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Eliminar Email",
                                                tint = Color.Red
                                            )
                                        }
                                    }
                                    Divider(color = Color.LightGray, thickness = 1.dp)
                                }
                            }
                        }
                    }
                }
                else{
                    Card(
                        modifier = Modifier.fillMaxWidth().weight(4f),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                    ) {
                        if (selectedMembers.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No hay miembros seleccionados")
                            }
                        } else {
                            LazyColumn(modifier = Modifier.fillMaxSize()) {
                                items(selectedMembers) { member ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 12.dp, horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = member.email,
                                            fontSize = 18.sp,
                                            fontWeight = Bold,
                                            modifier = Modifier.weight(3f)
                                        )

                                        IconButton(
                                            onClick = {
                                                selectedMembers.remove(member)
                                                allMembers = allMembers + member
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = "Eliminar Email",
                                                tint = Color.Red
                                            )
                                        }
                                    }
                                    Divider(color = Color.LightGray, thickness = 1.dp)
                                }
                            }
                        }
                    }
                }

                //Como uso el mensaje de error para mostrar el texto, he tenido que controlar que en
                //caso de éxito sea verde porque a los testers no les gustó que fuera siempre rojo...
                //Y tiene bastante sentido
                if (errorMessage == "Pago realizado con éxito.") {
                    Text(
                        text = errorMessage ?: "",
                        color = Color.Green,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                else if (errorMessage != "Pago realizado con éxito.") {
                    Text(
                        text = errorMessage ?: "",
                        color = Color.Red,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (selectedOption != "Personalizado"){
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = quantity,
                            onValueChange = { newValue ->
                                if (newValue.matches(Regex("^\\d{0,8}(\\.\\d{0,2})?$"))) {
                                    quantity = newValue
                                }
                            },
                            modifier = Modifier.weight(3f),
                            placeholder = { Text("Cantidad") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                        )
                        Text("€", fontSize = 30.sp, modifier = Modifier.weight(1f))
                    }
                }

                TextField(
                    value = description,
                    onValueChange = { new ->
                        val lines = new.split("\n") //Para limitar los saltos de linea
                        if (lines.size <= 3 && new.length <= 200) {
                            description = new
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Descripcion") }
                )

                //Esto es sobretodo visual para saber cuántos caracteres más puedes poner en la descripción
                Text(
                    text = "${description.length}/200",
                    fontSize = 12.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp)
                        .align(Alignment.Start)
                )

                //Para añadir imagen al pago
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Button(
                        onClick = { imagePicker.launch("image/*") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = if (imageUri == null) "Seleccionar imagen" else "Cambiar imagen")
                    }

                    if (imageUri != null) {
                        Spacer(modifier = Modifier.width(8.dp))

                        Image(
                            painter = rememberAsyncImagePainter(imageUri),
                            contentDescription = null,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .clickable { imageUri = null },
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Button(
                    onClick = {
                        //Para una buena gestión de los datos
                        val payDescription = description.trim()
                        val doubleQuantity = quantity.toDoubleOrNull() ?: 0.0
                        val userEmail = auth.currentUser?.email

                        //Personalizado tiene una interfaz y funcionalidad distinta, hay que separarlo
                        if (selectedOption != "Personalizado") {
                            if (doubleQuantity == null || doubleQuantity <= 0) {
                                errorMessage = "Introduce una cantidad válida"
                                return@Button
                            }
                        }
                        //Control de que estemos logueados
                        if (userEmail == null) {
                            errorMessage = "Usuario no logueado"
                            return@Button
                        }
                        //No podemos calcular sin miembros
                        if (selectedMembers.isEmpty()) {
                            errorMessage = "Selecciona algún destinatario"
                            return@Button
                        }
                        //Necesitamos controlar bien el caso de Personalizado
                        if (selectedOption == "Personalizado") {
                            if (personalizedQuantity.isEmpty() || selectedMembers.any { (personalizedQuantity[it.email]?.toDoubleOrNull() ?: 0.0) <= 0 }) {
                                errorMessage = "Introduce cantidades válidas para todos"
                                return@Button
                            }
                        }

                        //PAGAR A
                        if (selectedOption == "Pagar cantidad a:"){
                            // Mapa de ajustes de saldo
                            val ajustes = mutableMapOf<String, Double>()

                            selectedMembers.forEach { member ->
                                ajustes[member.email] = doubleQuantity
                            }

                            val totalPay = doubleQuantity * selectedMembers.size
                            ajustes[userEmail] = -totalPay

                            val groupRef = db.collection("groups").document(groupCode)
                            var pagoId: String? = null

                            db.runTransaction { transaction ->
                                val snapshot = transaction.get(groupRef)

                                // Obtener saldos actuales
                                val actualSaldo = snapshot.get("saldos") as? MutableMap<String, Double> ?: mutableMapOf()

                                // Actualizar los saldos
                                ajustes.forEach { (email, ajuste) ->
                                    val previousSaldo = actualSaldo[email] ?: 0.0
                                    actualSaldo[email] = previousSaldo - ajuste
                                }

                                // Guardar nuevos saldos
                                transaction.update(groupRef, "saldos", actualSaldo)

                                // Guardar el pago en subcolección
                                val pagoRef = groupRef.collection("pagos").document()
                                pagoId = pagoRef.id

                                val pagoData = mapOf(
                                    "id" to pagoRef.id,
                                    "pagador" to userEmail,
                                    "cantidadTotal" to doubleQuantity,
                                    "descripcion" to payDescription,
                                    "afectados" to ajustes,
                                    "timestamp" to com.google.firebase.Timestamp.now(),
                                    "tipoPago" to "El usuario debe:"
                                )

                                transaction.set(pagoRef, pagoData)
                                null
                            }.addOnSuccessListener {

                                val id = pagoId
                                if (imageUri != null && id != null) {
                                    val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance()
                                        .reference
                                        .child("pagos/$id.jpg")

                                    storageRef.putFile(imageUri!!)
                                }

                                description = ""
                                quantity = ""
                                imageUri = null
                                errorMessage = "Pago realizado con éxito."
                                //Necesario para que aparezcan de nuevo en el Dropdown, si no solo se borra la lista
                                allMembers = (allMembers + selectedMembers).distinctBy { it.email }
                                selectedMembers.clear()
                                expandedMembers = false
                            }.addOnFailureListener { e ->
                                errorMessage = "Error al registrar pago: ${e.message}."
                            }
                        }

                        //ME DEBEN
                        else if (selectedOption == "Deben pagarme esta cantidad:"){

                            // Mapa de ajustes de saldo
                            val ajustes = mutableMapOf<String, Double>()

                            selectedMembers.forEach { member ->
                                ajustes[member.email] = -doubleQuantity
                            }

                            val totalRestado = doubleQuantity * selectedMembers.size
                            ajustes[userEmail] = totalRestado

                            val groupRef = db.collection("groups").document(groupCode)
                            var pagoId: String? = null

                            db.runTransaction { transaction ->
                                val snapshot = transaction.get(groupRef)

                                // Obtener saldos actuales
                                val actualSaldo = snapshot.get("saldos") as? MutableMap<String, Double> ?: mutableMapOf()

                                // Actualizar los saldos
                                ajustes.forEach { (email, ajuste) ->
                                    val previousSaldo = actualSaldo[email] ?: 0.0
                                    actualSaldo[email] = previousSaldo + ajuste
                                }

                                // Guardar nuevos saldos
                                transaction.update(groupRef, "saldos", actualSaldo)

                                // Guardar el pago en subcolección
                                val pagoRef = groupRef.collection("pagos").document()
                                pagoId = pagoRef.id

                                val pagoData = mapOf(
                                    "id" to pagoRef.id,
                                    "pagador" to userEmail,
                                    "cantidadTotal" to doubleQuantity,
                                    "descripcion" to payDescription,
                                    "afectados" to ajustes,
                                    "timestamp" to com.google.firebase.Timestamp.now(),
                                    "tipoPago" to "Le deben al usuario:"
                                )

                                transaction.set(pagoRef, pagoData)
                                null
                            }.addOnSuccessListener {

                                val id = pagoId
                                if (imageUri != null && id != null) {
                                    val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance()
                                        .reference
                                        .child("pagos/$id.jpg")

                                    storageRef.putFile(imageUri!!)
                                }

                                description = ""
                                quantity = ""
                                imageUri = null
                                errorMessage = "Pago realizado con éxito."
                                //Necesario para que aparezcan de nuevo en el Dropdown, si no solo se borra la lista
                                allMembers = (allMembers + selectedMembers).distinctBy { it.email }
                                selectedMembers.clear()
                                expandedMembers = false
                            }.addOnFailureListener { e ->
                                errorMessage = "Error al registrar pago: ${e.message}."
                            }
                        }

                        //DEBER A
                        else if (selectedOption == "Debo pagar esta cantidad a:"){
                            // Mapa de ajustes de saldo
                            val ajustes = mutableMapOf<String, Double>()

                            selectedMembers.forEach { member ->
                                ajustes[member.email] = doubleQuantity
                            }

                            val totalRestado = doubleQuantity * selectedMembers.size
                            ajustes[userEmail] = -totalRestado

                            val groupRef = db.collection("groups").document(groupCode)
                            var pagoId: String? = null

                            db.runTransaction { transaction ->
                                val snapshot = transaction.get(groupRef)

                                // Obtener saldos actuales
                                val actualSaldo = snapshot.get("saldos") as? MutableMap<String, Double> ?: mutableMapOf()

                                // Actualizar los saldos
                                ajustes.forEach { (email, ajuste) ->
                                    val previousSaldo = actualSaldo[email] ?: 0.0
                                    actualSaldo[email] = previousSaldo + ajuste
                                }

                                // Guardar nuevos saldos
                                transaction.update(groupRef, "saldos", actualSaldo)

                                // Guardar el pago en subcolección
                                val pagoRef = groupRef.collection("pagos").document()
                                pagoId = pagoRef.id

                                val pagoData = mapOf(
                                    "id" to pagoRef.id,
                                    "pagador" to userEmail,
                                    "cantidadTotal" to doubleQuantity,
                                    "descripcion" to payDescription,
                                    "afectados" to ajustes,
                                    "timestamp" to com.google.firebase.Timestamp.now(),
                                    "tipoPago" to "El usuario debe:"
                                )

                                transaction.set(pagoRef, pagoData)
                                null
                            }.addOnSuccessListener {

                                val id = pagoId
                                if (imageUri != null && id != null) {
                                    val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance()
                                        .reference
                                        .child("pagos/$id.jpg")

                                    storageRef.putFile(imageUri!!)
                                }

                                description = ""
                                quantity = ""
                                imageUri = null
                                errorMessage = "Pago realizado con éxito."
                                //Necesario para que aparezcan de nuevo en el Dropdown, si no solo se borra la lista
                                allMembers = (allMembers + selectedMembers).distinctBy { it.email }
                                selectedMembers.clear()
                                expandedMembers = false
                            }.addOnFailureListener { e ->
                                errorMessage = "Error al registrar pago: ${e.message}."
                            }
                        }

                        //A PARTES IGUALES
                        else if (selectedOption == "A partes iguales"){
                            //Porque también se cuenta el que lo hace
                            val numDestinatarios = selectedMembers.size + 1
                            val individualQuantity = doubleQuantity / numDestinatarios

                            // Mapa de ajustes de saldo
                            val ajustes = mutableMapOf<String, Double>()

                            //Pagador se suma de esta manera
                            //(Ejemplo con numeros)
                            //40 / 4 = 10
                            //40 / 4 * 3 = 30 -> Esto es a lo que quiero llegar
                            //30 = 40 - (40 / 4)
                            //
                            //(Fórmula)
                            //X / Y = Z
                            //X / Y * A = B -> Esto es lo que quiero
                            //B = X - (X / Y)
                            ajustes[userEmail] = doubleQuantity - (doubleQuantity / numDestinatarios)

                            // Cada miembro seleccionado resta su parte
                            selectedMembers.forEach { member ->
                                ajustes[member.email] = -(individualQuantity)
                            }

                            val groupRef = db.collection("groups").document(groupCode)
                            var pagoId: String? = null

                            db.runTransaction { transaction ->
                                val snapshot = transaction.get(groupRef)

                                // Obtener saldos actuales
                                val actualSaldo = snapshot.get("saldos") as? MutableMap<String, Double> ?: mutableMapOf()

                                // Actualizar los saldos
                                ajustes.forEach { (email, ajuste) ->
                                    val previousSaldo = actualSaldo[email] ?: 0.0
                                    actualSaldo[email] = previousSaldo + ajuste
                                }

                                // Guardar nuevos saldos
                                transaction.update(groupRef, "saldos", actualSaldo)

                                // Guardar el pago en subcolección
                                val pagoRef = groupRef.collection("pagos").document()
                                pagoId = pagoRef.id

                                val pagoData = mapOf(
                                    "id" to pagoRef.id,
                                    "pagador" to userEmail,
                                    "cantidadTotal" to doubleQuantity,
                                    "descripcion" to payDescription,
                                    "afectados" to ajustes,
                                    "timestamp" to com.google.firebase.Timestamp.now(),
                                    "tipoPago" to "Le deben al usuario:"
                                )

                                transaction.set(pagoRef, pagoData)
                                null
                            }.addOnSuccessListener {

                                val id = pagoId
                                if (imageUri != null && id != null) {
                                    val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance()
                                        .reference
                                        .child("pagos/$id.jpg")

                                    storageRef.putFile(imageUri!!)
                                }

                                description = ""
                                quantity = ""
                                imageUri = null
                                errorMessage = "Pago realizado con éxito."
                                //Necesario para que aparezcan de nuevo en el Dropdown, si no solo se borra la lista
                                allMembers = (allMembers + selectedMembers).distinctBy { it.email }
                                selectedMembers.clear()
                                expandedMembers = false
                            }.addOnFailureListener { e ->
                                errorMessage = "Error al registrar pago: ${e.message}."
                            }
                        }

                        //PERSONALIZADO
                        else if (selectedOption == "Personalizado"){
                            // Mapa de ajustes de saldo
                            val ajustes = mutableMapOf<String, Double>()

                            selectedMembers.forEach { member ->
                                val quantity = personalizedQuantity[member.email]?.toDoubleOrNull() ?: 0.0
                                ajustes[member.email] = -quantity
                            }

                            val totalRestado = selectedMembers.sumOf { personalizedQuantity[it.email]?.toDoubleOrNull() ?: 0.0 }
                            ajustes[userEmail] = totalRestado

                            val groupRef = db.collection("groups").document(groupCode)
                            var pagoId: String? = null

                            db.runTransaction { transaction ->
                                val snapshot = transaction.get(groupRef)

                                // Obtener saldos actuales
                                val actualSaldo = snapshot.get("saldos") as? MutableMap<String, Double> ?: mutableMapOf()

                                // Actualizar los saldos
                                ajustes.forEach { (email, ajuste) ->
                                    val previousSaldo = actualSaldo[email] ?: 0.0
                                    actualSaldo[email] = previousSaldo + ajuste
                                }

                                // Guardar nuevos saldos
                                transaction.update(groupRef, "saldos", actualSaldo)

                                // Guardar el pago en subcolección
                                val pagoRef = groupRef.collection("pagos").document()
                                pagoId = pagoRef.id

                                val pagoData = mapOf(
                                    "id" to pagoRef.id,
                                    "pagador" to userEmail,
                                    "cantidadTotal" to totalRestado, //o con 0.0, porque si no aparece otro valor
                                    "descripcion" to payDescription,
                                    "afectados" to ajustes,
                                    "timestamp" to com.google.firebase.Timestamp.now(),
                                    "tipoPago" to "Se le debe al usuario:"
                                )

                                transaction.set(pagoRef, pagoData)
                                null
                            }.addOnSuccessListener {

                                val id = pagoId
                                if (imageUri != null && id != null) {
                                    val storageRef = com.google.firebase.storage.FirebaseStorage.getInstance()
                                        .reference
                                        .child("pagos/$id.jpg")

                                    storageRef.putFile(imageUri!!)
                                }

                                description = ""
                                quantity = ""
                                personalizedQuantity.clear() //Esto es así porque es un mapa y no un String
                                imageUri = null
                                errorMessage = "Pago realizado con éxito."
                                //Necesario para que aparezcan de nuevo en el Dropdown, si no solo se borra la lista
                                allMembers = (allMembers + selectedMembers).distinctBy { it.email }
                                selectedMembers.clear()
                                expandedMembers = false
                            }.addOnFailureListener { e ->
                                errorMessage = "Error al registrar pago: ${e.message}."
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(30.dp))
                ) {
                    Text("Añadir Pago", color = Color.White, fontSize = 20.sp)
                }
            }
        }
    }
}