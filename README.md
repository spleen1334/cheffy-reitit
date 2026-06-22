# Cheffy — Reitit Learning Project

Cheffy is a Clojure REST API built as a learning project for **Reitit**, Ring-style web development, Integrant system composition, PostgreSQL persistence, and Auth0-backed authentication/authorization.

It is the backend/API counterpart to the Cheffy recipe application idea: users can manage accounts, recipes, ingredients, steps, favorites, and conversations.

## Learning Goals

This project helped me practice:

- Building HTTP APIs in Clojure with Ring and Reitit
- Describing routes as data
- Applying middleware at route and route-branch levels
- Using request coercion and route metadata
- Generating Swagger/OpenAPI documentation from routes
- Wiring runtime components with Integrant
- Working with PostgreSQL through `next.jdbc`
- Structuring code into routes, handlers, and database layers
- Testing API endpoints with integration-style tests
- Adding Auth0/JWT-based authentication and authorization checks

## Tech Stack

- **Language:** Clojure 1.10.1
- **Build tool:** Leiningen
- **HTTP foundation:** Ring
- **Routing:** Reitit
- **System lifecycle:** Integrant
- **Serialization/coercion:** Muuntaja and Reitit middleware
- **Database:** PostgreSQL
- **JDBC access:** `next.jdbc`, HikariCP
- **Authentication:** Auth0/JWT, `ring-jwt`, JWKS validation
- **HTTP client:** `clj-http`
- **Testing:** `clojure.test`, `ring-mock`, Integrant test system

## Application Domain

The API models the backend for a recipe/chef marketplace-style app.

Main areas:

- **Recipes** — recipe CRUD, ingredients, steps, publishing, favorites
- **Accounts** — account creation, role promotion, account deletion
- **Conversations** — inbox/conversation management, messages, notifications
- **Authentication/authorization** — Auth0 JWT validation and role/ownership checks

## Architecture Overview

The request flow is intentionally layered:

```text
HTTP request
  -> Ring/Jetty
  -> Reitit route match
  -> middleware and coercion
  -> feature handler
  -> database/Auth0 service
  -> Ring response
```

### Runtime System

Runtime configuration is described with Integrant.

Key components:

- `:server/jetty` — starts the HTTP server
- `:cheffy/app` — builds the Ring/Reitit application
- `:db/postgres` — creates the PostgreSQL datasource/pool
- `:auth/auth0` — stores Auth0 integration configuration

Implementation entry point: [`src/cheffy/server.clj`](src/cheffy/server.clj)

### Router Layer

Main router: [`src/cheffy/router.clj`](src/cheffy/router.clj)

The router:

- Builds the top-level Reitit Ring handler
- Serves `/swagger.json`
- Serves Swagger UI at `/`
- Mounts versioned API routes under `/v1`
- Applies global middleware for formatting, exceptions, coercion, and Swagger data

### Feature Modules

Each feature is split into route, handler, and database namespaces.

```text
src/cheffy/
├── server.clj
├── router.clj
├── middleware.clj
├── responses.clj
├── auth0.clj
├── recipe/
│   ├── routes.clj
│   ├── handlers.clj
│   └── db.clj
├── account/
│   ├── routes.clj
│   ├── handlers.clj
│   └── db.clj
└── conversation/
    ├── routes.clj
    ├── handlers.clj
    └── db.clj
```

Responsibilities:

- `routes.clj` — URL structure, HTTP methods, parameter specs, middleware placement
- `handlers.clj` — request orchestration and response creation
- `db.clj` — SQL operations via `next.jdbc`

### Middleware

Middleware lives mainly in [`src/cheffy/middleware.clj`](src/cheffy/middleware.clj).

Examples:

- `wrap-auth0` — validates incoming Auth0 JWTs and attaches claims
- `wrap-manage-recipes` — requires the `manage-recipes` permission/role
- `wrap-recipe-owner` — checks recipe ownership before mutations
- `wrap-conversation-participant` — checks whether a user belongs to a conversation

This makes the project useful for studying where authorization logic belongs in a Reitit route tree.

## API Surface

Top-level endpoints:

- `GET /` — Swagger UI
- `GET /swagger.json` — generated Swagger/OpenAPI data
- `/v1/recipes` — recipes and nested recipe resources
- `/v1/account` — account lifecycle endpoints
- `/v1/conversation` — conversations and messages

Useful route files:

- [`src/cheffy/recipe/routes.clj`](src/cheffy/recipe/routes.clj)
- [`src/cheffy/account/routes.clj`](src/cheffy/account/routes.clj)
- [`src/cheffy/conversation/routes.clj`](src/cheffy/conversation/routes.clj)

## Database

Database schema: [`resources/schema.sql`](resources/schema.sql)

The app expects a PostgreSQL database. Database access is handled with `next.jdbc` and a HikariCP connection pool.

## Running Locally

### Prerequisites

- Java/JDK
- Leiningen
- PostgreSQL database
- Auth0 tenant/application/API configuration, if testing authenticated routes

### Configuration

Production/default config is in:

```text
resources/config.edn
```

Development config can be placed at:

```text
dev/resources/config.edn
```

That file is intentionally ignored by Git because it may contain local database URLs or Auth0 secrets. Use [`dev/resources/config.example.edn`](dev/resources/config.example.edn) as a safe template.

Expected environment/config values:

- `PORT`
- `JDBC_DATABASE_URL`
- `AUTH0_CLIENT_SECRET`

### Start The API

```bash
lein run resources/config.edn
```

For development, use your local dev config:

```bash
lein run dev/resources/config.edn
```

Then open Swagger UI:

```text
http://localhost:3000/
```

### REPL Development

Development helpers are in [`dev/src/user.clj`](dev/src/user.clj).

Common REPL helpers include:

- `user/go`
- `user/reset`
- `user/app`
- `user/db`

### Run Tests

```bash
lein test
```

Tests are under [`test/cheffy`](test/cheffy), including account, recipe, conversation, and test-system namespaces.

### Build Uberjar

```bash
lein uberjar
```

Run the built jar with:

```bash
java -cp target/cheffy.jar clojure.main -m cheffy.server resources/config.edn
```

## Publishing / Security Notes

Before publishing this repository remotely:

1. Do not commit real database URLs, passwords, Auth0 client secrets, JWTs, or API tokens.
2. Keep `dev/resources/config.edn` ignored and local only.
3. Rotate any credentials that were ever committed or shared outside your machine.
4. Review `git status` and `git diff --staged` before committing.

## Git / Remote Publishing

This project is already a local Git repository. It currently has a Heroku remote; add your personal GitHub remote separately:

```bash
git branch -M main
git remote add origin git@github.com:spleen1334/cheffy-reitit.git
git push -u origin main
```

If `origin` already exists, update it instead:

```bash
git remote set-url origin git@github.com:spleen1334/cheffy-reitit.git
```

### Suggested GitHub Topics

Add these repository topics on GitHub after publishing:

```text
clojure, reitit, ring, integrant, postgresql, auth0, rest-api, learning-project
```

## Status

This is a personal Clojure learning project for studying Reitit and backend API design. It is not production-ready without dependency updates, credential review, and deployment hardening.
