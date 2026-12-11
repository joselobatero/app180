import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/BlockScreen.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

target = """    LaunchedEffect(Unit) {
        var endTime = sharedPrefs.getLong("blockEndTime", 0L)
        if (endTime < System.currentTimeMillis()) {
            endTime = System.currentTimeMillis() + 420000L
            sharedPrefs.edit().putLong("blockEndTime", endTime).apply()
        }
        
        while (true) {
            val updatedEndTime = sharedPrefs.getLong("blockEndTime", 0L)
            val now = System.currentTimeMillis()
            val remaining = ((updatedEndTime - now) / 1000).toInt()
            if (remaining <= 0) {
                secondsRemaining = 0
                (context as? Activity)?.finish()
                break
            } else {
                secondsRemaining = remaining
            }
            delay(1000)
        }
    }"""

replacement = """    LaunchedEffect(Unit) {
        var endTime = sharedPrefs.getLong("blockEndTime", 0L)
        // Force a new block if it's already expired or about to expire
        if (endTime < System.currentTimeMillis() + 1000L) {
            endTime = System.currentTimeMillis() + 420000L
            sharedPrefs.edit().putLong("blockEndTime", endTime).commit()
        }
        
        while (true) {
            val updatedEndTime = sharedPrefs.getLong("blockEndTime", 0L)
            val now = System.currentTimeMillis()
            val remaining = ((updatedEndTime - now) / 1000).toInt()
            if (remaining <= 0) {
                secondsRemaining = 0
                (context as? Activity)?.finish()
                break
            } else {
                secondsRemaining = remaining
            }
            delay(1000)
        }
    }"""

code = code.replace(target, replacement)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
