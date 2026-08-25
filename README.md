# fintech-wallet-api

Backend-only Spring Boot interview-practice project for wallet transfers.

The compiling base exercise implements a money transfer between two wallets with a transactional service boundary, balance validation, persisted transaction record, DTOs, validation, global exception handling, Flyway schema migrations, seed data, JUnit tests, and optional Postgres integration tests through Testcontainers.

## Stack

- Java 26
- Spring Boot 4.1
- Spring Web MVC
- Spring Data JPA
- PostgreSQL
- Flyway
- JUnit 5
- Testcontainers

## Run Locally

Start Postgres:

```bash
docker compose up -d
```

The Compose file exposes Postgres on local port `5436` to avoid common conflicts with other local Postgres instances. The app is already configured to connect to `jdbc:postgresql://localhost:5436/fintech_wallet`.

Run the API:

```bash
mvn spring-boot:run
```

Send a sample transfer:

```bash
curl -X POST http://localhost:8080/api/wallets/transfer \
  -H "Content-Type: application/json" \
  -d '{
    "fromWalletId": "11111111-1111-1111-1111-111111111111",
    "toWalletId": "22222222-2222-2222-2222-222222222222",
    "amount": "25.00"
  }'
```

Run tests:

```bash
mvn test
```

The default test run includes the base wallet tests and skips the exercise test package. The Postgres integration test uses Testcontainers and is skipped automatically when Docker is unavailable.

Run the exercise tests when working through the learning path:

```bash
mvn -Pexercises test
```

The exercise tests load the Spring context against the configured local Postgres database, so start Docker Compose first with `docker compose up -d`.

## Current API

`POST /api/wallets/transfer`

Request:

```json
{
  "fromWalletId": "11111111-1111-1111-1111-111111111111",
  "toWalletId": "22222222-2222-2222-2222-222222222222",
  "amount": "25.00",
  "idempotencyKey": "optional-future-exercise-key"
}
```

Response:

```json
{
  "transactionId": "generated-uuid",
  "fromWalletId": "11111111-1111-1111-1111-111111111111",
  "toWalletId": "22222222-2222-2222-2222-222222222222",
  "amount": 25.00,
  "fromBalance": 975.00,
  "toBalance": 275.00,
  "createdAt": "2026-01-01T00:00:00Z"
}
```

## Suggested Learning Path

1. Read `WalletService.transfer` and explain exactly what happens inside the transaction.
2. Run the passing unit tests and integration test.
3. Run exercise tests with `mvn -Pexercises test`.
4. Make the test fail for the right reason.
5. Implement the smallest production change that makes it pass.
6. Refactor only after the behavior is covered.

## Exercise 1: Rollback Test

Goal: prove transaction boundaries protect consistency.

TODOs:

- Add a controlled failure after wallet debit but before transaction commit.
- Assert both balances remain unchanged.
- Assert no `wallet_transactions` row is inserted.
- Consider whether the failure should be triggered by a test-only collaborator, invalid data, or a domain rule.

Starter test: `RollbackExerciseTest`.

## Exercise 2: Idempotency Key

Goal: retries with the same key must not move money twice.

TODOs:

- Add an `idempotency_key` column with a unique constraint.
- Decide whether the key belongs on `wallet_transactions` or a separate request table.
- Return the original transaction result for duplicate keys.
- Handle concurrent duplicate requests.

Starter test: `IdempotencyExerciseTest`.

## Exercise 3: Race Condition Demo

Goal: demonstrate that concurrent transfers can create lost updates or overdrafts when locking is missing.

TODOs:

- Write a concurrent test using `CountDownLatch` or `CyclicBarrier`.
- Start two transfers from the same wallet at the same time.
- Capture the broken behavior before fixing it.

Starter test: `ConcurrencyExerciseTest`.

## Exercise 4: Fix Concurrency

Goal: protect wallet balances under concurrent access.

TODOs:

- Option A: use optimistic locking with `@Version` and retry handling.
- Option B: use pessimistic locking with `SELECT ... FOR UPDATE`.
- Assert only valid transfers commit.
- Return a clear API error for conflicts or exhausted retries.

Starter test: `ConcurrencyExerciseTest`.

## Exercise 5: Security Ownership Checks

Goal: prevent users from spending from wallets they do not own.

TODOs:

- Introduce a simple authenticated user abstraction.
- Require the caller to own the source wallet.
- Decide whether destination wallet visibility matters.
- Add 403 responses through the global exception handler.

Starter test: `SecurityAndLoggingExerciseTest`.

## Exercise 6: Safe Logging

Goal: useful operational logs without leaking sensitive data.

TODOs:

- Log transfer attempts and outcomes with correlation IDs.
- Avoid raw idempotency keys in logs.
- Avoid logging full request bodies.
- Add a log-capture test.

Starter test: `SecurityAndLoggingExerciseTest`.

## Exercise 7: Paginated Transaction History With Index

Goal: add efficient transaction history reads.

TODOs:

- Add `GET /api/wallets/{walletId}/transactions`.
- Support page size and stable ordering.
- Use the existing `(wallet_id, created_at, id)` style indexes or adjust them based on query shape.
- Add tests that prove newest-first ordering.

Starter test: `HistoryPaginationAndAsyncExerciseTest`.

## Exercise 8: Keyset Pagination

Goal: replace offset pagination with cursor-based pagination.

TODOs:

- Encode cursor fields such as `createdAt` and `id`.
- Query rows after the cursor with deterministic tie-breaking.
- Return `nextCursor`.
- Test identical timestamps.

Starter test: `HistoryPaginationAndAsyncExerciseTest`.

## Exercise 9: Async Event After Transfer

Goal: publish post-transfer work only after the database commit succeeds.

TODOs:

- Publish a domain event after a successful transfer.
- Handle it with `@TransactionalEventListener(phase = AFTER_COMMIT)` or transaction synchronization.
- Prove no event is emitted on rollback.

Starter test: `HistoryPaginationAndAsyncExerciseTest`.

## Exercise 10: Safe Retry Simulation

Goal: model transient failures without double-charging users.

TODOs:

- Simulate a timeout or transient downstream failure.
- Retry the operation safely.
- Combine this with idempotency to avoid duplicate transfers.
- Add observability around retry attempts without leaking sensitive values.

Starter test: `HistoryPaginationAndAsyncExerciseTest`.
