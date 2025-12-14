package com.example.sinpaga.screens.b_First

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sinpaga.R
import androidx.compose.material3.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

//Esta pantalla de introducción a iniciar sesión o registrarse en la app
//La pantalla será saltada en caso de que el usuario ya tenga la sesión iniciada
@Composable
fun InitialScreen(
    navigateToLogin: () -> Unit = {},
    navigateToSignUp: () -> Unit = {},
    onTogglePinkTheme: (Boolean) -> Unit
){
    //Una columna con botones que llevan a las pantallas correspondientes
    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(35.dp, Alignment.CenterVertically)
    ){

        //Esto es para un pequeño "Easter Egg" que se me ocurrió, pero ha gustado tanto a los testers
        //El modo pastel que me planteo añadirlo como opción normal en un futuro
        var tapCount by remember { mutableStateOf(0) }
        Image(
            painter = painterResource(R.drawable.roomieshare),
            contentDescription = "Logo",
            modifier = Modifier
                .size(169.dp)
                .clickable {
                    tapCount++
                    if (tapCount >= 7) {
                        onTogglePinkTheme(true)
                    }
                }
        )
        //Cada botón, con ayuda del NavigationWrapper, navega a la clase correspondiente
        //Todos los estilos de los botones se rigen por el Theme de la app

        //LOGIN
        Button(
            onClick = {
                navigateToLogin()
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

        //REGISTRO
        Button(
            onClick = {
                navigateToSignUp()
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
                text = "Registrarse", color = Color.White,
                fontSize = 20.sp
            )
        }

        //SALIR
        Button(
            onClick = {
                System.exit(0)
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
                text = "Salir", color = Color.White,
                fontSize = 20.sp
            )
        }
    }
}