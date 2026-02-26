# Bank Customer Onboarding API

Single-service Spring Boot backend for customer onboarding with JWT auth.

## Run

1. Start PostgreSQL separately (local/docker/remote).
   Ensure DB `onboarding` and schema `ONBOARDING` exist and DDL is applied from `migrations/2026/1.0.0/`.

2. Run the app locally:
```bash
./mvnw spring-boot:run
```

3. Or run app container only (DB is external):
```bash
docker compose up -d
```

4. Optional: override datasource/JWT env vars used by `application.yml`:
```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://host:5432/onboarding?currentSchema=onboarding
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=secret
APP_JWT_SECRET=<base64-secret>
APP_JWT_EXPIRATION_MS=86400000
```

## Test

Integration tests use Testcontainers + Rest Assured:
```bash
./mvnw test
```

## Notes

- Actuator endpoints exposed: `/actuator/health`, `/actuator/info` (ADMIN only).
- Swagger UI: `/swagger-ui/index.html`
- OpenAPI JSON: `/v3/api-docs`
- JWT settings are under `app.jwt.*` in `application.yml`.
- DDL scripts are in `migrations/2026/1.0.0/`.
- API spec: `specs/api-specs.md`.
