import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/BlockActivity.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

target = """        // Immersive Mode: Hide Status and Navigation bars
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())"""

replacement = """        // Immersive Mode: Hide Status and Navigation bars
        try {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
            windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        } catch (e: Exception) {
            e.printStackTrace()
        }"""

code = code.replace(target, replacement)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
