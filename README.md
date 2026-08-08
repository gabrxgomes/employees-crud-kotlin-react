# Employees CRUD — Kotlin + PostgreSQL + React

Full-stack CRUD example: a Kotlin Spring Boot Web API backed by PostgreSQL, with a React +
TypeScript frontend. Modeled after [products-crud-dotnet-react](https://github.com/gabrxgomes/products-crud-dotnet-react),
rebuilt around an `Employee` domain, with tests written test-first (TDD) on both sides.

```
.
├── employees-api/       Kotlin 2 + Spring Boot 4 (Web MVC, Spring Data JPA, Flyway, Testcontainers)
├── employees-ui/        React 19 + TypeScript + Vite (Axios, Vitest, React Testing Library)
└── docker-compose.yml   PostgreSQL for local development
```

## Quick start

```bash
# 1. Start PostgreSQL
docker compose up -d

# 2. Run the API (applies Flyway migrations automatically)
cd employees-api
./gradlew bootRun

# 3. Run the frontend (in a second terminal)
cd employees-ui
npm install
npm run dev
```

- API: http://localhost:8080/api/employees
- UI: http://localhost:5173

| Method | Route | Action |
|---|---|---|
| GET | /api/employees | List all (optional `?department=` / `?search=`) |
| GET | /api/employees/{id} | Get one |
| POST | /api/employees | Create |
| PUT | /api/employees/{id} | Update |
| DELETE | /api/employees/{id} | Delete |

## Testing

```bash
# Backend: unit tests (service, controller) run with no Docker required
cd employees-api && ./gradlew test --tests "*.service.*" --tests "*.controller.*"

# Backend: full suite, including Testcontainers-backed repository/context tests (needs Docker)
cd employees-api && ./gradlew test

# Frontend
cd employees-ui && npm test
```

## Docs

- **[SETUP.md](SETUP.md)** — every command to install prerequisites and run this project from a
  clean machine, on macOS, Windows, and Linux.
- **[PROJECT_GUIDE.md](PROJECT_GUIDE.md)** — architecture, backend/frontend walkthrough, the TDD
  approach used, and a checklist for adapting this project to a different entity.
