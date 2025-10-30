# EcoLogistics Integration Prototype

**Solución de integración empresarial para EcoLogistics S.A.**

## Descripción del Proyecto

Este proyecto implementa un **prototipo funcional de integración** que demuestra la modernización del flujo de envío de datos en EcoLogistics S.A. Actualmente los supervisores envían archivos CSV por correo; esta solución propone reemplazar este mecanismo con una **API RESTful documentada** que utiliza patrones clásicos de integración empresarial.

### Objetivo
1. Leer datos desde archivo CSV local (**patrón File Transfer**)
2. Transformar datos a formato JSON estandarizado (**patrón Transform**)
3. Exponer API REST documentada con OpenAPI
4. Demostrar transición de modelo tradicional a modelo moderno

---

## Stack Técnico (Opción A - Línea Base Oficial)

| Componente | Versión | Propósito |
|-----------|---------|----------|
| **Java** | 17 | Lenguaje de programación |
| **Maven** | 3.8+ | Herramienta de construcción |
| **Apache Camel** | 4.0.0 | Framework de integración |
| **Spring Boot** | 3.1.5 | Framework web |
| **Springdoc OpenAPI** | 2.1.0 | Documentación automática OpenAPI |

### Dependencias Principales
- `camel-spring-boot-starter`: Integración Camel con Spring Boot
- `camel-csv`: Procesamiento de archivos CSV
- `camel-file`: Monitoreo de archivos locales
- `camel-jackson`: Transformación JSON
- `spring-boot-starter-web`: Servidor REST
- `jackson-databind`: Serialización JSON

---

## Estructura del Proyecto

```
evaluacion-practica-ecologistics/
├── src/
│   ├── main/
│   │   ├── java/com/ecologistics/
│   │   │   ├── EcoLogisticsApplication.java      (Aplicación principal)
│   │   │   ├── model/
│   │   │   │   └── Envio.java                    (POJO - Modelo de datos)
│   │   │   ├── service/
│   │   │   │   └── EnvioService.java             (Lógica de negocio)
│   │   │   ├── controller/
│   │   │   │   └── EnvioController.java          (API REST)
│   │   │   └── camel/
│   │   │       └── EnviosCamelRoute.java         (Rutas Camel - patrones de integración)
│   │   └── resources/
│   │       └── application.yaml                  (Configuración)
├── pom.xml                                        (Definición Maven)
├── envios.csv                                     (Datos de entrada)
├── openapi.yaml                                   (Documentación OpenAPI)
├── postman_collection.json                        (Pruebas Postman)
├── README.md                                      (Este archivo)
└── reflexion.pdf                                  (Análisis y reflexión)
```

---

## Patrones de Integración Implementados

### 1. **File Transfer** (Patrón Clásico)
Ubicación: `src/main/java/com/ecologistics/camel/EnviosCamelRoute.java:28-50`

```java
// Monitorea archivo local envios.csv
from("file:./data?fileName=envios.csv&noop=true&readLock=none")
    .routeId("file-transfer-route")
    .log("[FILE TRANSFER] Iniciando lectura del archivo CSV...")
    .to("direct:procesarEnvios");
```

**Características**:
- Lee archivos CSV desde directorio local
- Genera log: `[FILE TRANSFER] Iniciando lectura del archivo CSV...`
- Flujo automático de datos

### 2. **Transform** (Patrón de Transformación)
Ubicación: `src/main/java/com/ecologistics/camel/EnviosCamelRoute.java:65-90`

```java
from("direct:procesarEnvios")
    .routeId("transform-route")
    .log("[TRANSFORM] Parseando contenido CSV...")
    .processor(exchange -> {
        String csvContent = exchange.getIn().getBody(String.class);
        List<Envio> envios = parsearCSV(csvContent);
        logger.info("[TRANSFORM] CSV parseado: {} registros", envios.size());
        exchange.getIn().setBody(envios);
    })
    .to("direct:cargarEnvios");
```

**Características**:
- Convierte CSV a objetos POJO (Envio)
- Estructura: `{id, cliente, direccion, estado}`
- Validación de datos durante transformación

