import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/OverlayManager.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

target = """        // Throttle warnings to once every 10 seconds to avoid annoyance
        val now = System.currentTimeMillis()
        if (now - lastWarningTime < 10000) return"""

replacement = """        // Throttle warnings to once every 60 seconds to avoid annoyance for legitimate use cases (e.g. Incognito for Web Dev)
        val now = System.currentTimeMillis()
        if (now - lastWarningTime < 60000) return"""

code = code.replace(target, replacement)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
