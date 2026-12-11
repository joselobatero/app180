import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/MainActivity.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

code = code.replace('setContent {', '''val currentUser = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser
        setContent {
            androidx.compose.material3.MaterialTheme {
                if (currentUser != null) {
                    com.example.app180.ui.MainNavigationScreen(
                        profile = null,
                        onPanic = {
                            val prefs = getSharedPreferences("App180Prefs", android.content.Context.MODE_PRIVATE)
                            val phone = prefs.getString("accountabilityPhone", "") ?: ""
                            if (phone.isNotEmpty()) {
                                try {
                                    val uri = android.net.Uri.parse("https://api.whatsapp.com/send?phone=$phone&text=Hola, estoy a punto de ceder a la tentación y he activado el botón de SOS en la app 180. Por favor, ora por mí y contáctame.")
                                    val intent = Intent(Intent.ACTION_VIEW, uri)
                                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    startActivity(intent)
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    Toast.makeText(this@MainActivity, "Error abriendo WhatsApp.", Toast.LENGTH_SHORT).show()
                                }
                            }
                            val overlayManager = com.example.app180.ui.OverlayManager(this@MainActivity)
                            overlayManager.showBlockOverlay()
                        }
                    )
                } else {''', 1)

code = code.replace('                )\n            }\n        }\n    }\n}', '                )\n                }\n            }\n        }\n    }\n}')

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
