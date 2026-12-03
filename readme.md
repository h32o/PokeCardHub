# PokeCardHub

A Spring Boot application called PokeCardHub, designed for managing Pokémon cards and built using Java 21, Maven, and PostgreSQL. Docker Compose is used to launch both the application and its database simultaneously.

## Requirements

- Docker Engine or Docker Desktop
- Docker Compose (`docker-compose` command)

## Launch

From the project root, run:

```bash
docker compose up
```

Compose builds the application image, starts PostgreSQL, waits for the database to become healthy, and then starts the application. On the first launch, building the image may take a few minutes.

Once the application has started, it is available at <http://localhost:8080>. PostgreSQL is exposed on `localhost:5433`.

To run the containers in the background instead, use `docker-compose up -d`. To stop them, run `docker-compose down` from the project root.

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

All endpoints under `/api/` require a valid JWT sent in the `Authorization` header, except `POST /api/auth/login` which is the only way to obtain a first token. A token is valid for the duration configured by `jwt.expiration-ms` in `application.yaml` (24h by default).

On an empty database, a default account is created so that someone can log in and get the first token: **admin / admin123** (override with the `ADMIN_USERNAME` / `ADMIN_PASSWORD` environment variables).

Log in:

```bash
curl -X POST http://localhost:8084/api/auth/login \
  -H 'Content-Type: application/json' \
  -d '{"username": "admin", "password": "admin123"}'
# {"token": "...", "tokenType": "Bearer", "expiresInMs": 86400000}
```

Use the token for protected endpoints (`cards`, `series`, `sets`, ...):

```bash
curl http://localhost:8084/api/cards -H 'Authorization: Bearer <token>'
```

Holders of a valid token can create accounts that can then log in on their own:

```bash
curl -X POST http://localhost:8084/api/auth/register \
  -H 'Content-Type: application/json' \
  -H 'Authorization: Bearer <token>' \
  -d '{"username": "ash", "password": "pikapika"}'
```

Status codes: `401` when the token is missing, invalid or expired, or when the credentials are wrong; `409` when registering a username that already exists.

## Names
- Delplace Hugo
- Deléglise Charly
- Dezitter Youenn
- Lefebvre Jean-François
