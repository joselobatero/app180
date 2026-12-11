import io

path = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/service/TextMonitorService.kt'
with io.open(path, 'r', encoding='utf-8') as f:
    code = f.read()

target = """        // Skip scanning our own app and system UI to prevent infinite loops
        if (activePackage == "com.example.app180" || 
            activePackage == "com.android.systemui" || """

replacement = """        // Skip scanning our own app and system UI to prevent infinite loops
        if (activePackage == "com.legacy.app180" || 
            activePackage == "com.example.app180" || 
            activePackage == "com.android.systemui" || """

code = code.replace(target, replacement)

with io.open(path, 'w', encoding='utf-8') as f:
    f.write(code)
