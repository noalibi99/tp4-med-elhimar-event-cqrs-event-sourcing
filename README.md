# TP4 — Event Sourcing & CQRS avec Axon Framework

Réalisé par : **Mohammed EL HIMAR**

Application Spring Boot illustrant les patterns **CQRS (Command Query Responsibility Segregation)** et **Event Sourcing** avec **Axon Framework**, **Axon Server** (Event Store & Message Bus) et **PostgreSQL** (Read Model).

---

## Architecture globale

```mermaid
flowchart LR
    Client["Client / Swagger UI"] -->|POST / PUT Commands| CmdCtrl["AccountCommandController"]
    CmdCtrl -->|CommandGateway| AxonBus["Axon Server (Bus & Event Store)"]
    AxonBus -->|"@CommandHandler"| Agg["AccountAggregate"]
    Agg -->|"AggregateLifecycle.apply()"| AxonBus
    AxonBus -->|"@EventHandler"| EvHandler["AccountEventHandler"]
    EvHandler -->|JPA Projection| PG["PostgreSQL (Read Model)"]
    EvHandler -->|QueryUpdateEmitter| SSE["SSE /watch/{accountId}"]
    Client -->|GET Queries| QryCtrl["AccountQueryController"]
    QryCtrl -->|QueryGateway| QryHandler["AccountQueryHandler"]
    QryHandler -->|JPA Repositories| PG
```

---

## Stack Technique

| Composant | Technologie | Rôle |
| :--- | :--- | :--- |
| **Backend** | Java 21, Spring Boot 3 | API REST & logique métier |
| **CQRS / ES** | Axon Framework 4 | CommandBus, QueryBus, Event Sourcing |
| **Event Store** | Axon Server (`axoniq/axonserver:latest`) | Stockage des événements & routage des messages |
| **Read Model** | PostgreSQL 16 + Spring Data JPA | Projections relationnelles (`account`, `account_operation`) |
| **Admin DB** | pgAdmin 4 (`dpage/pgadmin4`) | Interface web d'administration PostgreSQL |
| **Documentation** | Springdoc OpenAPI (Swagger UI) | Documentation interactive des endpoints |

---

## Structure du projet

```text
src/main/java/net/elhimar/tp4axon/
├── Tp4AxonApplication.java
├── commande/
│   ├── aggregates/AccountAggregate.java
│   ├── commandes/
│   │   ├── AddAccountCommand.java
│   │   ├── CreditAccountCommand.java
│   │   ├── DebitAccountCommand.java
│   │   └── UpdateAccountStatusCommand.java
│   ├── controllers/AccountCommandController.java
│   └── events/
│       ├── AccountActivatedEvent.java
│       ├── AccountCreatedEvent.java
│       ├── AccountCreditedEvent.java
│       ├── AccountDebitedEvent.java
│       └── AccountStatusUpdatedEvent.java
├── dto/
│   ├── AccountStatementResponseDTO.java
│   ├── AddNewAccountRequestDTO.java
│   ├── CreditAccountRequestDTO.java
│   ├── DebitAccountRequestDTO.java
│   └── UpdateAccountStatusRequestDTO.java
├── enums/
│   ├── AccountStatus.java
│   └── OperationType.java
└── query/
    ├── controllers/AccountQueryController.java
    ├── entities/
    │   ├── Account.java
    │   └── AccountOperation.java
    ├── handlers/
    │   ├── AccountEventHandler.java
    │   └── AccountQueryHandler.java
    ├── queries/
    │   ├── GetAccountStatementQuery.java
    │   ├── GetAllAccountsQuery.java
    │   └── WatchEventQuery.java
    └── repository/
        ├── AccountOperationRepository.java
        └── AccountRepository.java
```

---

## Implémentation (IntelliJ IDEA)

### 1. Command Side — `AccountAggregate` & `AccountCommandController`

L'agrégat `AccountAggregate` valide les règles métier (solde initial positif, compte activé, solde suffisant pour le débit) dans les méthodes `@CommandHandler` et émet les événements via `AggregateLifecycle.apply(...)`. L'état de l'agrégat est reconstruit dans les méthodes `@EventSourcingHandler`.

![AccountAggregate dans IntelliJ IDEA](images/05-intellij-aggregate.png)