### 3. **API Integration** (Patrón Moderno)
Ubicación: `src/main/java/com/ecologistics/controller/EnvioController.java`

Expone 3 endpoints REST:
- `GET /envios` - Lista todos los envíos
- `GET /envios/{id}` - Obtiene envío específico
- `POST /envios` - Registra nuevo envío

---

## Instalación y Ejecución

### Requisitos Previos
- **Java 17** (JDK 17+)
- **Maven 3.8.1+**
- **Git** (opcional)

### Paso 1: Compilar el proyecto

```bash
# Limpiar y compilar
mvn clean package

# Salida esperada:
# [INFO] Building EcoLogistics Integration Prototype 1.0.0
# [INFO] Dependencies resolved successfully
# [INFO] BUILD SUCCESS
```

### Paso 2: Ejecutar la aplicación

```bash
# Método 1: Usando Maven
mvn spring-boot:run

# Método 2: Usando JAR ejecutable
java -jar target/ecologistics-integration-1.0.0.jar

# Salida esperada en consola:
# 2024-10-29 14:35:42 [main] INFO EcoLogisticsApplication - Started EcoLogisticsApplication
# [FILE TRANSFER] Cargando archivos CSV local...
# [TRANSFORM] Parseando contenido CSV...
# [TRANSFORM] CSV parseado: 3 registros encontrados
# [INFO] Archivo cargado con 3 registros.
# [INFO] Datos transformados a formato JSON.
# [INFO] API iniciada en puerto 8081.
```

### Paso 3: Verificar que la API está operativa

```bash
curl -X GET http://localhost:8081/envios
```

Respuesta esperada:
```json
[
  {
    "id": "001",
    "cliente": "Juan Pérez",
    "direccion": "Calle 12 #45",
    "estado": "Entregado"
  },
  {
    "id": "002",
    "cliente": "María Gómez",
    "direccion": "Avenida 10 #33",
    "estado": "En tránsito"
  },
  {
    "id": "003",
    "cliente": "Luis Mora",
    "direccion": "Carrera 8 #22",
    "estado": "Pendiente"
  }
]
```

---

## Uso de la API

### 1. Obtener todos los envíos

```bash
curl -X GET http://localhost:8081/envios \
  -H "Accept: application/json"
```

### 2. Obtener un envío específico

```bash
curl -X GET http://localhost:8081/envios/001 \
  -H "Accept: application/json"

# Respuesta:
# {
#   "id": "001",
#   "cliente": "Juan Pérez",
#   "direccion": "Calle 12 #45",
#   "estado": "Entregado"
# }
```

### 3. Crear un nuevo envío

```bash
curl -X POST http://localhost:8081/envios \
  -H "Content-Type: application/json" \
  -d '{
    "cliente": "Carlos López",
    "direccion": "Calle Principal 100",
    "estado": "Registrado"
  }'

# Respuesta (201 Created):
# {
#   "id": "004",
#   "cliente": "Carlos López",
#   "direccion": "Calle Principal 100",
#   "estado": "Registrado"
# }
```

### 4. Verificar health check

```bash
curl -X GET http://localhost:8081/envios/health

# Respuesta:
# API de EcoLogistics operativa. Total de envíos: 3
```

---

## Documentación OpenAPI / Swagger

La API está completamente documentada con OpenAPI 3.0.

### Acceso a la documentación

**Swagger UI (interfaz web)**:
```
http://localhost:8081/swagger-ui.html
```

**JSON OpenAPI**:
```
http://localhost:8081/v3/api-docs
```

**Archivo estático OpenAPI**:
```
openapi.yaml (incluido en el proyecto)
```

---

## Pruebas con Postman

### Importar colección

1. Abrir Postman
2. Click en **Import**
3. Seleccionar archivo `postman_collection.json`
4. Se cargará automáticamente la colección con:
   - Health Check
   - GET /envios (todos)
   - GET /envios/{id} (cada ID)
   - POST /envios (crear nuevo)
   - GET /envios/999 (error 404)
   - OpenAPI docs endpoint

### Ejecutar pruebas

