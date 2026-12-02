# Plan de Monitoreo de Rendimiento y Salud — Clinivet Arias

## 1. Objetivo
Garantizar la disponibilidad, observabilidad y rendimiento del backend (`clinivet-arias-backend`) mediante logs estructurados, verificación continua de salud y métricas de JVM/HTTP.

## 2. Herramientas Configuradas
- **Logback (`src/main/resources/logback-spring.xml`):**
  - Salida estructurada en consola y archivo (`logs/clinivet-arias.log`).
  - Rotación diaria y por tamaño (`10MB` por archivo, retención de `30` días, límite total `300MB`).
  - Niveles: `DEBUG` para `com.clinivet.arias`, `INFO` para `root`, `WARN` para `org.hibernate.SQL`.
- **Spring Boot Actuator (`pom.xml`, `application.yml`, `SecurityConfig.java`):**
  - `GET /actuator/health` (Público): Estado general de la aplicación y conexión a PostgreSQL.
  - `GET /actuator/info` (Público): Metadatos de versión del servicio.
  - `GET /actuator/metrics` (Solo `ADMINISTRADOR`): Métricas en tiempo real de JVM, CPU, hilos y peticiones HTTP.

## 3. Métricas Clave y Umbrales
| Métrica | Endpoint / Origen | Umbral Normal | Acción ante Alerta |
| :--- | :--- | :--- | :--- |
| Estado de Salud y BD | `/actuator/health` | `status: UP` | Reinicio de servicio / revisión de conexión Supabase |
| Uso de Memoria Heap JVM | `/actuator/metrics/jvm.memory.used` | `< 80%` del máximo | Revisar fugas o ajustar `-Xmx` |
| Uso de CPU del Proceso | `/actuator/metrics/process.cpu.usage` | `< 75%` sostenido | Escalar instancia o revisar consultas lentas |
| Latencia HTTP | `/actuator/metrics/http.server.requests` | `< 500 ms` p95 | Optimizar consultas JPQL / índices |
| Tasa de Errores 5xx | Logs (`ERROR`) / métricas HTTP | `0%` | Inspeccionar `logs/clinivet-arias.log` |
