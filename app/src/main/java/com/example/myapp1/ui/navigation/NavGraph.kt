package com.example.myapp1.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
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
import com.example.myapp1.ui.screen.AgendaHoyScreen
import com.example.myapp1.ui.screen.AgendarScreen
import com.example.myapp1.ui.screen.CatalogScreen
import com.example.myapp1.ui.screen.ComoLlegarScreen
import com.example.myapp1.ui.screen.DetalleServicioScreen
import com.example.myapp1.ui.screen.EscanearScreen
import com.example.myapp1.ui.screen.HistorialVentasScreen
import com.example.myapp1.ui.screen.InsumosScreen
import com.example.myapp1.ui.screen.LoginScreen
import com.example.myapp1.ui.screen.PerfilScreen
import com.example.myapp1.ui.screen.RegisterScreen
import com.example.myapp1.ui.screen.TurnosScreen
import com.example.myapp1.ui.screen.construirCatalogo
import com.example.myapp1.ui.theme.Paleta
import com.example.myapp1.viewmodel.CatalogoViewModel
import com.example.myapp1.viewmodel.StaffViewModel

private object Rutas {
    const val CATALOGO = "catalogo"
    const val AGENDAR = "agendar"
    const val PERFIL = "perfil"
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val COMO_LLEGAR = "como_llegar"
    const val DETALLE = "detalle/{id}"

    const val ESCANEAR = "escanear"

    // pantallas del staff
    const val AGENDA_HOY = "agenda_hoy"
    const val INSUMOS = "insumos"
    const val HISTORIAL = "historial"
    const val TURNOS = "turnos"
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

private val tabCatalogo = Tab(Rutas.CATALOGO, "Catálogo", Icons.Filled.Home)
private val tabAgendar = Tab(Rutas.AGENDAR, "Agendar hora", Icons.Filled.DateRange)
private val tabPerfil = Tab(Rutas.PERFIL, "Perfil", Icons.Filled.Person)

private val tabEscanear = Tab(Rutas.ESCANEAR, "Escanear", Icons.Filled.Search)
private val tabAgendaHoy = Tab(Rutas.AGENDA_HOY, "Agenda", Icons.Filled.DateRange)
private val tabInsumos = Tab(Rutas.INSUMOS, "Insumos", Icons.Filled.ShoppingCart)

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val catalogoViewModel: CatalogoViewModel = viewModel()
    // uno solo para todas las pantallas del staff (así el peluquero se busca una vez)
    val staffViewModel: StaffViewModel = viewModel()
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

    // si es staff, se busca qué peluquero es con su correo
    LaunchedEffect(isStaff, usuario?.email) {
        val u = usuario
        if (isStaff && u != null) staffViewModel.iniciar(u.email, u.id, u.name)
    }

    // staff: agenda, QR e insumos / cliente logueado: agenda / sin sesión: catalogo y agendar
    val tabs = if (isStaff) listOf(tabCatalogo, tabAgendaHoy, tabEscanear, tabInsumos, tabPerfil)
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
                    // se navega con el id que viene de la API
                    onItemClick = { item ->
                        item.id?.let { id -> navController.navigate("detalle/$id") }
                    },
                    onComoLlegar = { navController.navigate(Rutas.COMO_LLEGAR) }
                )
            }

            composable(
                route = Rutas.DETALLE,
                // el argumento es un Long llamado "id"
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                val id = entry.arguments?.getLong("id")
                val servicios by catalogoViewModel.servicios.collectAsState()
                // se busca por id en lo que viene de la API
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
                val u = usuario
                if (u != null) {
                    AgendarScreen(
                        usuarioId = u.id,
                        onReservaExitosa = { navController.navigate(Rutas.COMO_LLEGAR) }
                    )
                } else {
                    SesionPendiente(onReiniciar = { navController.navigate(Rutas.LOGIN) })
                }
            }

            composable(Rutas.PERFIL) {
                val u = usuario
                if (u != null) {
                    PerfilScreen(
                        usuarioId = u.id,
                        onLoggedOut = { goToTab(Rutas.CATALOGO) },
                        onComoLlegar = { navController.navigate(Rutas.COMO_LLEGAR) }
                    )
                } else {
                    SesionPendiente(onReiniciar = { navController.navigate(Rutas.LOGIN) })
                }
            }

            composable(Rutas.LOGIN) {
                LoginScreen(
                    // el staff va a su agenda de hoy, el cliente a agendar
                    onLoginSuccess = { rol ->
                        val destino = if (rol == "STAFF") Rutas.AGENDA_HOY else Rutas.AGENDAR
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

            // ---------- staff ----------
            composable(Rutas.AGENDA_HOY) {
                AgendaHoyScreen(
                    viewModel = staffViewModel,
                    onHistorial = { navController.navigate(Rutas.HISTORIAL) },
                    onTurnos = { navController.navigate(Rutas.TURNOS) }
                )
            }

            composable(Rutas.INSUMOS) {
                InsumosScreen(viewModel = staffViewModel)
            }

            composable(Rutas.HISTORIAL) {
                HistorialVentasScreen(
                    viewModel = staffViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Rutas.TURNOS) {
                TurnosScreen(
                    viewModel = staffViewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Rutas.COMO_LLEGAR) {
                ComoLlegarScreen(
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Rutas.REGISTRO) {
                RegisterScreen(
                    // el registro ya guardó el token y el usuario: entra directo
                    // (igual que en el login: el staff va a su agenda, el cliente a agendar)
                    onRegistered = { rol ->
                        val destino = if (rol == "STAFF") Rutas.AGENDA_HOY else Rutas.AGENDAR
                        navController.navigate(destino) {
                            popUpTo(Rutas.LOGIN) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

// Se muestra mientras se lee el usuario de Room. Si hay token pero el usuario no está
// (por ejemplo después de actualizar la base de datos), permite volver a iniciar sesión.
@Composable
private fun SesionPendiente(onReiniciar: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = Paleta.Morado)
        Text("Cargando tu sesión...", color = Color.Gray, modifier = Modifier.padding(top = 12.dp))
        TextButton(onClick = {
            // limpia la sesión guardada y lleva al login
            scope.launch {
                AppDatabase.getDatabase(context).usuarioDao().borrarTodos()
                TokenDataStore.clearToken(context)
                onReiniciar()
            }
        }) {
            Text("¿No carga? Vuelve a iniciar sesión", color = Paleta.Morado)
        }
    }
}
