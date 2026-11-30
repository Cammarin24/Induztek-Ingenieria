package com.example.protocolosinduztekapp.navegations

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ElectricalServices
import androidx.compose.material.icons.filled.FactCheck
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.protocolosinduztekapp.LoginScreen
import com.example.protocolosinduztekapp.LoginViewModel
import com.example.protocolosinduztekapp.repository.data.AppDatabase
import com.example.protocolosinduztekapp.repository.InduztekRepository
import com.example.protocolosinduztekapp.view.ui.AdminDashboardScreen
import com.example.protocolosinduztekapp.view.ui.DashboardScreen
import com.example.protocolosinduztekapp.view.ui.DetalleEquipoScreen
import com.example.protocolosinduztekapp.view.ui.EquiposScreen
import com.example.protocolosinduztekapp.view.ui.FormularioScreen
import com.example.protocolosinduztekapp.view.ui.HistorialScreen
import com.example.protocolosinduztekapp.view.ui.NuevoEquipoScreen
import com.example.protocolosinduztekapp.view.ui.ProtocoloScreen
import com.example.protocolosinduztekapp.view.utils.navEnterTransition
import com.example.protocolosinduztekapp.view.utils.navExitTransition
import com.example.protocolosinduztekapp.view.utils.navPopEnterTransition
import com.example.protocolosinduztekapp.view.utils.navPopExitTransition
import com.example.protocolosinduztekapp.viewmodels.EquipoViewModel
import com.example.protocolosinduztekapp.viewmodels.PruebaViewModel

object Routes {
    const val LOGIN = "login"
    const val ADMIN_DASHBOARD = "admin_dashboard"
    const val DASHBOARD = "dashboard"
    const val FORMULARIO = "formulario"
    const val FORMULARIO_CON_EQUIPO = "formulario?equipoId={equipoId}"
    const val HISTORIAL = "historial"
    const val EQUIPOS = "equipos"
    const val NUEVO_EQUIPO = "nuevo_equipo"
    const val EDITAR_EQUIPO = "editar_equipo/{equipoId}"
    const val DETALLE_EQUIPO = "detalle_equipo/{equipoId}"
    const val PROTOCOLO = "protocolo/{pruebaId}"

    fun formularioConEquipo(equipoId: Long) = "formulario?equipoId=$equipoId"
    fun detalleEquipo(equipoId: Long) = "detalle_equipo/$equipoId"
    fun protocolo(pruebaId: Long) = "protocolo/$pruebaId"

    fun editarEquipo(equipoId: Long) = "editar_equipo/$equipoId"
}

data class ItemBarra(val ruta: String, val etiqueta: String, val icono: ImageVector)

private val itemsBarra = listOf(
    ItemBarra(Routes.DASHBOARD, "Inicio", Icons.Default.Home),
    ItemBarra(Routes.EQUIPOS, "Equipos", Icons.Default.ElectricalServices),
    ItemBarra(Routes.HISTORIAL, "Pruebas", Icons.Default.FactCheck)
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppNavigation(viewModel: PruebaViewModel) {
    val navController = rememberNavController()
    val pruebas by viewModel.listaPruebas.collectAsState()


    val contexto = LocalContext.current
    val mensaje by viewModel.mensaje.collectAsState()
    LaunchedEffect(mensaje) {
        mensaje?.let {
            Toast.makeText(contexto, it, Toast.LENGTH_LONG).show()
            viewModel.mensajeMostrado()
        }
    }

    val equipoViewModel: EquipoViewModel = viewModel()

    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route


    var isAdmin by remember { mutableStateOf(false) }


    val mostrarBarra = !isAdmin && (
            rutaActual == Routes.DASHBOARD ||
                    rutaActual == Routes.EQUIPOS ||
                    rutaActual == Routes.HISTORIAL
            )

    fun irASeccion(ruta: String) {
        navController.navigate(ruta) {
            popUpTo(Routes.DASHBOARD) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = mostrarBarra,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                NavigationBar {
                    itemsBarra.forEach { item ->
                        NavigationBarItem(
                            selected = rutaActual == item.ruta,
                            onClick = { irASeccion(item.ruta) },
                            icon = { Icon(item.icono, contentDescription = item.etiqueta) },
                            label = { Text(item.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding),
            enterTransition = navEnterTransition,
            exitTransition = navExitTransition,
            popEnterTransition = navPopEnterTransition,
            popExitTransition = navPopExitTransition
        ) {
            composable(Routes.LOGIN) {
                val context = LocalContext.current
                val database = AppDatabase.obtenerBaseDatos(context)
                val loginViewModel: LoginViewModel = viewModel(
                    factory = LoginViewModelFactory(InduztekRepository(database))
                )

                LoginScreen(
                    viewModel = loginViewModel,
                    onNavigateToDashboard = { user ->
                        val rol = user.role?.trim() ?: ""
                        val esAdmin = rol.equals("ADMIN", ignoreCase = true) ||
                                rol.equals("admin", ignoreCase = true) ||
                                user.username.equals("admin", ignoreCase = true)

                        isAdmin = esAdmin
                        viewModel.sincronizar()

                        if (esAdmin) {
                            navController.navigate(Routes.ADMIN_DASHBOARD) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        } else {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        }
                    }
                )
            }

            composable(Routes.ADMIN_DASHBOARD) {
                AdminDashboardScreen(
                    navController = navController,
                    totalRegistros = pruebas.size,
                    adminUsername = "Administrador"
                )
            }

            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    navController = navController,
                    totalRegistros = pruebas.size
                )
            }

            composable(
                route = Routes.FORMULARIO_CON_EQUIPO,
                arguments = listOf(navArgument("equipoId") { type = NavType.LongType; defaultValue = 0L })
            ) { entry ->
                FormularioScreen(
                    navController = navController,
                    viewModel = viewModel,
                    equipoIdInicial = entry.arguments?.getLong("equipoId") ?: 0L
                )
            }
            composable(Routes.HISTORIAL) {
                HistorialScreen(navController = navController, viewModel = viewModel, pruebas = pruebas)
            }
            composable(Routes.EQUIPOS) {
                EquiposScreen(navController = navController, viewModel = equipoViewModel)
            }
            composable(Routes.NUEVO_EQUIPO) {
                NuevoEquipoScreen(navController = navController, viewModel = equipoViewModel)
            }
            composable(
                route = Routes.EDITAR_EQUIPO,
                arguments = listOf(navArgument("equipoId") { type = NavType.LongType })
            ) { entry ->
                NuevoEquipoScreen(
                    navController = navController,
                    viewModel = equipoViewModel,
                    equipoId = entry.arguments?.getLong("equipoId") ?: 0L
                )
            }
            composable(
                route = Routes.DETALLE_EQUIPO,
                arguments = listOf(navArgument("equipoId") { type = NavType.LongType })
            ) { entry ->
                DetalleEquipoScreen(
                    navController = navController,
                    viewModel = equipoViewModel,
                    equipoId = entry.arguments?.getLong("equipoId") ?: 0L
                )
            }
            composable(
                route = Routes.PROTOCOLO,
                arguments = listOf(navArgument("pruebaId") { type = NavType.LongType })
            ) { entry ->
                ProtocoloScreen(
                    navController = navController,
                    viewModel = viewModel,
                    pruebaId = entry.arguments?.getLong("pruebaId") ?: 0L
                )
            }
        }
    }
}

class LoginViewModelFactory(private val repository: InduztekRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LoginViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}