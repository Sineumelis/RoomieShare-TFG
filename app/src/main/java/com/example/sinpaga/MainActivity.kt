package com.example.sinpaga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.example.sinpaga.ui.theme.SinPagaTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var navHostController: NavHostController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        auth = Firebase.auth

        enableEdgeToEdge()
        setContent {

            var easterEggTheme by remember { mutableStateOf(false) }

            navHostController = rememberNavController()

            SinPagaTheme(easterEggTheme = easterEggTheme) {
                Box(
                    //Busqué cómo hacer un fondo con variantes de color y encontré Gradient bastante útil
                    //Es un fondo que aplico así a toda la aplicación
                    //Pero para no resultar pesada la app, algunas pantallas las puse con un fondo
                    //A corde a su función y presentación
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = if (easterEggTheme) {
                                    //Fonde easter egg
                                    listOf(Color(0xFFFFF4F4), Color(0xFFFFC0CB))
                                } else {
                                    //Fondo normal
                                    listOf(Color(0xFFFFF4B2), Color(0xFF196EBD))
                                },
                                startY = 0f,
                                endY = 600f
                            )
                        )
                ) {
                    NavigationWrapper(
                        navHostController = navHostController,
                        auth = auth,
                        onToggleEasterEggTheme = { value ->
                            easterEggTheme = value
                        }
                    )
                }
            }
        }
    }
}