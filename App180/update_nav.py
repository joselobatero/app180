import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/MainNavigationScreen.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

target_imports = '''import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*'''
replacement_imports = '''import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material3.*'''
code = code.replace(target_imports, replacement_imports)

target_nav = '''                NavigationBarItem(
                    selected = currentRoute == "resources",
                    onClick = { navController.navigate("resources") { popUpTo(navController.graph.startDestinationId) { saveState = true } ; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(Icons.Default.LibraryBooks, contentDescription = "Recursos") },
                    label = { Text("Recursos") },
                    colors = NavigationBarItemDefaults.colors(selectedIconColor = accentGreen, selectedTextColor = accentGreen, indicatorColor = navColor)
                )'''
replacement_nav = '''                NavigationBarItem(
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
                )'''
code = code.replace(target_nav, replacement_nav)

target_host = '''            composable("resources") {
                ResourcesScreen()
            }'''
replacement_host = '''            composable("resources") {
                ResourcesScreen()
            }
            composable("process") {
                val selectedTheme = sharedPrefs.getString("selectedTheme", "Pausa y Calma (Oscuro)") ?: "Pausa y Calma (Oscuro)"
                ProcessScreen(selectedTheme = selectedTheme)
            }'''
code = code.replace(target_host, replacement_host)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
