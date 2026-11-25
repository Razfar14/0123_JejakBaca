package com.example.myapplication.ui.navigasi


import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.myapplication.data.repository.ReadingRepository
import com.example.myapplication.ui.screen.auth.LoginScreen
import com.example.myapplication.ui.screen.home.HomeScreen
import com.example.myapplication.ui.screen.home.ReadingFormScreen
import com.example.myapplication.viewmodel.AppViewModelFactory
import com.example.myapplication.viewmodel.ReadingFormViewModel
import com.example.myapplication.viewmodel.ReadingViewModel

@Composable
fun AppNavGraph(
    repository: ReadingRepository,
    isLoggedIn: Boolean
) {
    val navController = rememberNavController()
    val factory = remember(repository) { AppViewModelFactory(repository) }

    // Jika belum login, langsung tampilkan layar Login
    if (!isLoggedIn) {
        LoginScreen(repository = repository)
        return
    }

    val bottomItems = listOf(
        Triple(Screen.Home, "Bacaan", Icons.Default.Home),
        Triple(Screen.Forum, "Forum", Icons.Default.Forum),
        Triple(Screen.News, "Berita", Icons.Default.Newspaper)
    )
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
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                val vm: ReadingViewModel = viewModel(factory = factory)
                HomeScreen(
                    viewModel = vm,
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

            composable(Screen.Forum.route) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Forum Penggemar (Siap dikembangkan)")
                }
            }

            composable(Screen.News.route) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Berita & Rekomendasi Admin (Siap dikembangkan)")
                }
            }
        }
    }
}