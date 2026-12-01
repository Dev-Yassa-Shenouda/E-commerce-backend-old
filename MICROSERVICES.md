# Microservices migration

The project now has a Docker Compose deployment with an Nginx API gateway and independent Catalog, Orders, Payments, Identity, and Analytics services alongside the legacy backend. The gateway routes the corresponding API domains to these services while preserving existing public paths and response formats. The frontend CORS origin is configured for the current `http://localhost:4200` frontend.

## Run locally

1. Copy `.env.example` to `.env` and set unique local values for `POSTGRES_PASSWORD` and `JWT_SECRET`. `JWT_SECRET` must be Base64-encoded and decode to at least 32 bytes. Configure OAuth client credentials if you use Google or GitHub sign-in.
2. Run `docker compose up --build`.
3. Use `http://localhost:8080` as the API base URL. Override `GATEWAY_PORT` if port 8080 is already in use.

PostgreSQL data persists in the `postgres_data` volume. The legacy backend initializes the existing schema; Catalog validates and reads that schema. Do not remove the volume to reset data unless you intend to delete the local database.

## Extracted service boundaries

Catalog owns product/category CRUD and reads, product FAQs, wishlists, and review submission. Orders owns cart, order administration, order tracking, order-derived product details, and checkout routes. Payments owns wallet, payment lookup, and coupon management. Identity owns sign-up, login, verification, password recovery, and OAuth routes. Analytics owns the admin dashboard read model. Catalog, Orders, and Payments validate the existing signed JWT and current account role; Identity signs tokens compatible with the legacy API.

The services currently share the existing PostgreSQL database and tables as a migration bridge; independent service-owned databases and asynchronous inter-service contracts are still needed before this is a fully decoupled production architecture.

The previous OAuth and JWT values embedded in configuration have been externalized. Existing local deployments must set their credentials in the environment; rotate any values that were previously committed or shared.
