# TP4 — Event Sourcing & CQRS avec Axon Framework

Réalisé par : **Mohammed EL HIMAR**

Application Spring Boot mettant en œuvre les patterns **CQRS** et **Event Sourcing** avec **Axon Framework**, **Axon Server** (Event Store & Message Bus) et **PostgreSQL** (Read Model).

---

## Stack Technique

- **Java 21** / **Spring Boot 3**
- **Axon Framework** & **Axon Server** (`axoniq/axonserver:latest`)
- **PostgreSQL 16** & **pgAdmin 4**
- **Spring Data JPA** & **Springdoc OpenAPI (Swagger UI)**

---

## Architecture

```
Command (REST) ──▶ CommandGateway ──▶ AccountAggregate ──▶ Axon Server (Event Store)
                                                                  │
Query (REST)   ◀── QueryGateway   ◀── AccountQueryHandler ◀── PostgreSQL (Read Model)
```

---

## Lancement du projet

### 1. Démarrer l'infrastructure Docker

```bash
docker compose up -d
docker ps
```

![Docker Compose Services](images/01-docker-ps.png)

### 2. Lancer l'application Spring Boot

```bash
./mvnw spring-boot:run
```

- **Swagger UI** : `http://localhost:8066/swagger-ui/index.html`
- **Axon Server Dashboard** : `http://localhost:8024`
- **pgAdmin 4** : `http://localhost:8088`

---

## Vérification & Captures d'écran

### Swagger UI (Commandes & Requêtes)

![Swagger UI](images/02-swagger-ui.png)

### Axon Server Dashboard

![Axon Server](images/03-axon-server.png)

### Test des endpoints CQRS & Event Store

```bash
# Créer un compte
curl -X POST http://localhost:8066/commands/accounts/add \
  -H "Content-Type: application/json" \
  -d '{"initialBalance": 5000, "currency": "MAD"}'

# Créditer / Débiter un compte
curl -X POST http://localhost:8066/commands/accounts/account/credit \
  -H "Content-Type: application/json" \
  -d '{"accountId": "<ACCOUNT_ID>", "amount": 2500, "currency": "MAD"}'

curl -X POST http://localhost:8066/commands/accounts/account/debit \
  -H "Content-Type: application/json" \
  -d '{"accountId": "<ACCOUNT_ID>", "amount": 1000, "currency": "MAD"}'

# Consulter les comptes (Read Model) & l'Event Store
curl -s http://localhost:8066/query/account/all | jq
curl -s http://localhost:8066/commands/accounts/events/<ACCOUNT_ID> | jq
```

![CQRS & Event Store Verification](images/04-api-test-cli.png)
