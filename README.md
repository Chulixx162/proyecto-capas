# Sistema de Gestión Académica (`proyecto-capas`)

Aplicación web desarrollada bajo una **arquitectura por capas** (**Presentación**, **Lógica / API REST** y **Datos**) con **Spring Boot 4.2.0 (Java 25)**, **PostgreSQL 16 (Docker)** y un cliente web en **HTML, Tailwind CSS y JavaScript**.

Permite gestionar de forma integral **Programas**, **Aprendices**, **Instructores**, **Cursos**, **Matrículas** y **Calificaciones**, incluyendo:
- **Validaciones de longitud y formato** tanto en el cliente (`entities.js` / `app.js`) como en el servidor (`@Size`, `@Pattern`, `@Email`, `@Min`/`@Max`).
- **Soft Delete (borrado lógico):** las operaciones `DELETE` desactivan el registro (`estado = false` o `"Inactivo"`) en lugar de eliminarlo físicamente, preservando la integridad de los registros relacionados.
- **Carga inicial idempotente (`DataSeeder`):** si las tablas están vacías al iniciar, inserta datos de ejemplo automáticamente.

---

## Arquitectura por Capas

```text
proyecto-capas/
├── .env.example                                  # Plantilla de variables de entorno
├── .gitignore                                    # Exclusión de .env, target/, node_modules/ e IDE
├── docker-compose.yml                            # Contenedor PostgreSQL 16 con volumen persistente
├── README.md                                     # Guía del proyecto e instalación multiplataforma
├── backend/                                      # Capa de Lógica y API REST (Spring Boot)
│   ├── pom.xml
│   ├── mvnw / mvnw.cmd
│   └── src/main/java/com/sena/backend/
│       ├── BackendApplication.java
│       ├── config/
│       │   ├── CorsConfig.java                   # Configuración CORS para el cliente web
│       │   └── DataSeeder.java                   # Carga inicial idempotente
│       ├── controller/
│       │   ├── HealthController.java             # GET /health y /api/health
│       │   ├── ProgramaController.java           # CRUD + búsqueda + Soft Delete
│       │   ├── AprendizController.java           # CRUD + búsqueda + Soft Delete
│       │   ├── InstructorController.java         # CRUD + búsqueda + Soft Delete
│       │   ├── CursoController.java              # CRUD + búsqueda + Soft Delete
│       │   ├── MatriculaController.java          # CRUD + búsqueda + Soft Delete
│       │   ├── CalificacionController.java       # CRUD + búsqueda + Soft Delete
│       │   └── GlobalExceptionHandler.java       # Manejo uniforme de errores HTTP (400, 404, 409, 500)
│       ├── model/
│       │   ├── Programa.java                     # Entidad JPA -> tabla programas
│       │   ├── Aprendiz.java                     # Entidad JPA -> tabla aprendices
│       │   ├── Instructor.java                   # Entidad JPA -> tabla instructores
│       │   ├── Curso.java                        # Entidad JPA -> tabla cursos
│       │   ├── Matricula.java                    # Entidad JPA -> tabla matriculas
│       │   └── Calificacion.java                 # Entidad JPA -> tabla calificaciones
│       └── repository/
│           ├── ProgramaRepository.java
│           ├── AprendizRepository.java
│           ├── InstructorRepository.java
│           ├── CursoRepository.java
│           ├── MatriculaRepository.java
│           └── CalificacionRepository.java
└── front-end/                                    # Capa de Presentación (HTML, CSS, JS)
    ├── index.html
    ├── css/
    │   └── styles.css
    └── js/
        ├── api.js                                # Consumo HTTP con fetch
        ├── entities.js                           # Definición de columnas, campos y validaciones
        └── app.js                                # Lógica de interfaz, modales, búsqueda y toast
```

---

## Requisitos Previos (Windows, macOS y Linux)

