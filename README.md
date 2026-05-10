# 🍽️ Le Baroque — Backend Microservices

API REST pour un système de réservation de restaurant, architecturé en microservices Spring Cloud.

## Stack technique

| Composant | Technologie |
|-----------|-------------|
| Language | Java 17 |
| Framework | Spring Boot 3.2.0 |
| Microservices | Spring Cloud 2023.0.0 |
| Service Discovery | Eureka Server |
| Configuration | Spring Cloud Config (native) |
| API Gateway | Spring Cloud Gateway (WebFlux) |
| Communication inter-services | OpenFeign + Resilience4j |
| Messaging async | RabbitMQ (AMQP) |
| Base de données | H2 (in-memory, dev) |
| Documentation API | springdoc-openapi (Swagger UI) |
| Conteneurisation | Docker / Docker Compose |

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                      CLIENT (Angular)                    │
└──────────────────────────┬──────────────────────────────┘
                           │ HTTP :8080
                ┌──────────▼──────────┐
                │    API Gateway       │  :8080
                │  (Spring Gateway)    │
                └──┬──────────────┬───┘
                   │              │
        ┌──────────▼──┐    ┌──────▼──────────┐
        │ service-table│    │service-reservation│
        │   :8081      │◄───│     :8082         │
        └─────────────┘    └────────┬──────────┘
                                    │ AMQP
                           ┌────────▼──────────┐
                           │service-notification│
                           │     (consumer)     │
                           └────────────────────┘

        ┌─────────────────┐   ┌─────────────────┐
        │  eureka-server   │   │  config-server   │
        │     :8761        │   │     :8888        │
        └─────────────────┘   └─────────────────┘
```

## Modules

| Module | Port | Rôle |
|--------|------|------|
| `eureka-server` | 8761 | Service Discovery |
| `config-server` | 8888 | Configuration centralisée |
| `api-gateway` | 8080 | Point d'entrée unique, circuit breaker |
| `service-table` | 8081 | CRUD des tables restaurant |
| `service-reservation` | 8082 | Réservations, disponibilités, Feign vers service-table |
| `service-notification` | — | Consommateur RabbitMQ, logs de notifications |

## Prérequis

- Java 17+
- Maven 3.8+
- Docker & Docker Compose

## Démarrage rapide

### 1. RabbitMQ via Docker

```bash
docker compose up -d
```

### 2. Ordre de démarrage (important)

```bash
# Infrastructure
cd eureka-server  && mvn spring-boot:run &
cd config-server  && mvn spring-boot:run &

# Attendre ~10s que Eureka soit prêt, puis :
cd service-table        && mvn spring-boot:run &
cd service-reservation  && mvn spring-boot:run &
cd service-notification && mvn spring-boot:run &

# En dernier :
cd api-gateway && mvn spring-boot:run
```

### 3. Vérifications

| URL | Description |
|-----|-------------|
| http://localhost:8761 | Eureka Dashboard |
| http://localhost:8080/swagger-ui.html | Swagger UI (via Gateway) |
| http://localhost:15672 | RabbitMQ Management (guest/guest) |
| http://localhost:8082/h2-console | H2 Console (réservations) |
| http://localhost:8081/h2-console | H2 Console (tables) |

## API principale (via Gateway :8080)

### Tables

```
GET    /api/tables                          Liste toutes les tables
GET    /api/tables/{id}                     Détail d'une table
GET    /api/tables/disponibles?convives=N   Tables disponibles
POST   /api/tables                          Créer une table
PUT    /api/tables/{id}                     Modifier une table
PATCH  /api/tables/{id}/disponibilite       Changer la disponibilité
DELETE /api/tables/{id}                     Supprimer une table
```

### Réservations

```
GET    /api/reservations                    Liste toutes les réservations
GET    /api/reservations/{id}               Détail d'une réservation
GET    /api/reservations/email/{email}      Réservations par email
GET    /api/reservations/tables-disponibles?convives=N&date=YYYY-MM-DD&debut=HH:mm&fin=HH:mm
POST   /api/reservations                    Créer une réservation
PATCH  /api/reservations/{id}/statut        Changer le statut
DELETE /api/reservations/{id}/annuler       Annuler une réservation
```

## Flux de réservation

1. Le client appelle `GET /api/reservations/tables-disponibles`
2. `service-reservation` interroge `service-table` via **Feign** pour la liste des tables
3. Il filtre selon les créneaux déjà réservés en base locale
4. À la création d'une réservation, un événement est publié sur **RabbitMQ** (`reservation.created`)
5. `service-notification` consomme l'événement et logue la notification

## Configuration

Les configurations centralisées sont dans `config-server/src/main/resources/config/`.

> ⚠️ **Production** : Remplacer les credentials RabbitMQ par défaut (`guest/guest`) et utiliser une vraie base de données (PostgreSQL, MySQL).

## Frontend

Le frontend Angular est disponible dans le repo [my-restaurant-front](https://github.com/Taka31/my-restaurant-front).
