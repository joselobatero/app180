import io

# Fix MainActivity
path_main = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/MainActivity.kt'
with io.open(path_main, 'r', encoding='utf-8') as f:
    code_main = f.read()

if not code_main.strip().endswith('}'):
    code_main += '\n}'

with io.open(path_main, 'w', encoding='utf-8') as f:
    f.write(code_main)

# Fix ResourcesScreen
path_res = 'C:/Users/jotae/Documents/DANY/LEGACY/180/App180/app/src/main/java/com/example/app180/ui/ResourcesScreen.kt'
with io.open(path_res, 'r', encoding='utf-8') as f:
    code_res = f.read()

code_res = code_res.replace('}\n                Column(modifier = Modifier.padding(16.dp)) {', '}\n            ) {\n                Column(modifier = Modifier.padding(16.dp)) {')

with io.open(path_res, 'w', encoding='utf-8') as f:
    f.write(code_res)
