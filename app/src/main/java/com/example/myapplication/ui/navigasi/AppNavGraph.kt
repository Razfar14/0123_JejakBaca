package com.example.myapplication.ui.navigasi

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.ReadingRepository
import com.example.myapplication.model.User
import com.example.myapplication.model.UserRole
import com.example.myapplication.ui.screen.auth.LoginScreen
import com.example.myapplication.ui.screen.auth.RegisterScreen
import com.example.myapplication.ui.screen.home.HomeScreen
import com.example.myapplication.ui.screen.home.ReadingFormScreen
import com.example.myapplication.viewmodel.AppViewModelFactory
import com.example.myapplication.viewmodel.AuthViewModel
import com.example.myapplication.viewmodel.ReadingFormViewModel
import com.example.myapplication.viewmodel.ReadingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavGraph(
    readingRepository: ReadingRepository,
    authRepository: AuthRepository,
    isLoggedIn: Boolean,
    currentUser: User?
) {
    val factory = remember(readingRepository, authRepository) {
        AppViewModelFactory(readingRepository, authRepository)
    }

    // Jika belum login, jalankan NavHost khusus Autentikasi (Login & Register)
    if (!isLoggedIn) {
        val authNavController = rememberNavController()
        val authViewModel: AuthViewModel = viewModel(factory = factory)
        NavHost(
            navController = authNavController,
            startDestination = Screen.Login.route
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    viewModel = authViewModel,
                    onNavigateToRegister = {
                        authNavController.navigate(Screen.Register.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    viewModel = authViewModel,
                    onNavigateToLogin = {
                        authNavController.popBackStack()
                    }
                )
            }
        }
        return
    }

    val isAdmin = currentUser?.role == UserRole.ADMIN

    // Reset NavHost saat berganti akun/role agar startDestination & back stack selalu bersih
    key(currentUser?.id, isAdmin) {
        val navController = rememberNavController()
        val authViewModel: AuthViewModel = viewModel(factory = factory)

        // Role-Based Bottom Navigation:
        // - Reader: Bacaan (pribadi), Forum, Berita
        // - Admin: Kurasi Berita & Moderasi Forum (tanpa akses catatan pribadi user)
        val bottomItems = if (isAdmin) {
            listOf(
                Triple(Screen.News, "Kurasi Berita", Icons.Default.Newspaper),
                Triple(Screen.Forum, "Moderasi Forum", Icons.Default.Forum)
            )
        } else {
            listOf(
                Triple(Screen.Home, "Bacaan", Icons.Default.Home),
                Triple(Screen.Forum, "Forum", Icons.Default.Forum),
                Triple(Screen.News, "Berita", Icons.Default.Newspaper)
            )
        }

        val startDestination = if (isAdmin) Screen.News.route else Screen.Home.route
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        Scaffold(
            bottomBar = {
                if (currentRoute in bottomItems.map { it.first.route }) {
                    NavigationBar {
                        bottomItems.forEach { (screen, label, icon) ->
                            NavigationBarItem(
                                selected = currentRoute == screen.route,
                                onClick = {
                                    navController.navigate(screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Icon(icon, contentDescription = label) },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding)
            ) {
                if (!isAdmin) {
                    composable(Screen.Home.route) {
                        val vm: ReadingViewModel = viewModel(factory = factory)
                        HomeScreen(
                            viewModel = vm,
                            currentUser = currentUser,
                            onAddClick = { navController.navigate(Screen.ReadingForm.createAddRoute()) },
                            onItemClick = { id -> navController.navigate(Screen.ReadingForm.createEditRoute(id)) }
                        )
                    }

                    composable(
                        route = Screen.ReadingForm.route,
                        arguments = listOf(
                            navArgument("readingId") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->
                        val readingId = backStackEntry.arguments?.getString("readingId")
                        val vm: ReadingFormViewModel = viewModel(factory = factory)
                        ReadingFormScreen(
                            readingId = readingId,
                            viewModel = vm,
                            onNavigateBack = { navController.popBackStack() }
                        )
                    }
                }

                composable(Screen.Forum.route) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(if (isAdmin) "Moderasi Forum" else "Forum Penggemar")
                                },
                                actions = {
                                    if (isAdmin) {
                                        TextButton(onClick = { authViewModel.logout() }) {
                                            Text("Keluar")
                                        }
                                    }
                                }
                            )
                        }
                    ) { pad ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(pad)
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Forum,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (isAdmin) {
                                    "Panel Moderasi Forum (${currentUser?.username ?: "Admin"})"
                                } else {
                                    "Forum Penggemar JejakBaca"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Akan diisi pada Tahap 3 (CRUDS Forum Penggemar & Moderasi Admin).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                composable(Screen.News.route) {
                    Scaffold(
                        topBar = {
                            TopAppBar(
                                title = {
                                    Text(if (isAdmin) "Kurasi Berita & Rekomendasi" else "Berita & Rekomendasi")
                                },
                                actions = {
                                    if (isAdmin) {
                                        TextButton(onClick = { authViewModel.logout() }) {
                                            Text("Keluar")
                                        }
                                    }
                                }
                            )
                        }
                    ) { pad ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(pad)
                                .padding(24.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = if (isAdmin) Icons.Default.AdminPanelSettings else Icons.Default.Newspaper,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = if (isAdmin) {
                                    "Mode Admin: ${currentUser?.username ?: "Admin"} — Kurasi Bacaan Viral"
                                } else {
                                    "Berita & Rekomendasi Admin"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = if (isAdmin) {
                                    "Admin mengelola berita/rekomendasi & moderasi forum tanpa mengakses catatan pribadi Reader.\nAkan diisi pada Tahap 4."
                                } else {
                                    "Akan diisi pada Tahap 4 (Read & Search Berita/Rekomendasi Admin)."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
