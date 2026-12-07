# Guion del video demostrativo (5–7 min)

1. **Presentación (20 s):** nombre, ficha, qué es BellaSoft.
2. **Código (40 s):** estructura por capas, `Dockerfile` y `docker-compose.yml`.
3. **Compilación y pruebas (1 min):** `mvn clean test` → mostrar *BUILD SUCCESS* y abrir `target/site/jacoco/index.html`.
4. **Docker local (30 s):** `docker compose up --build` y abrir Swagger.
5. **Producción (2–3 min):** mostrar la URL pública en el navegador y en Postman (entorno *Produccion*) ejecutar: listar pacientes, crear paciente (201), documento repetido (409), datos inválidos (400), paciente inexistente (404), agendar cita y cruce de horario (409), factura + pago parcial → "Parcial" → pago restante → "Pagada", reporte resumen.
6. **Front (1 min):** abrir el front apuntando a la API pública y crear un paciente; mostrar que aparece en la base de datos.
7. **Release (20 s):** mostrar el tag `v1.0.0` en GitHub.
