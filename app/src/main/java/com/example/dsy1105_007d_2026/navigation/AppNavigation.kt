package com.example.dsy1105_007d_2026.navigation

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.dsy1105_007d_2026.ui.screen.ActivacionScreen
import com.example.dsy1105_007d_2026.ui.screen.GestionesScreen
import com.example.dsy1105_007d_2026.ui.screen.HistorialScreen
import com.example.dsy1105_007d_2026.ui.screen.RegistroScreen
import com.example.dsy1105_007d_2026.ui.screen.ResumenScreen
import com.example.dsy1105_007d_2026.ui.screen.SupervisionScreen
import com.example.dsy1105_007d_2026.ui.theme.HomeScreen
import com.example.dsy1105_007d_2026.utils.CameraPermissionHelper
import com.example.dsy1105_007d_2026.view.DrawerMenu
import com.example.dsy1105_007d_2026.view.ListaOportunidadesScreen
import com.example.dsy1105_007d_2026.view.OportunidadFormScreen
import com.example.dsy1105_007d_2026.view.ProductoFormScreen
import com.example.dsy1105_007d_2026.view.QrScannerScreen
import com.example.dsy1105_007d_2026.viewmodel.QrViewModel
import com.example.dsy1105_007d_2026.viewmodel.UsuarioViewModel
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.dsy1105_007d_2026.ui.screen.RecuperarScreen
import com.example.dsy1105_007d_2026.ui.screen.PerfilScreen
import com.example.dsy1105_007d_2026.ui.screen.FeriadosScreen
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    //  Aquí creamos el ViewModel una sola vez
    val usuarioViewModel: UsuarioViewModel = viewModel()

    //elementos extra para hacer funcionar el boton de regresar
    val rutaActual = navController.currentBackStackEntryAsState().value?.destination?.route
    val enMenu = rutaActual?.startsWith("menu") == true
    val mostrarVolver = rutaActual != null && rutaActual != "login"



Column(Modifier.fillMaxSize()) {
    NavHost(
        navController = navController,
        startDestination = "login",
        modifier = Modifier.weight(1f),
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally { it/4 } },
        popEnterTransition = { fadeIn(tween(300)) },
        popExitTransition = {fadeOut(tween(300)) + slideOutHorizontally { it / 4 } }
    ) {
        // Login (HomeScreen): navega a "menu/{usuario}" al iniciar sesión
        composable("login") {
            HomeScreen(navController)
        }
        composable("registro") {
            RegistroScreen(navController, usuarioViewModel)
        }

        composable("perfil") {
            PerfilScreen(navController)
        }
        composable("feriados") {
            FeriadosScreen()
        }

        composable("recuperar") {
            RecuperarScreen(navController)
        }

        composable("resumen") {
            ResumenScreen(usuarioViewModel)
        }

        composable("menu") {
            DrawerMenu(username = "Prueba", navController)
        }
        // Menú con el usuario que inició sesión (lo usa HomeScreen)
        composable(
            route = "menu/{username}",
            arguments = listOf(navArgument("username") { type = NavType.StringType })
        ) { entry ->
            val username = entry.arguments?.getString("username").orEmpty()

            DrawerMenu(
                username = username,
                navController = navController,
                perfil = username
            )
        }
        composable("oportunidad") {
            OportunidadFormScreen(
                navController = navController
            )
        }
        // Editar una oportunidad existente (CRUD)
        composable(
            route = "oportunidad/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            OportunidadFormScreen(
                navController = navController,
                oportunidadId = entry.arguments?.getLong("id")
            )
        }

        composable("lista") {
            ListaOportunidadesScreen(navController)
        }
        //Ruta de historial
        composable(
            route = "historial/{id}",
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            HistorialScreen(id = entry.arguments?.getLong("id") ?: 0L)
        }//Fin ruta historial

        composable("gestiones") {
            GestionesScreen()
        }

        composable("activacion") {
            ActivacionScreen()
        }

        composable("supervision") {
            SupervisionScreen()
        }

        composable("qr") {
            QrRoute(navController)
        }
        //Pide el permiso de cámara y muestra el escáner QR
        @Composable
        fun QrRoute(navController: NavController) {
            val context = LocalContext.current
            val qrViewModel: QrViewModel = viewModel()

            var tienePermiso by remember {
                mutableStateOf(CameraPermissionHelper.hasCameraPermission(context))
            }

            val launcher = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { concedido -> tienePermiso = concedido }

            QrScannerScreen(
                viewModel = qrViewModel,
                hasCameraPermission = tienePermiso,
                onRequestPermission = { launcher.launch(Manifest.permission.CAMERA) },
                onOportunidadGuardada = {
                    // Después de guardar desde el QR, se muestra la lista
                    navController.navigate("lista") {
                        popUpTo("qr") { inclusive = true }
                    }
                },
                onSalir = {
                    navController.navigate("lista") {
                        popUpTo("qr") { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }


        composable("producto/{nombre}/{precio}") { backStackEntry ->

            val nombre = backStackEntry.arguments?.getString("nombre") ?: ""
            val precio = backStackEntry.arguments?.getString("precio") ?: ""

            ProductoFormScreen(
                navController = navController,
                nombre = nombre,
                precio = precio
            )
        }

    }
    if (mostrarVolver) {
        Button(
            onClick = {
                if (enMenu) {
                    navController.navigate("login") { popUpTo(0) }
                } else {
                    navController.popBackStack()
                }
            },
            modifier = Modifier
                .navigationBarsPadding()
                .padding(16.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            Text(if (enMenu) " Cerrar sesión" else " Volver")
        }
    }
}
}
@Composable
private fun QrRoute(navController: NavController) {
    val context = LocalContext.current
    val qrViewModel: QrViewModel = viewModel()

    var tienePermiso by remember {
        mutableStateOf(CameraPermissionHelper.hasCameraPermission(context))
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido -> tienePermiso = concedido }

    QrScannerScreen(
        viewModel = qrViewModel,
        hasCameraPermission = tienePermiso,
        onRequestPermission = { launcher.launch(Manifest.permission.CAMERA) },
        onOportunidadGuardada = {
            // Después de guardar desde el QR, se muestra la lista
            navController.navigate("lista") {
                popUpTo("qr") { inclusive = true }
            }
        }
    )
}