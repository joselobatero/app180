package com.example.app180.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.app180.data.UserProfile

@Composable
fun MainNavigationScreen(profile: UserProfile?, onPanic: () -> Unit) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val sharedPrefs = context.getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)

    // Unified Theme Support
    val isDark = sharedPrefs.getBoolean("isDarkMode", false)
    val bgColor = if (isDark) Color(0xFF000000) else Color(0xFFF0F2F5)
    val navColor = if (isDark) Color(0xFF1E293B) else Color(0xFFFFFFFF)
    val textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val accentGreen = Color(0xFF34D399)

    Scaffold(
        floatingActionButton = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            if (navBackStackEntry?.destination?.route == "home") {
                ExtendedFloatingActionButton(
                    onClick = onPanic,
                    containerColor = Color(0xFFEF4444),
                    contentColor = Color.White,
                    icon = { Icon(Icons.Default.Home, contentDescription = "SOS") },
                    text = { Text("SOS", fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) }
                )
            }
        },
        
        containerColor = bgColor,
        bottomBar = {
            NavigationBar(
                containerColor = navColor,
                contentColor = textPrimary
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                NavigationBarItem(
                    selected = currentRoute == "home",
                    onClick = { navController.navigate("home") { popUpTo(navController.graph.startDestinationId) { saveState = true } ; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
                    label = { Text("Inicio") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = accentGreen, selectedTextColor = accentGreen, indicatorColor = navColor)
                )
                NavigationBarItem(
                    selected = currentRoute == "resources",
                    onClick = { navController.navigate("resources") { popUpTo(navController.graph.startDestinationId) { saveState = true } ; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(Icons.Default.LibraryBooks, contentDescription = "Recursos") },
                    label = { Text("Recursos") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = accentGreen, selectedTextColor = accentGreen, indicatorColor = navColor)
                )
                NavigationBarItem(
                    selected = currentRoute == "process",
                    onClick = { navController.navigate("process") { popUpTo(navController.graph.startDestinationId) { saveState = true } ; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(Icons.Default.TrackChanges, contentDescription = "Mi Proceso") },
                    label = { Text("Proceso") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = accentGreen, selectedTextColor = accentGreen, indicatorColor = navColor)
                )
                NavigationBarItem(
                    selected = currentRoute == "community",
                    onClick = { navController.navigate("community") { popUpTo(navController.graph.startDestinationId) { saveState = true } ; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(Icons.Default.Forum, contentDescription = "Comunidad") },
                    label = { Text("Comunidad") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = accentGreen, selectedTextColor = accentGreen, indicatorColor = navColor)
                )
                NavigationBarItem(
                    selected = currentRoute == "profile",
                    onClick = { navController.navigate("profile") { popUpTo(navController.graph.startDestinationId) { saveState = true } ; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                    label = { Text("Perfil") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = accentGreen, selectedTextColor = accentGreen, indicatorColor = navColor)
                )
            }
        }
    ) { innerPadding ->
        NavHost(navController = navController, startDestination = "home", modifier = Modifier.padding(innerPadding)) {
            composable("home") {
                DashboardScreen(profile = profile, onPanic = onPanic) { navController.navigate("devotional") }
            }
            composable("resources") {
                ResourcesScreen()
            }
            composable("process") {
                val selectedTheme = sharedPrefs.getString("selectedTheme", "Pausa y Calma (Oscuro)") ?: "Pausa y Calma (Oscuro)"
                ProcessScreen(selectedTheme = selectedTheme)
            }
            composable("profile") {
                ProfileScreen(profile) {
                    navController.navigate("home") { popUpTo("home") { inclusive = true } }
                }
            }
            composable("devotional") {
                DevotionalScreen(
                    onBack = { navController.popBackStack() },
                    onComplete = { 
                        navController.navigate("home") { popUpTo("home") { inclusive = true } } 
                    }
                )
            }
            composable("community") {
                CommunityScreen(
                    onNavigateToThread = { postId -> navController.navigate("thread/$postId") }
                )
            }
            composable("thread/{postId}") { backStackEntry ->
                val postId = backStackEntry.arguments?.getString("postId") ?: ""
                ThreadScreen(
                    postId = postId,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
