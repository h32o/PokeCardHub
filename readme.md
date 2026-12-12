# PokeCardHub

A Spring Boot application called PokeCardHub, designed for managing Pokémon cards and built using Java 21, Maven, and PostgreSQL. Docker Compose is used to launch both the application and its database simultaneously.

## Requirements

- Docker Engine or Docker Desktop
- Docker Compose (`docker-compose` command)

## Launch

From the project root, run:

```bash
docker compose up -d
```

Compose builds the application image, starts PostgreSQL, waits for the database to become healthy, and then starts the application. On the first launch, building the image may take a few minutes.

The containerized application is published on <http://localhost:8084>. PostgreSQL is exposed on `localhost:5433` and Adminer on `localhost:8081`.

To run the application from Maven or your IDE instead, run:

```bash
./mvnw spring-boot:run
```

That serves the application on <http://localhost:8086> and connects to the same PostgreSQL instance on `localhost:5433`. Both can run at once because they use different host ports; they share one database, so avoid starting both at the same moment while the schema is being created.

To stop the containers, run `docker compose down` from the project root.

The Compose configuration uses a named volume (`postgres_data`) to retain database data when the containers are stopped.

Adminer is available at <http://localhost:8081/?pgsql=postgres&username=postgres&db=base_db> for managing the PostgreSQL database through a web interface.

## Reset the database

If the database is in a bad state and you want to start over, run:

```bash
docker compose down -v
docker compose up -d
```

The `-v` option deletes the database volume, so **all stored database data will be permanently removed**. The second command recreates the containers in the background.

## Authentication (JWT)

A token is valid for the duration configured by `app.jwt.expiration-ms` in `application.yaml` (24h by default). On an empty database, a default admin account is seeded: **admin@pokehub.dev / admin123** (username `admin`, role `ADMIN`), plus a small demo catalog.

Access policy:

- **Public (no token):** `POST /api/auth/login`, `POST /api/auth/register`, and all `GET` endpoints on `/api/cards/**`, `/api/sets/**`, `/api/series/**`.
- **Any authenticated user:** `GET /api/auth/me` and any other endpoint not listed above, called with `Authorization: Bearer <token>`.
- **ADMIN role required:** `POST`, `PUT` and `DELETE` on `/api/cards/**`, `/api/sets/**`, `/api/series/**`.

The examples below target the locally run application on port 8086. Use 8084 instead to reach the containerized one.

Register an account (returns a token right away):

```bash
curl -X POST http://localhost:8086/api/auth/register \
  -H 'Content-Type: application/json' \
  -d '{"username": "ash", "email": "ash@pokecardhub.com", "password": "Pikachu!123"}'
# {"token": "...", "tokenType": "Bearer", "user": {...}}
```

Log in with email and password:

```bash
curl -X POST http://localhost:8086/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"email": "admin@pokehub.dev", "password": "admin123"}'
# {"token": "...", "tokenType": "Bearer", "user": {...}}
```

Read the catalog anonymously, or use a token for `GET /api/auth/me`:

```bash
curl http://localhost:8086/api/cards
curl http://localhost:8086/api/auth/me -H 'Authorization: Bearer <token>'
```

Status codes: `401` when the token is missing, invalid or expired, or when the credentials are wrong; `403` when the token is valid but the account lacks the ADMIN role for a write; `409` when registering an email that already exists; `400` on validation errors.

## Names
- Delplace Hugo
- Deléglise Charly
- Dezitter Youenn
- Lefebvre Jean-François