```bash
# Usando Newman (CLI de Postman)
newman run postman_collection.json \
  --environment "{ \"baseUrl\": \"http://localhost:8081\" }"
```

---

## Logs y Trazas

La aplicación genera logs detallados en cada etapa:

### 1. Carga del archivo CSV

```
[FILE TRANSFER] Cargando archivos CSV local...
[FILE TRANSFER] Iniciando lectura del archivo CSV...
[INFO] Archivo cargado con 3 registros.
```

### 2. Transformación de datos

```
[TRANSFORM] Parseando contenido CSV...
[TRANSFORM] CSV parseado: 3 registros encontrados
[TRANSFORM] Registro transformado: Envio{id='001', cliente='Juan Pérez', direccion='Calle 12 #45', estado='Entregado'}
[TRANSFORM] Registro transformado: Envio{id='002', cliente='María Gómez', direccion='Avenida 10 #33', estado='En tránsito'}
[TRANSFORM] Registro transformado: Envio{id='003', cliente='Luis Mora', direccion='Carrera 8 #22', estado='Pendiente'}
[INFO] Datos transformados a formato JSON.
```

### 3. API iniciada

```
[INFO] API iniciada en puerto 8081.
Tomcat started on port(s): 8081
Started EcoLogisticsApplication in 3.245 seconds
```

### 4. Solicitudes REST

```
[API] GET /envios - Listando todos los envíos
[API] Respuesta: 3 envíos encontrados

[API] GET /envios/001 - Buscando envío por ID
[API] Envío encontrado: Envio{id='001', cliente='Juan Pérez', ...}

[API] POST /envios - Creando nuevo envío: Envio{id='004', ...}
[API] Envío creado exitosamente con ID: 004
```

---

## Configuración de Logging

Archivo: `src/main/resources/application.yaml`

```yaml
logging:
  level:
    root: INFO
    com.ecologistics: DEBUG
    org.apache.camel: INFO
  pattern:
    console: "%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n"
```

---

## Estructura de Datos CSV

**Archivo**: `envios.csv`

```csv
id_envio,cliente,direccion,estado
001,Juan Pérez,Calle 12 #45,Entregado
002,María Gómez,Avenida 10 #33,En tránsito
003,Luis Mora,Carrera 8 #22,Pendiente
```

**Modelo JSON de salida**:
```json
{
  "id": "001",
  "cliente": "Juan Pérez",
  "direccion": "Calle 12 #45",
  "estado": "Entregado"
}
```

---

## Componentes Principales

### 1. Modelo de datos (`Envio.java`)
- POJO con anotaciones Jackson
- Anotaciones OpenAPI para documentación automática
- Propiedades: `id`, `cliente`, `direccion`, `estado`

### 2. Servicio (`EnvioService.java`)
- Gestión en memoria de envíos
- Métodos: `obtenerTodos()`, `obtenerPorId()`, `crear()`
- Logs de operaciones

### 3. Controlador REST (`EnvioController.java`)
- Endpoints según especificación
- Anotaciones OpenAPI
- Manejo de errores (404, 201, etc.)

### 4. Rutas Camel (`EnviosCamelRoute.java`)
- Implementación de patrones File Transfer y Transform
- Procesamiento de CSV
- Carga de datos al servicio

---

## Flujo de Datos (End-to-End)

