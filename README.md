# Tournament Service

A backend service for managing single-elimination head-to-head tournaments.
Supports both SOLO (1v1) and TEAM-based tournament formats.

Built using Java 17, Spring Boot 3, PostgreSQL, Maven, and Docker.

---

## Overview

This service allows organizers to:

- Create tournaments
- Register players or teams
- Generate tournament brackets automatically
- Manage matches round by round
- Automatically advance winners
- View live tournament standings

---

## Tech Stack

| Component | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Database | PostgreSQL |
| ORM | Spring Data JPA / Hibernate |
| Documentation | Swagger / OpenAPI |
| Build Tool | Maven |
| Containerization | Docker & Docker Compose |

---

## Features

- SOLO and TEAM tournament support
- Automatic single-elimination bracket generation
- Automatic winner progression to next round
- Live standings calculation
- Swagger API documentation
- Docker support for easy setup
- Validation and centralized exception handling
- BYE support for incomplete brackets
- Player uniqueness enforcement across teams in same tournament

---

## Tournament Flow

### SOLO Tournament

```
1. Create tournament (format: SOLO)
2. Create player profiles
3. Register players into tournament
4. Generate bracket
5. Update match winners
6. View standings
```

### TEAM Tournament

```
1. Create tournament (format: TEAM)
2. Create players
3. Create teams
4. Add members to teams
5. Register teams into tournament
6. Generate bracket
7. Update match winners
8. View standings
```

---

## Setup & Run Instructions

### Option A — Docker (Recommended)

Only requirement is Docker Desktop installed on your machine.

**Step 1 — Clone the repository**

```bash
git clone <your-repository-url>
cd tournament-service
```

**Step 2 — Start the application**

```bash
docker compose up --build
```

First run takes 3–5 minutes. App is ready when you see:

```
Started TournamentServiceApplication in X.X seconds
```

**Step 3 — Open in browser**

```
http://localhost:8080/swagger-ui.html
```

**Stop the application**

```bash
docker compose down
```

**Stop and clear database**

```bash
docker compose down -v
```

---

### Option B — Run Locally Without Docker

Requirements: Java 17, Maven 3.8+, PostgreSQL running locally

**Step 1 — Create database**

```bash
psql -U postgres
CREATE DATABASE tournament_db;
\q
```

**Step 2 — Configure database credentials**

Open `src/main/resources/application.properties` and update:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/tournament_db
spring.datasource.username=postgres
spring.datasource.password=postgres
```

**Step 3 — Build the project**

```bash
mvn clean install -DskipTests
```

**Step 4 — Run the application**

```bash
mvn spring-boot:run
```

Application runs at `http://localhost:8080`

---

## API Documentation

**Swagger UI**
```
http://localhost:8080/swagger-ui.html
```

**OpenAPI JSON**
```
http://localhost:8080/api-docs
```

A Postman collection is also included in the repository:
`Gamehok_Tournament_API.postman_collection.json`

Import it into Postman and all endpoints are ready to use.

---

## API Endpoints

### Tournament

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/tournaments` | Create tournament |
| GET | `/api/v1/tournaments` | Get all tournaments |
| GET | `/api/v1/tournaments/{id}` | Get tournament by ID |
| PATCH | `/api/v1/tournaments/{id}` | Update tournament |

### Players

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/players` | Create player |
| GET | `/api/v1/players` | Get all players |
| GET | `/api/v1/players/{id}` | Get player by ID |
| POST | `/api/v1/tournaments/{id}/register/player/{playerId}` | Register player |

### Teams

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/teams` | Create team |
| GET | `/api/v1/teams` | Get all teams |
| GET | `/api/v1/teams/{id}` | Get team details |
| POST | `/api/v1/teams/{id}/members/{playerId}` | Add member to team |
| POST | `/api/v1/tournaments/{id}/register/team/{teamId}` | Register team |

### Bracket & Matches

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/v1/tournaments/{id}/bracket/generate` | Generate bracket |
| GET | `/api/v1/tournaments/{id}/bracket` | View bracket |
| GET | `/api/v1/tournaments/{id}/standings` | View standings |
| GET | `/api/v1/matches/{id}` | Get match details |
| PATCH | `/api/v1/matches/{id}` | Update match details |
| PATCH | `/api/v1/matches/{id}/winner` | Set winner and auto-progress |

