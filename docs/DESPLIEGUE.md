# Despliegue en producción (con Docker)

## 1. Probar localmente con Docker
```bash
cp .env.example .env
docker compose up --build
# API:     http://localhost:8080/api/categorias-tratamiento
# Swagger: http://localhost:8080/swagger-ui.html
```

## 2. Publicar (ejemplo Render + base de datos MySQL en la nube)
La API necesita **MySQL**. Render no ofrece MySQL gestionado; usa uno gratuito/barato (Aiven, Railway, FreeSQLDatabase, PlanetScale-compatible…) e importa `database/bellasoft.sql`.

1. Crea la base MySQL en la nube y ejecuta `database/bellasoft.sql` (Workbench o `mysql -h HOST -u USER -p < database/bellasoft.sql`).
2. En Render: **New → Web Service → Build from a Dockerfile** y conecta el repositorio de GitHub.
3. Variables de entorno:

| Variable | Valor |
|----------|-------|
| `DB_URL` | `jdbc:mysql://HOST:PUERTO/bellasoft?useSSL=true&serverTimezone=America/Bogota` |
| `DB_USER` | usuario de la base |
| `DB_PASSWORD` | clave de la base |

(`PORT` lo define la plataforma; la app ya lo lee.)
4. Cuando termine el despliegue, abre `https://TU-API/api/categorias-tratamiento` y `https://TU-API/swagger-ui.html`.
5. Escribe esa URL en el README (sección *Producción*), en `docs/BellaSoft.produccion.postman_environment.json` y en `api.js` del front.

> Alternativa: cualquier VPS con Docker → `docker compose up -d --build`.
