# Informe QA · BellaSoft API v1.0.0

**Responsable:** Linda Camila Ruiz Ayala · **Ficha:** 3186695
**Fecha de ejecución:** ____/____/______ · **Entorno de producción:** <URL pública, ej. https://bellasoft-api.onrender.com>
**Commit / tag probado:** `v1.0.0`

> Completa las columnas *Resultado* y *Evidencia* después de ejecutar cada prueba (✅ pasó · ❌ falló). Pega la captura en `docs/evidencias/`.

## 1. Pruebas automáticas (`mvn clean test`)

| ID | Clase de prueba | Qué valida | Esperado | Resultado |
|----|-----------------|-----------|----------|-----------|
| U01 | `ApiErrorTest` | La clase `ApiError` guarda fecha, estado, error, mensaje y detalles | OK | |
| U02 | `ReporteResumenTest` | El DTO `ReporteResumen` expone sus datos | OK | |
| U03 | `GlobalExceptionHandlerTest` | 404, 400 y 409 con el formato `ApiError` | OK | |
| U04 | `TratamientoServiceTest` | Nombre duplicado → 409; sin categoría → 400; inexistente → 404; desactivar | OK | |
| U05 | `ReporteServiceTest` | `hasta < desde` → 400; cálculo de tarjetas; sin ingresos → 0 | OK | |
| U06 | `TratamientoControllerTest` | HTTP 200 / 201 / 204 / 400 / 404 / 409 sobre `/api/tratamientos` | OK | |
| U07 | `BellasoftApiApplicationTest` | Existe la clase de arranque | OK | |

**Resultado global:** Tests run: __ , Failures: __ , Errors: __ , Skipped: __ (pegar la salida de `mvn clean test`)
**Cobertura (JaCoCo, `target/site/jacoco/index.html`):** líneas __ % · ramas __ % · captura en `docs/evidencias/cobertura.png`

## 2. Pruebas funcionales con Postman contra producción

Colección: `docs/BellaSoft.postman_collection.json` · Entorno: `docs/BellaSoft.produccion.postman_environment.json` (baseUrl = enlace de producción, **no** localhost).
Ejecutar con *Runner* en orden y exportar el reporte.

