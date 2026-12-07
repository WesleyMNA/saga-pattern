# Saga Pattern — Bank Transfer

This project is a study of **distributed architecture** and the **Saga Orchestration** pattern for bank transfers
between microservices.

The Transaction Service acts as the orchestrator: it creates the transfer, persists the Saga state, and sends commands
for fraud analysis and account operations through RabbitMQ. The Saga advances only when it receives the corresponding
events and starts compensation when one step fails.

## Architecture

```mermaid
flowchart LR
    Client[Client]
    Transaction[Transaction Service]
    Fraud[Fraud Service]
    Account[Account Service]
    Notification[Notification Service]
    RabbitMQ[RabbitMQ]
    Postgres[(PostgreSQL)]
    Client -->|REST| Transaction
    Client -->|REST| Account
    Transaction --> Postgres
    Fraud --> Postgres
    Account --> Postgres
    Notification --> Postgres
    Transaction <-->|commands and events| RabbitMQ
    Fraud <-->|commands and events| RabbitMQ
    Account <-->|commands and events| RabbitMQ
    Notification <-->|result events| RabbitMQ
```

## Microservices

| Service      | Default port | Database       | Responsibility                                                                         |
|--------------|-------------:|----------------|----------------------------------------------------------------------------------------|
| Account      |       `8080` | `account`      | Creates accounts, checks balances, and executes debit, credit, and reversal operations |
| Fraud        |       `8081` | `fraud`        | Evaluates transfers using antifraud rules                                              |
| Transaction  |       `8082` | `transactions` | Exposes the transfer API and orchestrates the Saga                                     |
| Notification |            - | `notification` | Consumes results and records processed notifications                                   |

The databases are created automatically by `docker/postgres/init/init-databases.sql`.

## Technologies

- Java 25
- Spring Boot 4.2
- Spring Web MVC
- Spring Data JPA
- Spring AMQP
- PostgreSQL 17
- RabbitMQ 3 with the management dashboard
- Maven Wrapper
- Docker Compose
- Multi-stage Dockerfiles for all microservices
- SpringDoc OpenAPI
- Lombok

## Saga Flow

```text
Create transfer
        |
        v
Fraud analysis
        |
  approved?
    |       |
   yes      no
    |       |
    v       v
Debit     Transfer FAILED
source
    |
 Failure?
  |      |
  no    yes
  |      |
  v      v
Credit  Transfer FAILED
destination
  |
 Failure?
  |      |
  no    yes
  |      |
  v      v
Reverse debit
  |
  v
Transfer FAILED
  |
  v
Transfer COMPLETED
```

Persisted states:

- **Transfer:** `PROCESSING`, `COMPLETED`, `FAILED`
- **Saga:** `RUNNING`, `COMPLETED`, `FAILED`, `COMPENSATING`, `COMPENSATION_FAILED`
- **Steps:** `FRAUD_ANALYSIS`, `DEBIT_SOURCE`, `CREDIT_DESTINATION`, `COMPENSATE_DEBIT`, `FINISHED`

## Antifraud Rules

- Rejects transfers above **10,000**
- Rejects blocked destination accounts
- Rejects transfers when the source account's frequency limit is exceeded

Blocked accounts can be configured with the `fraud.blocked-destination-accounts` variable by separating account numbers
with commas.

## Reliability

- Correlation IDs and operation IDs to associate Saga messages
- Idempotency for operations and notification processing
- Pessimistic writes for critical records
- Retries and DLQs configured in RabbitMQ
- Correlated publisher confirmations and mandatory messages
- Transactional Outbox for publishing completion and failure notifications
- Publishing and processing records for already published events

## Prerequisites

- Docker and Docker Compose
- Java 25
- PowerShell or a compatible terminal

## Running with Docker

Docker Compose builds each microservice from its own Dockerfile and starts the complete stack.

From the project root, copy and adjust the environment template:

```powershell
Copy-Item .env.example .env
```

Then build and start the services:

```powershell
docker compose up -d --build
```

This starts PostgreSQL, RabbitMQ, and all four microservices.

The containerized stack exposes:

