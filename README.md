# BellaSoft API

API REST del sistema de gestión para clínica estética **BellaSoft**, hecha con **Spring Boot + JPA + MySQL**.
Es el backend del front (HTML/CSS/JS → React) del proyecto.

**Aprendiz:** Linda Camila Ruiz Ayala · **Ficha:** 3186695

## Tecnologías
Java 17+ · Spring Boot 3.5 · Spring Data JPA (Hibernate) · MySQL 8 · Lombok · Bean Validation · Swagger (springdoc) · BCrypt

## Arquitectura (por capas)

```
Postman / Front  ──HTTP/JSON──▶  Controller  ──▶  Service  ──▶  Repository  ──JPA──▶  MySQL
                                 (rutas)          (reglas)      (consultas)           (tablas = Entity)
```

| Capa | Paquete | Qué hace |
|------|---------|----------|
| Modelo | `model` | Una `@Entity` por tabla (16 tablas) con sus validaciones |
| Repositorio | `repository` | Interfaces `JpaRepository`: acceso a datos sin escribir SQL |
| Servicio | `service` | Reglas de negocio y validaciones |
| Controlador | `controller` | Endpoints REST (`@RestController`) |
| Excepciones | `exception` | Errores → JSON con el código HTTP correcto (400, 404, 409) |
| Config | `config` | CORS para el front, BCrypt, Swagger |

## Cómo ejecutarla

1. **Base de datos:** en MySQL ejecuta `database/bellasoft.sql` (Workbench: *File → Open SQL Script → ⚡*, o phpMyAdmin → Importar).
   Si ya la habías importado antes, primero `DROP DATABASE bellasoft;` para evitar duplicados.
2. **Conexión:** en `src/main/resources/application.properties` está `root` sin clave. Si tu MySQL tiene clave:
   define las variables de entorno `DB_USER` y `DB_PASSWORD` (o edita el archivo).
3. **Arrancar:** abre el proyecto en NetBeans / IntelliJ / VS Code y ejecuta `BellasoftApiApplication`, o desde la terminal:
   ```
   mvn spring-boot:run
   ```
4. **Probar:**
   - Swagger (documentación interactiva): <http://localhost:8080/swagger-ui.html>
   - Postman: *Import* → `docs/BellaSoft.postman_collection.json` y ejecuta las carpetas en orden.

> Si Lombok da error con un JDK muy nuevo, sube `lombok.version` en el `pom.xml` y activa el procesamiento de anotaciones en el IDE.

## Producción, Docker y calidad

- **API en producción:** `https://TU-API-PUBLICA` ← reemplaza por tu enlace · Swagger: `/swagger-ui.html`
- **Docker:** `cp .env.example .env && docker compose up --build` (MySQL + API en el puerto 8080). Detalles en `docs/DESPLIEGUE.md`.
- **Pruebas y cobertura:** `mvn clean test` → informe en `target/site/jacoco/index.html`.
- **Informe QA:** `docs/INFORME_QA.md` · **Postman:** `docs/BellaSoft.postman_collection.json` con entornos Local y Producción.
- **Release:** `v1.0.0` (ver `docs/RELEASE.md`) · **Video:** `docs/GUION_VIDEO.md`.
- Puerto único: **8080** (variable `PORT`).

## Endpoints

Todos devuelven y reciben JSON. CRUD estándar en cada recurso: `GET /`, `GET /{id}`, `POST /`, `PUT /{id}`, `DELETE /{id}`.

| Recurso | Ruta base | Extras |
|---------|-----------|--------|
| Pacientes | `/api/pacientes` | `GET /buscar?texto=` · `PATCH /{id}/desactivar` |
| Historias clínicas | `/api/historias-clinicas` | `GET /paciente/{idPaciente}` |
| Tratamientos | `/api/tratamientos` | `GET /activos` · `PATCH /{id}/desactivar` |
| Categorías | `/api/categorias-tratamiento` | |
| Tratamientos del paciente | `/api/pacientes-tratamientos` | |
| Consentimientos | `/api/consentimientos` | |
| Citas | `/api/citas` | `GET /fecha/{aaaa-mm-dd}` · `PATCH /{id}/cancelar?motivo=` |
| Sesiones | `/api/sesiones-tratamiento` | |
| Facturas | `/api/facturas` | `GET /paciente/{id}` · `GET /{id}/detalles` · `GET /{id}/pagos` · `PATCH /{id}/anular` |
| Detalle de factura | `/api/detalles-factura` | |
| Pagos | `/api/pagos` | solo crear, consultar y eliminar (un pago no se edita) |
| Usuarios | `/api/usuarios` | `PATCH /{id}/desactivar` |
| Roles / Permisos | `/api/roles` · `/api/permisos` | el rol incluye su lista de permisos |
| Reportes | `/api/reportes/resumen?desde=&hasta=` | tarjetas, ingresos por tratamiento y citas por estado |
| Auditoría | `/api/auditoria` | solo crear y consultar (un log no se modifica) |

### Cómo se envían las relaciones
Una relación se envía **solo con su id**; la API verifica que exista y devuelve 404 si no:

```json
POST /api/citas
{
  "paciente":    { "idPaciente": 2 },
  "tratamiento": { "idTratamiento": 1 },
  "profesional": { "idUsuario": 4 },
  "fecha": "2026-07-21",
  "horaInicio": "09:00",
  "horaFin": "10:00"
}
```

`PUT` reemplaza el registro completo: los campos que no envíes quedan vacíos.

## Reglas de negocio (capa Service)
Son las mismas validaciones que ya tenía `script.js`, ahora garantizadas en el servidor:

- **Citas:** hora fin > hora inicio · sin cruce de horario del mismo profesional (409) · tratamiento y paciente activos · el profesional debe tener rol *Profesional* y estar activo.
- **Tratamientos:** nombre único · duración mínima 5 min · precio ≥ 0.
- **Pacientes:** documento único (tipo + número) · la edad se calcula desde la fecha de nacimiento.
- **Facturas:** número único · `total = subtotal − descuento + impuesto` · descuento ≤ subtotal.
- **Detalle:** `subtotal = cantidad × precio unitario` · no se edita una factura anulada.
- **Pagos:** no superan el saldo · la factura pasa sola de *Pendiente → Parcial → Pagada* · no se paga una factura anulada.
- **Usuarios:** correo único · la contraseña llega en `password`, se guarda cifrada con **BCrypt** y nunca se devuelve.

## Formato de errores
```json
{ "fecha": "...", "estado": 409, "error": "Conflict",
  "mensaje": "Ese horario se cruza con otra cita del profesional.", "detalles": [] }
```
`400` datos inválidos o regla incumplida · `404` no existe · `409` duplicado / cruce / registro relacionado.

## Estructura
```
bellasoft-api/
├─ database/bellasoft.sql              ← script (DDL + datos de prueba + DML/DQL/TCL)
├─ docs/mer_bellasoft.png              ← diagrama entidad-relación
├─ docs/BellaSoft.postman_collection.json
└─ src/main/java/com/bellasoft/api/
   ├─ controller/  service/  repository/  model/  exception/  config/  dto/
```

## Control de versiones sugerido
```
git checkout -b feature/api-rest
git add .
git commit -m "feat: API REST de BellaSoft con Spring Boot"
git checkout main && git merge feature/api-rest && git push origin main
```
