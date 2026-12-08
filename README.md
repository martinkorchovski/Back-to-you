# BackToYou

A lost-and-found platform. People post what they lost or found, the app suggests likely matches, and the finder and the owner can verify and complete the return through claims.

## Features

- Lost and found reports with photos, categories, city, location and date
- Search, filters and pagination, plus a "My reports" view
- Smart matching of lost and found reports with a match percentage
- Claims for found items (message and private proof), accepted, rejected and completed by the finder
- Messages, notifications and complaints
- Roles: user, moderator, admin

## Tech stack

| Part | Technologies |
|------|--------------|
| Backend | Java 17, Spring Boot, Spring Security (JWT), JPA/Hibernate, Flyway, PostgreSQL |
| Frontend | React, TypeScript, Vite, Tailwind CSS, TanStack Query, React Router |

```
back-to-you-backend/    Spring Boot REST API
back-to-you-frontend/   React web app
docker-compose.yml      Runs the database, backend and frontend together
```

## Quick start (Docker)

The only requirement is [Docker Desktop](https://www.docker.com/products/docker-desktop).

```bash
git clone https://github.com/martinkorchovski/Back-to-you.git
cd Back-to-you
docker compose up --build
```

The first build takes a few minutes. Then open:

- App: http://localhost:5173
- API docs (Swagger): http://localhost:8080/swagger-ui.html

The database starts empty, so register a new user in the app. To make a user an admin:

```bash
docker compose exec db psql -U postgres -d backtoyou -c "UPDATE users SET role='ADMIN' WHERE email='your@email.com';"
```

Stop with `Ctrl+C` and `docker compose down`. Data and uploaded images are kept in Docker volumes; use `docker compose down -v` to wipe them.

## Manual setup (for development)

Requirements: Java 17, Node.js 22.22 or newer, PostgreSQL.

1. Create an empty database: `CREATE DATABASE backtoyou;` (Flyway creates the tables on the first start).
2. Set the environment variables, then run the backend:

   ```powershell
   $env:DB_PASSWORD="your_postgres_password"
   $env:JWT_SECRET="a-long-random-secret-at-least-32-characters"
   cd back-to-you-backend
   ./mvnw spring-boot:run
   ```

   On Bash use `export` instead of `$env:`. The API runs on http://localhost:8080.

3. Create `back-to-you-frontend/.env` with `VITE_API_URL=http://localhost:8080`, then:

   ```bash
   cd back-to-you-frontend
   npm install
   npm run dev
   ```

   Open http://localhost:5173.

Uploaded images are stored in `back-to-you-backend/reports_images/` (created automatically, not tracked by git).