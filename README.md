# JAHRVIS

> A personal command center for *all my stuff*.

Jahrvis is a self-hosted, single-user management system I'm building for myself. The idea is to have one calm place to keep track of the things I care about: books I'm reading, money coming in and out, budgets and savings goals, skills I want to learn and how far along I am, and my speedcubing journey.

It isn't a product. There are no users, no sign-up flow, and no plans to make it one. It's a personal project — equal parts useful tool and something I can show off.

![Jahrvis finance dashboard](docs/screenshots/banner.png)

## What exists today

The app runs on a Spring Boot REST API backed by PostgreSQL with a Vue dashboard on the front end. The current modules are **books**, **studies**, **shopping**, and **finance**.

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

The finance dashboard (`/finance`) includes:

- Accounts with starting balances, live balances, account numbers, and archiving
- Income, expense, and transfer records; transfers move money between accounts with a single record
- Managed income/expense categories
- Recurring monthly or weekly **overall expense budgets** with names; every expense in the selected period counts toward the budget
- Optional monthly carry-forward: an overspent month applies a negative adjustment to the same budget's next month and can only be applied once per month
- Loans in both directions (`I_OWE`, `OWED_TO_ME`) with payment history and remaining-amount tracking

All dashboards share a deliberate wasteland/terminal aesthetic: charcoal surfaces, rust and amber signals, hazard stripes, scanlines, and monospace type, built with Tailwind CSS.

## Screenshots

All screenshots use disposable demo data. Account numbers and counterparties are fictional.

| The Archive | Studies | Supply List |
| --- | --- | --- |
| [![Books dashboard](docs/screenshots/thumbs/archive.png)](docs/screenshots/archive.png) | [![Studies dashboard](docs/screenshots/thumbs/studies.png)](docs/screenshots/studies.png) | [![Shopping dashboard](docs/screenshots/thumbs/shopping.png)](docs/screenshots/shopping.png) |

### Finance

| Accounts | Transactions |
| --- | --- |
| [![Finance accounts](docs/screenshots/thumbs/finance-accounts.png)](docs/screenshots/finance-accounts.png) | [![Finance transactions](docs/screenshots/thumbs/finance-transactions.png)](docs/screenshots/finance-transactions.png) |

| Budgets | Loans |
| --- | --- |
| [![Finance budgets](docs/screenshots/thumbs/finance-budgets.png)](docs/screenshots/finance-budgets.png) | [![Finance loans](docs/screenshots/thumbs/finance-loans.png)](docs/screenshots/finance-loans.png) |

## Planned modules

These are the ideas driving the project, not implemented yet:

- Savings goals with progress toward targets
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
│   ├── controllers/            # REST controllers (books, studies, shopping, finance)
│   ├── services/               # Business logic and service contracts
│   ├── repositories/           # Spring Data repositories
│   ├── models/                 # JPA entities, including models/finance
│   ├── dtos/                   # Request/response records
│   └── enums/                  # Domain enums, including enums/finance
├── src/main/resources/
│   └── application.properties  # Datasource + JPA settings
└── client/                     # Vue 3 + Vite front end
    └── src/
        ├── api/                # fetch wrapper + per-entity API modules
        ├── constants/          # Shared vocabularies and finance tabs
        ├── stores/             # Pinia stores (books, studies, shopping, finance)
        ├── views/              # Dashboard pages (books, studies, shopping, finance)
        └── components/         # books/, studies/, shopping/, finance/, and shared/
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

### Finance API

Finance resources live under `/api/v1/finance`. Accounts, categories, transactions, and loans use the standard list/get/create/update/delete pattern. Loans also expose `GET|POST /api/v1/finance/loans/{loanId}/payments` and `DELETE /api/v1/finance/loans/{loanId}/payments/{paymentId}`.

Budgets are recurring rules rather than separate records per month:

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/v1/finance/budgets?date=YYYY-MM-DD` | List budgets with status calculated for the month/week containing `date` |
| `GET` | `/api/v1/finance/budgets/{id}?date=YYYY-MM-DD` | Get one budget with calculated status |
| `POST` | `/api/v1/finance/budgets` | Create a recurring budget |
| `PUT` | `/api/v1/finance/budgets/{id}` | Update a recurring budget |
| `DELETE` | `/api/v1/finance/budgets/{id}` | Delete a budget and its carry-forward adjustments |
| `POST` | `/api/v1/finance/budgets/{id}/carry-forward?periodStart=YYYY-MM-DD` | Apply the selected month's overspend to the next month |

A budget payload looks like this:

```json
{
  "name": "Monthly Budget",
  "periodType": "MONTHLY",
  "limitAmount": 50000.00,
  "carryForwardEnabled": true,
  "notes": "All household spending"
}
```

`periodType` is `MONTHLY` or `WEEKLY`; weekly budgets cannot enable carry-forward. Responses add the normalized `periodStart` plus `spent`, `carriedOverAdjustment`, `effectiveLimit`, `remaining`, `overspent`, and `canCarryForward` for the requested date. Every `EXPENSE` transaction in the period counts, regardless of category. Carry-forward is monthly-only, requires `carryForwardEnabled`, and is recorded once per source month.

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