Necesitas tener instalado en tu sistema operativo:
1. **Git** para clonar el repositorio.
2. **Docker y Docker Compose:**
   - **Windows / macOS:** [Docker Desktop](https://www.docker.com/products/docker-desktop/) (asegúrate de que esté iniciado).
   - **Linux:** Docker Engine + Docker Compose plugin (`docker compose`).
3. **Java JDK 25** (el proyecto incluye Maven Wrapper `mvnw` / `mvnw.cmd`, por lo que no necesitas instalar Maven aparte).
4. **Python 3** (recomendado para servir `front-end/` localmente), **Node.js** o la extensión **Live Server** de VS Code, junto con un navegador moderno (Chrome, Edge, Firefox, Safari).

### Verificación rápida de herramientas

**Windows (PowerShell):**
```powershell
git --version
docker --version
docker compose version
java -version
python --version
```

**macOS / Linux (Bash o Zsh):**
```bash
git --version
docker --version
docker compose version
java -version
python3 --version
```

---

## Instalación y Ejecución Paso a Paso

### 1. Clonar el repositorio

```bash
git clone https://github.com/Chulixx162/proyecto-capas.git
cd proyecto-capas
```

### 2. Configurar Variables de Entorno (`.env`)

En la raíz `proyecto-capas/`, crea tu archivo `.env` a partir de `.env.example` y ajusta las credenciales si lo necesitas:

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
```

**Windows (CMD):**
```cmd
copy .env.example .env
```

**macOS / Linux (Bash/Zsh):**
```bash
cp .env.example .env
```

Variables definidas por defecto en `.env.example`:
- `DB_NAME=sena_capas`
- `DB_USER=postgres`
- `DB_PASSWORD=postgres`
- `DB_HOST=localhost`
- `DB_PORT=5432`

### 3. Levantar PostgreSQL en Docker

Desde la raíz `proyecto-capas/`, ejecuta (en Linux puede requerir `sudo` si tu usuario no pertenece al grupo `docker`):

```bash
docker compose up -d
```

Verifica que el contenedor `proyecto-capas-postgres` esté en estado `healthy`:

```bash
docker compose ps
```

### 4. Ejecutar el Backend (Spring Boot)

El archivo `backend/src/main/resources/application.properties` importa automáticamente `../.env` y expone la API en `http://localhost:8080`.

**Windows (PowerShell o CMD):**
```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

**macOS / Linux (Bash/Zsh):**
```bash
cd backend
chmod +x mvnw
./mvnw spring-boot:run
```

Al iniciar:
- Hibernate creará/actualizará automáticamente las tablas en PostgreSQL (`ddl-auto=update`).
- `DataSeeder` insertará los registros iniciales de ejemplo si las tablas están vacías.
- Puedes comprobar que el servidor responde abriendo `http://localhost:8080/health` (o `http://localhost:8080/api/health`).

### 5. Abrir el Cliente Web (`front-end/`)

Abre otra terminal en la raíz `proyecto-capas/` y sirve la carpeta `front-end/` mediante un servidor HTTP local (se recomienda `--bind 127.0.0.1` en Windows para evitar conflictos con IPv6):

**Windows (PowerShell / CMD):**
```powershell
cd front-end
python -m http.server 3000 --bind 127.0.0.1
```

**macOS / Linux (Bash/Zsh):**
```bash
cd front-end
python3 -m http.server 3000 --bind 127.0.0.1
```

**Alternativa con Node.js (cualquier sistema operativo):**
```bash
npx --yes serve front-end -l 3000
```

**Alternativa con VS Code:**
Haz clic derecho en `front-end/index.html` → **Open with Live Server**.

Luego abre en tu navegador: [http://127.0.0.1:3000](http://127.0.0.1:3000) (o [http://localhost:3000](http://localhost:3000)).

---

## Validaciones de Longitud y Soft Delete

### Límites de caracteres aplicados
- **Programas:** `nombre` (2–45), `codigo` (2–15), `nivel` (máx. 30).
- **Aprendices:** `documento` (5–15 dígitos), `nombres` (2–45), `apellidos` (2–45), `correo` (máx. 60), `telefono` (7–15 dígitos), `ciudad` (2–45).
- **Instructores:** `documento` (5–15 dígitos), `nombres` (2–45), `apellidos` (2–45), `correo` (máx. 60), `especialidad` (2–45).
- **Cursos:** `nombre` (2–45), `descripcion` (2–150).
- **Calificaciones:** `observacion` (2–150).

### Soft Delete (Desactivación Lógica)
Ningún endpoint `DELETE` borra filas de PostgreSQL ni elimina registros dependientes:
- **Programas, Instructores y Calificaciones:** `DELETE` actualiza `estado = false` (`Inactivo`).
- **Aprendices, Cursos y Matrículas:** `DELETE` actualiza `estado = "Inactivo"`.
- Los registros desactivados pueden reactivarse desde la interfaz mediante el botón de cambio de estado (`PATCH`) o editando el registro (`PUT`).

---

## Endpoints de la API REST

| Módulo | Método | Endpoint | Descripción | Códigos HTTP |
| :--- | :--- | :--- | :--- | :--- |
| **Salud** | `GET` | `/health`, `/api/health` | Estado del servidor backend | `200` |
| **Programas** | `GET` | `/api/programas` | Listar programas | `200` |
| | `GET` | `/api/programas/{id}` | Obtener programa por ID | `200`, `400`, `404` |
| | `GET` | `/api/programas/buscar?texto=...` | Buscar por nombre, código o nivel | `200` |
| | `POST` | `/api/programas` | Crear programa | `201`, `400`, `409` |
| | `PUT` | `/api/programas/{id}` | Actualizar programa | `200`, `400`, `404`, `409` |
| | `PATCH` | `/api/programas/{id}` | Cambiar estado (`true` / `false`) | `200`, `400`, `404` |
| | `DELETE` | `/api/programas/{id}` | Desactivar programa (Soft Delete) | `200`, `404` |
| **Aprendices** | `GET` | `/api/aprendices` | Listar aprendices | `200` |
| | `GET` | `/api/aprendices/{id}` | Obtener aprendiz por ID | `200`, `400`, `404` |
| | `GET` | `/api/aprendices/buscar?texto=...` | Buscar por nombre, apellido o documento | `200` |
| | `POST` | `/api/aprendices` | Crear aprendiz | `201`, `400`, `409` |
| | `PUT` | `/api/aprendices/{id}` | Actualizar aprendiz | `200`, `400`, `404`, `409` |
| | `PATCH` | `/api/aprendices/{id}` | Cambiar estado (`Activo` / `Inactivo`) | `200`, `400`, `404` |
| | `DELETE` | `/api/aprendices/{id}` | Desactivar aprendiz (Soft Delete) | `200`, `404` |
| **Instructores** | `GET` | `/api/instructores` | Listar instructores | `200` |
| | `GET` | `/api/instructores/{id}` | Obtener instructor por ID | `200`, `400`, `404` |
| | `GET` | `/api/instructores/buscar?texto=...` | Buscar por nombre, documento o especialidad | `200` |
| | `POST` | `/api/instructores` | Crear instructor | `201`, `400`, `409` |
| | `PUT` | `/api/instructores/{id}` | Actualizar instructor | `200`, `400`, `404`, `409` |
| | `PATCH` | `/api/instructores/{id}` | Cambiar estado (`true` / `false`) | `200`, `400`, `404` |
| | `DELETE` | `/api/instructores/{id}` | Desactivar instructor (Soft Delete) | `200`, `404` |
| **Cursos** | `GET` | `/api/cursos` | Listar cursos | `200` |
| | `GET` | `/api/cursos/{id}` | Obtener curso por ID | `200`, `400`, `404` |
| | `GET` | `/api/cursos/buscar?texto=...` | Buscar por nombre, descripción o instructor | `200` |
| | `POST` | `/api/cursos` | Crear curso | `201`, `400` |
| | `PUT` | `/api/cursos/{id}` | Actualizar curso | `200`, `400`, `404` |
| | `PATCH` | `/api/cursos/{id}` | Cambiar estado | `200`, `400`, `404` |
| | `DELETE` | `/api/cursos/{id}` | Desactivar curso (Soft Delete) | `200`, `404` |
| **Matrículas** | `GET` | `/api/matriculas` | Listar matrículas | `200` |
| | `GET` | `/api/matriculas/{id}` | Obtener matrícula por ID | `200`, `400`, `404` |
| | `GET` | `/api/matriculas/buscar?texto=...` | Buscar por aprendiz, curso o estado | `200` |
| | `POST` | `/api/matriculas` | Crear matrícula | `201`, `400`, `409` |
| | `PUT` | `/api/matriculas/{id}` | Actualizar matrícula | `200`, `400`, `404`, `409` |
| | `PATCH` | `/api/matriculas/{id}` | Cambiar estado | `200`, `400`, `404`, `409` |
| | `DELETE` | `/api/matriculas/{id}` | Desactivar matrícula (Soft Delete) | `200`, `404` |
| **Calificaciones** | `GET` | `/api/calificaciones` | Listar calificaciones | `200` |
| | `GET` | `/api/calificaciones/{id}` | Obtener calificación por ID | `200`, `400`, `404` |
| | `GET` | `/api/calificaciones/buscar?texto=...` | Buscar por aprendiz, curso u observación | `200` |
| | `POST` | `/api/calificaciones` | Crear calificación | `201`, `400` |
| | `PUT` | `/api/calificaciones/{id}` | Actualizar calificación | `200`, `400`, `404` |
| | `PATCH` | `/api/calificaciones/{id}` | Cambiar estado (`true` / `false`) | `200`, `400`, `404` |
| | `DELETE` | `/api/calificaciones/{id}` | Desactivar calificación (Soft Delete) | `200`, `404` |

---

## Verificar Persistencia en PostgreSQL

Funciona igual en **Windows (PowerShell/CMD)**, **macOS** y **Linux**:

```bash
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "\dt"
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "SELECT id, codigo, nombre, nivel, estado FROM programas;"
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "SELECT id, documento, nombres, apellidos, estado FROM aprendices;"
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "SELECT id, documento, nombres, apellidos, especialidad, estado FROM instructores;"
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "SELECT id, nombre, horas, estado FROM cursos;"
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "SELECT id, aprendiz_id, curso_id, fecha_matricula, estado FROM matriculas;"
docker exec -it proyecto-capas-postgres psql -U postgres -d sena_capas -c "SELECT id, matricula_id, nota, estado FROM calificaciones;"
```
