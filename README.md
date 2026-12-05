# Sistema de Gestión Académica (`proyecto-capas`)

Aplicación web desarrollada bajo una **arquitectura por capas** (Presentación, Lógica/API REST y Datos), migrando el módulo de **Programas** y **Aprendices** desde el ejercicio previo en `json-server` (`proyecto-api`) hacia un backend en **Java con Spring Boot** conectado a **PostgreSQL** en Docker.

---

## Arquitectura por Capas

```text
proyecto-capas/
├── .env.example                                  # Plantilla de variables de entorno
├── .gitignore                                    # Exclusión de .env, target/, node_modules/ e IDE
├── docker-compose.yml                            # Contenedor PostgreSQL 16 con volumen persistente
├── README.md                                     # Guía de configuración y ejecución
├── backend/                                      # Capa de Lógica y API REST (Spring Boot)
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/main/java/com/sena/backend/
│       ├── BackendApplication.java
│       ├── config/
│       │   ├── CorsConfig.java                   # Configuración CORS para el cliente web
│       │   └── DataSeeder.java                   # Carga inicial idempotente desde db.json
│       ├── controller/
│       │   ├── HealthController.java             # GET /health y /api/health
│       │   ├── AprendizController.java           # CRUD + búsqueda personalizada
│       │   ├── ProgramaController.java           # CRUD + búsqueda personalizada
│       │   └── GlobalExceptionHandler.java       # Manejo uniforme de errores HTTP
│       ├── model/
│       │   ├── Aprendiz.java                     # Entidad JPA -> tabla aprendices
│       │   └── Programa.java                     # Entidad JPA -> tabla programas
│       └── repository/
│           ├── AprendizRepository.java           # Spring Data JPA + @Query buscarPorTexto
│           └── ProgramaRepository.java           # Spring Data JPA + @Query buscarPorTexto
└── front-end/                                    # Capa de Presentación (HTML, CSS, JS)
    ├── index.html
    ├── css/
    │   └── styles.css
    └── js/
        ├── api.js                                # Consumo HTTP con fetch
        ├── entities.js                           # Definición de campos y validaciones
        └── app.js                                # Lógica de interfaz, modales y búsqueda
```

---

## Requisitos Previos

- **Docker** y **Docker Compose** (Docker Desktop en Windows/macOS o Docker Engine en Linux).
- **Java JDK 25** (el proyecto incluye Maven Wrapper `mvnw` / `mvnw.cmd`).
- Un navegador web moderno (Chrome, Edge, Firefox) y opcionalmente Python 3 o VS Code Live Server para servir `front-end/`.

---

## 1. Configurar Variables de Entorno (`.env`)

Desde la carpeta `proyecto-capas/`, copia `.env.example` a `.env` (si aún no existe) y ajusta las credenciales si lo necesitas:

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
```

**Linux / macOS (Bash):**
```bash
cp .env.example .env
```

Variables definidas en `.env.example`:
- `DB_NAME=sena_capas`
- `DB_USER=postgres`
- `DB_PASSWORD=postgres`
- `DB_HOST=localhost`
- `DB_PORT=5432`

---

## 2. Levantar PostgreSQL en Docker

Desde `proyecto-capas/`, ejecuta:

```bash
docker compose up -d
```

Verifica que el contenedor `proyecto-capas-postgres` esté en estado `healthy`:

```bash
docker compose ps
```

---

## 3. Ejecutar el Backend (Spring Boot)

El archivo `backend/src/main/resources/application.properties` importa automáticamente `../.env` y expone la API en `http://localhost:8080`.

**En Windows (PowerShell o CMD):**
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

**En Linux / macOS:**
```bash
cd backend
chmod +x mvnw
./mvnw spring-boot:run
```

Al iniciar por primera vez:
- Hibernate creará automáticamente las tablas `programas` y `aprendices` en PostgreSQL (`ddl-auto=update`).
- `DataSeeder` insertará los registros iniciales migrados si las tablas están vacías.

Para comprobar el endpoint de salud:
- Abrir `http://localhost:8080/health` (o `http://localhost:8080/api/health`).

---

## 4. Abrir el Cliente Web (`front-end/`)

Puedes servir `front-end/` mediante un servidor HTTP local (recomendado para evitar restricciones de `file://` en algunos navegadores) o abrir `front-end/index.html` directamente:

**Opción A — Servidor local con Python (Windows / Linux / macOS):**
```bash
cd front-end
python -m http.server 3000
```
Luego abre en el navegador: [http://localhost:3000](http://localhost:3000)

**Opción B — Extensión Live Server (VS Code):**
Haz clic derecho en `front-end/index.html` → **Open with Live Server**.

---

## 5. Endpoints de la API REST

| Método | Endpoint | Descripción | Códigos HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Verificación de estado del servidor | `200` |
| `GET` | `/api/aprendices` | Listar todos los aprendices | `200` |
| `GET` | `/api/aprendices/{id}` | Obtener aprendiz por ID | `200`, `400`, `404` |
| `GET` | `/api/aprendices/buscar?texto=...` | Búsqueda con `@Query` (nombre, apellido o documento) | `200` |
| `POST` | `/api/aprendices` | Crear aprendiz | `201`, `400`, `409` |
| `PUT` | `/api/aprendices/{id}` | Actualizar aprendiz completo | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/aprendices/{id}` | Cambiar estado (`Activo` / `Inactivo`) | `200`, `400`, `404` |
| `DELETE` | `/api/aprendices/{id}` | Eliminar aprendiz | `200`, `404` |
| `GET` | `/api/programas` | Listar todos los programas | `200` |
| `GET` | `/api/programas/{id}` | Obtener programa por ID | `200`, `400`, `404` |
| `GET` | `/api/programas/buscar?texto=...` | Búsqueda con `@Query` (nombre, código o nivel) | `200` |
| `POST` | `/api/programas` | Crear programa | `201`, `400`, `409` |
| `PUT` | `/api/programas/{id}` | Actualizar programa completo | `200`, `400`, `404`, `409` |
| `PATCH` | `/api/programas/{id}` | Cambiar estado booleano (`true` / `false`) | `200`, `400`, `404` |
| `DELETE` | `/api/programas/{id}` | Eliminar programa | `200`, `404` |

---

## 6. Verificar Persistencia en PostgreSQL

Para inspeccionar directamente las tablas y registros almacenados dentro del contenedor:

```bash
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "\dt"
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "SELECT id, codigo, nombre, nivel, estado FROM programas;"
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "SELECT id, documento, nombres, apellidos, estado FROM aprendices;"
```