Le contrôleur `AccountCommandController` expose les endpoints REST d'écriture et délègue les commandes au `CommandGateway`, tout en permettant de consulter l'Event Store via `EventStore.readEvents(accountId)`.

![AccountCommandController dans IntelliJ IDEA](images/06-intellij-command-controller.png)

### 2. Query Side — `AccountEventHandler` & `AccountQueryController`

`AccountEventHandler` écoute les événements émis par Axon Server (`@EventHandler`), met à jour les tables PostgreSQL (`Account` et `AccountOperation`) et notifie les abonnés temps réel via `QueryUpdateEmitter`.

![AccountEventHandler dans IntelliJ IDEA](images/07-intellij-event-handler.png)

`AccountQueryController` expose les endpoints de lecture (`GET /query/account/all`, `GET /query/account/accountStatement/{accountId}`) ainsi que le flux temps réel SSE (`GET /query/account/watch/{accountId}`).

![AccountQueryController dans IntelliJ IDEA](images/08-intellij-query-controller.png)

---

## Déploiement & Lancement

### 1. Démarrer l'infrastructure Docker

```bash
docker compose up -d
docker ps
```

![Conteneurs Docker en cours d'exécution](images/01-docker-ps.png)

### 2. Lancer l'application Spring Boot

```bash
./mvnw spring-boot:run
```

Services accessibles localement :
- **Swagger UI** : `http://localhost:8066/swagger-ui/index.html`
- **Axon Server Dashboard** : `http://localhost:8024`
- **pgAdmin 4** : `http://localhost:8088`

### 3. Interfaces d'administration

#### Axon Server — Event Store & Commands
Consultation des événements stockés (`AccountAggregate`) dans l'Event Store :

![Axon Server Event Store](images/03-axon-server-events.png)

Suivi des commandes traitées (`AddAccountCommand`, `CreditAccountCommand`, `DebitAccountCommand`) par `tp4-axon` :

![Axon Server Commands](images/12-axon-server-commands.png)

#### pgAdmin 4 — Consultation du Read Model (`es-accounts_db`)
Requête SQL sur la table `account` :

![pgAdmin 4 Account Table](images/10-pgadmin-accounts.png)

Requête SQL sur la table `account_operation` :

![pgAdmin 4 Account Operations Table](images/13-pgadmin-operations.png)

---

## Tests & Vérification

### Swagger UI — Endpoints & Exécution en direct

![Swagger UI](images/02-swagger-ui.png)

Test de l'endpoint `GET /query/account/all` directement depuis Swagger UI (`200 OK`) :

![Swagger UI Execute](images/11-swagger-execute.png)

### Scénario de test (Commandes, Event Store & Read Model)

```bash
# 1. Créer un compte (solde initial : 5000 MAD)
curl -X POST http://localhost:8066/commands/accounts/add \
  -H "Content-Type: application/json" \
  -d '{"initialBalance": 5000, "currency": "MAD"}'

# 2. Créditer le compte (+2500 MAD)
curl -X POST http://localhost:8066/commands/accounts/account/credit \
  -H "Content-Type: application/json" \
  -d '{"accountId": "<ACCOUNT_ID>", "amount": 2500, "currency": "MAD"}'

# 3. Débiter le compte (-1000 MAD)
curl -X POST http://localhost:8066/commands/accounts/account/debit \
  -H "Content-Type: application/json" \
  -d '{"accountId": "<ACCOUNT_ID>", "amount": 1000, "currency": "MAD"}'

# 4. Consulter les comptes (Read Model) et l'Event Store
curl -s http://localhost:8066/query/account/all | jq
curl -s http://localhost:8066/commands/accounts/events/<ACCOUNT_ID> | jq
```

![Vérification CQRS et Event Store](images/04-api-test-cli.png)

### Vérification du Read Model dans PostgreSQL

```bash
docker exec -it tp4-med-elhimar-event-cqrs-event-sourcing-postgres-1 \
  psql -U admin -d es-accounts_db \
  -c "SELECT id, balance, status, currency, created_at FROM account;" \
  -c "SELECT * FROM account_operation;"
```

![Tables PostgreSQL Read Model](images/09-postgres-read-model.png)
