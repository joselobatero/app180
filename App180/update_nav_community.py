import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/MainNavigationScreen.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

# Add imports
target_imports = '''import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*'''
replacement_imports = '''import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material3.*'''
code = code.replace(target_imports, replacement_imports)

# Add NavigationBarItem
target_nav = '''                NavigationBarItem(
                    selected = currentRoute == "process",
                    onClick = { navController.navigate("process") { popUpTo(navController.graph.startDestinationId) { saveState = true } ; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(Icons.Default.TrackChanges, contentDescription = "Mi Proceso") },
                    label = { Text("Proceso") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = accentGreen, selectedTextColor = accentGreen, indicatorColor = navColor)
                )'''

replacement_nav = '''                NavigationBarItem(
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
                )'''

code = code.replace(target_nav, replacement_nav)

# Add composables
target_host = '''            composable("devotional") {
                DevotionalScreen(
                    onBack = { navController.popBackStack() },
                    onComplete = { 
                        navController.navigate("home") { popUpTo("home") { inclusive = true } } 
                    }
                )
            }'''

replacement_host = '''            composable("devotional") {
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
            }'''

code = code.replace(target_host, replacement_host)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
