# Secure Multi-Currency Wallet

Backend: Spring Boot 3 (JWT, JPA, Swagger) + PostgreSQL
Frontend: Flutter 3 (planned)

## Running with Docker Compose

```bash
docker compose up --build
```

Backend API base URL: `http://localhost:8080/api`

Swagger: `http://localhost:8080/api/swagger-ui/index.html`

Default DB credentials (dev): database `wallet`, user `wallet`, password `wallet`

## Endpoints (initial)

- `POST /api/auth/register` { fullName, email, password } -> { token }
- `POST /api/auth/login` { email, password } -> { token }
- `GET /api/wallets` (Bearer) -> list wallets
- `POST /api/wallets` (Bearer) { currency } -> wallet
- `POST /api/wallets/send` (Bearer) { currency, toWalletId, amount } -> transaction
- `GET /api/wallets/{walletId}/transactions` (Bearer) -> history

## Environment

- `JWT_SECRET` (required in production)

## Next

- Scaffold Flutter app and integrate auth + biometrics
- Currency conversion and rates service
- Hardening and tests
