# Order Management System

## Overview

A full-stack portfolio project built with Java, Spring Boot and React. The project demonstrates REST APIs, authentication, caching, event-driven messaging, gRPC, containerization and cloud deployment.

## Technology stack

- Java 21, Spring Boot 4.1.1, Maven
- PostgreSQL 16, Redis, Apache Kafka
- JWT authentication, gRPC and Protocol Buffers
- Docker and Docker Compose
- React, Vite and JavaScript
- Azure Container Registry and Azure App Service (deployment work)

## Architecture

The React frontend calls the Spring Boot REST API. The backend persists orders in PostgreSQL, uses Redis for caching, publishes order events to Kafka, and exposes an internal gRPC service. JWT protects the order endpoints.

## Backend implementation

- CRUD operations for orders with PostgreSQL persistence.
- Registration and login endpoints at `/api/auth/register` and `/api/auth/login`.
- Login returns a raw JWT; the frontend stores it in localStorage and sends it as a bearer token.
- Redis caching with Jackson JSON serialization.
- Kafka topic `order-created` and consumer group `order-management-group`.
- gRPC `OrderService` with `GetOrder`, defined in `order.proto`.
- Dockerized backend and supporting services.

## Local environment

| Component | Port / name |
| --- | --- |
| Spring Boot REST | 8080 |
| gRPC | 9090 |
| PostgreSQL | 5432, `order-postgres` |
| Redis | 6379, `order-redis` |
| Kafka | 9092, `order-kafka` |
| React / Vite | 5173 |

Database: `orderdb`; database user: `orderuser`. Keep passwords and JWT secrets outside version control. Backend package: `com.example.ordermanagement`.

## Build and run

From the project root, with Java 21 and Docker installed:

```bash
./mvnw clean package -DskipTests
docker compose up --build -d
```

The backend JAR is `order-management-0.0.1-SNAPSHOT.jar`; the Docker image uses `eclipse-temurin:21-jre`. Check the compose configuration before stopping services: the current setup has no named PostgreSQL volume, so `docker compose down` can remove database data.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Set `VITE_API_URL=http://localhost:8080` in `frontend/.env`. Open http://localhost:5173.

The frontend includes login, token storage, logout, protected order CRUD, a service layer and handling for expired sessions. An earlier issue in `Orders.jsx` was `onLogin is not a function`.

## Azure deployment

The project uses Azure Container Registry and Azure App Service resources in `order-management-rg`. Existing resources include `ordermanagementacr`, `order-management-env`, `order-management-app`, `order-management-identity`, and PostgreSQL flexible server `order-management-db`. Do not delete the resource group during lab cleanup.

A separate Microsoft Learn container-hosting exercise was completed using a dedicated registry `docprocessoracr`, image `docprocessor:v1`, Linux Basic B1 plan `docprocessor-plan` in Central US, and web app `docprocessor-web-7264`. East US B1 quota was zero, so Central US was used. The app used a user-assigned managed identity with `AcrPull` permission. Port 80 and app service storage were configured, Always On and container logging enabled, and the documents endpoint returned one processed document. The diagnostic console sign-in was unreachable; application settings were verified through Azure CLI instead.

The exercise web app, plan and registry were subsequently deleted. These were separate from the Order Management deployment. The exercise is not a deployment of the Order Management application itself.

## Project roadmap

- [x] CRUD and PostgreSQL
- [x] JWT authentication
- [x] Redis
- [x] Kafka
- [x] gRPC
- [x] Docker
- [x] React frontend
- [x] Azure deployment
- [x] AI / RAG integration

The user has confirmed the React, Azure deployment, and AI/RAG stages are complete. Detailed implementation and verification steps for the final Azure and AI/RAG stages are not recorded here; add the exact service configuration and endpoints from the repository when available.

## Lessons learned

- Use Java 21 with the Maven wrapper; an older system Maven was using Java 8 and caused a gRPC build failure.
- Use managed identity and registry pull permissions instead of registry admin credentials where possible.
- Check regional App Service quotas before provisioning paid plans.
- Keep exercise resources separate and verify their names before cleanup.
- Never commit credentials, tokens, local environment files or cloud secrets.
