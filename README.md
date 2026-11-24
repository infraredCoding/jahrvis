# JAHRVIS

> A personal command center for *all my stuff*.

Jahrvis is a self-hosted, single-user management system I'm building for myself. The idea is to have one calm place to keep track of the things I care about: books I'm reading, money coming in and out, budgets and savings goals, skills I want to learn and how far along I am, and my speedcubing journey.

It isn't a product. There are no users, no sign-up flow, and no plans to make it one. It's a personal project — equal parts useful tool and something I can show off.

## What exists today

The app runs on a Spring Boot REST API backed by PostgreSQL with a Vue dashboard on the front end. Two modules are fully working: **books** and **studies**.

The books dashboard includes:

- A single-page dashboard with an at-a-glance stat strip (records, pages logged, completion %, active/recovered counts)
- Searchable and filterable book grid
- Add and edit forms in modals
- Delete confirmation in a modal
- A progress bar on every book card showing `pagesRead / totalPages`
- A separate inline **Log Pages** control on each card that reuses the same `PUT` update endpoint

The studies dashboard (`/studies`) includes:

- An overview strip with categories logged, active subjects, tasks cleared, and overall completion, plus a subject-status breakdown and high-priority alerts
- A filterable category → subject → task hierarchy with search by title, notes, and resources
- Full CRUD modals for categories, subjects, and tasks
- Subjects with a fixed status (`PLANNING`, `STUDYING`, `PAUSED`, `BACKLOG`, `COMPLETED`), field notes, and labelled supply links
- Tasks that are either one-off (done/not done) or progress-based (`completedUnits / totalUnits`) with an inline **Log Units** control, plus priority (`LOW`, `MEDIUM`, `HIGH`) and notes
- Delete guards: a category or subject with children cannot be purged until those children are cleared

Both dashboards share a deliberate wasteland/terminal aesthetic: charcoal surfaces, rust and amber signals, hazard stripes, scanlines, and monospace type, built with Tailwind CSS.

## Planned modules

These are the ideas driving the project, not implemented yet:

- Finances: transactions, accounts, and cash-flow overview
- Budgets and savings goals with progress toward targets
- Speedcubing log: solve times, averages, PBs, and training history
- A shared "home" dashboard once more than one module exists

## Stack

**Backend**

- Java 21, Spring Boot 4.1.1
- Spring Web MVC (REST API)
- Spring Data JPA / Hibernate
- PostgreSQL
- Lombok
- Maven (wrapper included)

**Front end**

- Vue 3 with `<script setup>`
- Vite 8, Vue Router, Pinia
- Tailwind CSS v4 (via `@tailwindcss/vite`)

## Project layout

```
jahrvis/
├── pom.xml                     # Spring Boot backend
├── src/main/java/.../jahrvis/
│   ├── controllers/            # REST controllers (BookController, study controllers)
│   ├── services/               # Business logic (BookService, study services)
│   ├── repositories/           # Spring Data repositories
│   ├── models/                 # JPA entities (Book, Category, Subject, Task, Resource)
│   ├── dtos/                   # Request/response records for the studies API
│   └── enums/                  # Domain enums (ReadingStatus, StudyStatus, Priority, TaskType)
├── src/main/resources/
│   └── application.properties  # Datasource + JPA settings
└── client/                     # Vue 3 + Vite front end
    └── src/
        ├── api/                # fetch wrapper + per-entity API modules
        ├── constants/          # Study status/priority/type vocabularies
        ├── stores/             # Pinia stores (books, studies)
        ├── views/              # Dashboard pages (books, studies)
        └── components/         # books/, studies/, and shared/ components
```

## API

Base path: `/api/v1/books`

| Method | Path | Description | Success |
| --- | --- | --- | --- |
| `GET` | `/api/v1/books` | List all books | `200` with a JSON array |
| `POST` | `/api/v1/books` | Create a book | `201` with the created book |
| `PUT` | `/api/v1/books` | Update a book (full object, including `id`) | `200`, or `404` if missing |
| `DELETE` | `/api/v1/books/{id}` | Delete a book by id | `204`, or `404` if missing |

A book looks like this:

```json
{
  "id": 1,
  "title": "The Last Library",
  "totalPages": 320,
  "pagesRead": 96,
  "isReading": "READING"
}
```

`isReading` is one of `BACKLOG`, `READING`, `DONE`, or `RE_READ`.

### Studies API

The studies module uses three flat REST resources. Unlike the books endpoint, updates use the id in the path.

