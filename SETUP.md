# Setup Guide — Every Command, macOS / Windows / Linux

Everything you need, in order, to go from a clean machine to a running Employees CRUD app:
Kotlin + Spring Boot API, PostgreSQL, React + TypeScript frontend.

Skip to your OS: [macOS](#macos) · [Windows](#windows) · [Linux](#linux-ubuntudebian) —
then continue from [3. Get the project](#3-get-the-project), which is the same for everyone.

---

## Prerequisites

| Tool | Version | Why |
|---|---|---|
| JDK | 21 (LTS) | Compiles/runs the Kotlin backend. The Gradle wrapper handles Gradle and Kotlin themselves. |
| Node.js | 20 LTS+ | Runs the Vite dev server and builds the React frontend. |
| PostgreSQL | 16+ | The application database. Easiest via Docker (see below). |
| Docker (optional but recommended) | any recent | Runs PostgreSQL with one command; also required for the backend's Testcontainers-based integration tests. |
| Git | any recent | To clone the repository. |

You do **not** need to install Gradle or Kotlin separately — `employees-api/gradlew` /
`gradlew.bat` downloads the exact Gradle version the project was built with on first run, and
Gradle's Kotlin plugin downloads the Kotlin compiler itself.

---

## macOS

### Install [Homebrew](https://brew.sh) (if you don't have it)
```bash
/bin/bash -c "$(curl -fsSL https://raw.githubusercontent.com/Homebrew/install/HEAD/install.sh)"
```

### Install JDK 21, Node.js, Git and Docker Desktop
```bash
brew install openjdk@21 node git
brew install --cask docker   # or: brew install colima docker   (CLI-only, no Docker Desktop)
open -a Docker                # start Docker Desktop once, then leave it running
```

### Point JAVA_HOME at the JDK you just installed
Homebrew's `openjdk@21` is "keg-only" (not symlinked onto your PATH automatically):
```bash
echo 'export JAVA_HOME="/opt/homebrew/opt/openjdk@21"' >> ~/.zshrc
echo 'export PATH="$JAVA_HOME/bin:$PATH"' >> ~/.zshrc
source ~/.zshrc
```
> Apple Silicon uses `/opt/homebrew`; on an Intel Mac, Homebrew installs under `/usr/local`, so
> use `/usr/local/opt/openjdk@21` instead.

### Verify
```bash
java -version     # openjdk 21.x
node --version     # v20.x or newer
docker --version
git --version
```

Continue at [3. Get the project](#3-get-the-project).

---

## Windows

Commands below use `winget` (built into Windows 10 2004+/11). A Chocolatey equivalent is included
where it differs meaningfully. Run these in **PowerShell**.

### Install JDK 21, Node.js, Git and Docker Desktop
```powershell
winget install --id EclipseAdoptium.Temurin.21.JDK -e
winget install --id OpenJS.NodeJS.LTS -e
winget install --id Git.Git -e
winget install --id Docker.DockerDesktop -e
```
<details>
<summary>Chocolatey equivalent</summary>

```powershell
choco install temurin21 nodejs-lts git docker-desktop -y
```
</details>

Restart PowerShell after installing (so `PATH`/`JAVA_HOME` set by the installers take effect),
then start Docker Desktop from the Start menu and wait for it to say "Docker Desktop is running".

### Verify JAVA_HOME is set
The Temurin installer sets `JAVA_HOME` automatically. Confirm it in a **new** PowerShell window:
```powershell
$env:JAVA_HOME
java -version
```
If `$env:JAVA_HOME` is empty, set it manually (adjust the path to what `Get-Command java` shows):
```powershell
[System.Environment]::SetEnvironmentVariable('JAVA_HOME', 'C:\Program Files\Eclipse Adoptium\jdk-21.0.x-hotspot', 'User')
```
Open a new terminal afterwards for the change to apply.

### Verify the rest
```powershell
node --version
git --version
docker --version
```

> Use `gradlew.bat` instead of `./gradlew` for every Gradle command below, and PowerShell/CMD
> instead of bash for path separators. Everything else in this guide is identical.

Continue at [3. Get the project](#3-get-the-project).

---

## Linux (Ubuntu/Debian)

For Fedora/RHEL swap `apt` for `dnf`; for Arch, `pacman`. Package names are noted where they differ.

### Install JDK 21
```bash
sudo apt update
sudo apt install -y openjdk-21-jdk
```
```bash
# Fedora/RHEL: sudo dnf install -y java-21-openjdk-devel
# Arch:        sudo pacman -S jdk21-openjdk
```

### Install Node.js 20 LTS (Ubuntu's apt repo is usually too old — use NodeSource)
```bash
curl -fsSL https://deb.nodesource.com/setup_20.x | sudo -E bash -
sudo apt install -y nodejs
```

### Install Git
```bash
sudo apt install -y git
```

### Install Docker Engine
```bash
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker "$USER"
newgrp docker   # or log out/in for the group change to take effect
sudo systemctl enable --now docker
```

### Verify JAVA_HOME
```bash
readlink -f "$(which java)"    # e.g. /usr/lib/jvm/java-21-openjdk-amd64/bin/java
echo 'export JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64' >> ~/.bashrc
source ~/.bashrc
```

### Verify everything
```bash
java -version
node --version
git --version
docker --version
```

Continue at [3. Get the project](#3-get-the-project).

---

## 3. Get the project

If you're cloning this as a Git repository:
```bash
git clone <this-repo-url> employees-crud-kotlin-react
cd employees-crud-kotlin-react
```
If you already have the folder locally (e.g. it was copied to `~/Desktop`), just `cd` into it.

```
employees-crud-kotlin-react/
├── employees-api/        Kotlin + Spring Boot backend
├── employees-ui/         React + TypeScript frontend
└── docker-compose.yml    PostgreSQL for local development
```

---

## 4. Start PostgreSQL

The easiest, identical-on-every-OS way is Docker Compose:
```bash
docker compose up -d
docker compose ps       # postgres should be "healthy"
```
This starts PostgreSQL 16 on `localhost:5432` with database `employeesdb`, user `postgres`,
password `postgres` — matching the backend's defaults in `employees-api/src/main/resources/application.yml`.

<details>
<summary>Alternative: a natively installed PostgreSQL instead of Docker</summary>

```bash
# macOS
brew install postgresql@16
brew services start postgresql@16
createdb employeesdb

# Linux
sudo apt install -y postgresql
sudo -u postgres psql -c "CREATE DATABASE employeesdb;"
sudo -u postgres psql -c "ALTER USER postgres PASSWORD 'postgres';"
```
On Windows, use the PostgreSQL installer from https://www.postgresql.org/download/windows/ (or
`winget install PostgreSQL.PostgreSQL.16`) and create the database with pgAdmin or `psql`.

If your local username/password/port differ from the defaults, override them with environment
variables instead of editing `application.yml` — see [Environment variables](#environment-variables) below.
</details>

You do **not** need to create tables by hand — the backend applies its Flyway migration
(`employees-api/src/main/resources/db/migration/V1__create_employees_table.sql`) automatically on
startup.

---

## 5. Run the backend API

```bash
cd employees-api
./gradlew bootRun          # macOS/Linux
# .\gradlew.bat bootRun    # Windows
```
The first run downloads Gradle + all dependencies, so it takes a minute or two; subsequent runs are
fast. The API is ready when you see:
```
Started EmployeesApiApplication in X seconds
```
- API base URL: http://localhost:8080/api/employees

| Method | Route | Action |
|---|---|---|
| GET | /api/employees | List all (`?department=` and/or `?search=` optional) |
| GET | /api/employees/{id} | Get one |
| POST | /api/employees | Create |
| PUT | /api/employees/{id} | Update |
| DELETE | /api/employees/{id} | Delete |

---

## 6. Run the frontend

In a second terminal:
```bash
cd employees-ui
npm install
npm run dev
```
- UI: http://localhost:5173

The frontend calls the API at `http://localhost:8080/api` by default (see
`employees-ui/src/services/api.ts`). To point it elsewhere, copy `.env.example` to `.env` and set
`VITE_API_BASE_URL`. The backend's CORS policy allows `http://localhost:5173` by default (see
`app.cors.allowed-origin` in `application.yml`).

---

## 7. Run both together

```bash
# Terminal 1
docker compose up -d
cd employees-api && ./gradlew bootRun

# Terminal 2
cd employees-ui && npm run dev
```
Open http://localhost:5173.

---

## Environment variables

Both apps read configuration from environment variables with sensible local defaults, so nothing
needs editing for the default `docker compose` setup — only override what differs.

**Backend** (`employees-api`):

| Variable | Default | Purpose |
|---|---|---|
| `DB_HOST` | `localhost` | PostgreSQL host |
| `DB_PORT` | `5432` | PostgreSQL port |
| `DB_NAME` | `employeesdb` | Database name |
| `DB_USER` | `postgres` | Database user |
| `DB_PASSWORD` | `postgres` | Database password |
| `SERVER_PORT` | `8080` | Port the API listens on |
| `CORS_ALLOWED_ORIGIN` | `http://localhost:5173` | Origin allowed to call the API from a browser |
| `APP_LOG_LEVEL` | `INFO` | Log level for `com.gabrxgomes.employeesapi` |

```bash
# example: run against a different database/port
DB_NAME=mydb DB_PORT=5433 ./gradlew bootRun
```

**Frontend** (`employees-ui`, via `.env`, copy from `.env.example`):

| Variable | Default | Purpose |
|---|---|---|
| `VITE_API_BASE_URL` | `http://localhost:8080/api` | Base URL the UI calls |

---

## 8. Run the tests

**Backend** — unit + web-layer tests need no external services:
```bash
cd employees-api
./gradlew test --tests "*.service.*" --tests "*.controller.*"
```
The full suite also runs a Testcontainers-backed repository test and a full Spring context test
against a real, disposable PostgreSQL container — **Docker must be running**:
```bash
./gradlew test
```

**Frontend**:
```bash
cd employees-ui
npm test          # single run
npm run test:watch  # watch mode
```

---

## 9. Test the API manually (curl)

```bash
# List all employees
curl http://localhost:8080/api/employees

# Filter by department or search
curl "http://localhost:8080/api/employees?department=Engineering"
curl "http://localhost:8080/api/employees?search=lovelace"

# Get a single employee (replace 1 with a real id)
curl http://localhost:8080/api/employees/1

# Create an employee
curl -X POST http://localhost:8080/api/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Ada",
    "lastName": "Lovelace",
    "email": "ada.lovelace@example.com",
    "jobTitle": "Software Engineer",
    "department": "Engineering",
    "salary": 9500.00,
    "hireDate": "2024-03-01",
    "active": true
  }'

# Update an employee
curl -X PUT http://localhost:8080/api/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Ada",
    "lastName": "Lovelace",
    "email": "ada.lovelace@example.com",
    "jobTitle": "Principal Engineer",
    "department": "Engineering",
    "salary": 12000.00,
    "hireDate": "2024-03-01",
    "active": true
  }'

# Delete an employee
curl -X DELETE http://localhost:8080/api/employees/1
```

---

## 10. Query the database directly

```bash
docker compose exec postgres psql -U postgres -d employeesdb
```
Inside psql:
```sql
\dt                                 -- list tables
SELECT * FROM employees;
SELECT COUNT(*) FROM employees;
SELECT * FROM employees WHERE department = 'Engineering';
SELECT * FROM flyway_schema_history; -- applied migrations
\q
```

---

## 11. Common issues and fixes

| Problem | Fix |
|---|---|
| `java: command not found` | `JAVA_HOME`/`PATH` not set — see the OS-specific "Verify JAVA_HOME" step above. |
| `./gradlew: Permission denied` (macOS/Linux) | `chmod +x gradlew` |
| Backend fails to start: connection refused to Postgres | Run `docker compose up -d` and wait for `docker compose ps` to show `healthy`. |
| `relation "employees" does not exist` | Flyway didn't run — check the API's startup logs for a migration error; confirm `DB_NAME`/credentials match `docker-compose.yml`. |
| `password authentication failed for user "postgres"` | Your env vars don't match the container. If you changed `docker-compose.yml`, set matching `DB_USER`/`DB_PASSWORD` when running the API. |
| CORS error in the browser console | The UI's origin must exactly match `CORS_ALLOWED_ORIGIN` (default `http://localhost:5173`), including port. |
| Port already in use (8080 or 5173) | macOS/Linux: `lsof -ti :8080 \| xargs kill -9`. Windows: `Get-Process -Id (Get-NetTCPConnection -LocalPort 8080).OwningProcess \| Stop-Process`. |
| `./gradlew test` hangs or fails to start a container | Testcontainers needs a running Docker daemon — start Docker Desktop/`dockerd`, or skip those tests with the `--tests` filter from step 8. |
| `npm run dev` can't reach the API | Confirm the backend is running on port 8080 and `VITE_API_BASE_URL` (if set) points at it. |

---

## 12. Useful commands reference

### Gradle (via the wrapper — no global install needed)
```bash
./gradlew bootRun              # run the API
./gradlew build                # compile + run all tests + package the jar
./gradlew test                 # run all tests
./gradlew test --tests "ClassName"   # run one test class
./gradlew clean                # remove build/ output
```

### npm
```bash
npm install         # install dependencies from package.json
npm run dev          # start the Vite dev server
npm run build         # type-check and build for production
npm run preview        # preview the production build locally
npm test               # run the test suite once
```

### Docker / Docker Compose
```bash
docker compose up -d        # start Postgres in the background
docker compose down          # stop and remove the container (keeps the data volume)
docker compose down -v        # stop and also delete the data volume (destructive)
docker compose logs -f postgres
docker compose ps
```

### PostgreSQL (psql)
```bash
psql -U postgres -d employeesdb -h localhost   # connect
psql -U postgres -c "SELECT 1;"                 # run one command without an interactive shell
```
