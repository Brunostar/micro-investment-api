# Micro-Investment Portfolio API

REST API for a micro-investment platform: users, multiple investment accounts per user, round-up purchases into a default account, paginated transaction history, a simulated monthly maintenance fee, and withdrawals with a flat capital-gains tax.

## Stack

- Java 21, Spring Boot 3.4.2
- PostgreSQL (Flyway migrations under `src/main/resources/db/migration`)  
- OpenAPI UI: `/swagger-ui` (springdoc)

## Prerequisites

- JDK 21  
- Maven (or use the included `./mvnw`)  
- PostgreSQL 16+ for running the app locally  
- **Docker** (optional but recommended): integration tests use Testcontainers. If Docker is not available, those tests are skipped automatically.

## Configure and run

1. Create a database and user (or use Docker Compose below).

2. Set datasource settings in `src/main/resources/application.properties` (or override with environment variables):

   - `SPRING_DATASOURCE_URL`  
   - `SPRING_DATASOURCE_USERNAME`  
   - `SPRING_DATASOURCE_PASSWORD`  

3. Optional tuning (same file or env):

   - `MICROINVEST_USER_INITIAL_FUNDING_BALANCE` — simulated funding wallet for new users (default `10000.0000`)  
   - `MICROINVEST_FEES_MONTHLY_MAINTENANCE` — flat monthly fee (default `1.0000`)  
   - `MICROINVEST_TAX_WITHDRAWAL_RATE` — withdrawal tax rate (default `0.15`)  
   - `MICROINVEST_SCHEDULING_ENABLED` — set to `false` to disable the monthly fee scheduler (default `true`)

4. Run the application (default **http://localhost:8081** — see `server.port` in `application.properties`):

```bash
./mvnw spring-boot:run
```

Swagger UI: **http://localhost:8081/swagger-ui**

**Port 8080 already in use?** Another process (often Node) may own 8080. Either stop it (`ss -tlnp | grep 8080`) or run on 8080 explicitly: `SERVER_PORT=8080 ./mvnw spring-boot:run`

### Docker Compose (PostgreSQL only)

The compose file maps Postgres to **host port 15432** by default (avoids **5432** and many setups that use **5433**). If that port is busy, pick another without editing the file:

```bash
docker compose up -d
# or, e.g. if 15432 is taken:
POSTGRES_HOST_PORT=30543 docker compose up -d
```

With `sudo`, pass the variable through the environment Docker sees, for example: `sudo env POSTGRES_HOST_PORT=30543 docker compose up -d` (or `export POSTGRES_HOST_PORT=30543` then `sudo -E docker compose up -d`).

Point the app at the container (env or `application.properties`); use the **same** host port (default **15432**):

- `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:15432/microinvest`

To see what is bound to a port: `ss -tlnp | grep ':15432\\|:5432\\|:5433'` (may need `sudo` for process names).

Uses `docker-compose.yml` in the repository root (database `microinvest`, user/password `microinvest`).

If a previous run failed after creating the container, clean up then start again: `docker compose down` and remove the stuck container if needed, then `docker compose up -d`.

## Run tests

```bash
# Start Compose Postgres first (integration test uses host port 15432)
docker compose up -d

./mvnw test
```

- **Unit tests** (round-up math, withdrawal service with mocks) run without any database.  
- **`PurchaseFlowLocalIntegrationTest`** (recommended locally) hits the **same** Compose Postgres as the app (`localhost:15432`). No access to `docker.sock` is required, so it works from IntelliJ even when you only use `sudo docker compose`.  
- **`PurchaseFlowTestcontainersIntegrationTest`** (optional) starts its own Postgres container via Testcontainers. Requires your user to read `/var/run/docker.sock` (add yourself to the `docker` group and log out/in, or run tests from a terminal where `docker ps` works without `sudo`).

If the local integration test is **disabled** in the IDE, Compose is not running or not reachable on port **15432**. Start it with `docker compose up -d` and confirm:

```bash
PGPASSWORD=microinvest psql -h localhost -p 15432 -U microinvest -d microinvest -c 'SELECT 1'
```

**Fix Testcontainers “Permission denied” on docker.sock** (optional, for the Testcontainers test only):

```bash
sudo usermod -aG docker "$USER"
# log out and back in, then verify:
docker ps
```

## API overview (`/api/v1`)

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/users` | Register a user |
| `GET` | `/users` | List users (paginated: `page`, `size`, max 100) |
| `GET` | `/users/{userId}` | Get user profile and simulated funding balance |
| `POST` | `/users/{userId}/accounts` | Create an investment account; first account or explicit default becomes the default |
| `GET` | `/users/{userId}/accounts` | List all accounts for a user |
| `GET` | `/accounts/{accountId}` | Get account details (balance, default flag, active) |
| `GET` | `/accounts/{accountId}/balance` | Current account balance only |
| `POST` | `/users/{userId}/purchases` | Record a purchase; round-up is moved from simulated funding into the user’s **default** account (single atomic transaction) |
| `GET` | `/accounts/{accountId}/transactions` | Paginated history (`page`, `size`, max size 100) |
| `POST` | `/accounts/{accountId}/withdrawals` | Withdraw gross amount; response includes 15% tax withheld and net payout; balance reduced by gross |

Errors use a consistent JSON body (`ApiError`: `timestamp`, `status`, `code`, `message`, optional `fieldErrors`).

## Postman

Ready-made requests and tests live under [`postman/`](postman/):

| File | Purpose |
|------|---------|
| [`postman/Micro-Investment-API.postman_collection.json`](postman/Micro-Investment-API.postman_collection.json) | Collection with **Happy path** (run in order) and **Errors** folders |
| [`postman/Local.postman_environment.json`](postman/Local.postman_environment.json) | Environment with `baseUrl` = `http://localhost:8081` |

**Import in Postman**

1. **Import** → drag both JSON files (or import collection, then import environment).
2. Select the **Micro-Investment Local** environment.
3. Start the app and Compose Postgres (`docker compose up -d`, `./mvnw spring-boot:run`).
4. Open the **Happy path** folder → **Run collection** (runner). Variables `userId` and `accountId` are set automatically from responses.

**Manual smoke test**

```bash
curl -s http://localhost:8081/api/v1/users?page=0&size=5 | jq .
```

Swagger UI remains available at **http://localhost:8081/swagger-ui** for interactive exploration.

## Design notes

- **Atomic purchase + investment:** Funding, account balance, and ledger rows are updated in one `@Transactional` boundary. Funding is validated **before** any ledger rows are written so a failed transfer does not leave an inconsistent purchase record.  
- **Concurrency:** `recordPurchase` locks the `app_users` row and the user’s default `investment_accounts` row with `PESSIMISTIC_WRITE`, serializing concurrent round-ups for the same user. JPA `@Version` on users and accounts adds optimistic checks on other updates.  
- **Monthly fee:** Cron `0 0 0 1 * *` (UTC) deducts the configured flat fee from each **active** account when balance is sufficient. Each account is processed in its own `REQUIRES_NEW` transaction so one failure does not roll back others.

## License

See `LICENSE` in the repository.
