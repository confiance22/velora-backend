# VELORA API

Spring Boot API for the VELORA 3D bicycle rental platform. It owns authentication, the bike catalog, pricing, availability, bookings, and admin operations.

## Stack

Java 21, Spring Boot 3.3, Maven, Spring Security + JWT, Spring Data JPA, Flyway, H2 (development), PostgreSQL (production), springdoc-openapi.

## Run locally

No Docker is required. Development uses an in-memory H2 database and seeds the demo accounts automatically.

```powershell
$env:JAVA_HOME = 'C:\Program Files\Java\latest\jdk-21'
mvn spring-boot:run
```

Use Maven 3.9+ with Java 21.

- API base: `http://localhost:8080/api`
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- H2 console: `http://localhost:8080/h2-console`

## Environment variables

Development defaults are safe for local use. Production must supply its own values.

| Variable | Default | Purpose |
| --- | --- | --- |
| `VELORA_JWT_SECRET` | dev-only value | JWT signing secret; required in production |
| `VELORA_JWT_EXPIRATION_MS` | `86400000` | Token lifetime |
| `VELORA_CORS_ORIGINS` | `http://localhost:5173` | Comma-separated allowed frontend origins |
| `VELORA_SEED_ACCOUNTS` | `true` | Seeds demo accounts when the database has no matching email |
| `VELORA_SEED_ADMIN_PASSWORD` | `Admin@123` | Seeded admin password |
| `VELORA_SEED_DEMO_PASSWORD` | `Rider@123` | Seeded rider password |
| `SPRING_DATASOURCE_URL` | local H2 URL in dev | Production PostgreSQL JDBC URL; required in prod |
| `SPRING_DATASOURCE_USERNAME` | `sa` in dev | Production database user; required in prod |
| `SPRING_DATASOURCE_PASSWORD` | empty in dev | Production database password; required in prod |

There is no hardcoded production database password. The six-fleet catalog and demo accounts are seeded idempotently on startup; set `VELORA_SEED_ACCOUNTS=false` to skip account seeding.

## Fly.io deployment

The Fly app is `velora-backend`. Pushing to `main` runs `.github/workflows/deploy.yml`, which builds the Dockerfile remotely and deploys it. The GitHub Actions repository secret `FLY_API_TOKEN` must contain a Fly deploy token scoped to that app:

```powershell
flyctl tokens create deploy -a velora-backend -n velora-backend-github-actions
```

Fly runtime secrets:

```powershell
flyctl secrets set `
  SPRING_DATASOURCE_URL='jdbc:postgresql://HOST/DB' `
  SPRING_DATASOURCE_USERNAME='USER' `
  SPRING_DATASOURCE_PASSWORD='PASSWORD' `
  VELORA_JWT_SECRET='LONG_RANDOM_SECRET' `
  VELORA_CORS_ORIGINS='https://YOUR_VERCEL_DOMAIN' `
  VELORA_SEED_ADMIN_PASSWORD='ADMIN_PASSWORD' `
  VELORA_SEED_DEMO_PASSWORD='RIDER_PASSWORD' `
  --app velora-backend
```

Health check: `https://velora-backend.fly.dev/actuator/health`.

The `VELORA_CORS_ORIGINS` value must include the deployed Vercel frontend origin; comma-separate multiple origins if needed.

## Demo accounts

| Role | Email | Password |
| --- | --- | --- |
| Admin | `admin@velora.com` | `Admin@123` |
| Rider | `demo@velora.com` | `Rider@123` |

## Main API areas

- `/api/auth` — register, login, current user
- `/api/bikes` — catalog, availability, admin bike management
- `/api/bookings` — create, list, cancel, admin status updates
- `/api/admin` — stats and admin operations

The frontend client lives at [confiance22/velora-frontend](https://github.com/confiance22/velora-frontend).

The original product build specification is retained at [`docs/BUILD_SPEC.md`](./docs/BUILD_SPEC.md).

## Quality checks

```bash
mvn test
```