| Method | Path | Description | Success |
| --- | --- | --- | --- |
| `GET` | `/api/v1/categories` | List all categories | `200` with a JSON array |
| `GET` | `/api/v1/categories/{id}` | Get one category | `200`, or `404` if missing |
| `POST` | `/api/v1/categories` | Create a category | `201` with the created category |
| `PUT` | `/api/v1/categories/{id}` | Replace a category | `200`, `404`, or `400` |
| `DELETE` | `/api/v1/categories/{id}` | Delete a category | `204`, `404`, or `409` if it still has subjects |
| `GET` | `/api/v1/subjects` | List all subjects | `200` with a JSON array |
| `GET` | `/api/v1/subjects/{id}` | Get one subject | `200`, or `404` if missing |
| `POST` | `/api/v1/subjects` | Create a subject | `201` with the created subject |
| `PUT` | `/api/v1/subjects/{id}` | Replace a subject | `200`, `404`, or `400` |
| `DELETE` | `/api/v1/subjects/{id}` | Delete a subject | `204`, `404`, or `409` if it still has tasks |
| `GET` | `/api/v1/tasks` | List all tasks | `200` with a JSON array |
| `GET` | `/api/v1/tasks/{id}` | Get one task | `200`, or `404` if missing |
| `POST` | `/api/v1/tasks` | Create a task | `201` with the created task |
| `PUT` | `/api/v1/tasks/{id}` | Replace a task | `200`, `404`, or `400` |
| `DELETE` | `/api/v1/tasks/{id}` | Delete a task | `204`, or `404` if missing |

Errors return `{ "message": "..." }` with an appropriate status code.

A subject looks like this:

```json
{
  "id": 7,
  "categoryId": 1,
  "title": "Distributed Systems",
  "description": "Consensus, replication, fault tolerance",
  "status": "STUDYING",
  "resources": [
    { "label": "MIT 6.824", "url": "https://pdos.csail.mit.edu/6.824/" }
  ]
}
```

`status` is one of `PLANNING`, `STUDYING`, `PAUSED`, `BACKLOG`, or `COMPLETED`.

A task looks like this:

```json
{
  "id": 12,
  "subjectId": 7,
  "title": "Complete the MIT Course",
  "notes": "Focus on labs 1-4",
  "priority": "HIGH",
  "type": "PROGRESS",
  "done": false,
  "totalUnits": 12,
  "completedUnits": 3,
  "complete": false
}
```

`priority` is one of `LOW`, `MEDIUM`, or `HIGH`. `type` is `ONE_OFF` or `PROGRESS`; one-off tasks use `done` and clear the unit fields, while progress tasks require `totalUnits >= 1`, clamp `completedUnits` to that total, and derive `complete` when the units are exhausted.

### Shopping API

The shopping list tracks big-ticket goals, the capital stashed toward each one, and the eligibility gate that has to be cleared before buying. Updates use the id in the path.

| Method | Path | Description | Success |
| --- | --- | --- | --- |
| `GET` | `/api/v1/shopping-items` | List all targets | `200` with a JSON array |
| `GET` | `/api/v1/shopping-items/{id}` | Get one target | `200`, or `404` if missing |
| `POST` | `/api/v1/shopping-items` | Create a target | `201` with the created target |
| `PUT` | `/api/v1/shopping-items/{id}` | Replace a target | `200`, `404`, or `400` |
| `DELETE` | `/api/v1/shopping-items/{id}` | Delete a target | `204`, or `404` if missing |

A shopping target looks like this:

```json
{
  "id": 3,
  "imageUrl": null,
  "title": "Mac Mini M4",
  "priority": "HIGH",
  "cost": 899.00,
  "eligibility": 1500.00,
  "savedAmount": 620.00,
  "bought": false
}
```

`priority` is one of `LOW`, `MEDIUM`, or `HIGH`. `imageUrl` is nullable; when absent the UI renders a generic SVG. Amounts are decimals displayed with the Taka sign (`৳`). `eligibility` must be at least `cost` and `savedAmount` cannot be negative; a target is considered cleared once `savedAmount >= eligibility`.

## Getting started

### Prerequisites

- **JDK 21 or newer** for the backend. If your IDE reports `release version 21 not supported`, set the project SDK (and language level) to 21+ in *Project Structure*; the `pom.xml` deliberately targets Java 21.
- **PostgreSQL** running locally.
- **Node.js** `^22.18.0` or `>=24.12.0`, with npm.

### 1. Database

Create a database named `jahrvis`, then adjust the credentials in `src/main/resources/application.properties` if needed (defaults are `postgres` / `postgres`):

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/jahrvis
spring.datasource.username=postgres
spring.datasource.password=postgres
```

Hibernate uses `ddl-auto=update`, so the schema is created/updated automatically on startup. That's fine for a personal project, not for production.

### 2. Backend

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8080`.

### 3. Front end

```bash
cd client
npm install --legacy-peer-deps
npm run dev
```

`--legacy-peer-deps` is needed because the original Vue scaffold pins `oxlint` and `eslint-plugin-oxlint` to slightly different versions. It doesn't change any versions.

Open `http://localhost:5173`. The Vite dev server proxies `/api` to `http://localhost:8080`, so no CORS configuration is required.

### Useful commands

```bash
# backend
./mvnw compile
./mvnw test

# front end (from client/)
npm run dev
npm run build
npm run lint
npm run format
```

## Notes

- **No authentication.** This is intended to run locally for one person. 
- **Persistence is PostgreSQL only** for now; there is no seed data or migration tool yet.
- The UI is intentionally opinionated: one dashboard, modals for destructive or form-heavy actions, and a slightly worn-in, post-apocalyptic feel.

## License

Personal project. Not licensed for redistribution.
