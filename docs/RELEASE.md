# Publicar el tag v1.0.0

```bash
# 1. Compilar y probar
mvn clean test

# 2. Subir todo
git add .
git commit -m "fix: corregir compilación, agregar Docker, pruebas, cobertura e informe QA"
git push origin main

# 3. Crear y subir el tag
git tag -a v1.0.0 -m "BellaSoft API v1.0.0"
git push origin v1.0.0
```

Luego en GitHub → *Releases → Draft a new release* → elige `v1.0.0` → adjunta el informe QA, la cobertura y el enlace del video.
Verificar: `git ls-remote --tags origin` debe listar `refs/tags/v1.0.0`.