| ID | Módulo | Caso | Petición | Código esperado | Código obtenido | Resultado |
|----|--------|------|----------|-----------------|-----------------|-----------|
| P01 | Pacientes | Listar pacientes | `GET /api/pacientes` | 2xx | | |
| P02 | Pacientes | Obtener paciente 1 | `GET /api/pacientes/1` | 2xx | | |
| P03 | Pacientes | Buscar por nombre o documento | `GET /api/pacientes/buscar?texto=laura` | 2xx | | |
| P04 | Pacientes | Crear paciente (201) | `POST /api/pacientes` | 201 | | |
| P05 | Pacientes | Crear paciente con documento repetido (409) | `POST /api/pacientes` | 409 | | |
| P06 | Pacientes | Crear paciente con datos inválidos (400) | `POST /api/pacientes` | 400 | | |
| P07 | Pacientes | Actualizar paciente creado (PUT) | `PUT /api/pacientes/{{pacienteId}}` | 2xx | | |
| P08 | Pacientes | Desactivar paciente creado (PATCH) | `PATCH /api/pacientes/{{pacienteId}}/desactivar` | 2xx | | |
| P09 | Pacientes | Eliminar paciente creado (204) | `DELETE /api/pacientes/{{pacienteId}}` | 204 | | |
| P10 | Pacientes | Paciente inexistente (404) | `GET /api/pacientes/9999` | 404 | | |
| P11 | Tratamientos | Listar tratamientos | `GET /api/tratamientos` | 2xx | | |
| P12 | Tratamientos | Solo activos | `GET /api/tratamientos/activos` | 2xx | | |
| P13 | Tratamientos | Crear tratamiento (201) | `POST /api/tratamientos` | 201 | | |
| P14 | Tratamientos | Crear con nombre repetido (409) | `POST /api/tratamientos` | 409 | | |
| P15 | Tratamientos | Crear con duración menor a 5 (400) | `POST /api/tratamientos` | 400 | | |
| P16 | Tratamientos | Desactivar tratamiento creado | `PATCH /api/tratamientos/{{tratamientoId}}/desactivar` | 2xx | | |
| P17 | Citas | Listar citas | `GET /api/citas` | 2xx | | |
| P18 | Citas | Citas de un día | `GET /api/citas/fecha/2026-07-19` | 2xx | | |
| P19 | Citas | Agendar cita (201) | `POST /api/citas` | 201 | | |
| P20 | Citas | Cita con cruce de horario (409) | `POST /api/citas` | 409 | | |
| P21 | Citas | Cita con hora fin anterior al inicio (400) | `POST /api/citas` | 400 | | |
| P22 | Citas | Cita con tratamiento inactivo (400) | `POST /api/citas` | 400 | | |
| P23 | Citas | Cancelar cita (PATCH) | `PATCH /api/citas/{{citaId}}/cancelar?motivo=Paciente no puede asistir` | 2xx | | |
| P24 | Facturación | Listar facturas | `GET /api/facturas` | 2xx | | |
| P25 | Facturación | Facturas de un paciente | `GET /api/facturas/paciente/1` | 2xx | | |
| P26 | Facturación | Crear factura (201) | `POST /api/facturas` | 201 | | |
| P27 | Facturación | Factura con total incorrecto (400) | `POST /api/facturas` | 400 | | |
| P28 | Facturación | Agregar detalle a la factura (201) | `POST /api/detalles-factura` | 201 | | |
| P29 | Facturación | Ver detalles de la factura | `GET /api/facturas/{{facturaId}}/detalles` | 2xx | | |
| P30 | Facturación | Pago parcial (queda 'Parcial') | `POST /api/pagos` | 2xx | | |
| P31 | Facturación | Pago que supera el saldo (400) | `POST /api/pagos` | 400 | | |
| P32 | Facturación | Pago restante (queda 'Pagada') | `POST /api/pagos` | 2xx | | |
| P33 | Facturación | Ver pagos de la factura | `GET /api/facturas/{{facturaId}}/pagos` | 2xx | | |
| P34 | Facturación | Anular factura con pagos (400) | `PATCH /api/facturas/{{facturaId}}/anular` | 400 | | |
| P35 | Usuarios y roles | Listar usuarios (sin contraseñas) | `GET /api/usuarios` | 2xx | | |
| P36 | Usuarios y roles | Listar roles con permisos | `GET /api/roles` | 2xx | | |
| P37 | Usuarios y roles | Crear usuario (201) | `POST /api/usuarios` | 201 | | |
| P38 | Usuarios y roles | Crear usuario con correo repetido (409) | `POST /api/usuarios` | 409 | | |
| P39 | Usuarios y roles | Desactivar usuario creado | `PATCH /api/usuarios/{{usuarioId}}/desactivar` | 2xx | | |
| P40 | Reportes | Resumen de julio 2026 | `GET /api/reportes/resumen?desde=2026-07-01&hasta=2026-07-31` | 2xx | | |
| P41 | Otros catálogos | Categorías | `GET /api/categorias-tratamiento` | 2xx | | |
| P42 | Otros catálogos | Historia clínica del paciente 2 | `GET /api/historias-clinicas/paciente/2` | 2xx | | |
| P43 | Otros catálogos | Tratamientos de pacientes | `GET /api/pacientes-tratamientos` | 2xx | | |
| P44 | Otros catálogos | Consentimientos | `GET /api/consentimientos` | 2xx | | |
| P45 | Otros catálogos | Sesiones | `GET /api/sesiones-tratamiento` | 2xx | | |
| P46 | Otros catálogos | Auditoría | `GET /api/auditoria` | 2xx | | |

## 3. Resumen

| Métrica | Valor |
|---------|-------|
| Casos automáticos ejecutados / aprobados | __ / __ |
| Casos Postman ejecutados / aprobados | __ / __ |
| Defectos encontrados | __ |
| Cobertura de líneas | __ % |

## 4. Defectos encontrados y corregidos

| # | Descripción | Causa | Corrección |
|---|-------------|-------|-----------|
| 1 | `mvn test` fallaba en `ReporteResumen` y `ApiError` | Eran `record` (Java 16+) y el entorno compilaba con un nivel de lenguaje menor | Se convirtieron en clases con getters; el JSON no cambia |
| 2 | Compilación dependía del procesador de anotaciones implícito de Lombok | JDK 23+ no lo activa solo | `maven-compiler-plugin` con `annotationProcessorPaths` y `release 17` |
| 3 | Colección Postman en el puerto 8080 y front en 8081 | Puertos distintos | Un solo puerto (8080, variable `PORT`) y `baseUrl` por entorno |
| 4 | Sin pruebas ni cobertura | — | JUnit 5 + Mockito + JaCoCo |
