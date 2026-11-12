package com.example.myapp1.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapp1.data.TokenDataStore
import com.example.myapp1.data.local.database.AppDatabase
import com.example.myapp1.ui.components.Header
import com.example.myapp1.ui.screen.AgendarScreen
import com.example.myapp1.ui.screen.CatalogScreen
import com.example.myapp1.ui.screen.ComoLlegarScreen
import com.example.myapp1.ui.screen.DetalleServicioScreen
import com.example.myapp1.ui.screen.EscanearScreen
import com.example.myapp1.ui.screen.LoginScreen
import com.example.myapp1.ui.screen.PerfilScreen
import com.example.myapp1.ui.screen.RegisterScreen
import com.example.myapp1.ui.screen.construirCatalogo
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.viewmodel.CatalogoViewModel

private object Rutas {
    const val CATALOGO = "catalogo"
    const val AGENDAR = "agendar"
    const val PERFIL = "perfil"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val COMO_LLEGAR = "como_llegar"
    const val DETALLE = "detalle/{id}"   // CAMBIO: antes era detalle/{nombre}

    const val ESCANEAR = "escanear"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabCatalogo = Tab(Rutas.CATALOGO, "Catálogo", Icons.Filled.Home)
private val tabAgendar = Tab(Rutas.AGENDAR, "Agendar hora", Icons.Filled.DateRange)
private val tabPerfil = Tab(Rutas.PERFIL, "Perfil", Icons.Filled.Person)

private val tabEscanear = Tab(Rutas.ESCANEAR, "Escanear QR", Icons.Filled.Search)

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val catalogoViewModel: CatalogoViewModel = viewModel()
    val context = LocalContext.current

    // Sesión: hay token guardado = logueado
    val token by TokenDataStore.getToken(context).collectAsState(initial = null)
    val isLoggedIn = token != null

    // Usuario guardado en Room al iniciar sesión o registrarse (el id viene del backend)
    val usuarioFlow = remember { AppDatabase.getDatabase(context).usuarioDao().usuarioActual() }
    val usuario by usuarioFlow.collectAsState(initial = null)

    // rol guardado al iniciar sesión
    val roles by TokenDataStore.getRoles(context).collectAsState(initial = emptyList())
    val isStaff = "STAFF" in roles

    // staff: escanea QR / cliente logueado: agenda / sin sesión: catalogo y agendar
    val tabs = if (isStaff) listOf(tabCatalogo, tabEscanear, tabPerfil)
    else if (isLoggedIn) listOf(tabCatalogo, tabAgendar, tabPerfil)
    else listOf(tabCatalogo, tabAgendar)

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBars = currentRoute in tabs.map { it.route }

    fun goToTab(route: String) {
        navController.navigate(route) {
            popUpTo(Rutas.CATALOGO)
            launchSingleTop = true
        }
    }

    Scaffold(
        containerColor = Paleta.Crema,
        contentColor = Paleta.Texto,
        topBar = { if (showBars) Header(title = "EasyHair") },
        bottomBar = {
            if (showBars) {
                NavigationBar(containerColor = Paleta.Crema) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                if (tab.route == Rutas.AGENDAR && !isLoggedIn) {
                                    navController.navigate(Rutas.LOGIN)
                                } else {
                                    goToTab(tab.route)
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Paleta.Morado,
                                selectedTextColor = Paleta.Morado,
                                indicatorColor = Paleta.Morado.copy(alpha = 0.15f),
                                unselectedIconColor = Color.Gray,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.CATALOGO,   // Catálogo es la pantalla principal
            modifier = Modifier.padding(padding),
            // animación al cambiar de pantalla: la nueva aparece y la anterior se desvanece
            enterTransition = { fadeIn(animationSpec = tween(400)) },
            exitTransition = { fadeOut(animationSpec = tween(400)) }
        ) {
            composable(Rutas.CATALOGO) {
                CatalogScreen(
                    viewModel = catalogoViewModel,
                    // CAMBIO: se navega con el id que viene de la API
                    onItemClick = { item ->
                        item.id?.let { id -> navController.navigate("detalle/$id") }
                    },
                    onComoLlegar = { navController.navigate(Rutas.COMO_LLEGAR) }
                )
            }

            composable(
                route = Rutas.DETALLE,
                // CAMBIO: el argumento ahora es un Long llamado "id"
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id")
                val servicios by catalogoViewModel.servicios.collectAsState()
                // CAMBIO: se busca por id en lo que viene de la API
                val item = construirCatalogo(servicios).flatMap { it.items }
                    .firstOrNull { it.id == id }
                if (item != null) {
                    DetalleServicioScreen(
                        item = item,
                        onBack = { navController.popBackStack() },
                        onAgendar = {
                            // Misma regla que la pestaña: el login se pide recién al agendar
                            if (isLoggedIn) goToTab(Rutas.AGENDAR)
                            else navController.navigate(Rutas.LOGIN)
                        }
                    )
                }
            }

            composable(Rutas.AGENDAR) {
                // el id real viene de Room; se espera a que esté cargado
                usuario?.let { u ->
                    AgendarScreen(
                        usuarioId = u.id,
                        onReservaExitosa = { navController.navigate(Rutas.COMO_LLEGAR) }
                    )
                }
            }

            composable(Rutas.PERFIL) {
                usuario?.let { u ->
                    PerfilScreen(
                        usuarioId = u.id,
                        onLoggedOut = { goToTab(Rutas.CATALOGO) },
                        onComoLlegar = { navController.navigate(Rutas.COMO_LLEGAR) }
                    )
                }
            }

            composable(Rutas.LOGIN) {
                LoginScreen(
                    // el staff va a escanear, el cliente a agendar
                    onLoginSuccess = { rol ->
                        val destino = if (rol == "STAFF") Rutas.ESCANEAR else Rutas.AGENDAR
                        navController.navigate(destino) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Rutas.REGISTRO) }
                )
            }
            composable(Rutas.ESCANEAR) {
                EscanearScreen()
            }

            composable(Rutas.COMO_LLEGAR) {
                ComoLlegarScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Rutas.REGISTRO) {
                RegisterScreen(
                    // el registro ya guardó el token y el usuario: entra directo como cliente
                    onRegistered = {
                        navController.navigate(Rutas.AGENDAR) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}