```
┌─────────────────────────────────────────────────────────────────┐
│                        FLUJO DE INTEGRACIÓN                     │
└─────────────────────────────────────────────────────────────────┘

[1] ENTRADA: envios.csv (archivo local)
    ├─ id_envio,cliente,direccion,estado
    ├─ 001,Juan Pérez,Calle 12 #45,Entregado
    ├─ 002,María Gómez,Avenida 10 #33,En tránsito
    └─ 003,Luis Mora,Carrera 8 #22,Pendiente

          ↓ [FILE TRANSFER] - Apache Camel

[2] PROCESAMIENTO: Lectura de archivo
    └─ Route: file-transfer-route + carga-inicial-route

          ↓ [TRANSFORM] - Conversión CSV → JSON

[3] TRANSFORMACIÓN: Parseado a POJO
    └─ Route: transform-route
    └─ Estructura: {id, cliente, direccion, estado}

          ↓ [LOAD] - Carga en memoria

[4] ALMACENAMIENTO: EnvioService
    └─ List<Envio> en memoria
    └─ Disponible vía API REST

          ↓ [API REST] - Exposición de datos

[5] SALIDA: API RESTful (Spring Boot)
    ├─ GET /envios              (lista todos)
    ├─ GET /envios/{id}         (obtiene por ID)
    └─ POST /envios             (crea nuevo)

[6] DOCUMENTACIÓN: OpenAPI 3.0
    ├─ openapi.yaml (estático)
    ├─ /v3/api-docs (JSON automático)
    └─ /swagger-ui.html (interfaz web)
```

---

## Validaciones Mínimas Cumplidas

✅ El archivo CSV se procesa correctamente (3 registros)
✅ La API responde a los tres endpoints definidos
✅ Las respuestas son JSON válidos
✅ La documentación OpenAPI es visible y válida
✅ Se incluye una colección de pruebas Postman funcional
✅ Se evidencia el uso de patrones File Transfer y API REST
✅ Logs en consola en cada etapa (carga, transformación, publicación)

---

## Troubleshooting

### Problema: Puerto 8081 ya en uso

```bash
# Solución 1: Cambiar puerto en application.yaml
server:
  port: 8081

# Solución 2: Matar proceso en puerto 8081
lsof -ti:8081 | xargs kill -9  # Linux/Mac
netstat -ano | findstr :8081   # Windows
```

### Problema: Archivo envios.csv no encontrado

Asegúrese de que el archivo `envios.csv` está en la raíz del proyecto (mismo nivel que pom.xml).

### Problema: Maven no encuentra Java 17

```bash
# Verificar versión de Java
java -version

# Configurar JAVA_HOME
export JAVA_HOME=/path/to/jdk-17  # Linux/Mac
set JAVA_HOME=C:\path\to\jdk-17   # Windows
```

---

## Referencia de Comandos

```bash
# Compilar
mvn clean package

# Ejecutar
mvn spring-boot:run
# o
java -jar target/ecologistics-integration-1.0.0.jar

# Ejecutar pruebas
mvn test

# Generar documentación
mvn javadoc:javadoc

# Verificar dependencias
mvn dependency:tree

# Limpiar
mvn clean
```

---

## API Endpoints Resumen

| Método | Endpoint | Descripción | Código |
|--------|----------|-------------|--------|
| GET | `/envios` | Obtener todos | 200 OK |
| GET | `/envios/{id}` | Obtener uno | 200 OK / 404 |
| POST | `/envios` | Crear nuevo | 201 Created |
| GET | `/envios/health` | Estado API | 200 OK |
| GET | `/v3/api-docs` | Spec OpenAPI | 200 JSON |
| GET | `/swagger-ui.html` | Swagger UI | 200 HTML |

---

## Archivos Generados

| Archivo | Propósito |
|---------|----------|
| `pom.xml` | Definición de proyecto Maven y dependencias |
| `envios.csv` | Datos de entrada (3 registros) |
| `src/main/java/com/ecologistics/**` | Código fuente (6 clases) |
| `src/main/resources/application.yaml` | Configuración Spring Boot |
| `openapi.yaml` | Documentación OpenAPI |
| `postman_collection.json` | Suite de pruebas Postman |
| `README.md` | Este archivo |
| `reflexion.pdf` | Análisis y reflexión |

---

## Conclusión

Este prototipo demuestra exitosamente la modernización de EcoLogistics S.A. desde un modelo tradicional de envío de archivos CSV por correo hacia un modelo moderno basado en APIs RESTful. La implementación utiliza patrones clásicos de integración empresarial (File Transfer, Transform) mediante Apache Camel, combinados con una API REST bien documentada.

---

**Versión**: 1.0.0
**Fecha**: Octubre 2024
**Autor**: Equipo de Arquitectura - EcoLogistics S.A.
**Licencia**: MIT
