# Spring E-commerce Backend

A Spring Boot store API built while following Code with Mosh’s Spring Boot course. The repository includes user authentication, products, carts, orders, Stripe checkout, and payment webhooks.

## Features and stack

- Registration, JWT access tokens, and refresh-token cookies.
- Product CRUD and category filtering.
- Cart creation and item management.
- Authenticated order access and role-based administration.
- Stripe checkout and webhook processing.
- MySQL, Spring Data JPA, Flyway migrations, MapStruct, and request validation.

## Requirements

- JDK 23, as configured in `pom.xml`.
- MySQL and a database user allowed to create and update the `store_api` schema.
- Stripe test credentials for checkout and webhook testing.

## Configuration

Copy `.env.example` to `.env` and fill in:

| Variable | Purpose |
| --- | --- |
| `JWT_SECRET` | A locally generated signing secret of at least 32 bytes for the configured HMAC key handling. |
| `STRIPE_SECRET_KEY` | Stripe test-mode API credential. |
| `STRIPE_WEBHOOK_SECRET_KEY` | Signing secret for the webhook endpoint used in your test environment. |

The project includes `spring-dotenv` to load `.env`. Keep credentials out of commits.

Set the database connection through Spring environment variables:

```sh
export SPRING_DATASOURCE_URL='jdbc:mysql://localhost:3306/store_api?createDatabaseIfNotExist=true'
export SPRING_DATASOURCE_USERNAME='your_database_user'
export SPRING_DATASOURCE_PASSWORD='your_database_password'
```

These override the development values in `application.yaml`. Flyway migrations are under `src/main/resources/db/migration/`. The separate Flyway Maven plugin has its own connection settings in `pom.xml`; runtime datasource overrides do not automatically update those plugin settings.

`websiteUrl` defaults to `http://localhost:4242` for checkout redirects. Override it with `WEBSITEURL` if your checkout frontend uses another origin.

## Run locally

```sh
git clone https://github.com/PravatKumaraMishra/Spring-E-commerce-Backend.git
cd Spring-E-commerce-Backend
cp .env.example .env
# Fill .env and export the database settings described above.
sh mvnw spring-boot:run
```

The API uses port 8080 by default. MySQL must be available before startup; migrations create the application tables.

## Example workflow

Register a user:

```sh
curl -X POST http://localhost:8080/users   -H 'Content-Type: application/json'   -d '{"name":"Demo User","email":"demo@example.com","password":"example-password"}'
```

Log in with the same email and password at `POST /auth/login`, save the returned access token, and send it as `Authorization: Bearer <token>` on protected requests. The login response also sets a refresh-token cookie for `POST /auth/refresh`.

## Main routes

| Route | Purpose |
| --- | --- |
| `/users` | Registration and user management. |
| `/auth/login`, `/auth/refresh`, `/auth/me` | Authentication and current user. |
| `/products` | Product listing and management. |
| `/carts` and `/carts/{cartId}/items` | Cart creation and item operations. |
| `/orders` | Authenticated order retrieval. |
| `/checkout` | Create a Stripe checkout session. |
| `/checkout/webhook` | Receive Stripe event notifications. |
| `/admin/hello` | Admin-role example endpoint. |

Access rules differ by operation: carts and registration are public, the admin path requires ADMIN, and most other requests require authentication. Configure Stripe to deliver test events to `/checkout/webhook` and use the matching signing secret.

## Build and checks

```sh
sh mvnw test
sh mvnw package
```

Tests and runtime startup may require database and environment configuration. A 401 means authentication is missing or invalid; a 403 means access is denied. Check database connectivity and Flyway errors if startup fails.

## Project structure

- `controllers/`: REST endpoints.
- `services/`: store operations and payment handling.
- `entities/`, `repositories/`: persistence model and queries.
- `dtos/`, `mappers/`: request and response mapping.
- `config/`, `filters/`: JWT, security, and Stripe configuration.
- `src/main/resources/db/migration/`: versioned SQL migrations.

## Attribution

Based on [Code with Mosh’s Spring Boot course](https://codewithmosh.com/p/spring-boot-advanced) and its [starter repository](https://github.com/mosh-hamedani/spring-api-starter). This repository records my implementation and learning progress.
