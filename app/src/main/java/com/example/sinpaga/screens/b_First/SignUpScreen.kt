package com.example.sinpaga.screens.b_First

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
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

@Composable
fun SignUpScreen(
    auth: FirebaseAuth,
    navigateToHome: () -> Unit = {},
    navigateToInitial: () -> Unit = {}
) {
    //Igual que en la pantalla de Login, tenemos credenciales que introducir, pero con un extra
    //Que nos asegura que la contraseña que añadamos a Firebase sea la que realmente queramos
    var email by remember { mutableStateOf("") }
    var passwd by remember { mutableStateOf("") }
    var passwdConfirmation by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    //Una pantalla compuesta de textfields que subirán datos a Firebase mediante un botón
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 40.dp)
            .padding(horizontal = 32.dp)
    ) {
        IconButton(
            onClick = navigateToInitial
        ) {
            Icon(
                imageVector = Icons.Filled.ArrowBack,
                contentDescription = null,
                modifier = Modifier.size(30.dp)
            )
        }

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(50.dp, Alignment.CenterVertically)
        ) {
            Text(
                text = "Registrarse",
                fontSize = 40.sp,
                fontWeight = Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            TextField(
                value = email,
                onValueChange = {
                    if (it.length <= 40) {
                        email = it
                    } },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Correo") },
                singleLine = true
            )

            //Ver o dejar de ver la contraseña con el IconButton
            var passwdVisible by remember { mutableStateOf(false) }
            TextField(
                value = passwd,
                onValueChange = {
                    if (it.length <= 18) {
                        passwd = it
                    } },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Contraseña") },
                visualTransformation = if (passwdVisible) VisualTransformation.None else PasswordVisualTransformation(),                singleLine = true,
                trailingIcon = {
                    val icon = if (passwdVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(
                        onClick = {
                            passwdVisible = !passwdVisible
                        }) {
                        Icon(imageVector = icon, contentDescription = null)
                    }
                }
            )
            TextField(
                value = passwdConfirmation,
                onValueChange = { passwdConfirmation = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Confirmar Contraseña") },
                visualTransformation = if (passwdVisible) VisualTransformation.None else PasswordVisualTransformation(),                singleLine = true,
                trailingIcon = {
                    val icon = if (passwdVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    IconButton(
                        onClick = {
                            passwdVisible = !passwdVisible
                        }) {
                        Icon(imageVector = icon, contentDescription = null)
                    }
                }
            )
            Button(
                onClick = {
                    //Mediante "createUserWithEmailAndPassword", tras comprobar que coincidan las
                    //contraseñas y que nada esté vacío, estos se subiran a Firestore,
                    //iniciando sesión y accediendo a la pantalla "Home" a su vez.
                    when {
                        email.isBlank() || passwd.isBlank() || passwdConfirmation.isBlank() -> {
                            errorMessage = "Los campos no pueden estar vacíos"
                        }
                        //Minimo de longitud de contraseña permitido por Firebase
                        passwd.length < 6 -> {
                            errorMessage = "La contraseña debe de tener más de 6 caracteres"
                        }
                        passwd != passwdConfirmation -> {
                            errorMessage = "Las contraseñas no coinciden"
                        }
                        else -> {
                            auth.createUserWithEmailAndPassword(email, passwd)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        errorMessage = null
                                        navigateToHome()
                                    } else {
                                        errorMessage = "Error al registrarse"
                                    }
                                }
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
                Text(
                    text = "Registrarse",
                    color = Color.White,
                    fontSize = 20.sp
                )
            }
            //Mensaje de error personalizado en cada caso de error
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
