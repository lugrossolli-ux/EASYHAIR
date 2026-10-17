package com.example.myapp1.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapp1.data.TokenDataStore
import com.example.myapp1.ui.components.Header
import com.example.myapp1.ui.screen.AgendarScreen
import com.example.myapp1.ui.screen.CatalogScreen
import com.example.myapp1.ui.screen.ComoLlegarScreen
import com.example.myapp1.ui.screen.LoginScreen
import com.example.myapp1.ui.screen.PerfilScreen
import com.example.myapp1.ui.screen.RegisterScreen

private object Rutas {
    const val CATALOGO = "catalogo"
    const val AGENDAR = "agendar"
    const val PERFIL = "perfil"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val COMO_LLEGAR = "como_llegar"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabCatalogo = Tab(Rutas.CATALOGO, "Catálogo", Icons.Filled.Home)
private val tabAgendar = Tab(Rutas.AGENDAR, "Agendar hora", Icons.Filled.DateRange)
private val tabPerfil = Tab(Rutas.PERFIL, "Perfil", Icons.Filled.Person)

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Sesión: hay token guardado = logueado
    val token by TokenDataStore.getToken(context).collectAsState(initial = null)
    val isLoggedIn = token != null

    // El login no tiene botón propio: solo se pide al presionar "Agendar hora".
    // Perfil aparece recién cuando hay sesión iniciada.
    val tabs = if (isLoggedIn) listOf(tabCatalogo, tabAgendar, tabPerfil)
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
        topBar = { if (showBars) Header(title = "EasyHair") },
        bottomBar = {
            if (showBars) {
                NavigationBar {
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
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Rutas.CATALOGO,   // Catálogo es la pantalla principal
            modifier = Modifier.padding(padding)
        ) {
            composable(Rutas.CATALOGO) { CatalogScreen() }

            composable(Rutas.AGENDAR) {
                val usuarioId = token?.removePrefix("local-")?.toIntOrNull() ?: 0
                AgendarScreen(
                    usuarioId = usuarioId,
                    onReservaExitosa = { navController.navigate(Rutas.COMO_LLEGAR) }
                )
            }

            composable(Rutas.PERFIL) {
                val usuarioId = token?.removePrefix("local-")?.toIntOrNull() ?: 0
                PerfilScreen(
                    usuarioId = usuarioId,
                    onLoggedOut = { goToTab(Rutas.CATALOGO) },
                    onComoLlegar = { navController.navigate(Rutas.COMO_LLEGAR) }
                )
            }

            composable(Rutas.LOGIN) {
                LoginScreen(
                    // Tras iniciar sesión se continúa a Agendar (único camino al login)
                    onLoginSuccess = {
                        navController.navigate(Rutas.AGENDAR) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = { navController.navigate(Rutas.REGISTRO) }
                )
            }

            composable(Rutas.COMO_LLEGAR) {
                ComoLlegarScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Rutas.REGISTRO) {
                RegisterScreen(
                    onRegistered = { navController.popBackStack() }  // vuelve al login
                )
            }
        }
    }
}