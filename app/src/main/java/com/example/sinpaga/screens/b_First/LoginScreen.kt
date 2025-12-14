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
fun LoginScreen(
    auth: FirebaseAuth,
    navigateToHome: () -> Unit = {},
    navigateToInitial: () -> Unit = {}
){
    //Pantalla con lo necesario para iniciar sesión mediante Firebase Auth
    //Las dos credenciales necesarias para ello
    var email by remember { mutableStateOf("") }
    var passwd by remember { mutableStateOf("") }
    //Mensaje en caso de error
    var errorMessage by remember { mutableStateOf<String?>(null) }

    //Una pantalla con textfields para rellenear las credenciales y un botón que, tras comprobar
    //la veracidad de estas, nos lleva a la pantalla "Home"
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
                modifier = Modifier
                    .size(30.dp)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(50.dp, Alignment.CenterVertically)
        ){
            Text(
                text = "Iniciar Sesión",
                fontSize = 40.sp,
                fontWeight = Bold,
                modifier = Modifier
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )
            TextField(
                value = email, onValueChange = {email = it},
                modifier = Modifier.fillMaxWidth(),
                placeholder = {Text("Correo")},
                singleLine = true
            )

            //Con esto y visualTransformation podemos ver o dejar de ver la contraseña
            var passwdVisible by remember { mutableStateOf(false) }
            TextField(
                value = passwd, onValueChange = {passwd = it},
                modifier = Modifier.fillMaxWidth(),
                placeholder = {Text("Contraseña")},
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
                    //Comprobamos que los campos no estén vacíos, estén dentro del límite de carácteres
                    //Y luego mediante "signInWithEmailAndPassword" comprobamos que los campos se
                    //Correspondan con los de Firebase
                    when {
                        email.isBlank() || passwd.isBlank() -> {
                            errorMessage = "Los campos no pueden estar vacíos"
                        }
                        passwd.length < 6 -> { //Firebase no permite contraseñas de menor longitud
                            errorMessage = "La contraseña debe de tener más de 6 caracteres"
                        }
                        else -> {
                            auth.signInWithEmailAndPassword(email, passwd)
                                .addOnCompleteListener { task ->
                                    if (task.isSuccessful) {
                                        errorMessage = null
                                        navigateToHome()
                                    } else {
                                        errorMessage = "Usuario o contraseña incorrectos"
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
                    text = "Iniciar Sesión", color = Color.White,
                    fontSize = 20.sp
                )
            }
            //Mensaje de error personalizado en cada caso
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