# Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    Frontend Layer (Angular)                  │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │  Components  │  │   Services   │  │    Guards    │      │
│  │   (Pages)    │  │  (API Calls) │  │ (Auth/Route) │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
                            ↕ HTTP/REST API
┌─────────────────────────────────────────────────────────────┐
│                Backend Layer (Spring Boot)                   │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │ Controllers  │→ │   Services   │→ │ Repositories │      │
│  │  (REST API)  │  │  (Business)  │  │ (Data Access)│      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
│                                                               │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐      │
│  │   Security   │  │  JWT Filter  │  │ Rate Limiter │      │
│  │   (Spring)   │  │ (Auth Token) │  │  (Bucket4j)  │      │
│  └──────────────┘  └──────────────┘  └──────────────┘      │
└─────────────────────────────────────────────────────────────┘
                            ↕ JDBC/JPA
┌─────────────────────────────────────────────────────────────┐
│                    Database Layer (MySQL)                    │
│  Users | Events | Concerns | Tasks | Notifications | Roles  │
└─────────────────────────────────────────────────────────────┘
```

**Architecture Pattern:** Layered (3-Tier)  
**Communication:** RESTful API with JSON  
**Authentication:** JWT Token-based  
**Authorization:** Role-Based Access Control (RBAC)

## Project structure

```
YouthConnect/
├── backend/youthconnect_id/
│   ├── src/main/java/.../
│   │   ├── config/          # Security, CORS, rate limit setup
│   │   ├── security/        # JWT, filters
│   │   ├── ratelimit/       # Rate limiting
│   │   ├── common/          # Types shared by several features
│   │   ├── auth/            # Login, registration, password reset
│   │   ├── user/            # User accounts, approval, roles
│   │   ├── youth/           # Youth profiles
│   │   ├── skofficial/      # SK Official accounts
│   │   ├── administrator/   # Administrator accounts
│   │   ├── event/           # Events, RSVPs, attendance
│   │   ├── concern/         # Youth concerns
│   │   ├── task/            # SK Official tasks
│   │   ├── notification/    # In-app notifications
│   │   ├── email/           # Email sending
│   │   └── system/          # Database backup, system status
│   ├── src/main/resources/
│   │   ├── db/migration/    # Database changes (Flyway)
│   │   └── templates/email/ # Email HTML
│   ├── src/test/            # Tests (in-memory database)
│   ├── .env.example         # Copy to .env and fill in
│   └── pom.xml              # Dependencies
│
├── docs/                    # Architecture and API
│
├── frontend/youthconnect-frontend/
│   ├── public/assets/       # Images: backgrounds, logos, icons, officials, projects
│   ├── src/app/
│   │   ├── core/            # Guards, interceptors, models, shared services
│   │   ├── shared/          # Reusable UI components
│   │   ├── app.routes.ts    # Public pages and the entry to each portal
│   │   └── features/        # Pages, services and routes by feature
│   │       ├── public/      # Landing pages
│   │       ├── auth/        # Login, sign-up, password reset
│   │       ├── youth/       # Youth portal
│   │       ├── sk-official/ # SK Official portal
│   │       └── admin/       # Administrator portal
│   ├── src/styles/          # Shared colors and dialog styles
│   └── package.json
│
└── README.md
```

Each backend feature folder uses the same layout, leaving out what it does not need:

```
event/
├── controller/    # REST endpoints
├── dto/           # Request and response bodies
├── enums/         # Fixed values
├── model/         # Database entities
├── repository/    # Data access
└── service/       # Business logic (implementations in impl/)
```

## Database changes

Flyway runs the files in `backend/youthconnect_id/src/main/resources/db/migration` when the backend starts. Hibernate then only checks that the tables match the entities, and the backend does not start when they differ.

To change a table:

1. Change the entity.
2. Add the next file, for example `V2__add_event_category.sql`. Never edit a file that has already run.
3. Run the backend tests. They run the migrations too, so they fail when the two do not match.

A database from before Flyway is taken to be at V1. If the backend reports a missing table or column on such a database, start the last version without Flyway once, so that it is up to date, and try again.
