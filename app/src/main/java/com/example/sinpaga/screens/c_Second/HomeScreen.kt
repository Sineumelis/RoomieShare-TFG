package com.example.sinpaga.screens.c_Second

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.firebase.auth.FirebaseAuth

//Esta es la pantalla principal con las funciones esenciales de la app
//Si estás logueado cuando cierras la app, se dirigirá a esta pantalla en lugar de la initial
@Composable
fun HomeScreen(
    auth: FirebaseAuth,
    navigateToInitial:() -> Unit = {},
    navigateToGroupList:() -> Unit = {},
    navigateToJoin:() -> Unit = {},
    navigateToCreate:() -> Unit ={}
){
    Column (
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 30.dp)
            .padding(vertical = 50.dp)
    ){
        //Aquí se CIERRA SESIÓN, quise que esta opción de manejara manualmente y no cuando se cierre la app
        //Además te lleva a la INITIAL con un control de popupto(0) que evita que se regrese aquí de manera errónea
        Button(
            onClick = {
                auth.signOut()
                navigateToInitial()
            },
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(30.dp))
        ) {
            Text(
                text = "Cerrar Sesión",
                fontSize = 18.sp
            )
        }
        //Es, al igual que la pantalla inicial, una columna con diferentes botones que llevan a
        //Las pantallas que realizan las acciones importantes, no hay mucho más que decir de ellos
        Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(50.dp, Alignment.CenterVertically)
        ){

            //GROUPLIST
            Button(
                onClick = {
                    navigateToGroupList()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(30.dp))
            ) {
                Text(
                    text = "Lista de Grupos",
                    fontSize = 20.sp
                )
            }

            //JOIN
            Button(
                onClick = {
                    navigateToJoin()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(30.dp))
            ) {
                Text(
                    text = "Unirme a un Grupo",
                    fontSize = 20.sp
                )
            }

            //CREATEGROUP
            Button(
                onClick = {
                    navigateToCreate()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(30.dp))
            ) {
                Text(
                    text = "Crear un Grupo",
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
                    .height(80.dp)
                    .clip(RoundedCornerShape(30.dp))
            ) {
                Text(
                    text = "Salir",
                    fontSize = 20.sp
                )
            }
        }
    }
}