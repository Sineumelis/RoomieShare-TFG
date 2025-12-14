package com.example.sinpaga.screens.a_Splash

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight.Companion.Bold
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sinpaga.R
import com.google.firebase.auth.FirebaseAuth

//Pantalla que aparecerá al abrir la app
@Composable
fun SplashScreen(
    auth: FirebaseAuth,
    navigateToInitial: () -> Unit = {},
    navigateToHome: () -> Unit = {}
) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000) //La pantalla tendrá una duración de 2 segundos
        if (auth.currentUser != null) navigateToHome() else navigateToInitial()
    }

    //Consiste en el Logo y el nombre de la app durante unos pocos segundos como introducción a ella
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White), //En contraste con el tema de la app
        contentAlignment = Alignment.Center
    ) {
        Column (
            verticalArrangement = Arrangement.spacedBy(30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Image(
                painter = painterResource(id = R.drawable.roomieshare),
                contentDescription = "Logo",
                modifier = Modifier.size(300.dp)
            )
            //No es necesario el texto de título ya que el logo que he creado lo contiene
            /*Text(
                text = "RoomieShare",
                fontSize = 40.sp,
                fontWeight = Bold,
                modifier = Modifier
                    .fillMaxWidth(),
                textAlign = TextAlign.Center
            )*/
        }
    }
}
