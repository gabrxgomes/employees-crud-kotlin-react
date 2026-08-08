# Project Guide

A walkthrough of how this project is built, why it's built that way, and how to extend it. If
you just want to run it, see [SETUP.md](SETUP.md) instead — this document is about the code.

## Contents

1. [Overview](#1-overview)
2. [Tech stack and why](#2-tech-stack-and-why)
3. [Backend (`employees-api`)](#3-backend-employees-api)
4. [Frontend (`employees-ui`)](#4-frontend-employees-ui)
5. [The TDD approach used here](#5-the-tdd-approach-used-here)
6. [How to extend this project](#6-how-to-extend-this-project)
7. [Design decisions and trade-offs](#7-design-decisions-and-trade-offs)
8. [What's intentionally not here](#8-whats-intentionally-not-here)

---

## 1. Overview

A full-stack CRUD for an `Employee` resource: `id`, `firstName`, `lastName`, `email`, `jobTitle`,
`department`, `salary`, `hireDate`, `active`, plus server-managed `createdAt`/`updatedAt`.

```
Browser ──HTTP/JSON──▶ React SPA (employees-ui) ──HTTP/JSON──▶ Spring Boot API (employees-api) ──JDBC──▶ PostgreSQL
```

The backend owns validation, business rules (e.g. "email must be unique") and persistence. The
frontend owns presentation and never talks to the database directly — it only ever calls the
REST API. Both sides are covered by automated tests written before (or immediately alongside) the
code that makes them pass.

---

## 2. Tech stack and why

| Layer | Choice | Why |
|---|---|---|
| Backend language | Kotlin | Null-safety catches a whole class of bugs (`Employee?` vs `Employee`) at compile time; data classes remove DTO boilerplate; concise enough that business logic isn't buried in ceremony. |
| Backend framework | Spring Boot 4 (Spring Web MVC, Spring Data JPA) | The de-facto standard for JVM REST APIs — dependency injection, transaction management, and JPA repositories with almost no boilerplate. |
| Schema management | Flyway | The database schema is defined in versioned SQL files, not inferred by Hibernate (`ddl-auto: validate`, never `update`). This means what runs in production is exactly what you tested, and every schema change has an audit trail. |
| Database | PostgreSQL | Free, battle-tested, and what most teams actually run in production for this kind of service. |
| Frontend framework | React + TypeScript | Ubiquitous, and TypeScript keeps the wire contract (`Employee`, `EmployeeInput`) honest between components. |
| Build tool (frontend) | Vite | Fast dev server and build; the community default for a new React + TS project today. |
| HTTP client | Axios | Small, promise-based, easy to unit test by mocking the module. |
| Backend test tools | JUnit 5, MockK, Spring's `MockMvc`, Testcontainers | See [§5](#5-the-tdd-approach-used-here) — each targets a different layer. |
| Frontend test tools | Vitest, React Testing Library | Vitest shares Vite's config/transform pipeline (no separate Jest config to maintain); RTL tests components the way a user interacts with them, not their internals. |

---

## 3. Backend (`employees-api`)

### Layout

```
src/main/kotlin/com/gabrxgomes/employeesapi/
├── EmployeesApiApplication.kt   Spring Boot entry point
├── model/Employee.kt            JPA entity — the persistence model
├── dto/
│   ├── EmployeeRequest.kt       Inbound payload + Bean Validation rules
│   └── EmployeeResponse.kt      Outbound payload + Employee.toResponse() mapper
├── repository/EmployeeRepository.kt   Spring Data JPA repository (query methods + one @Query)
├── service/
│   ├── EmployeeService.kt       Interface — the use-case boundary
│   └── EmployeeServiceImpl.kt   Business rules (duplicate-email checks, not-found handling)
├── controller/EmployeeController.kt   HTTP layer: routes, status codes, request/response mapping
├── exception/
│   ├── EmployeeExceptions.kt    Domain exceptions (not found, duplicate email)
│   ├── ErrorResponse.kt         Uniform error JSON shape
│   └── GlobalExceptionHandler.kt   @RestControllerAdvice — exceptions → HTTP responses, in one place
└── config/WebConfig.kt          CORS

src/main/resources/
├── application.yml
└── db/migration/V1__create_employees_table.sql
```

This is a classic layered architecture, and the dependency direction only ever points inward:
`controller → service → repository`. The controller never touches `EmployeeRepository` directly,
and the service never builds an `EmployeeResponse` or knows about HTTP status codes — that
separation is what makes each layer testable in isolation (see §5).

### Why the entity, request DTO, and response DTO are three separate classes

It's tempting to expose the JPA `Employee` entity directly over HTTP. Three reasons this project
doesn't:

1. **The wire format and the storage format evolve independently.** Renaming a database column
   shouldn't be a breaking API change, and vice versa.
2. **A request must never be able to set `id`, `createdAt`, or `updatedAt`.** `EmployeeRequest`
   simply doesn't have those fields, so there's no field to accidentally trust from the client.
3. **Validation belongs on the boundary.** `@field:NotBlank`, `@field:Email` etc. live on
   `EmployeeRequest` — the one place user input actually enters the system — not scattered across
   the entity or re-implemented in the service.

`Employee.toResponse()` (an extension function in `EmployeeResponse.kt`) is the one place that
maps entity → response, so there's a single source of truth for "what does the API return."

### Persistence details worth knowing

- **`ddl-auto: validate`, not `update`.** Hibernate is only allowed to check that the entity
  mapping matches the schema Flyway already created — never to alter the schema itself.
- **`open-in-view: false`.** The Hibernate session closes when the service method returns, before
  the response is serialized. This is deliberate: it forces every field a controller needs to
  already be loaded inside the `@Transactional` service method, instead of silently issuing extra
  queries during JSON serialization (the "open session in view" anti-pattern).
- **`id`, `createdAt`, `updatedAt` use `internal set`.** They're mutated by JPA and by
  `@PrePersist`/`@PreUpdate` callbacks, never by application code — `internal` (rather than
  `public var`) makes that a compiler-enforced rule, while still letting test fixtures in the same
  Gradle module build an entity "as if persisted" without needing a real database (see
  `util/EmployeeFixtures.kt`).
- **`update()` never calls `repository.save()`.** Inside a `@Transactional` method, an entity
  loaded via `findById` is *managed* — Hibernate tracks changes to it and flushes them at commit
  automatically (dirty checking). Calling `save()` on an already-managed entity is redundant; the
  test `update mutates the existing managed entity instead of saving a new one` in
  `EmployeeServiceTest` pins this down explicitly, so nobody "fixes" it back to a needless
  `save()` call later.
- **Duplicate emails are rejected at two levels.** `EmployeeRepository` has a unique constraint at
  the database level (`uk_employees_email` in the Flyway migration) as the actual source of
  truth, *and* the service checks `existsByEmailIgnoreCase` first so the API can return a clean
  `409 Conflict` with a helpful message instead of a raw constraint-violation stack trace.

### Error handling

Every non-2xx response has the same JSON shape (`ErrorResponse`): `timestamp`, `status`, `error`,
`message`, `path`, and — for validation failures — `fieldErrors` (a map of field name → message).
`GlobalExceptionHandler` is the only place that builds this shape, so no controller method needs
its own try/catch.

| Exception | HTTP status |
|---|---|
| `EmployeeNotFoundException` | 404 |
| `DuplicateEmailException` | 409 |
| `MethodArgumentNotValidException` (a `@Valid` failure) | 400, with `fieldErrors` populated |

### Configuration

`application.yml` reads every environment-specific value (`DB_HOST`, `DB_PORT`, `DB_NAME`,
`DB_USER`, `DB_PASSWORD`, `SERVER_PORT`, `CORS_ALLOWED_ORIGIN`, `APP_LOG_LEVEL`) from an
environment variable with a local-dev default, e.g.:
```yaml
url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:employeesdb}
```
So the exact same jar runs unchanged against `docker-compose.yml` locally, a CI database, or a
production one — only the environment differs, never the code or a config file per environment.

---

## 4. Frontend (`employees-ui`)

### Layout

```
src/
├── types/employee.ts           Employee, EmployeeInput, ApiError — mirrors the backend's DTOs
├── services/
│   ├── api.ts                  One shared Axios instance (baseURL from VITE_API_BASE_URL)
│   └── employeeService.ts      One function per endpoint; the only file that imports `api`
├── components/
│   ├── EmployeeList.tsx        Renders the table, delegates actions via onEdit/onDelete callbacks
│   └── EmployeeForm.tsx        Create/edit form; same component for both, switched by an `initial` prop
├── App.tsx                     Wires everything: load, search, create/edit/delete, error banner
└── test/setup.ts               Vitest + jest-dom + RTL cleanup wiring (see §5)
```

### State management

All state lives in `App.tsx` via `useState`/`useCallback` — there's no Redux/Zustand/Context here.
For an app this size (one resource, no cross-cutting state like auth or theming shared across many
routes) a global store would be pure ceremony. `EmployeeList` and `EmployeeForm` are both fully
"controlled" — they receive data and callbacks as props and hold no server data themselves — so
if the app grows past one resource, lifting this into a store later is a mechanical refactor, not
a redesign.

### Why `services/api.ts` is a separate file from `employeeService.ts`

`api.ts` owns *how* to talk to the backend (base URL, and the place future concerns like auth
headers or interceptors would go). `employeeService.ts` owns *what* to ask for (one function per
endpoint, returning already-unwrapped data — callers get `Employee[]`, not an Axios response
object). Splitting them means a component test never needs to know Axios exists at all — it mocks
`employeeService`, not HTTP.

### Error handling

`App.tsx` catches failures from every service call and renders a `role="alert"` banner instead of
letting the UI silently do nothing. `extractErrorMessage()` reaches into the backend's
`ErrorResponse.message` when present (e.g. "An employee with email '...' already exists" from a
409), falling back to a generic message for anything else (network failure, 500, etc.).

---

## 5. The TDD approach used here

Every layer is tested at the level where its own logic actually lives, from fastest/narrowest to
slowest/broadest:

| Layer | Test | Tool | What it catches |
|---|---|---|---|
| Backend business rules | `EmployeeServiceTest` | JUnit 5 + MockK (repository mocked) | Duplicate-email logic, not-found handling — runs in milliseconds, no Spring context. |
| Backend HTTP contract | `EmployeeControllerTest` | `@WebMvcTest` + MockMvc (service mocked via a `@TestConfiguration` MockK bean) | Status codes, JSON shape, validation error responses — without a database. |
| Backend persistence | `EmployeeRepositoryIT` | `@DataJpaTest` + Testcontainers (real PostgreSQL) | Things a mock can't catch: the unique-email constraint, a typo in the hand-written JPQL `search` query, whether Flyway's migration actually matches the entity mapping. |
| Frontend HTTP layer | `employeeService.test.ts` | Vitest, `vi.mock('./api')` | Each service function calls the right method/URL/params and unwraps `response.data`. |
| Frontend components | `EmployeeList.test.tsx`, `EmployeeForm.test.tsx` | Vitest + React Testing Library | Rendering, empty state, and that user interactions call the right callback with the right data. |
| Frontend integration | `App.test.tsx` | Vitest + RTL, `vi.mock('./services/employeeService')` | The load → create → refresh flow, the error banner, and the delete-confirmation flow, wired together. |

`EmployeeRepositoryIT` and the generated `EmployeesApiApplicationTests` need a running Docker
daemon (Testcontainers starts a real, disposable PostgreSQL for the duration of the test). Every
other test needs nothing but the JVM/Node — see [SETUP.md §8](SETUP.md#8-run-the-tests) for exact
commands.

### Two real bugs this process caught

Writing the test first (or immediately alongside the component, then running it before trusting
it) isn't a formality — it caught two genuine bugs while this project was built:

1. **RTL doesn't auto-cleanup under Vitest without `test.globals`.** The first version of
   `EmployeeList.test.tsx` had `calls onEdit`/`calls onDelete` fail because DOM from earlier tests
   in the same file was still mounted, so `getAllByRole('button', ...)` returned buttons from more
   than one render. `@testing-library/react` only self-registers its `afterEach(cleanup)` hook
   when it detects Jest's global `afterEach`; this project runs Vitest without `test.globals`, so
   that auto-registration silently never happens. Fixed once, correctly, in
   `src/test/setup.ts` — every future test file gets it for free.
2. **`vi.fn()` call counts are not reset between tests in the same file by default.** The first
   version of `App.test.tsx` asserted `employeeService.getAll` was called twice after a create
   (mount + reload) but observed four — call counts from earlier tests in the same `describe`
   block were still accumulating on the shared mock. Fixed with `vi.clearAllMocks()` in
   `beforeEach`.

Both are exactly the kind of bug that's invisible by reading the code and only shows up by
actually running the test — which is the point of writing it first.

### Adding a test for a new behavior — the loop this project follows

1. Write the test against the interface you wish existed (a new service method, a new prop, a new
   route) — it will fail to compile or fail to pass. That failure is the specification.
2. Write the minimum code to make it pass.
3. Run it. If it's still red, the previous two bugs above are exactly the kind of thing to suspect
   (test-infrastructure issues, not just the feature code) before assuming the feature logic is
   wrong.
4. Refactor with the test as a safety net, then move to the next case.

---

## 6. How to extend this project

### Adding a field to `Employee` (e.g. `phoneNumber: String`)

1. **Migration** — add `V2__add_phone_number_to_employees.sql` (never edit `V1` after it's been
   applied anywhere — Flyway checksums applied migrations). Never reuse a version number.
2. **Entity** — add the property to `model/Employee.kt`, mapped with `@Column`.
3. **Request DTO** — add it to `EmployeeRequest.kt` with whatever `@field:...` validation applies.
4. **Response DTO** — add it to `EmployeeResponse.kt` and to `Employee.toResponse()`.
5. **Service** — pass it through in `create()`/`update()` in `EmployeeServiceImpl.kt`.
6. **Backend tests first** — extend `EmployeeFixtures`, then add/adjust assertions in
   `EmployeeServiceTest` and `EmployeeControllerTest` (and `EmployeeRepositoryIT` if the field has
   a database-level constraint, e.g. uniqueness) *before* wiring the field through, so you have a
   failing test to make pass.
7. **Frontend type** — add it to `Employee`/`EmployeeInput` in `types/employee.ts`.
8. **Frontend form** — add the input to `EmployeeForm.tsx` and `emptyForm`/`toFormValues`.
9. **Frontend tests first** — extend the fixtures in `EmployeeForm.test.tsx`/`EmployeeList.test.tsx`
   before touching the components.

### Adding a whole new entity (e.g. `Department` as its own resource)

Mirror the `Employee` vertical slice exactly, one file at a time, test-first within each:
`V{n}__create_departments_table.sql` → `model/Department.kt` → `dto/DepartmentRequest.kt` +
`DepartmentResponse.kt` → `repository/DepartmentRepository.kt` → `service/DepartmentService(Impl)`
→ `controller/DepartmentController.kt`, then the equivalent frontend files
(`types/department.ts` → `services/departmentService.ts` → `components/Department*.tsx`). If
`Employee` should reference `Department` (a real foreign key, not just a free-text `department`
string), add the relationship in the migration and entity, decide whether the response embeds the
department or just its id, and update `EmployeeRequest`/`EmployeeResponse` accordingly.

### Adding pagination

`EmployeeRepository` already extends `JpaRepository`, which has `findAll(Pageable)` for free.
Swap `EmployeeService.findAll()`'s return type to a `Page<EmployeeResponse>` (or a small custom
wrapper), thread a `Pageable` through the controller via `@PageableDefault`, and update
`employeeService.getAll()`/`EmployeeList` on the frontend to handle a paged response. Write the
service test for "page 2 of 3, sorted by lastName" before changing the signature.

### Adding authentication

Not implemented here — this is a demo CRUD, and auth is a project-specific decision (session vs
JWT vs an external IdP). The seam to add it at is `WebConfig`/a new `SecurityConfig` class on the
backend (Spring Security) and an Axios request interceptor in `services/api.ts` on the frontend
(attach the token, and handle 401s centrally in one place rather than per-call).

---

## 7. Design decisions and trade-offs

- **MockK over Mockito.** Idiomatic for Kotlin (no `open` classes required for mocking outside of
  what the `allOpen`/`plugin.spring`/`plugin.jpa` Gradle plugins already open for Spring/JPA), and
  the backtick-named `` `create rejects a duplicate email...` `` test-method style reads closer to
  a spec than `shouldRejectDuplicateEmail()` would.
- **A hand-written `@TestConfiguration` MockK bean, not `@MockitoBean`/a MockK-Spring integration
  library, in `EmployeeControllerTest`.** Spring Boot 4 restructured its test-slice annotations
  significantly (see the migration note below); wiring the mock explicitly via a `@Bean` method
  is a few more lines but has zero dependency on which bean-override annotation happens to exist
  in a given Spring Boot version.
- **`internal set` on entity-managed fields**, not `private set` + reflection in tests, and not a
  public setter. See §3 — it's the difference between "tests can build realistic fixtures" and
  "any code anywhere can corrupt an id."
- **A free-text `department: String` on `Employee`, not a `Department` entity.** Simpler for a
  CRUD demo; §6 above shows the seam to promote it to a real relationship when/if that's needed.
- **No frontend state library.** See §4 — proportional to the app's actual size today.

### A note on package names in this codebase

Spring Boot 4 / Spring Framework 7 (used here) reorganized several test-support packages compared
to Spring Boot 3.x — for example `@WebMvcTest` now lives at
`org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest` and `@DataJpaTest` at
`org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest`, not under
`org.springframework.boot.test.autoconfigure.web.servlet`/`orm.jpa` as in Boot 3. Testcontainers
2.x similarly moved `PostgreSQLContainer` to `org.testcontainers.postgresql.PostgreSQLContainer`.
If you're used to older Spring Boot/Testcontainers versions, don't assume the old import paths —
this project's imports are correct for the versions pinned in `build.gradle.kts`; if you upgrade
those versions later, re-check the actual package with your IDE's auto-import rather than
copy-pasting an import from an older tutorial.

---

## 8. What's intentionally not here

- **Authentication/authorization** — see §6.
- **Pagination/sorting in the API or UI** — see §6; the repository already supports it, it's just
  not wired up, to keep the demo's surface area small.
- **A production Dockerfile for the API/UI** — `docker-compose.yml` only runs PostgreSQL, matching
  how this project is meant to be run (backend/frontend via their native tools during
  development). Containerizing the app itself is a reasonable next step but a different concern
  from "get a CRUD running locally."
- **Soft delete / audit trail beyond `createdAt`/`updatedAt`** — `DELETE /api/employees/{id}` is a
  real `DELETE FROM`. Add an `active`-style tombstone column (there's already an `active: Boolean`
  field, currently just a status flag) if "deleted but recoverable" data becomes a requirement.