- Account: `http://localhost:8080`
- Fraud: `http://localhost:8081`
- Transaction: `http://localhost:8082`
- Notification: -
- PostgreSQL: `localhost:5432`
- RabbitMQ AMQP: `localhost:5672`
- RabbitMQ Management: `http://localhost:15672`

To view service status and logs:

```powershell
docker compose ps
docker compose logs -f
```

To stop the services:

```powershell
docker compose down
```

To also remove the persistent volumes:

```powershell
docker compose down -v
```

## Running the Microservices

Open a terminal for each project. The commands below use the Maven Wrappers included in the repository.

### Account Service

```powershell
cd account
.\mvnw.cmd spring-boot:run
```

### Fraud Service

```powershell
cd fraud
.\mvnw.cmd spring-boot:run
```

### Transaction Service

```powershell
cd transaction
.\mvnw.cmd spring-boot:run
```

### Notification Service

The port can be set explicitly to avoid conflicts:

```powershell
cd notification
$env:SERVER_PORT="8083"
.\mvnw.cmd spring-boot:run
```

## Configuration

Docker Compose reads shared settings from `.env`. `.env.example` is a safe template for local configuration.

| Variable                             | Default        | Description                              |
|--------------------------------------|----------------|------------------------------------------|
| `POSTGRES_HOST`                      | `postgres`     | PostgreSQL container hostname            |
| `POSTGRES_PORT`                      | `5432`         | PostgreSQL host port                     |
| `POSTGRES_USERNAME`                  | `postgres`     | PostgreSQL username                      |
| `POSTGRES_PASSWORD`                  | `postgres`     | PostgreSQL password                      |
| `RABBITMQ_HOST`                      | `rabbitmq`     | RabbitMQ container hostname              |
| `RABBITMQ_PORT`                      | `5672`         | RabbitMQ AMQP host port                  |
| `RABBITMQ_USERNAME`                  | `guest`        | RabbitMQ username                        |
| `RABBITMQ_PASSWORD`                  | `guest`        | RabbitMQ password                        |
| `RABBITMQ_MANAGEMENT_PORT`           | `15672`        | RabbitMQ management host port            |
| `ACCOUNT_PORT`                       | `8080`         | Account Service port                     |
| `ACCOUNT_DB_NAME`                    | `account`      | Account database name                    |
| `FRAUD_PORT`                         | `8081`         | Fraud Service port                       |
| `FRAUD_DB_NAME`                      | `fraud`        | Fraud database name                      |
| `TRANSACTION_PORT`                   | `8082`         | Transaction Service port                 |
| `TRANSACTION_DB_NAME`                | `transactions` | Transaction database name                |
| `NOTIFICATION_DB_NAME`               | `notification` | Notification database name               |
| `fraud.blocked-destination-accounts` | Empty          | Comma-separated list of blocked accounts |

The microservices can also be configured directly through their `application.yaml` files or environment variables such
as `SERVER_PORT`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `RABBITMQ_HOST`, and `RABBITMQ_PORT`. Exchange names, queues, routing
keys, DLQs, and outbox intervals are also declared in those files.

## API

### Create an account

```http
POST http://localhost:8080/api/accounts
Content-Type: application/json

{
  "ownerName": "Maria Silva"
}
```

### Get an account

```http
GET http://localhost:8080/api/accounts/{accountNumber}
```

### Get an account balance

```http
GET http://localhost:8080/api/accounts/{accountNumber}/balance
```

### Create a transfer

```http
POST http://localhost:8082/api/transfers
Content-Type: application/json

{
  "sourceAccountNumber": "source-account-number",
  "destinationAccountNumber": "destination-account-number",
  "amount": 150.00
}
```

The response contains the transfer ID and the initial `PROCESSING` state. Check the result using the returned ID:

```http
GET http://localhost:8082/api/transfers/{transferId}
```

SpringDoc is available for each microservice that exposes an HTTP API:

- Account: `http://localhost:8080/swagger-ui.html`
- Fraud: `http://localhost:8081/swagger-ui.html`
- Transaction: `http://localhost:8082/swagger-ui.html`