---

## Example Requests

**Create Tournament**

```http
POST /api/v1/tournaments
```
```json
{
  "name": "Spring Championship 2025",
  "description": "Solo elimination tournament",
  "format": "SOLO",
  "maxParticipants": 8,
  "game": "Chess",
  "organizer": "Admin",
  "registrationDeadline": "2025-06-01T18:00:00",
  "startDate": "2025-06-05T10:00:00"
}
```

**Create Player**

```http
POST /api/v1/players
```
```json
{
  "username": "shadow99",
  "email": "shadow99@test.com",
  "displayName": "Shadow"
}
```

**Create Team**

```http
POST /api/v1/teams
```
```json
{
  "name": "Team Alpha",
  "tag": "ALPH",
  "captainPlayerId": 1
}
```

**Register Player**

```http
POST /api/v1/tournaments/1/register/player/1
```

**Register Team**

```http
POST /api/v1/tournaments/1/register/team/1
```

**Generate Bracket**

```http
POST /api/v1/tournaments/1/bracket/generate
```

**Set Match Winner**

```http
PATCH /api/v1/matches/1/winner
```
```json
{
  "winnerId": 3,
  "scoreParticipant1": "3",
  "scoreParticipant2": "1"
}
```

> **Note:** `winnerId` must be the `participant.id` from the bracket response — not player ID or team ID.

**View Standings**

```http
GET /api/v1/tournaments/1/standings
```

---

## Project Structure

```
src/main/java/com/gamehok/tournament/
│
├── config/
│   └── OpenApiConfig.java
│
├── controller/
│   ├── TournamentController.java
│   ├── PlayerController.java
│   ├── TeamController.java
│   ├── BracketController.java
│   └── MatchController.java
│
├── service/
│   ├── TournamentService.java
│   ├── PlayerService.java
│   ├── TeamService.java
│   └── BracketService.java
│
├── repository/
│   ├── TournamentRepository.java
│   ├── PlayerRepository.java
│   ├── TeamRepository.java
│   ├── ParticipantRepository.java
│   ├── MatchRepository.java
│   └── RoundRepository.java
│
├── entity/
│   ├── Tournament.java
│   ├── Player.java
│   ├── Team.java
│   ├── Participant.java
│   ├── Match.java
│   └── Round.java
│
├── dto/
│   ├── request/
│   └── response/
│
├── enums/
└── exception/
```

---

## Assumptions & Design Decisions

**1. Power of Two Validation**
`maxParticipants` must be 2, 4, 8, 16, 32, or 64. This is required for valid single-elimination brackets.

**2. One Team Per Player Per Tournament**
A player cannot belong to two different teams in the same tournament. This is validated during team registration.

**3. Single Bracket Generation**
Bracket can only be generated once per tournament to prevent data corruption.

**4. Random Seeding**
Participants are shuffled randomly before bracket generation.

**5. BYE Support**
If fewer participants register than `maxParticipants`, BYE matches are created and those participants auto-advance.

**6. Flexible Score Format**
Scores are stored as strings to support any game format — `"3"`, `"2:1"`, `"21-18"`.

**7. Live Standings**
Standings are computed dynamically from match results. No separate leaderboard table is maintained.

**8. No Authentication**
The organizer field is a plain string. JWT authentication can be added as a layer on top without changing business logic.

---

## Common Errors & Fixes

| Error | Fix |
|-------|-----|
| Port 8080 already in use | Change `server.port=8081` in application.properties |
| PostgreSQL connection error | Check PostgreSQL is running, database exists, credentials are correct |
| Tournament is full | Use `maxParticipants` value of 2, 4, 8, 16, 32, or 64 |
| Bracket already generated | Bracket generation is one-time only. Use GET /bracket to view it |
| Invalid winnerId | Use `participant.id` from the bracket response, not team ID or player ID |
| Player already in another team | A player can only be in one team per tournament |

---

## Future Improvements

- JWT Authentication & Authorization
- Tournament seeding system
- Double elimination support
- Match statistics and analytics
- WebSocket live updates
- Pagination and filtering
- Unit and integration tests
- Cloud deployment pipeline

---

## Author

**Siddharth Kamble**
Java Full Stack Developer
Spring Boot | PostgreSQL | REST APIs | Docker
