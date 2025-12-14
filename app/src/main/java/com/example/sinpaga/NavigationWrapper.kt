package com.example.sinpaga

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.sinpaga.screens.a_Splash.SplashScreen
import com.example.sinpaga.screens.b_First.InitialScreen
import com.example.sinpaga.screens.b_First.LoginScreen
import com.example.sinpaga.screens.b_First.SignUpScreen
import com.example.sinpaga.screens.c_Second.CreateScreen
import com.example.sinpaga.screens.c_Second.GroupListScreen
import com.example.sinpaga.screens.c_Second.HomeScreen
import com.example.sinpaga.screens.c_Second.JoinScreen
import com.example.sinpaga.screens.d_Third.AddPagoScreen
import com.example.sinpaga.screens.d_Third.GroupScreen
import com.example.sinpaga.screens.d_Third.MemberListScreen
import com.example.sinpaga.screens.d_Third.PagoScreen
import com.example.sinpaga.screens.e_Fourth.PagoDetailScreen
import com.google.firebase.auth.FirebaseAuth

@Composable
fun NavigationWrapper(
    navHostController: NavHostController,
    auth: FirebaseAuth,
    onToggleEasterEggTheme: (Boolean) -> Unit
){
    val startDestination = "splash"
    val currentGroupCode = remember { mutableStateOf("") }
    val currentPagoId = remember { mutableStateOf("") }

    NavHost(
        navController = navHostController,
        startDestination = startDestination
    ) {
        //SplashScreen
        composable("splash") {
            SplashScreen(
                auth = auth,
                navigateToInitial = { navHostController.navigate("initial"){
                    popUpTo(0)
                }},
                //Para cuando navegues pero no quieras que se pueda volver se usa popUpto(0), se evitan errores con esto
                navigateToHome = { navHostController.navigate("home"){
                    popUpTo(0)
                }}
            )
        }
        //Primer set de pantallas
        composable("initial") {
            InitialScreen(
                navigateToLogin = { navHostController.navigate("login") },
                navigateToSignUp = { navHostController.navigate("signUp") },
                onTogglePinkTheme = { value ->
                    onToggleEasterEggTheme(value)
                }
            )
        }
        composable("login") {
            LoginScreen(
                auth = auth,
                navigateToHome = {navHostController.navigate("home"){
                    popUpTo(0)
                }},
                navigateToInitial = {navHostController.navigate("initial"){
                    popUpTo(0)
                } }
            )
        }
        composable("signUp") {
            SignUpScreen(
                auth = auth,
                navigateToHome = {navHostController.navigate("home"){
                    popUpTo(0)
                }},
                navigateToInitial = {navHostController.navigate("initial"){
                    popUpTo(0)
                }}
            )
        }

        //Segundo set de pantallas
        composable("home"){
            HomeScreen (
                auth = auth,
                navigateToInitial = {navHostController.navigate("initial"){
                    popUpTo(0)
                }},
                navigateToGroupList = {navHostController.navigate("groupList")},
                navigateToJoin = {navHostController.navigate("join")},
                navigateToCreate = {navHostController.navigate("create")}
            )
        }
        composable("groupList"){
            GroupListScreen(
                auth = auth,
                navigateToHome = {navHostController.navigate("home"){
                    popUpTo(0)
                } },
                navigateToGroup = { codigo ->
                    currentGroupCode.value = codigo
                    navHostController.navigate("group")
                }
            )
        }
        composable("join"){
            JoinScreen(
                auth = auth,
                setCurrentGroupCode = { currentGroupCode.value = it },
                navigateToHome = {navHostController.navigate("home"){
                    popUpTo(0)
                }},
                navigateToGroup = {navHostController.navigate("group")}
            )
        }
        composable("create"){
            CreateScreen(
                auth = auth,
                setCurrentGroupCode = { currentGroupCode.value = it },
                navigateToHome = {navHostController.navigate("home"){
                    popUpTo(0)
                } },
                navigateToGroup = {navHostController.navigate("group")}
            )
        }
        //Tercer set de pantallas
        composable("group") {
            GroupScreen(
                auth = auth,
                groupCode = currentGroupCode.value,
                navigateToGroupList = { navHostController.navigate("groupList") },
                navigateToMember = { navHostController.navigate("memberList") },
                navigateToAddPago = { navHostController.navigate("addPago") },
                navigateToPago = { navHostController.navigate("pago") },
                navigateToHome = { navHostController.navigate("home"){
                    popUpTo(0)
                }}
            )
        }
        composable("memberList"){
            MemberListScreen(
                auth = auth,
                groupCode = currentGroupCode.value,
                navigateToGroup = {navHostController.navigate("group")}
            )
        }
        composable("addPago"){
            AddPagoScreen(
                auth = auth,
                groupCode = currentGroupCode.value,
                navigateToGroup = {navHostController.navigate("group")}
            )
        }
        composable("pago"){
            PagoScreen(
                auth = auth,
                groupCode = currentGroupCode.value,
                navigateToGroup = {navHostController.navigate("group")},
                navigateToPagoDetail = { pagoId ->
                    currentPagoId.value = pagoId
                    navHostController.navigate("pagoDetail")
                }
                )
        }
        //Cuarto set de pantallas
        composable("pagoDetail"){
            PagoDetailScreen(
                auth = auth,
                groupCode = currentGroupCode.value,
                pagoId = currentPagoId.value,
                navigateToPago = { navHostController.navigate("pago") }
            )
        }
    }
}